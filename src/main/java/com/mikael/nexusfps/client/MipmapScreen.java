package com.mikael.nexusfps.client;

import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

/** Controle independente de mipmaps, acessível pela tela de configuração do mod. */
public final class MipmapScreen extends GuiScreen {
    private final GuiScreen parent;
    private MipmapController controller;
    private String message = "A redução é opcional e pode causar serrilhado.";
    private int messageColor = 0xFFFFFF;
    private boolean pending;

    public MipmapScreen(GuiScreen parent) { this.parent = parent; }

    @Override public void initGui() {
        controller = new MipmapController(mc, mc.mcDataDir.toPath().resolve("config")
                .resolve("nexusfps-mipmap-backup.properties"));
        buttonList.clear();
        int x = width / 2 - 100;
        buttonList.add(new GuiButton(0, x, 65, 200, 20, "Reduzir/desligar mipmap"));
        buttonList.add(new GuiButton(1, x, 91, 200, 20, "Restaurar mipmap"));
        buttonList.add(new GuiButton(2, x, 117, 200, 20, "Voltar"));
        updateButtons();
    }

    private void updateButtons() {
        boolean hasBackup = controller != null && controller.hasBackup();
        for (GuiButton button : buttonList) {
            if (button.id == 0) button.enabled = !pending && !hasBackup && mc.gameSettings.mipmapLevels > 0;
            if (button.id == 1) button.enabled = !pending && hasBackup;
            if (button.id == 2) button.enabled = !pending;
        }
    }

    @Override protected void actionPerformed(GuiButton button) {
        if (!button.enabled) return;
        if (button.id == 2) { mc.displayGuiScreen(parent); return; }
        try {
            pending = true;
            updateButtons();
            if (button.id == 0) {
                controller.reduce(new MipmapController.Completion() {
                    @Override public void finished(boolean success) {
                        pending = false;
                        message = success ? "Mipmap reduzido; opção salva." : "Falha ao aplicar; backup mantido.";
                        messageColor = success ? 0x88FF88 : 0xFF8888;
                        updateButtons();
                    }
                });
            } else if (button.id == 1) {
                controller.restore(new MipmapController.Completion() {
                    @Override public void finished(boolean success) {
                        pending = false;
                        message = success ? "Mipmap restaurado; mudanças manuais preservadas." : "Falha ao restaurar; backup mantido.";
                        messageColor = success ? 0x88FF88 : 0xFF8888;
                        updateButtons();
                    }
                });
            }
        } catch (IOException | RuntimeException e) {
            pending = false;
            message = "Falha ao salvar/restaurar. Veja o log do jogo.";
            messageColor = 0xFF8888;
            com.mikael.nexusfps.NexusFPS.LOGGER.error("Falha no controle de mipmap do Nexus FPS", e);
            updateButtons();
        }
    }

    @Override public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawCenteredString(fontRenderer, "Mipmap de texturas", width / 2, 25, 0x55FFFF);
        drawCenteredString(fontRenderer, "Desligar pode reduzir memória de textura, sem garantir ganho de FPS.",
                width / 2, 43, 0xFFFFFF);
        drawCenteredString(fontRenderer, message, width / 2, height - 28, messageColor);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override public boolean doesGuiPauseGame() { return true; }
}
