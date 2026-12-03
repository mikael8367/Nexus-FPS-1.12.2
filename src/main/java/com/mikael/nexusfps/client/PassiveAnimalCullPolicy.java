package com.mikael.nexusfps.client;

/** Decisão pura para o corte visual; não acessa Minecraft nem altera entidades. */
public final class PassiveAnimalCullPolicy {
    public static final double DISTANCE_BLOCKS = 48.0D;
    private static final double DISTANCE_SQUARED = DISTANCE_BLOCKS * DISTANCE_BLOCKS;

    private PassiveAnimalCullPolicy() { }

    /**
     * Só permite cortar a renderização quando todas as condições de segurança
     * são satisfeitas. A distância recebida deve estar em blocos ao quadrado.
     */
    public static boolean shouldCull(boolean enabled, boolean whitelistedPassiveAnimal,
            boolean player, boolean hostile, boolean dangerousNeutral, boolean mounted,
            double distanceSquared) {
        return enabled
                && whitelistedPassiveAnimal
                && !player
                && !hostile
                && !dangerousNeutral
                && !mounted
                && !Double.isNaN(distanceSquared)
                && !Double.isInfinite(distanceSquared)
                && distanceSquared >= 0.0D
                && distanceSquared > DISTANCE_SQUARED;
    }
}
