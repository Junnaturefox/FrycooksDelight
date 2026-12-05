package com.uraneptus.frycooks_delight.common.blocks;

import com.mojang.serialization.MapCodec;
import com.uraneptus.frycooks_delight.client.OilBubbleOptions;
import com.uraneptus.frycooks_delight.common.FryingUtil;
import com.uraneptus.frycooks_delight.common.recipe.FryingRecipe;
import com.uraneptus.frycooks_delight.core.other.FCDCriteriaTriggers;
import com.uraneptus.frycooks_delight.core.other.tags.FCDBlockTags;
import com.uraneptus.frycooks_delight.core.other.tags.FCDEntityTypeTags;
import com.uraneptus.frycooks_delight.core.other.tags.FCDItemTags;
import com.uraneptus.frycooks_delight.core.registry.FCDBlocks;
import com.uraneptus.frycooks_delight.core.registry.FCDDamageTypes;
import com.uraneptus.frycooks_delight.core.registry.FCDItems;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.WorldlyContainerHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/**
 * The frying cauldron: a vanilla-shaped cauldron filled with oil.
 * <p>
 * Oil stage 1..8 heats up while standing on a heat source; stage 8 is boiling hot grease, stage 9 has
 * cooled down into a lard block that can be pulled out of the cauldron.
 * <p>
 * All right-click handling goes through {@link CauldronInteraction} maps instead of a global
 * {@code PlayerInteractEvent} listener: that keeps the logic server authoritative and avoids touching
 * registry holders from a global event handler (which used to crash clients on servers with
 * registry-tweaking mods installed).
 */
public class CanolaOilCauldronBlock extends LayeredCauldronBlock implements WorldlyContainerHolder {
    public static final IntegerProperty OIL_STAGE = IntegerProperty.create("oil_stage", 1, 9);
    public static final int MIN_OIL_STAGE = 1;
    /** From this stage on the oil is boiling hot grease - food burns instead of frying. */
    public static final int HOT_STAGE = 8;
    /** Boiling oil left without a heat source turns into lard. */
    public static final int LARD_STAGE = 9;

    // Declared before OIL_INTERACTIONS: that field's initializer already reads this one.
    private static final CauldronInteraction DEFAULT_OIL_INTERACTION = (state, level, pos, player, hand, stack) ->
            stack.is(FCDItemTags.OILS)
                    ? addOil(state, level, pos, player, hand, stack)
                    : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

    public static final CauldronInteraction.InteractionMap OIL_INTERACTIONS = createInteractionMap();

    public CanolaOilCauldronBlock(Properties properties) {
        super(Biome.Precipitation.NONE, OIL_INTERACTIONS, properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(OIL_STAGE, MIN_OIL_STAGE));
    }

    private static CauldronInteraction.InteractionMap createInteractionMap() {
        Object2ObjectOpenHashMap<Item, CauldronInteraction> map = new Object2ObjectOpenHashMap<>();
        map.defaultReturnValue(DEFAULT_OIL_INTERACTION);
        map.put(Items.GLASS_BOTTLE, CanolaOilCauldronBlock::fillOilBottle);
        map.put(Items.BUCKET, CanolaOilCauldronBlock::fillHotGreaseBucket);
        CauldronInteraction.InteractionMap interactionMap = new CauldronInteraction.InteractionMap("frycooks_delight_oil", map);
        CauldronInteraction.INTERACTIONS.put(interactionMap.name(), interactionMap);
        return interactionMap;
    }

    /**
     * Registers the interactions that live on the <em>vanilla</em> cauldron: pouring oil (or hot grease)
     * into an empty cauldron turns it into a frying cauldron.
     */
    public static void registerEmptyCauldronInteractions() {
        java.util.Map<Item, CauldronInteraction> empty = CauldronInteraction.EMPTY.map();
        empty.put(FCDItems.HOT_GREASE_BUCKET.get(), CanolaOilCauldronBlock::fillEmptyCauldronWithHotGrease);
        // Anything that is not explicitly registered falls through to this handler, which is how other
        // mods' oils (the #frycooks_delight:oils tag) can fill a cauldron too. Fastutil maps keep a
        // dedicated default value slot, which is exactly what vanilla itself relies on.
        if (empty instanceof Object2ObjectOpenHashMap rawMap) {
            @SuppressWarnings("unchecked")
            Object2ObjectOpenHashMap<Item, CauldronInteraction> map = (Object2ObjectOpenHashMap<Item, CauldronInteraction>) rawMap;
            CauldronInteraction previous = map.defaultReturnValue();
            map.defaultReturnValue((state, level, pos, player, hand, stack) ->
                    stack.is(FCDItemTags.OILS)
                            ? fillEmptyCauldron(state, level, pos, player, hand, stack)
                            : previous.interact(state, level, pos, player, hand, stack));
        }
    }

    // ------------------------------------------------------------------
    // Interactions
    // ------------------------------------------------------------------

    private static ItemInteractionResult fillEmptyCauldron(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, oilContainer(stack)));
        level.setBlockAndUpdate(pos, FCDBlocks.CANOLA_OIL_CAULDRON.get().defaultBlockState().setValue(LEVEL, 1));
        level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
        return ItemInteractionResult.SUCCESS;
    }

    private static ItemInteractionResult fillEmptyCauldronWithHotGrease(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
        level.setBlockAndUpdate(pos, FCDBlocks.CANOLA_OIL_CAULDRON.get().defaultBlockState()
                .setValue(LEVEL, 3)
                .setValue(OIL_STAGE, HOT_STAGE));
        level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
        return ItemInteractionResult.SUCCESS;
    }

    /** Tops the cauldron up with oil: one oil item per vanilla fill level, up to a full cauldron. */
    private static ItemInteractionResult addOil(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        int currentLevel = state.getValue(LEVEL);
        if (currentLevel >= 3) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, oilContainer(stack)));
        level.setBlockAndUpdate(pos, state.setValue(LEVEL, currentLevel + 1));
        level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
        return ItemInteractionResult.SUCCESS;
    }

    /** Filling a glass bottle with canola oil - unless the oil is boiling hot, then it burns the player. */
    private static ItemInteractionResult fillOilBottle(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        if (state.getValue(OIL_STAGE) >= HOT_STAGE) {
            if (level.isClientSide) {
                return ItemInteractionResult.SUCCESS;
            }
            if (!player.isCreative()) {
                player.hurt(FCDDamageTypes.frying(level), 1.0F);
            }
            return ItemInteractionResult.SUCCESS;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }

        player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(FCDItems.CANOLA_OIL.get())));
        lowerFillLevel(state, level, pos);
        level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.gameEvent(null, GameEvent.FLUID_PICKUP, pos);
        return ItemInteractionResult.SUCCESS;
    }

    /** A bucket only scoops the boiling stage; cooled down grease is harvested as lard instead. */
    private static ItemInteractionResult fillHotGreaseBucket(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        if (state.getValue(OIL_STAGE) != HOT_STAGE) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(FCDItems.HOT_GREASE_BUCKET.get())));
        level.setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
        level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.gameEvent(null, GameEvent.FLUID_PICKUP, pos);
        return ItemInteractionResult.SUCCESS;
    }

    /** Empty hand on a cold cauldron: pull the lard block out. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (state.getValue(OIL_STAGE) != LARD_STAGE) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        player.addItem(new ItemStack(FCDBlocks.LARD_BLOCK.get()));
        level.setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, state));
        level.playSound(null, pos, SoundEvents.SLIME_BLOCK_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
        return InteractionResult.CONSUME;
    }

    /** The item that is handed back when an oil item is emptied into the cauldron. */
    private static ItemStack oilContainer(ItemStack stack) {
        return stack.hasCraftingRemainingItem() ? stack.getCraftingRemainingItem() : new ItemStack(Items.GLASS_BOTTLE);
    }

    // ------------------------------------------------------------------
    // Ticking / visual state
    // ------------------------------------------------------------------

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(OIL_STAGE);
    }

    @Override
    public MapCodec<LayeredCauldronBlock> codec() {
        return LayeredCauldronBlock.CODEC;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!isBoiling(state, level, pos) || state.getValue(OIL_STAGE) > HOT_STAGE) {
            return;
        }
        int color = state.getValue(OIL_STAGE) < HOT_STAGE ? 12955730 : 5848363;
        for (int i = 0; i < 2; i++) {
            double x = pos.getX() + 0.125 + 0.75 * random.nextFloat();
            double y = pos.getY() + 0.9375;
            double z = pos.getZ() + 0.125 + 0.75 * random.nextFloat();
            level.addParticle(new OilBubbleOptions(Vec3.fromRGB24(color).toVector3f()), x, y, z, 0.0, 0.02, 0.0);
        }
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int stage = state.getValue(OIL_STAGE);
        if (stage < HOT_STAGE) {
            if (isBoiling(state, level, pos) && random.nextInt(10) == 0) {
                level.setBlock(pos, state.setValue(OIL_STAGE, stage + 1), Block.UPDATE_ALL);
            }
        } else if (stage == HOT_STAGE && !isHeatedFromBelow(level, pos) && !level.dimensionType().ultraWarm()) {
            level.setBlock(pos, state.setValue(OIL_STAGE, LARD_STAGE), Block.UPDATE_ALL);
        }
    }

    // ------------------------------------------------------------------
    // Frying
    // ------------------------------------------------------------------

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || !isBoiling(state, level, pos)) {
            return;
        }
        if (entity instanceof ItemEntity itemEntity) {
            fry(itemEntity, state, level, pos);
        } else if (entity instanceof LivingEntity living && !living.getType().is(FCDEntityTypeTags.FRYING_IMMUNE_ENTITY_TYPES)) {
            entity.hurt(FCDDamageTypes.frying(level), 2.0F);
        }
    }

    private static void fry(ItemEntity itemEntity, BlockState state, Level level, BlockPos pos) {
        ItemStack stack = itemEntity.getItem();
        int count = stack.getCount();
        int stage = state.getValue(OIL_STAGE);

        if (FryingUtil.isDestroyedByOil(stack)) {
            itemEntity.discard();
            FryingUtil.playExtinguishSound(level, pos);
            increaseStage(level, pos, state, count);
            return;
        }

        if (stack.is(FCDItemTags.CAUSE_OIL_OVERFLOW)) {
            // Ice (or similar) in boiling oil makes the cauldron boil over into hot grease.
            BlockPos above = pos.above();
            if (level.getBlockState(above).canBeReplaced()) {
                level.setBlock(above, FCDBlocks.HOT_GREASE.get().defaultBlockState(), Block.UPDATE_ALL);
            }
            level.setBlock(pos, Blocks.CAULDRON.defaultBlockState(), Block.UPDATE_ALL);
            FryingUtil.playExtinguishSound(level, pos);
            if (itemEntity.getOwner() instanceof ServerPlayer serverPlayer) {
                FCDCriteriaTriggers.FRYING_ICE.trigger(serverPlayer);
            }
            itemEntity.discard();
            return;
        }

        if (stage >= HOT_STAGE) {
            if (FryingUtil.canBeFried(stack)) {
                itemEntity.discard();
                FryingUtil.spawnFriedItem(level, pos, FryingUtil.burntMorsel(count), 1.0F);
                increaseStage(level, pos, state, count);
            }
            return;
        }

        FryingRecipe recipe = FryingRecipe.findFor(level, stack);
        if (recipe != null) {
            itemEntity.discard();
            for (ItemStack result : recipe.getResults()) {
                FryingUtil.spawnFriedItem(level, pos, result.copyWithCount(result.getCount() * count), 1.0F);
            }
            increaseStage(level, pos, state, count);
            return;
        }

        if (!FryingUtil.canBeFried(stack)) {
            return;
        }
        itemEntity.discard();
        if (stack.is(FCDItemTags.IS_FRIED)) {
            // Already fried food survives another round, it just does not turn into anything better.
            FryingUtil.spawnFriedItem(level, pos, stack.copyWithCount(count), 0.5F);
        } else {
            FryingUtil.spawnFriedItem(level, pos, FryingUtil.burntMorsel(count), 1.0F);
            increaseStage(level, pos, state, count);
        }
    }

    /**
     * Every item fried away has a 1 in 10 chance to noticeably dirty the oil. The stage is re-read from the
     * live block state on every step so that several increments in one batch stack correctly instead of
     * all writing the same "old stage + 1" value.
     */
    private static void increaseStage(Level level, BlockPos pos, BlockState state, int itemCount) {
        for (int i = 0; i < itemCount; i++) {
            BlockState current = level.getBlockState(pos);
            if (!(current.getBlock() instanceof CanolaOilCauldronBlock)) {
                return;
            }
            int stage = current.getValue(OIL_STAGE);
            if (stage >= HOT_STAGE) {
                return;
            }
            if (level.random.nextInt(10) == 0) {
                level.setBlock(pos, current.setValue(OIL_STAGE, stage + 1), Block.UPDATE_ALL);
            }
        }
    }

    public static boolean isBoiling(BlockState state, Level level, BlockPos pos) {
        return state.getValue(LEVEL) == 3 && isHeatedFromBelow(level, pos);
    }

    /** Hot blocks below the cauldron, plus lit campfires. */
    public static boolean isHeatedFromBelow(Level level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        if (below.is(FCDBlockTags.FRY_HEAT_SOURCES)) {
            return true;
        }
        return below.getBlock() instanceof CampfireBlock && below.getValue(CampfireBlock.LIT);
    }

    // ------------------------------------------------------------------
    // Lard extraction through hoppers / containers
    // ------------------------------------------------------------------

    @Override
    public WorldlyContainer getContainer(BlockState state, LevelAccessor level, BlockPos pos) {
        return state.getValue(OIL_STAGE) == LARD_STAGE ? new OutputContainer(state, level, pos) : new EmptyContainer();
    }

    /** Used only for the "nothing to extract" case; keeps the hopper path cheap. */
    static class EmptyContainer extends SimpleContainer implements WorldlyContainer {
        public EmptyContainer() {
            super(0);
        }

        @Override
        public int[] getSlotsForFace(Direction side) {
            return new int[0];
        }

        @Override
        public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
            return false;
        }

        @Override
        public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
            return false;
        }
    }

    static class OutputContainer extends SimpleContainer implements WorldlyContainer {
        private final BlockState state;
        private final LevelAccessor level;
        private final BlockPos pos;
        private boolean changed;

        public OutputContainer(BlockState state, LevelAccessor level, BlockPos pos) {
            super(new ItemStack(FCDBlocks.LARD_BLOCK.get()));
            this.state = state;
            this.level = level;
            this.pos = pos;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public int[] getSlotsForFace(Direction side) {
            return side == Direction.DOWN ? new int[]{0} : new int[0];
        }

        @Override
        public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
            return false;
        }

        @Override
        public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
            return !this.changed && direction == Direction.DOWN && stack.is(FCDBlocks.LARD_BLOCK.get().asItem());
        }

        @Override
        public void setChanged() {
            this.level.setBlock(this.pos, Blocks.CAULDRON.defaultBlockState(), Block.UPDATE_ALL);
            this.level.gameEvent(GameEvent.BLOCK_CHANGE, this.pos, GameEvent.Context.of(null, this.state));
            this.changed = true;
        }
    }
}
