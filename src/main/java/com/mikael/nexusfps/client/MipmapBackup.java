package com.mikael.nexusfps.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.zip.CRC32;

/** Backup isolado para mipmaps; não compartilha estado com os perfis gráficos/FPS. */
public final class MipmapBackup {
    private final Path path;

    public MipmapBackup(Path path) { this.path = path; }
    public boolean exists() { return Files.exists(path); }

    public void save(int originalLevel, int appliedLevel) throws IOException {
        validateLevel(originalLevel);
        validateLevel(appliedLevel);
        if (appliedLevel != 0) throw new IOException("O nível aplicado deve ser zero.");
        if (exists()) throw new IOException("Já existe um backup de mipmap; restaure-o antes de aplicar novamente.");

        Properties properties = new Properties();
        properties.setProperty("format", "1");
        properties.setProperty("original", Integer.toString(originalLevel));
        properties.setProperty("applied", Integer.toString(appliedLevel));
        properties.setProperty("checksum", checksum(originalLevel, appliedLevel));

        Path target = path.toAbsolutePath();
        Path parent = target.getParent();
        if (parent == null) throw new IOException("Diretório do backup de mipmap inválido.");
        Files.createDirectories(parent);
        Path temporary = Files.createTempFile(parent, "nexusfps-mipmap-", ".tmp");
        try {
            try (OutputStream output = Files.newOutputStream(temporary)) {
                properties.store(output, "Nexus FPS mipmap backup");
            }
            read(temporary); // Valida antes de publicar o arquivo.
            Files.move(temporary, target); // Não substitui um backup existente.
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    public Data load() throws IOException { return read(path); }
    public void remove() throws IOException { Files.delete(path); }

    private static Data read(Path file) throws IOException {
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(file)) {
            properties.load(input);
        } catch (IllegalArgumentException e) {
            throw invalid(e);
        }
        try {
            if (!"1".equals(properties.getProperty("format"))) throw new IllegalArgumentException("format");
            int original = Integer.parseInt(properties.getProperty("original", ""));
            int applied = Integer.parseInt(properties.getProperty("applied", ""));
            validateLevel(original);
            validateLevel(applied);
            if (applied != 0 || !checksum(original, applied).equals(properties.getProperty("checksum")))
                throw new IllegalArgumentException("checksum/value");
            return new Data(original, applied);
        } catch (IllegalArgumentException e) {
            throw invalid(e);
        }
    }

    private static IOException invalid(Exception cause) {
        return new IOException("Backup de mipmap inválido; as opções não foram alteradas.", cause);
    }

    private static void validateLevel(int level) {
        if (level < 0 || level > 4) throw new IllegalArgumentException("Nível de mipmap fora de 0..4");
    }

    private static String checksum(int original, int applied) {
        CRC32 crc = new CRC32();
        crc.update(("1," + original + "," + applied).getBytes(StandardCharsets.UTF_8));
        return String.format(java.util.Locale.ROOT, "%08x", crc.getValue());
    }

    public static final class Data {
        public final int originalLevel;
        public final int appliedLevel;

        private Data(int originalLevel, int appliedLevel) {
            this.originalLevel = originalLevel;
            this.appliedLevel = appliedLevel;
        }

        /** Restaura somente se o valor atual ainda for aquele aplicado pelo Nexus FPS. */
        public int restoredLevel(int currentLevel) {
            return currentLevel == appliedLevel ? originalLevel : currentLevel;
        }
    }
}
