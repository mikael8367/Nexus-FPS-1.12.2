package mekanism.common.config;

/** Test-only stand-in for Mekanism's 1.12.2 config shape; not packaged in the mod JAR. */
public final class MekanismConfig {
    private static final MekanismConfig LOCAL = new MekanismConfig();
    public final Client client = new Client();

    public static MekanismConfig local() {
        return LOCAL;
    }

    public static void reset(boolean machineEffects) {
        LOCAL.client.machineEffects.set(machineEffects);
        LOCAL.client.machineEffects.saveCalls = 0;
    }

    public static final class Client {
        public final BooleanOption machineEffects = new BooleanOption();
    }

    public static final class BooleanOption {
        private boolean value = true;
        public int saveCalls;

        public boolean val() {
            return value;
        }

        public void set(boolean value) {
            this.value = value;
        }

        public void save() {
            saveCalls++;
        }
    }
}
