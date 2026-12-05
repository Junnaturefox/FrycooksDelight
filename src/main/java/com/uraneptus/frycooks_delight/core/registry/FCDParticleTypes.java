package com.uraneptus.frycooks_delight.core.registry;

import com.uraneptus.frycooks_delight.FrycooksDelight;
import com.uraneptus.frycooks_delight.client.OilBubbleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class FCDParticleTypes {
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, FrycooksDelight.MOD_ID);

    public static final DeferredHolder<ParticleType<?>, OilBubbleType> OIL_BUBBLE = PARTICLES.register("oil_bubble", OilBubbleType::new);

    public static class OilBubbleType extends ParticleType<OilBubbleOptions> {
        public OilBubbleType() {
            super(false);
        }

        @Override
        public com.mojang.serialization.MapCodec<OilBubbleOptions> codec() {
            return OilBubbleOptions.CODEC;
        }

        @Override
        public net.minecraft.network.codec.StreamCodec<? super net.minecraft.network.RegistryFriendlyByteBuf, OilBubbleOptions> streamCodec() {
            return OilBubbleOptions.STREAM_CODEC;
        }
    }
}
