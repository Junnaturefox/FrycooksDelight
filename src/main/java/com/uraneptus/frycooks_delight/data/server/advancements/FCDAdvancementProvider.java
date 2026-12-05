package com.uraneptus.frycooks_delight.data.server.advancements;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@SuppressWarnings("unused")
public class FCDAdvancementProvider extends AdvancementProvider {
    public FCDAdvancementProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> registries, ExistingFileHelper fileHelperIn) {
        super(packOutput, registries, fileHelperIn, List.of(new FCDFDAdvancements()));
    }
}
