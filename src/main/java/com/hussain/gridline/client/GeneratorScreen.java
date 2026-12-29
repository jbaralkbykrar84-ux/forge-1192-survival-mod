package com.hussain.gridline.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.hussain.gridline.menu.GeneratorMenu;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GeneratorScreen extends AbstractContainerScreen<GeneratorMenu> {
    public GeneratorScreen(GeneratorMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void init() {
        super.init();
        int x = leftPos, y = topPos;
        addRenderableWidget(new Button(x + 12, y + 56, 72, 20, Component.literal("Breaker"), btn -> {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
        }));
        addRenderableWidget(new Button(x + 92, y + 56, 72, 20, Component.literal("Amp"), btn -> {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 1);
        }));
    }

    @Override
    protected void renderBg(PoseStack pose, float partial, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1, 1, 1, 1);
        fill(pose, leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFF2B2E33);
        fill(pose, leftPos + 79, topPos + 34, leftPos + 97, topPos + 52, 0xFF15171A);
    }

    @Override
    protected void renderLabels(PoseStack pose, int mouseX, int mouseY) {
        int energy = menu.data.get(0);
        int amp = menu.data.get(3);
        boolean breaker = menu.data.get(4) != 0;
        int draw = menu.data.get(5);

        font.draw(pose, title, 8, 6, 0xFFFFFF);
        font.draw(pose, "FE: " + energy + "/20000", 8, 20, 0x6EE7B7);
        font.draw(pose, "Load: " + draw + "A / " + amp + "A", 8, 32, draw > amp ? 0xF87171 : 0xFBBF24);
        font.draw(pose, breaker ? "ON" : "TRIPPED", 125, 20, breaker ? 0x34D399 : 0xEF4444);
    }

    @Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partial) {
        renderBackground(pose);
        super.render(pose, mouseX, mouseY, partial);
        renderTooltip(pose, mouseX, mouseY);
    }
}
