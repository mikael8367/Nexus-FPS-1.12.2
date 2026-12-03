package com.mikael.nexusfps;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.Logger;

/** Ponto de entrada do Nexus FPS. */
@Mod(modid = NexusFPS.MOD_ID, name = NexusFPS.NAME, version = NexusFPS.VERSION,
        acceptedMinecraftVersions = "[1.12.2]")
public final class NexusFPS {
    public static final String MOD_ID = "nexusfps";
    public static final String NAME = "Nexus FPS";
    public static final String VERSION = "0.1.0";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        Logger logger = event.getModLog();
        logger.info("Nexus FPS {} carregado.", VERSION);
    }
}
