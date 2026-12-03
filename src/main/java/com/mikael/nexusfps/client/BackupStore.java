package com.mikael.nexusfps.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

/** Salva um único ponto de restauração antes de alterar o options.txt. */
public final class BackupStore {
    private final Path path;
    public BackupStore(Path path) { this.path = path; }
    public boolean exists() { return Files.exists(path); }

    public void save(GraphicsValues original, GraphicsValues applied) throws IOException {
        if (exists()) throw new IOException("Já existe um backup; restaure-o antes de aplicar outro perfil.");
        Properties p = new Properties();
        p.setProperty("format", "1");
        put(p, "original.", original);
        put(p, "applied.", applied);
        Files.createDirectories(path.getParent());
        Path temp = Files.createTempFile(path.getParent(), "nexusfps-", ".tmp");
        try {
            try (OutputStream out = Files.newOutputStream(temp)) { p.store(out, "Nexus FPS backup"); }
            // Não sobrescrever um backup existente.
            Files.move(temp, path);
        } finally { Files.deleteIfExists(temp); }
    }
    public GraphicsValues[] load() throws IOException {
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(path)) { p.load(in); }
        if (!"1".equals(p.getProperty("format"))) throw new IOException("Formato de backup inválido.");
        try { return new GraphicsValues[] {get(p, "original."), get(p, "applied.")}; }
        catch (IllegalArgumentException e) { throw new IOException("Backup inválido; as opções não foram alteradas.", e); }
    }
    public void remove() throws IOException { Files.delete(path); }
    private static void put(Properties p, String k, GraphicsValues v) {
        p.setProperty(k + "distance", Integer.toString(v.distance));
        p.setProperty(k + "particles", Integer.toString(v.particles));
        p.setProperty(k + "clouds", Integer.toString(v.clouds));
        p.setProperty(k + "lighting", Integer.toString(v.lighting));
        p.setProperty(k + "fancy", Boolean.toString(v.fancy));
        p.setProperty(k + "shadows", Boolean.toString(v.shadows));
    }
    private static int number(Properties p, String key, int min, int max) {
        int v = Integer.parseInt(p.getProperty(key, ""));
        if (v < min || v > max) throw new IllegalArgumentException(key);
        return v;
    }
    private static boolean bool(Properties p, String key) {
        String v = p.getProperty(key);
        if (!"true".equals(v) && !"false".equals(v)) throw new IllegalArgumentException(key);
        return Boolean.parseBoolean(v);
    }
    private static GraphicsValues get(Properties p, String k) {
        return new GraphicsValues(number(p,k+"distance",2,128), number(p,k+"particles",0,2),
                number(p,k+"clouds",0,2), number(p,k+"lighting",0,2), bool(p,k+"fancy"), bool(p,k+"shadows"));
    }
}
