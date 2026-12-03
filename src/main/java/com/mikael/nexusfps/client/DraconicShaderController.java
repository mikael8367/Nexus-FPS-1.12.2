package com.mikael.nexusfps.client;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/** Runtime-only bridge to Draconic Evolution's documented client shader switches. */
final class DraconicShaderController {
    private static final String DE_CONFIG = "com.brandon3055.draconicevolution.DEConfig";
    private static final String[] PROPERTIES = {
            "useShaders", "useCrystalShaders", "useReactorBeamShaders"
    };
    private final String configClassName;
    private final String[] propertyNames;
    private Field[] fields;
    private boolean[] originalValues;

    DraconicShaderController() {
        this(DE_CONFIG, PROPERTIES);
    }

    DraconicShaderController(String configClassName, String[] propertyNames) {
        this.configClassName = configClassName;
        this.propertyNames = propertyNames.clone();
    }

    synchronized boolean isAvailable() {
        return findFields() != null;
    }

    /**
     * Disables all documented DE shader paths while enabled, restoring the saved
     * values on disable unless another actor has since changed a switch to true.
     * Never opens or edits DraconicEvolution.cfg.
     */
    synchronized boolean setReduced(boolean enabled) {
        Field[] resolved = findFields();
        if (resolved == null) return false;

        if (enabled) {
            if (originalValues == null) {
                boolean[] snapshot = new boolean[resolved.length];
                try {
                    for (int i = 0; i < resolved.length; i++) snapshot[i] = resolved[i].getBoolean(null);
                } catch (IllegalAccessException | RuntimeException | LinkageError failure) {
                    return false;
                }
                // Keep the snapshot until all writes succeed (or rollback completes),
                // so callers can retry restoration if reflection fails partway.
                originalValues = snapshot;
                try {
                    for (Field field : resolved) field.setBoolean(null, false);
                } catch (IllegalAccessException | RuntimeException | LinkageError failure) {
                    if (restore(resolved, snapshot)) originalValues = null;
                    return false;
                }
            }
            return true;
        }

        if (originalValues == null) return true;
        boolean restored = restore(resolved, originalValues);
        if (restored) originalValues = null;
        return restored;
    }

    private Field[] findFields() {
        if (fields != null) return fields;
        try {
            Class<?> config = Class.forName(configClassName, false, getClass().getClassLoader());
            Field[] found = new Field[propertyNames.length];
            for (int i = 0; i < propertyNames.length; i++) {
                Field field = config.getField(propertyNames[i]);
                int modifiers = field.getModifiers();
                if (field.getType() != boolean.class || !Modifier.isStatic(modifiers)
                        || Modifier.isFinal(modifiers)) return null;
                found[i] = field;
            }
            fields = found;
            return fields;
        } catch (ClassNotFoundException | NoSuchFieldException | LinkageError | SecurityException missingOrIncompatible) {
            return null;
        }
    }

    private static boolean restore(Field[] fields, boolean[] values) {
        boolean success = true;
        for (int i = 0; i < fields.length; i++) {
            try {
                // Preserve a value another mod or config UI changed after opt-in.
                if (!fields[i].getBoolean(null)) fields[i].setBoolean(null, values[i]);
            } catch (IllegalAccessException | RuntimeException | LinkageError failure) {
                success = false;
            }
        }
        return success;
    }
}
