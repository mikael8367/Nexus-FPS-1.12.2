package com.mikael.nexusfps.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.zip.CRC32;
import java.nio.charset.StandardCharsets;

/** Backup separado para o limite de quadros e VSync. */
public final class FpsBackup {
    private final Path path;
    public FpsBackup(Path path) { this.path = path; }
    public boolean exists() { return Files.exists(path); }

    public void save(int limit, boolean vsync, int applied) throws IOException {
        if (exists()) throw new IOException("Backup de FPS já existe");
        if (limit < 1 || limit > 10000 || applied < 1 || applied > 10000)
            throw new IOException("Limite de FPS inválido");
        Properties p = new Properties();
        p.setProperty("format", "1");
        p.setProperty("limit", Integer.toString(limit));
        p.setProperty("vsync", Boolean.toString(vsync));
        p.setProperty("applied", Integer.toString(applied));
        p.setProperty("checksum", checksum(limit, vsync, applied));
        Path target = path.toAbsolutePath();
        Files.createDirectories(target.getParent());
        Path temp = Files.createTempFile(target.getParent(), "nexusfps-limit-", ".tmp");
        try {
            try (OutputStream out = Files.newOutputStream(temp)) { p.store(out, "Nexus FPS frame limit backup"); }
            read(temp);
            Files.move(temp, target);
        } finally { Files.deleteIfExists(temp); }
    }
    public Data load() throws IOException { return read(path); }
    public void remove() throws IOException { Files.delete(path); }
    private static Data read(Path file) throws IOException {
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file)) { p.load(in); }
        catch (IllegalArgumentException e) { throw new IOException("Backup de FPS inválido", e); }
        try {
            if (!"1".equals(p.getProperty("format"))) throw new IllegalArgumentException("format");
            int limit = Integer.parseInt(p.getProperty("limit", ""));
            int applied = Integer.parseInt(p.getProperty("applied", ""));
            String s = p.getProperty("vsync");
            if (limit < 1 || limit > 10000 || applied < 1 || applied > 10000 || (!"true".equals(s) && !"false".equals(s))) throw new IllegalArgumentException("values");
            boolean vsync = Boolean.parseBoolean(s);
            if (!checksum(limit, vsync, applied).equals(p.getProperty("checksum"))) throw new IllegalArgumentException("checksum");
            return new Data(limit, vsync, applied);
        } catch (IllegalArgumentException e) { throw new IOException("Backup de FPS inválido", e); }
    }
    private static String checksum(int limit, boolean vsync, int applied) {
        CRC32 crc = new CRC32();
        crc.update((limit + "," + vsync + "," + applied).getBytes(StandardCharsets.UTF_8));
        return Long.toHexString(crc.getValue());
    }
    public static final class Data {
        public final int limit, applied;
        public final boolean vsync;
        Data(int limit, boolean vsync, int applied) { this.limit = limit; this.vsync = vsync; this.applied = applied; }
        public int restoredLimit(int current) { return current == applied ? limit : current; }
        public boolean restoredVsync(boolean current) { return !current ? vsync : current; }
    }
}
