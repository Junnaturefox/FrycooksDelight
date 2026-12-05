package com.uraneptus.frycooks_delight.core.other;

import com.uraneptus.frycooks_delight.FrycooksDelight;
import com.uraneptus.frycooks_delight.common.advancement.CodeTrigger;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Both advancement criteria of this mod are triggered from code only.
 * <p>
 * They have to be added through a {@link DeferredRegister}: since 1.20.5 the built-in {@code trigger_type}
 * registry is already frozen when a mod constructor runs, so {@code CriteriaTriggers.register(...)} from a
 * static initializer would throw "Registry is already frozen".
 */
public class FCDCriteriaTriggers {
    public static final CodeTrigger FRYING_ICE = new CodeTrigger();
    public static final CodeTrigger OILED_PIG = new CodeTrigger();

    /** Registered from the mod constructor. */
    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS = DeferredRegister.create(Registries.TRIGGER_TYPE, FrycooksDelight.MOD_ID);

    static {
        TRIGGERS.register("frying_ice", () -> FRYING_ICE);
        TRIGGERS.register("oiled_pig", () -> OILED_PIG);
    }
}
