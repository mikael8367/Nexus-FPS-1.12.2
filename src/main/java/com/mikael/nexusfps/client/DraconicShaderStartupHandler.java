package com.mikael.nexusfps.client;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(value = Side.CLIENT)
public final class DraconicShaderStartupHandler {
    private static boolean attempted;
    private DraconicShaderStartupHandler() { }
    @SubscribeEvent public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || attempted) return;
        attempted = true;
        // The UI reads the result so a saved opt-in is never silently presented as applied.
        DraconicShaderConfig.applySavedState();
    }
}
