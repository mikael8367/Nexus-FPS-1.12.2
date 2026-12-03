package com.mikael.nexusfps.client;

import mekanism.common.config.MekanismConfig;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class MekanismMachineEffectsOverrideTest {
    private MekanismMachineEffectsOverride override;

    @Before
    public void setUp() {
        override = new MekanismMachineEffectsOverride();
        MekanismConfig.reset(true);
    }

    @Test
    public void optInDisablesOnlyRuntimeMachineEffectsAndRestoresPriorValue() {
        assertTrue(override.setDisabled(true));
        assertFalse(MekanismConfig.local().client.machineEffects.val());
        assertTrue(override.isActive());

        assertTrue(override.setDisabled(false));
        assertTrue(MekanismConfig.local().client.machineEffects.val());
        assertFalse(override.isActive());
        assertTrue("The bridge must not save Mekanism config", MekanismConfig.local().client.machineEffects.saveCalls == 0);
    }

    @Test
    public void initiallyDisabledSettingRemainsDisabledWhenOptInEnds() {
        MekanismConfig.reset(false);
        assertTrue(override.setDisabled(true));
        assertTrue(override.setDisabled(false));
        assertFalse(MekanismConfig.local().client.machineEffects.val());
    }

    @Test
    public void doesNotReplaceAValueChangedByAnotherConfigUiDuringOptIn() {
        assertTrue(override.setDisabled(true));
        MekanismConfig.local().client.machineEffects.set(true);

        assertTrue(override.setDisabled(false));
        assertTrue(MekanismConfig.local().client.machineEffects.val());
    }
}
