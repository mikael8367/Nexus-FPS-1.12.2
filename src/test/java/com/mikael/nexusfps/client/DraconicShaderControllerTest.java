package com.mikael.nexusfps.client;

import org.junit.Test;
import static org.junit.Assert.*;

public class DraconicShaderControllerTest {
    public static class FakeDraconicConfig {
        public static boolean useShaders = true;
        public static boolean useCrystalShaders = false;
        public static boolean useReactorBeamShaders = true;
    }

    @Test public void optInDisablesSettingsAndDisableRestoresOriginalValues() {
        FakeDraconicConfig.useShaders = true;
        FakeDraconicConfig.useCrystalShaders = false;
        FakeDraconicConfig.useReactorBeamShaders = true;
        DraconicShaderController controller = controller();

        assertTrue(controller.isAvailable());
        assertTrue(controller.setReduced(true));
        assertFalse(FakeDraconicConfig.useShaders);
        assertFalse(FakeDraconicConfig.useCrystalShaders);
        assertFalse(FakeDraconicConfig.useReactorBeamShaders);

        // Reapplying the enabled state must not replace the saved user values.
        FakeDraconicConfig.useShaders = true;
        assertTrue(controller.setReduced(true));
        assertTrue(FakeDraconicConfig.useShaders);

        assertTrue(controller.setReduced(false));
        assertTrue(FakeDraconicConfig.useShaders);
        assertFalse(FakeDraconicConfig.useCrystalShaders);
        assertTrue(FakeDraconicConfig.useReactorBeamShaders);
    }

    @Test public void missingOrIncompatibleModIsSafeAndDoesNotChangeValues() {
        FakeDraconicConfig.useShaders = true;
        DraconicShaderController missing = new DraconicShaderController(
                "not.installed.DraconicConfig", new String[] {"useShaders"});
        assertFalse(missing.isAvailable());
        assertFalse(missing.setReduced(true));
        assertTrue(FakeDraconicConfig.useShaders);

        DraconicShaderController incompatible = new DraconicShaderController(
                FakeDraconicConfig.class.getName(), new String[] {"missingProperty"});
        assertFalse(incompatible.isAvailable());
        assertFalse(incompatible.setReduced(true));
        assertTrue(FakeDraconicConfig.useShaders);
    }

    private static DraconicShaderController controller() {
        return new DraconicShaderController(FakeDraconicConfig.class.getName(), new String[] {
                "useShaders", "useCrystalShaders", "useReactorBeamShaders"
        });
    }
}
