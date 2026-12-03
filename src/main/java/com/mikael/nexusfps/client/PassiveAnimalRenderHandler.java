package com.mikael.nexusfps.client;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityDonkey;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityLlama;
import net.minecraft.entity.passive.EntityMule;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntityRabbit;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Corta exclusivamente a renderização local dos animais explicitamente permitidos. */
@Mod.EventBusSubscriber(value = Side.CLIENT)
public final class PassiveAnimalRenderHandler {
    private PassiveAnimalRenderHandler() { }

    @SubscribeEvent
    public static void onRenderLivingPre(RenderLivingEvent.Pre event) {
        if (!PassiveAnimalCullConfig.isEnabled()) return;

        EntityLivingBase entity = event.getEntity();
        Minecraft minecraft = Minecraft.getMinecraft();
        if (entity == null || minecraft == null || minecraft.getRenderViewEntity() == null) return;

        boolean mounted = entity.isRiding() || entity.isBeingRidden();
        boolean shouldCull = PassiveAnimalCullPolicy.shouldCull(
                true,
                isExactVanillaPassiveAnimal(entity),
                entity instanceof EntityPlayer,
                entity instanceof IMob,
                isDangerousNeutral(entity),
                mounted,
                entity.getDistanceSq(minecraft.getRenderViewEntity()));
        if (shouldCull) event.setCanceled(true);
    }

    /** Exact classes make the allowlist fail closed for modded or behavior-overriding subclasses. */
    private static boolean isExactVanillaPassiveAnimal(Entity entity) {
        Class<?> type = entity.getClass();
        return type == EntitySheep.class
                || type == EntityPig.class
                || type == EntityCow.class
                || type == EntityChicken.class
                || type == EntityHorse.class
                || type == EntityDonkey.class
                || type == EntityMule.class
                || type == EntityMooshroom.class;
    }

    /** Explicit guard for neutral threats, even though they are absent from the allowlist. */
    private static boolean isDangerousNeutral(Entity entity) {
        return entity instanceof net.minecraft.entity.passive.EntityWolf
                || entity instanceof net.minecraft.entity.passive.EntityOcelot;
    }
}
