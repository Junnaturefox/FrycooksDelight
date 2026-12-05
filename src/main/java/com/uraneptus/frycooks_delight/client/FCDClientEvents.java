package com.uraneptus.frycooks_delight.client;

import com.uraneptus.frycooks_delight.core.registry.FCDFluids;
import com.uraneptus.frycooks_delight.core.registry.FCDParticleTypes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/**
 * Client-only setup. Registered from the mod constructor behind a distribution check so this class is
 * never loaded on a dedicated server.
 */
public final class FCDClientEvents {
    private FCDClientEvents() {}

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(FCDClientEvents::registerClientExtensions);
        modEventBus.addListener(FCDClientEvents::registerParticleProviders);
    }

    private static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerFluidType(new HotGreaseClientExtensions(), FCDFluids.HOT_GREASE_FLUID_TYPE);
    }

    private static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(FCDParticleTypes.OIL_BUBBLE.get(), OilBubbleParticle.Provider::new);
    }
}
