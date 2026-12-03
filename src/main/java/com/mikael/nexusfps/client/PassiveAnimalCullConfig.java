package com.mikael.nexusfps.client;

import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

/** Preferência local do cliente; não é sincronizada nem aplicada no servidor. */
public final class PassiveAnimalCullConfig {
    private static final String CATEGORY = "client";
    private static final String KEY = "cullDistantPassiveAnimals";
    private static Configuration configuration;
    private static Property enabledProperty;

    private PassiveAnimalCullConfig() { }

    public static synchronized boolean isEnabled() {
        initialize();
        return enabledProperty.getBoolean(false);
    }

    /** Persiste a escolha imediatamente; desativado por padrão. */
    public static synchronized void setEnabled(boolean enabled) {
        initialize();
        enabledProperty.set(enabled);
        configuration.save();
    }

    private static void initialize() {
        if (configuration != null) return;

        File configFile = new File(new File(Minecraft.getMinecraft().mcDataDir, "config"), "nexusfps-client-culling.cfg");
        configuration = new Configuration(configFile);
        configuration.load();
        enabledProperty = configuration.get(CATEGORY, KEY, false,
                "Oculta apenas animais passivos vanilla exatos além de 48 blocos; somente renderização local. Opt-in.");
        if (configuration.hasChanged()) configuration.save();
    }
}
