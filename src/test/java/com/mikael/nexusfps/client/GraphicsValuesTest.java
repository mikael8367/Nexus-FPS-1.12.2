package com.mikael.nexusfps.client;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class GraphicsValuesTest {
    @Test public void balancedAndStrongReduceWork() {
        GraphicsValues v = new GraphicsValues(12, 0, 2, 2, true, true);
        GraphicsValues b = v.optimized(false), s = v.optimized(true);
        assertEquals(8, b.distance); assertEquals(1, b.particles); assertEquals(1, b.clouds);
        assertEquals(1, b.lighting); assertTrue(b.fancy); assertFalse(b.shadows);
        assertEquals(5, s.distance); assertEquals(2, s.particles); assertEquals(0, s.clouds);
        assertEquals(0, s.lighting); assertFalse(s.fancy); assertFalse(s.shadows);
    }
    @Test public void neverIncreasesExistingDistanceOrParticles() {
        GraphicsValues v = new GraphicsValues(3, 2, 0, 0, false, false).optimized(false);
        assertEquals(3, v.distance); assertEquals(2, v.particles); assertEquals(0, v.clouds);
    }
    @Test public void restoresButPreservesManualChanges() {
        GraphicsValues original = new GraphicsValues(16,0,2,2,true,true);
        GraphicsValues applied = original.optimized(true);
        GraphicsValues current = new GraphicsValues(7,2,0,0,false,false);
        GraphicsValues restored = current.restoreUnchanged(original, applied);
        assertEquals(7, restored.distance); assertEquals(0, restored.particles); assertEquals(2, restored.clouds);
        assertEquals(2, restored.lighting); assertTrue(restored.fancy); assertTrue(restored.shadows);
    }
    @Test public void backupRoundTripAndNoOverwrite() throws Exception {
        Path dir = Files.createTempDirectory("nexusfps-test");
        BackupStore store = new BackupStore(dir.resolve("backup.properties"));
        GraphicsValues before = new GraphicsValues(12,0,2,2,true,true), after = before.optimized(true);
        store.save(before, after); assertTrue(store.exists());
        try { store.save(after, after); fail("Backup existente não pode ser substituído"); } catch (java.io.IOException expected) { }
        GraphicsValues[] loaded = store.load();
        assertEquals(12, loaded[0].distance); assertEquals(5, loaded[1].distance);
        store.remove(); assertFalse(store.exists());
    }
    @Test public void corruptedBackupFailsClosed() throws Exception {
        Path path = Files.createTempDirectory("nexusfps-test").resolve("backup.properties");
        Files.write(path, "format=1\noriginal.distance=-1\n".getBytes("UTF-8"));
        try { new BackupStore(path).load(); fail("Backup corrompido deve falhar"); } catch (java.io.IOException expected) { }
        assertTrue(Files.exists(path));
    }
}
