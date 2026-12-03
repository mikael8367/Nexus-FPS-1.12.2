package com.mikael.nexusfps.client;

import org.junit.Test;
import static org.junit.Assert.*;

public class PassiveAnimalCullPolicyTest {
    @Test
    public void disabledByDefaultIsRepresentedByFalseAndDoesNotCull() {
        assertFalse(PassiveAnimalCullPolicy.shouldCull(false, true, false, false, false, false, 10000.0D));
    }

    @Test
    public void cullsEligiblePassiveAnimalOnlyBeyond48Blocks() {
        assertFalse(PassiveAnimalCullPolicy.shouldCull(true, true, false, false, false, false, 48.0D * 48.0D));
        assertTrue(PassiveAnimalCullPolicy.shouldCull(true, true, false, false, false, false, 48.0D * 48.0D + 0.01D));
    }

    @Test
    public void neverCullsPlayersHostilesOrDangerousNeutrals() {
        assertFalse(PassiveAnimalCullPolicy.shouldCull(true, true, true, false, false, false, 3000.0D));
        assertFalse(PassiveAnimalCullPolicy.shouldCull(true, true, false, true, false, false, 3000.0D));
        assertFalse(PassiveAnimalCullPolicy.shouldCull(true, true, false, false, true, false, 3000.0D));
    }

    @Test
    public void neverCullsNonAllowlistedOrMountedEntities() {
        assertFalse(PassiveAnimalCullPolicy.shouldCull(true, false, false, false, false, false, 3000.0D));
        assertFalse(PassiveAnimalCullPolicy.shouldCull(true, true, false, false, false, true, 3000.0D));
    }

    @Test
    public void invalidDistanceDoesNotCull() {
        assertFalse(PassiveAnimalCullPolicy.shouldCull(true, true, false, false, false, false, Double.NaN));
        assertFalse(PassiveAnimalCullPolicy.shouldCull(true, true, false, false, false, false, -1.0D));
    }
}
