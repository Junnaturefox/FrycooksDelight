package com.uraneptus.frycooks_delight;

import com.uraneptus.frycooks_delight.core.events.FCDCommonEvents;
import com.uraneptus.frycooks_delight.core.events.FCDEntityEvents;
import com.uraneptus.frycooks_delight.core.events.FCDPlayerEvents;
import com.uraneptus.frycooks_delight.core.other.FCDCriteriaTriggers;
import com.uraneptus.frycooks_delight.core.other.FCDTextUtil;
import com.uraneptus.frycooks_delight.core.registry.FCDBlocks;
import com.uraneptus.frycooks_delight.core.registry.FCDCreativeTabs;
import com.uraneptus.frycooks_delight.core.registry.FCDFluids;
import com.uraneptus.frycooks_delight.core.registry.FCDItems;
import com.uraneptus.frycooks_delight.core.registry.FCDMobEffects;
import com.uraneptus.frycooks_delight.core.registry.FCDParticleTypes;
import com.uraneptus.frycooks_delight.core.registry.FCDRecipes;
import com.uraneptus.frycooks_delight.data.FCDDataGen;
import com.uraneptus.frycooks_delight.data.server.advancements.FCDFDAdvancements;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

@Mod(FrycooksDelight.MOD_ID)
public class FrycooksDelight {
    public static final String MOD_ID = "frycooks_delight";

    public FrycooksDelight(IEventBus modEventBus) {
        FCDTextUtil.init();
        // Fills the advancement title/description strings before any data provider runs; data providers may
        // execute in parallel, so this cannot be done inside the advancement generator.
        FCDFDAdvancements.initAdvancementTranslations();

        FCDBlocks.BLOCKS.register(modEventBus);
        FCDItems.ITEMS.register(modEventBus);
        FCDFluids.FLUID_TYPES.register(modEventBus);
        FCDFluids.FLUIDS.register(modEventBus);
        FCDCreativeTabs.TABS.register(modEventBus);
        FCDRecipes.RECIPE_TYPES.register(modEventBus);
        FCDRecipes.RECIPE_SERIALIZERS.register(modEventBus);
        FCDParticleTypes.PARTICLES.register(modEventBus);
        FCDMobEffects.EFFECTS.register(modEventBus);
        FCDCriteriaTriggers.TRIGGERS.register(modEventBus);

        modEventBus.addListener(FCDCommonEvents::commonSetup);
        modEventBus.addListener(FCDDataGen::gather);

        NeoForge.EVENT_BUS.addListener(FCDEntityEvents::onEntityJoin);
        NeoForge.EVENT_BUS.addListener(FCDPlayerEvents::onEntityInteract);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            com.uraneptus.frycooks_delight.client.FCDClientEvents.register(modEventBus);
        }
    }

    public static ResourceLocation modPrefix(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
