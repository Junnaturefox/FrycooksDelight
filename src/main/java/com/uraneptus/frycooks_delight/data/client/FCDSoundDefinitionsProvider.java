package com.uraneptus.frycooks_delight.data.client;

import com.uraneptus.frycooks_delight.FrycooksDelight;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.SoundDefinitionsProvider;

/**
 * Generates {@code assets/frycooks_delight/sounds.json}. The mod currently has no sound events of its
 * own (it reuses vanilla ones), so this stays empty and therefore writes no file; it is wired in so
 * adding a sound later only needs a definition here.
 */
public class FCDSoundDefinitionsProvider extends SoundDefinitionsProvider {

    public FCDSoundDefinitionsProvider(PackOutput output, ExistingFileHelper helper) {
        super(output, FrycooksDelight.MOD_ID, helper);
    }

    @Override
    public void registerSounds() {
    }
}
