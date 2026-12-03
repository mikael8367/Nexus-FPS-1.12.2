package com.mikael.nexusfps.client;

import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

/** Local Nexus FPS preference; never edits Mekanism's own config file. */
public final class MekanismMachineEffectsConfig {
    private static final String CATEGORY = "client";
    private static final String KEY = "disableMekanismMachineEffects";
    private static Configuration configuration;
    private static Property disabledProperty;

    private MekanismMachineEffectsConfig() { }

    public static synchronized boolean isDisabled() {
        initialize();
        return disabledProperty.getBoolean(false);
    }

    /** Persists only this Nexus FPS preference; disabled by default. */
    public static synchronized void setDisabled(boolean disabled) {
        initialize();
        disabledProperty.set(disabled);
        configuration.save();
    }

    private static void initialize() {
        if (configuration != null) return;

        File file = new File(new File(Minecraft.getMinecraft().mcDataDir, "config"),
                "nexusfps-client-mekanism.cfg");
        configuration = new Configuration(file);
        configuration.load();
        disabledProperty = configuration.get(CATEGORY, KEY, false,
                "Opt-in: suppresses Mekanism machine activity particles locally; may remove visual activity cues.");
        if (configuration.hasChanged()) configuration.save();
    }
}
