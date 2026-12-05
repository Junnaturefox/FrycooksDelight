package com.uraneptus.frycooks_delight.client;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.uraneptus.frycooks_delight.core.registry.FCDParticleTypes;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import org.joml.Vector3f;

import java.util.Locale;

/**
 * A coloured oil bubble particle: the tint carries the stage of the oil (fresh vs. hot grease).
 */
public class OilBubbleOptions implements ParticleOptions {
    public static final MapCodec<OilBubbleOptions> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ExtraCodecs.VECTOR3F.fieldOf("color").forGetter(OilBubbleOptions::getColor)
    ).apply(instance, OilBubbleOptions::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, OilBubbleOptions> STREAM_CODEC = StreamCodec.of(
            (buffer, options) -> {
                buffer.writeFloat(options.color.x());
                buffer.writeFloat(options.color.y());
                buffer.writeFloat(options.color.z());
            },
            buffer -> new OilBubbleOptions(new Vector3f(buffer.readFloat(), buffer.readFloat(), buffer.readFloat())));

    private final Vector3f color;

    public OilBubbleOptions(Vector3f color) {
        this.color = color;
    }

    public Vector3f getColor() {
        return this.color;
    }

    @Override
    public ParticleType<OilBubbleOptions> getType() {
        return FCDParticleTypes.OIL_BUBBLE.get();
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%s %.2f %.2f %.2f", FCDParticleTypes.OIL_BUBBLE.getKey().location(), this.color.x(), this.color.y(), this.color.z());
    }
}
