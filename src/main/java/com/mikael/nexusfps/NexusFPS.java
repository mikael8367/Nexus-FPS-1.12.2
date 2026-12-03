package com.mikael.nexusfps;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.minecraftforge.common.config.Configuration;
import org.apache.logging.log4j.Logger;

/** Ponto de entrada do Nexus FPS. */
@Mod(modid = NexusFPS.MOD_ID, name = NexusFPS.NAME, version = NexusFPS.VERSION,
        acceptedMinecraftVersions = "[1.12.2]", acceptableRemoteVersions = "*",
        guiFactory = "com.mikael.nexusfps.client.ClientGuiFactory")
public final class NexusFPS {
    public static final String MOD_ID = "nexusfps";
    public static final String NAME = "Nexus FPS";
    public static final String VERSION = "0.5.0";
    public static Logger LOGGER;
    private boolean serverOptimization;
    private int serverMaxViewDistance;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        LOGGER = event.getModLog();
        Configuration config = new Configuration(event.getSuggestedConfigurationFile());
        serverOptimization = config.getBoolean("enabled", "server", true,
                "Limita a distância de chunks apenas em servidor dedicado. Reinicie para aplicar.");
        serverMaxViewDistance = config.getInt("maxViewDistance", "server", 8, 2, 32,
                "Distância máxima de chunks do servidor (2 a 32). Nunca aumenta o valor existente.");
        if (config.hasChanged()) config.save();
        LOGGER.info("Nexus FPS {} carregado.", VERSION);
    }

    @Mod.EventHandler
    public void serverStarted(FMLServerStartedEvent event) {
        net.minecraft.server.MinecraftServer server = net.minecraftforge.fml.common.FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server == null || !server.isDedicatedServer() || !serverOptimization) return;
        int original = server.getPlayerList().getViewDistance();
        int limited = Math.min(original, serverMaxViewDistance);
        if (limited < original) server.getPlayerList().setViewDistance(limited);
        LOGGER.info("Nexus FPS: distância do servidor {} -> {} chunks (temporária).", original, limited);
    }
}
