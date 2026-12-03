package com.mikael.nexusfps.client;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Runtime-only bridge to Mekanism 1.12.2's client.machineEffects option.
 * No Mekanism classes are linked at compile time and no Mekanism config is saved.
 */
final class MekanismMachineEffectsOverride {
    private static final String CONFIG_CLASS = "mekanism.common.config.MekanismConfig";

    private Setting setting;
    private boolean previousValue;
    private boolean active;

    /** @return true when applied, already in the requested state, or safely unavailable. */
    synchronized boolean setDisabled(boolean disabled) {
        if (disabled) {
            if (active) return true;
            Setting found = findSetting();
            if (found == null) return false;
            try {
                previousValue = found.get();
                found.set(false);
                setting = found;
                active = true;
                return true;
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
                clear();
                return false;
            }
        }

        if (!active) return true;
        try {
            // Do not overwrite a value that another config UI changed while the opt-in was active.
            if (!setting.get()) setting.set(previousValue);
            clear();
            return true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return false;
        }
    }

    synchronized boolean isActive() {
        return active;
    }

    static boolean isAvailable() { return findSetting() != null; }

    private static Setting findSetting() {
        try {
            ClassLoader loader = MekanismMachineEffectsOverride.class.getClassLoader();
            Class<?> configClass = Class.forName(CONFIG_CLASS, true, loader);
            Object localConfig = configClass.getMethod("local").invoke(null);
            Field clientField = configClass.getField("client");
            Object clientConfig = clientField.get(localConfig);
            Object option = clientConfig.getClass().getField("machineEffects").get(clientConfig);
            Method getter = option.getClass().getMethod("val");
            Method setter = option.getClass().getMethod("set", boolean.class);
            return new Setting(option, getter, setter);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return null;
        }
    }

    private void clear() {
        setting = null;
        active = false;
    }

    private static final class Setting {
        private final Object option;
        private final Method getter;
        private final Method setter;

        private Setting(Object option, Method getter, Method setter) {
            this.option = option;
            this.getter = getter;
            this.setter = setter;
        }

        private boolean get() throws ReflectiveOperationException {
            return ((Boolean) getter.invoke(option)).booleanValue();
        }

        private void set(boolean value) throws ReflectiveOperationException {
            setter.invoke(option, Boolean.valueOf(value));
        }
    }
}
