package com.mikael.nexusfps.client;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

/** Optional visual-only integrations, without compile-time mod dependencies. */
public final class ModPerformanceScreen extends GuiScreen {
    private final GuiScreen parent;
    private String message = "Ambas as opções são visuais e opcionais.";
    public ModPerformanceScreen(GuiScreen parent) { this.parent = parent; }
    @Override public void initGui() {
        buttonList.clear();
        message = "Ambas as opções são visuais e opcionais.";
        boolean mekFailed = MekanismMachineEffectsHandler.didSavedStateApplyFail();
        boolean draconicFailed = DraconicShaderConfig.didSavedStateApplyFail();
        if (mekFailed && draconicFailed)
            message = "Mekanism e Draconic salvos, mas não aplicados.";
        else if (mekFailed)
            message = "Mekanism salvo, mas efeitos não aplicados.";
        else if (draconicFailed)
            message = "Draconic salvo, mas shaders não aplicados.";
        int x = width / 2 - 100, y = height / 2 - 36;
        GuiButton mek = new GuiButton(0, x, y, 200, 20, mekLabel());
        GuiButton de = new GuiButton(1, x, y + 26, 200, 20, deLabel());
        mek.enabled = MekanismMachineEffectsHandler.isAvailable();
        de.enabled = DraconicShaderConfig.isAvailable();
        buttonList.add(mek); buttonList.add(de);
        buttonList.add(new GuiButton(2, x, y + 52, 200, 20, "Voltar"));
    }
    private String mekLabel() { return "Mekanism visuais/luz: " + (MekanismMachineEffectsHandler.isEnabled() ? "reduzidos" : "normal"); }
    private String deLabel() { return "Draconic shaders: " + (DraconicShaderConfig.isEnabled() ? "desligados" : "restaurar no reinício"); }
    @Override protected void actionPerformed(GuiButton button) {
        if (!button.enabled) return;
        if (button.id == 2) { mc.displayGuiScreen(parent); return; }
        boolean ok = button.id == 0
            ? MekanismMachineEffectsHandler.setEnabled(!MekanismMachineEffectsHandler.isEnabled())
            : DraconicShaderConfig.setEnabled(!DraconicShaderConfig.isEnabled());
        message = ok ? (button.id == 1 && !DraconicShaderConfig.isEnabled() ? "Reinicie o jogo para restaurar os shaders." : "Alteração aplicada. Você pode reverter aqui.") : "Não foi possível aplicar; verifique compatibilidade.";
        button.displayString = button.id == 0 ? mekLabel() : deLabel();
    }
    @Override public void drawScreen(int x, int y, float ticks) {
        drawDefaultBackground();
        drawCenteredString(fontRenderer, "Desempenho de mods", width / 2, 20, 0x55FFFF);
        drawCenteredString(fontRenderer, "Visuais, iluminação e shaders podem ficar ocultos.", width / 2, 34, 0xFFFFFF);
        drawCenteredString(fontRenderer, message, width / 2, height - 25, 0xFFFFFF);
        super.drawScreen(x, y, ticks);
    }
    @Override public boolean doesGuiPauseGame() { return true; }
}
