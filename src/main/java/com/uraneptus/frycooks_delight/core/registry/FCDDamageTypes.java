package com.uraneptus.frycooks_delight.core.registry;

import com.uraneptus.frycooks_delight.FrycooksDelight;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.Level;

public class FCDDamageTypes {
    /** Translation key: {@code death.attack.frying}. */
    public static final String FRYING_MESSAGE_ID = "frying";

    public static final ResourceKey<DamageType> FRYING = ResourceKey.create(Registries.DAMAGE_TYPE, FrycooksDelight.modPrefix("frying"));

    /** The damage type entry itself; used by datagen to write the damage type file. */
    public static DamageType fryingType() {
        return new DamageType(FRYING_MESSAGE_ID, 0.0F);
    }

    /** Builds the frying damage source from the level's damage type registry. */
    public static DamageSource frying(Level level) {
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(FRYING));
    }
}
