package com.mikael.nexusfps.client;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

/** Ponto de acesso para as telas existentes e o controle independente de mipmap. */
public final class ConfigHubScreen extends GuiScreen {
    private final GuiScreen parent;

    public ConfigHubScreen(GuiScreen parent) { this.parent = parent; }

    @Override public void initGui() {
        buttonList.clear();
        int x = width / 2 - 100, y = height / 2 - 51;
        buttonList.add(new GuiButton(0, x, y - 26, 200, 20, "Perfis e limite de FPS"));
        buttonList.add(new GuiButton(1, x, y, 200, 20, "Mipmap de texturas"));
        buttonList.add(new GuiButton(3, x, y + 26, 200, 20, animalLabel()));
        buttonList.add(new GuiButton(4, x, y + 52, 200, 20, "Desempenho de mods"));
        buttonList.add(new GuiButton(2, x, y + 78, 200, 20, "Voltar"));
    }

    private String animalLabel() {
        return "Animais distantes: " + (PassiveAnimalCullConfig.isEnabled() ? "ocultos" : "visíveis");
    }

    @Override protected void actionPerformed(GuiButton button) {
        if (button.id == 0) mc.displayGuiScreen(new ProfileScreen(this));
        else if (button.id == 1) mc.displayGuiScreen(new MipmapScreen(this));
        else if (button.id == 2) mc.displayGuiScreen(parent);
        else if (button.id == 4) mc.displayGuiScreen(new ModPerformanceScreen(this));
        else if (button.id == 3) {
            PassiveAnimalCullConfig.setEnabled(!PassiveAnimalCullConfig.isEnabled());
            button.displayString = animalLabel();
        }
    }

    @Override public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawCenteredString(fontRenderer, "Nexus FPS", width / 2, height / 2 - 90, 0x55FFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override public boolean doesGuiPauseGame() { return true; }
}
