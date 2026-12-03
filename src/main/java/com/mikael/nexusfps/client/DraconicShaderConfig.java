package com.mikael.nexusfps.client;

import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

/** Client-only, opt-in shader reduction. The Draconic Evolution config is never written. */
public final class DraconicShaderConfig {
    private static final String CATEGORY = "client";
    private static final String KEY = "reduceDraconicShaders";
    private static final DraconicShaderController CONTROLLER = new DraconicShaderController();
    private static Configuration configuration;
    private static Property enabledProperty;

    private DraconicShaderConfig() { }

    /** Whether this client has the expected Draconic Evolution shader settings. */
    public static synchronized boolean isAvailable() {
        return CONTROLLER.isAvailable();
    }

    /** Current persisted opt-in preference; startup applies it to Draconic Evolution. */
    public static synchronized boolean isEnabled() {
        initialize();
        return enabledProperty.getBoolean(false);
    }

    /**
     * Changes the local preference. Enabling fails cleanly if Draconic Evolution or
     * its expected settings are absent. Disabling restores this session's exact
     * original in-memory values. Only Nexus FPS's separate config file is saved.
     */
    public static synchronized boolean setEnabled(boolean enabled) {
        initialize();
        if (enabled && !CONTROLLER.setReduced(true)) return false;
        // Re-enabling shaders safely requires a restart: DE may have skipped shader initialization.
        // Keep them off in this session and let DE read its own original settings on restart.
        enabledProperty.set(enabled);
        configuration.save();
        return true;
    }

    static synchronized void applySavedState() {
        initialize();
        if (enabledProperty.getBoolean(false) && isAvailable()) CONTROLLER.setReduced(true);
    }

    private static void initialize() {
        if (configuration != null) return;
        File configFile = new File(new File(Minecraft.getMinecraft().mcDataDir, "config"),
                "nexusfps-client-draconic.cfg");
        configuration = new Configuration(configFile);
        configuration.load();
        enabledProperty = configuration.get(CATEGORY, KEY, true,
                "Desativa os caminhos de shader do Draconic Evolution por meio de DEConfig.useShaders, useCrystalShaders e useReactorBeamShaders somente neste cliente; ao desligar, restaura os valores anteriores em memória. Opt-in.");
        if (configuration.hasChanged()) configuration.save();
    }
}
