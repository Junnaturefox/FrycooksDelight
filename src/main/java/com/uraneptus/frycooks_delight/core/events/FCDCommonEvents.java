package com.uraneptus.frycooks_delight.core.events;

import com.uraneptus.frycooks_delight.common.blocks.CanolaOilCauldronBlock;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

public final class FCDCommonEvents {
    private FCDCommonEvents() {}

    public static void commonSetup(FMLCommonSetupEvent event) {
        // Cauldron interactions need the item registry, so they can only be wired up once registration is done.
        event.enqueueWork(CanolaOilCauldronBlock::registerEmptyCauldronInteractions);
    }
}
