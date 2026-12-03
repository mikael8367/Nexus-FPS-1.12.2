package com.mikael.nexusfps.client;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class GraphicsValuesTest {
    @Test public void balancedAndStrongReduceWork() {
        GraphicsValues v = new GraphicsValues(12, 0, 2, 2, true, true);
        GraphicsValues b = v.optimized(false), s = v.optimized(true);
        assertEquals(6, b.distance); assertEquals(1, b.particles); assertEquals(1, b.clouds);
        assertEquals(1, b.lighting); assertFalse(b.fancy); assertFalse(b.shadows);
        assertEquals(4, s.distance); assertEquals(2, s.particles); assertEquals(0, s.clouds);
        assertEquals(0, s.lighting); assertFalse(s.fancy); assertFalse(s.shadows);
    }

    @Test public void doesNotRaiseExistingPerformanceSettings() {
        GraphicsValues v = new GraphicsValues(3, 2, 0, 0, false, false);
        GraphicsValues b = v.optimized(false), s = v.optimized(true);
        assertEquals(3, b.distance); assertEquals(2, b.particles); assertEquals(0, b.clouds);
        assertEquals(0, b.lighting); assertEquals(3, s.distance); assertEquals(2, s.particles);
    }

    @Test public void minimumMemoryProfileAndRestoration() {
        GraphicsValues original = new GraphicsValues(12, 0, 2, 2, true, true);
        GraphicsValues applied = original.optimized(2);
        assertEquals(2, applied.distance); assertEquals(2, applied.particles);
        assertEquals(0, applied.clouds); assertEquals(0, applied.lighting);
        assertFalse(applied.fancy); assertFalse(applied.shadows);
        GraphicsValues restored = applied.restoreUnchanged(original, applied);
        assertEquals(original.distance, restored.distance);
        assertEquals(original.particles, restored.particles);
        assertEquals(original.clouds, restored.clouds);
        assertEquals(original.lighting, restored.lighting);
        assertTrue(restored.fancy); assertTrue(restored.shadows);
    }

    @Test public void galaxyA12ProfileUsesLowCostVanillaOptionsAndRestoresExactly() {
        GraphicsValues original = new GraphicsValues(12, 0, 2, 2, true, true);
        GraphicsValues applied = original.optimized(3);
        assertEquals(3, applied.distance);
        assertEquals(2, applied.particles);
        assertEquals(0, applied.clouds);
        assertEquals(0, applied.lighting);
        assertFalse(applied.fancy);
        assertFalse(applied.shadows);

        GraphicsValues restored = applied.restoreUnchanged(original, applied);
        assertEquals(original.distance, restored.distance);
        assertEquals(original.particles, restored.particles);
        assertEquals(original.clouds, restored.clouds);
        assertEquals(original.lighting, restored.lighting);
        assertEquals(original.fancy, restored.fancy);
        assertEquals(original.shadows, restored.shadows);
    }

    @Test public void galaxyA12ProfileNeverRaisesAlreadyLowerSettings() {
        GraphicsValues original = new GraphicsValues(2, 2, 0, 0, false, false);
        GraphicsValues applied = original.optimized(3);
        assertEquals(2, applied.distance);
        assertEquals(2, applied.particles);
        assertEquals(0, applied.clouds);
        assertEquals(0, applied.lighting);
    }

    @Test public void galaxyA12BackupRoundTripSupportsConditionalRestore() throws Exception {
        Path path = Files.createTempDirectory("nexusfps-test").resolve("a12-backup.properties");
        BackupStore store = new BackupStore(path);
        GraphicsValues original = new GraphicsValues(10, 1, 2, 1, true, true);
        GraphicsValues applied = original.optimized(3);
        store.save(original, applied);
        GraphicsValues[] loaded = store.load();
        GraphicsValues restored = applied.restoreUnchanged(loaded[0], loaded[1]);
        assertEquals(original.distance, restored.distance);
        assertEquals(original.particles, restored.particles);
        assertEquals(original.clouds, restored.clouds);
        assertEquals(original.lighting, restored.lighting);
        assertEquals(original.fancy, restored.fancy);
        assertEquals(original.shadows, restored.shadows);
    }

    @Test public void invalidProfileIsRejected() {
        try { new GraphicsValues(8, 0, 2, 2, true, true).optimized(4); fail("Perfil inválido"); }
        catch (IllegalArgumentException expected) { }
    }

    @Test public void restoresButPreservesManualChanges() {
        GraphicsValues original = new GraphicsValues(16, 0, 2, 2, true, true);
        GraphicsValues applied = original.optimized(true);
        GraphicsValues current = new GraphicsValues(7, 2, 0, 0, false, false);
        GraphicsValues restored = current.restoreUnchanged(original, applied);
        assertEquals(7, restored.distance); assertEquals(0, restored.particles); assertEquals(2, restored.clouds);
        assertEquals(2, restored.lighting); assertTrue(restored.fancy); assertTrue(restored.shadows);
    }

    @Test public void backupRoundTripAndNoOverwrite() throws Exception {
        Path dir = Files.createTempDirectory("nexusfps-test");
        BackupStore store = new BackupStore(dir.resolve("backup.properties"));
        GraphicsValues before = new GraphicsValues(12, 0, 2, 2, true, true), after = before.optimized(true);
        store.save(before, after); assertTrue(store.exists());
        try { store.save(after, after); fail("Backup existente não pode ser substituído"); }
        catch (java.io.IOException expected) { }
        GraphicsValues[] loaded = store.load();
        assertEquals(12, loaded[0].distance); assertEquals(4, loaded[1].distance);
        assertEquals(before.particles, loaded[0].particles); assertEquals(after.shadows, loaded[1].shadows);
        store.remove(); assertFalse(store.exists());
    }

    @Test public void readsPreviousFormatOneBackups() throws Exception {
        Path path = Files.createTempDirectory("nexusfps-test").resolve("backup.properties");
        String legacy = "format=1\n" + values("original.", 12, 0, 2, 2, true, true)
                + values("applied.", 4, 2, 0, 0, false, false);
        Files.write(path, legacy.getBytes("UTF-8"));
        GraphicsValues[] loaded = new BackupStore(path).load();
        assertEquals(12, loaded[0].distance); assertEquals(4, loaded[1].distance);
        assertTrue(loaded[0].fancy); assertFalse(loaded[1].shadows);
    }

    @Test public void saveCreatesMissingParentDirectories() throws Exception {
        Path path = Files.createTempDirectory("nexusfps-test").resolve("nested/config/backup.properties");
        BackupStore store = new BackupStore(path);
        GraphicsValues value = new GraphicsValues(8, 1, 1, 1, false, false);
        store.save(value, value.optimized(false));
        assertEquals(8, store.load()[0].distance);
    }

    @Test public void changedVersionTwoBackupFailsClosedAndIsPreserved() throws Exception {
        Path path = Files.createTempDirectory("nexusfps-test").resolve("backup.properties");
        BackupStore store = new BackupStore(path);
        store.save(new GraphicsValues(12, 0, 2, 2, true, true),
                new GraphicsValues(4, 2, 0, 0, false, false));
        String saved = new String(Files.readAllBytes(path), "ISO-8859-1");
        Files.write(path, saved.replace("original.distance=12", "original.distance=11").getBytes("ISO-8859-1"));
        try { store.load(); fail("Backup alterado deve falhar pela soma de verificação"); }
        catch (java.io.IOException expected) { }
        assertTrue("O backup inválido deve permanecer disponível para diagnóstico", store.exists());
    }

    @Test public void corruptedBackupFailsClosed() throws Exception {
        Path path = Files.createTempDirectory("nexusfps-test").resolve("backup.properties");
        Files.write(path, "format=1\noriginal.distance=-1\n".getBytes("UTF-8"));
        try { new BackupStore(path).load(); fail("Backup corrompido deve falhar"); }
        catch (java.io.IOException expected) { }
        assertTrue(Files.exists(path));
    }

    private static String values(String prefix, int distance, int particles, int clouds, int lighting,
                                 boolean fancy, boolean shadows) {
        return prefix + "distance=" + distance + "\n" + prefix + "particles=" + particles + "\n"
                + prefix + "clouds=" + clouds + "\n" + prefix + "lighting=" + lighting + "\n"
                + prefix + "fancy=" + fancy + "\n" + prefix + "shadows=" + shadows + "\n";
    }
}
