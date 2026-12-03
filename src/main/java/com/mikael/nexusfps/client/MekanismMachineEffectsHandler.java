package com.mikael.nexusfps.client;

import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Applies the opt-in client setting without loading Mekanism classes on dedicated servers. */
@Mod.EventBusSubscriber(value = Side.CLIENT)
public final class MekanismMachineEffectsHandler {
    private static final String MEKANISM_MOD_ID = "mekanism";
    private static final MekanismMachineEffectsOverride OVERRIDE = new MekanismMachineEffectsOverride();
    private static boolean attempted;

    private MekanismMachineEffectsHandler() { }

    public static boolean isAvailable() {
        return Loader.isModLoaded(MEKANISM_MOD_ID) && MekanismMachineEffectsOverride.isAvailable();
    }

    public static boolean isEnabled() { return MekanismMachineEffectsConfig.isDisabled(); }

    public static boolean setEnabled(boolean enabled) {
        if (enabled && !isAvailable()) return false;
        if (!OVERRIDE.setDisabled(enabled)) return false;
        MekanismMachineEffectsConfig.setDisabled(enabled);
        attempted = enabled;
        return true;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || attempted) return;
        attempted = true;
        if (MekanismMachineEffectsConfig.isDisabled() && isAvailable()) OVERRIDE.setDisabled(true);
    }
}
