package com.mikael.nexusfps.client;

import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings;

/** Perfis acionados pelo jogador, sem alteração automática das opções do cliente. */
public final class ProfileScreen extends GuiScreen {
    private final GuiScreen parent;
    private String message = "Selecione um perfil ou restaure o anterior.";
    private int messageColor = 0xFFFFFF;
    private BackupStore store;
    private FpsBackup fpsStore;
    private int compactPage;
    private static final int COMPACT_HEIGHT = 240;
    private static final int NEXT_PAGE = 8;
    private static final int PREVIOUS_PAGE = 9;

    public ProfileScreen(GuiScreen parent) { this.parent = parent; }

    @Override public void initGui() {
        store = new BackupStore(mc.mcDataDir.toPath().resolve("config").resolve("nexusfps-client-backup.properties"));
        fpsStore = new FpsBackup(mc.mcDataDir.toPath().resolve("config").resolve("nexusfps-limit-backup.properties"));
        buildButtons();
    }

    private boolean isCompactLayout() { return height <= COMPACT_HEIGHT; }

    private void buildButtons() {
        buttonList.clear();
        int x = width / 2 - 100;
        if (!isCompactLayout()) {
            int y = 45;
            buttonList.add(new GuiButton(0, x, y, 200, 20, "Equilibrado"));
            buttonList.add(new GuiButton(1, x, y + 24, 200, 20, "Mais desempenho"));
            buttonList.add(new GuiButton(4, x, y + 48, 200, 20, "Memória mínima (2 chunks)"));
            buttonList.add(new GuiButton(7, x, y + 72, 200, 20, "Galaxy A12 / FPS (3 chunks)"));
            buttonList.add(new GuiButton(2, x, y + 96, 200, 20, "Restaurar opções"));
            buttonList.add(new GuiButton(5, x, y + 120, 98, 20, "Liberar FPS"));
            buttonList.add(new GuiButton(6, x + 102, y + 120, 98, 20, "Restaurar FPS"));
            buttonList.add(new GuiButton(3, x, y + 144, 200, 20, "Voltar"));
        } else {
            int y = 32;
            int step = 22;
            if (compactPage == 0) {
                buttonList.add(new GuiButton(0, x, y, 200, 20, "Equilibrado"));
                buttonList.add(new GuiButton(1, x, y + step, 200, 20, "Mais desempenho"));
                buttonList.add(new GuiButton(4, x, y + step * 2, 200, 20, "Memória mínima (2 chunks)"));
                buttonList.add(new GuiButton(7, x, y + step * 3, 200, 20, "Galaxy A12 / FPS (3 chunks)"));
                buttonList.add(new GuiButton(NEXT_PAGE, x, y + step * 4, 200, 20, "Mais opções >"));
            } else {
                buttonList.add(new GuiButton(2, x, y, 200, 20, "Restaurar opções"));
                buttonList.add(new GuiButton(5, x, y + step, 200, 20, "Liberar FPS"));
                buttonList.add(new GuiButton(6, x, y + step * 2, 200, 20, "Restaurar FPS"));
                buttonList.add(new GuiButton(3, x, y + step * 3, 200, 20, "Voltar"));
                buttonList.add(new GuiButton(PREVIOUS_PAGE, x, y + step * 4, 200, 20, "< Perfis"));
            }
        }
        updateButtons();
    }
    private void updateButtons() {
        boolean backup = store.exists();
        for (GuiButton button : buttonList) {
            if (button.id == 0 || button.id == 1 || button.id == 4 || button.id == 7) button.enabled = !backup;
            if (button.id == 2) button.enabled = backup;
            if (button.id == 5) button.enabled = !fpsStore.exists();
            if (button.id == 6) button.enabled = fpsStore.exists();
        }
    }
    private void applyFps(int limit, boolean vsync) {
        GameSettings s = mc.gameSettings;
        if (s.limitFramerate != limit) s.setOptionFloatValue(GameSettings.Options.FRAMERATE_LIMIT, limit);
        if (s.enableVsync != vsync) s.setOptionValue(GameSettings.Options.ENABLE_VSYNC, 1);
        s.saveOptions();
    }
    private GraphicsValues readSettings() {
        GameSettings s = mc.gameSettings;
        return new GraphicsValues(s.renderDistanceChunks, s.particleSetting, s.clouds, s.ambientOcclusion, s.fancyGraphics, s.entityShadows);
    }
    private void applySettings(GraphicsValues v) {
        GameSettings s = mc.gameSettings;
        boolean rebuild = s.renderDistanceChunks != v.distance || s.ambientOcclusion != v.lighting || s.fancyGraphics != v.fancy;
        s.renderDistanceChunks = v.distance;
        s.particleSetting = v.particles;
        s.clouds = v.clouds;
        s.ambientOcclusion = v.lighting;
        s.fancyGraphics = v.fancy;
        s.entityShadows = v.shadows;
        s.saveOptions();
        if (rebuild && mc.world != null && mc.renderGlobal != null) mc.renderGlobal.loadRenderers();
    }
    @Override protected void actionPerformed(GuiButton button) throws IOException {
        if (!button.enabled) return;
        if (button.id == NEXT_PAGE || button.id == PREVIOUS_PAGE) {
            compactPage = button.id == NEXT_PAGE ? 1 : 0;
            buildButtons();
            return;
        }
        try {
            if (button.id == 3) { mc.displayGuiScreen(parent); return; }
            if (button.id == 0 || button.id == 1 || button.id == 4 || button.id == 7) {
                GraphicsValues original = readSettings();
                int profile = button.id == 7 ? 3 : (button.id == 4 ? 2 : button.id);
                GraphicsValues optimized = original.optimized(profile);
                store.save(original, optimized);
                applySettings(optimized);
                message = "Perfil aplicado. As opções anteriores foram salvas.";
            } else if (button.id == 2) {
                GraphicsValues[] backup = store.load();
                applySettings(readSettings().restoreUnchanged(backup[0], backup[1]));
                store.remove();
                message = "Restaurado; alterações manuais foram preservadas.";
            } else if (button.id == 5) {
                GameSettings s = mc.gameSettings;
                int max = Math.max(s.limitFramerate, (int) GameSettings.Options.FRAMERATE_LIMIT.getValueMax());
                fpsStore.save(s.limitFramerate, s.enableVsync, max);
                applyFps(max, false);
                message = "FPS livre: pode aumentar calor e consumo.";
            } else if (button.id == 6) {
                FpsBackup.Data backup = fpsStore.load();
                GameSettings s = mc.gameSettings;
                int limit = backup.restoredLimit(s.limitFramerate);
                boolean vsync = backup.restoredVsync(s.enableVsync);
                applyFps(limit, vsync);
                fpsStore.remove();
                message = "FPS restaurado; mudanças manuais preservadas.";
            }
            messageColor = 0x88FF88;
        } catch (IOException | RuntimeException e) {
            message = "Falha ao salvar/restaurar. Veja o log do jogo.";
            messageColor = 0xFF8888;
            com.mikael.nexusfps.NexusFPS.LOGGER.error("Falha nas opções do Nexus FPS", e);
        }
        updateButtons();
    }
    @Override public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        if (isCompactLayout()) {
            drawCenteredString(fontRenderer, "Nexus FPS", width / 2, 6, 0x55FFFF);
            drawCenteredString(fontRenderer, compactPage == 0 ? "Perfis gráficos — página 1/2" : "Opções — página 2/2", width / 2, 19, 0xFFFFFF);
            drawCenteredString(fontRenderer, message, width / 2, height - 12, messageColor);
        } else {
            drawCenteredString(fontRenderer, "Nexus FPS", width / 2, 15, 0x55FFFF);
            drawCenteredString(fontRenderer, "Os perfis mudam opções gráficas do Minecraft.", width / 2, 29, 0xFFFFFF);
            drawCenteredString(fontRenderer, message, width / 2, height - 28, messageColor);
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
    }
    @Override public boolean doesGuiPauseGame() { return true; }
}
