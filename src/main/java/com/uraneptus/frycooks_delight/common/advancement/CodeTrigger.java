package com.uraneptus.frycooks_delight.common.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

/**
 * A criterion that is only ever triggered from code (no in-world condition to inspect).
 */
public class CodeTrigger extends SimpleCriterionTrigger<CodeTrigger.TriggerInstance> {
    public static final Codec<CodeTrigger.TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(CodeTrigger.TriggerInstance::player)
    ).apply(instance, CodeTrigger.TriggerInstance::new));

    @Override
    public Codec<TriggerInstance> codec() {
        return CODEC;
    }

    public void trigger(ServerPlayer player) {
        this.trigger(player, instance -> true);
    }

    /** Convenience for advancement datagen. */
    public net.minecraft.advancements.Criterion<TriggerInstance> instance() {
        return this.createCriterion(new TriggerInstance(Optional.empty()));
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player) implements SimpleCriterionTrigger.SimpleInstance {
    }
}
