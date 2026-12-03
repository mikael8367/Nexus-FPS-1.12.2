package com.mikael.nexusfps.client;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.Test;
import static org.junit.Assert.*;

public class MipmapBackupTest {
    @Test public void roundTripAndRestoreOnlyWhenStillAtAppliedValue() throws Exception {
        Path directory = Files.createTempDirectory("nexusfps-mipmap-test");
        Path path = directory.resolve("config/mipmap.properties");
        MipmapBackup backup = new MipmapBackup(path);
        backup.save(4, 0);
        MipmapBackup.Data loaded = backup.load();
        assertEquals(4, loaded.originalLevel);
        assertEquals(0, loaded.appliedLevel);
        assertEquals(4, loaded.restoredLevel(0));
        assertEquals(2, loaded.restoredLevel(2)); // Alteração manual preservada.
        try {
            backup.save(3, 0);
            fail("Não deve sobrescrever um backup existente");
        } catch (IOException expected) { }
        backup.remove();
        assertFalse(backup.exists());
        Files.delete(path.getParent());
        Files.delete(directory);
    }

    @Test public void rejectsTamperingAndKeepsBackupForDiagnosis() throws Exception {
        Path directory = Files.createTempDirectory("nexusfps-mipmap-corrupt");
        Path path = directory.resolve("backup.properties");
        MipmapBackup backup = new MipmapBackup(path);
        backup.save(3, 0);
        String contents = new String(Files.readAllBytes(path), StandardCharsets.ISO_8859_1);
        Files.write(path, contents.replace("original=3", "original=2").getBytes(StandardCharsets.ISO_8859_1));
        try {
            backup.load();
            fail("Backup alterado deve falhar na validação");
        } catch (IOException expected) { }
        assertTrue("Backup inválido deve permanecer para diagnóstico", backup.exists());
        Files.delete(path);
        Files.delete(directory);
    }

    @Test public void rejectsOutOfRangeAndNonZeroAppliedValues() throws Exception {
        Path directory = Files.createTempDirectory("nexusfps-mipmap-invalid");
        Path path = directory.resolve("backup.properties");
        Files.write(path, ("format=1\noriginal=5\napplied=0\nchecksum=00000000\n").getBytes(StandardCharsets.UTF_8));
        try { new MipmapBackup(path).load(); fail("Nível inválido deve ser rejeitado"); }
        catch (IOException expected) { }
        Files.write(path, ("format=1\noriginal=3\napplied=1\nchecksum=00000000\n").getBytes(StandardCharsets.UTF_8));
        try { new MipmapBackup(path).load(); fail("Backup que não desligou mipmap deve ser rejeitado"); }
        catch (IOException expected) { }
        assertTrue(Files.exists(path));
        Files.delete(path);
        Files.delete(directory);
    }

    @Test public void rejectsInvalidValuesBeforeCreatingBackup() throws Exception {
        Path directory = Files.createTempDirectory("nexusfps-mipmap-range");
        MipmapBackup backup = new MipmapBackup(directory.resolve("backup.properties"));
        try { backup.save(5, 0); fail("Nível acima de 4 deve ser rejeitado"); }
        catch (IllegalArgumentException expected) { }
        assertFalse(backup.exists());
        Files.delete(directory);
    }
}
