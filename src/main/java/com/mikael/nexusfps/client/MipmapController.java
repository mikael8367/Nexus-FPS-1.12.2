package com.mikael.nexusfps.client;

import java.io.IOException;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;

/** Aplica mipmaps apenas após ação explícita do jogador. */
public final class MipmapController {
    private final Minecraft minecraft;
    private final MipmapBackup backup;

    public MipmapController(Minecraft minecraft, Path backupPath) {
        if (minecraft == null || backupPath == null) throw new IllegalArgumentException("Minecraft/caminho obrigatório");
        this.minecraft = minecraft;
        this.backup = new MipmapBackup(backupPath);
    }

    public boolean hasBackup() { return backup.exists(); }

    public void reduce(final Completion completed) throws IOException {
        final GameSettings settings = minecraft.gameSettings;
        final int original = settings.mipmapLevels;
        if (original == 0) throw new IOException("Mipmap já está desligado; nada foi alterado.");
        backup.save(original, 0);
        scheduleApply(0, new Runnable() {
            @Override public void run() {
                if (completed != null) completed.finished(true);
            }
        }, completed);
    }

    public void restore(final Completion completed) throws IOException {
        final MipmapBackup.Data saved = backup.load(); // Valida antes de tocar nas opções.
        final int restored = saved.restoredLevel(minecraft.gameSettings.mipmapLevels);
        scheduleApply(restored, new Runnable() {
            @Override public void run() {
                try {
                    backup.remove();
                } catch (IOException e) {
                    com.mikael.nexusfps.NexusFPS.LOGGER.error("Não foi possível remover o backup de mipmap", e);
                    if (completed != null) completed.finished(false);
                    return;
                }
                if (completed != null) completed.finished(true);
            }
        }, completed);
    }

    private void scheduleApply(final int level, final Runnable completed, final Completion callback) {
        // Usa o caminho vanilla, que atualiza TextureManager/atlas, e o enfileira na thread do cliente.
        minecraft.addScheduledTask(new Runnable() {
            @Override public void run() {
                try {
                    minecraft.gameSettings.setOptionFloatValue(GameSettings.Options.MIPMAP_LEVELS, (float) level);
                    minecraft.gameSettings.saveOptions();
                } catch (RuntimeException e) {
                    com.mikael.nexusfps.NexusFPS.LOGGER.error("Falha ao atualizar o nível de mipmap", e);
                    if (callback != null) callback.finished(false);
                    return; // Mantém o backup para que o usuário possa tentar restaurar novamente.
                }
                if (completed != null) completed.run();
            }
        });
    }

    public interface Completion { void finished(boolean success); }
}
