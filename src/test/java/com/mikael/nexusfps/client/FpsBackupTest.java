package com.mikael.nexusfps.client;

import org.junit.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class FpsBackupTest {
    @Test public void preservesOriginalAndManualChanges() throws Exception {
        Path dir = Files.createTempDirectory("fps-test");
        Path path = dir.resolve("backup.properties");
        FpsBackup store = new FpsBackup(path);
        store.save(60, true, 260);
        FpsBackup.Data d = store.load();
        assertEquals(60, d.restoredLimit(260));
        assertEquals(120, d.restoredLimit(120));
        assertTrue(d.restoredVsync(false));
        assertTrue(d.restoredVsync(true));
        try { store.save(30, false, 260); fail(); } catch (java.io.IOException expected) { }
        store.remove();
        assertFalse(store.exists());
        Files.delete(dir);
    }
    @Test public void rejectsTamperedBackup() throws Exception {
        Path dir = Files.createTempDirectory("fps-corrupt");
        Path path = dir.resolve("backup.properties");
        FpsBackup store = new FpsBackup(path);
        store.save(60, false, 260);
        String data = new String(Files.readAllBytes(path), StandardCharsets.ISO_8859_1).replace("limit=60", "limit=30");
        Files.write(path, data.getBytes(StandardCharsets.ISO_8859_1));
        try { store.load(); fail(); } catch (java.io.IOException expected) { }
        assertTrue(store.exists());
        Files.delete(path); Files.delete(dir);
    }
}
