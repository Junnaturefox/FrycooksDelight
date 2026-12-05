package com.uraneptus.frycooks_delight.core.registry;

import com.uraneptus.frycooks_delight.FrycooksDelight;
import com.uraneptus.frycooks_delight.core.other.FCDTextUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class FCDCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FrycooksDelight.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> FRYCOOKS_DELIGHT_TAB = TABS.register("frycooks_delight_tab", () -> CreativeModeTab.builder()
            .title(FCDTextUtil.addModTranslatable("itemGroup.frycooks_delight", "Frycook's Delight"))
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> FCDItems.CANOLA.get().getDefaultInstance())
            .displayItems((parameters, output) -> FCDItems.creativeTabItems().forEach(item -> output.accept(item.get())))
            .build());
}
