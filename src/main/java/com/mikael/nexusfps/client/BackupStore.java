package com.mikael.nexusfps.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;
import java.util.zip.CRC32;

/** Salva um único ponto de restauração antes de alterar o options.txt. */
public final class BackupStore {
    private final Path path;

    public BackupStore(Path path) { this.path = path; }
    public boolean exists() { return Files.exists(path); }

    public void save(GraphicsValues original, GraphicsValues applied) throws IOException {
        if (exists()) throw new IOException("Já existe um backup; restaure-o antes de aplicar outro perfil.");
        Properties p = new Properties();
        p.setProperty("format", "2");
        put(p, "original.", original);
        put(p, "applied.", applied);
        p.setProperty("checksum", checksum(original, applied));

        // Resolve o pai mesmo quando o caminho informado é relativo e sem diretório.
        Path target = path.toAbsolutePath();
        Path parent = target.getParent();
        if (parent == null) throw new IOException("Diretório do backup inválido.");
        Files.createDirectories(parent);
        Path temp = Files.createTempFile(parent, "nexusfps-", ".tmp");
        try {
            try (OutputStream out = Files.newOutputStream(temp)) {
                p.store(out, "Nexus FPS backup");
            }
            // Valida o arquivo completo antes de publicá-lo; mantém o destino sem sobrescrita.
            loadFile(temp);
            Files.move(temp, target);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    public GraphicsValues[] load() throws IOException { return loadFile(path); }

    private static GraphicsValues[] loadFile(Path source) throws IOException {
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(source)) {
            p.load(in);
        } catch (IllegalArgumentException e) {
            throw new IOException("Backup inválido; as opções não foram alteradas.", e);
        }
        try {
            String format = p.getProperty("format");
            if (!"1".equals(format) && !"2".equals(format))
                throw new IllegalArgumentException("format");
            GraphicsValues original = get(p, "original.");
            GraphicsValues applied = get(p, "applied.");
            if ("2".equals(format) && !checksum(original, applied).equals(p.getProperty("checksum")))
                throw new IllegalArgumentException("checksum");
            return new GraphicsValues[] {original, applied};
        } catch (IllegalArgumentException e) {
            throw new IOException("Backup inválido; as opções não foram alteradas.", e);
        }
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
        return new GraphicsValues(number(p, k + "distance", 2, 128), number(p, k + "particles", 0, 2),
                number(p, k + "clouds", 0, 2), number(p, k + "lighting", 0, 2),
                bool(p, k + "fancy"), bool(p, k + "shadows"));
    }

    private static String checksum(GraphicsValues original, GraphicsValues applied) {
        StringBuilder data = new StringBuilder();
        append(data, original);
        append(data, applied);
        CRC32 crc = new CRC32();
        crc.update(data.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
        return String.format(Locale.ROOT, "%08x", crc.getValue());
    }

    private static void append(StringBuilder data, GraphicsValues value) {
        data.append(value.distance).append(',').append(value.particles).append(',')
                .append(value.clouds).append(',').append(value.lighting).append(',')
                .append(value.fancy).append(',').append(value.shadows).append(';');
    }
}
