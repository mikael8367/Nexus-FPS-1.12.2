package com.mikael.nexusfps.client;

import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

/** Client-only shader reduction. The Draconic Evolution config is never written. */
public final class DraconicShaderConfig {
    private static final String CATEGORY = "client";
    private static final String KEY = "reduceDraconicShaders";
    private static final DraconicShaderController CONTROLLER = new DraconicShaderController();
    private static Configuration configuration;
    private static Property enabledProperty;
    private static boolean savedStateApplyFailed;

    private DraconicShaderConfig() { }

    /** Whether this client has the expected Draconic Evolution shader settings. */
    public static synchronized boolean isAvailable() {
        return CONTROLLER.isAvailable();
    }

    /** Current persisted preference; startup applies it to Draconic Evolution. */
    public static synchronized boolean isEnabled() {
        initialize();
        return enabledProperty.getBoolean(false);
    }

    /** True when the saved preference could not be applied during client startup. */
    public static synchronized boolean didSavedStateApplyFail() {
        return savedStateApplyFailed;
    }

    /**
     * Changes the local preference. Enabling fails cleanly if Draconic Evolution or
     * its expected settings are absent. Disabling restores Draconic settings after restarting. Only Nexus FPS's separate config file is saved.
     */
    public static synchronized boolean setEnabled(boolean enabled) {
        initialize();
        if (enabled && !CONTROLLER.setReduced(true)) return false;
        savedStateApplyFailed = false;
        // Re-enabling shaders safely requires a restart: DE may have skipped shader initialization.
        // Keep them off in this session and let DE read its own original settings on restart.
        enabledProperty.set(enabled);
        configuration.save();
        return true;
    }

    static synchronized boolean applySavedState() {
        initialize();
        boolean enabled = enabledProperty.getBoolean(false);
        savedStateApplyFailed = enabled && net.minecraftforge.fml.common.Loader.isModLoaded("draconicevolution")
                && (!isAvailable() || !CONTROLLER.setReduced(true));
        return !savedStateApplyFailed;
    }

    private static void initialize() {
        if (configuration != null) return;
        File configFile = new File(new File(Minecraft.getMinecraft().mcDataDir, "config"),
                "nexusfps-client-draconic.cfg");
        configuration = new Configuration(configFile);
        configuration.load();
        enabledProperty = configuration.get(CATEGORY, KEY, true,
                "Desativa os caminhos de shader do Draconic Evolution por meio de DEConfig.useShaders, useCrystalShaders e useReactorBeamShaders somente neste cliente; ao desligar, reinicie para restaurar os valores originais.");
        if (configuration.hasChanged()) configuration.save();
    }
}
