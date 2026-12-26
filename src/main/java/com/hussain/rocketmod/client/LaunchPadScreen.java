package com.hussain.rocketmod.client;

import com.hussain.rocketmod.menu.LaunchPadMenu;
import com.hussain.rocketmod.network.ModNetwork;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class LaunchPadScreen extends AbstractContainerScreen<LaunchPadMenu> {
    private EditBox xBox;
    private EditBox yBox;
    private EditBox zBox;

    public LaunchPadScreen(LaunchPadMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void init() {
        super.init();
        BlockPos initial = menu.getInitialTarget();
        int left = this.leftPos;
        int top = this.topPos;

        xBox = new EditBox(this.font, left + 14, top + 46, 44, 16, Component.literal("X"));
        yBox = new EditBox(this.font, left + 66, top + 46, 44, 16, Component.literal("Y"));
        zBox = new EditBox(this.font, left + 118, top + 46, 44, 16, Component.literal("Z"));

        xBox.setValue(String.valueOf(initial.getX()));
        yBox.setValue(String.valueOf(initial.getY()));
        zBox.setValue(String.valueOf(initial.getZ()));

        this.addRenderableWidget(xBox);
        this.addRenderableWidget(yBox);
        this.addRenderableWidget(zBox);

        this.addRenderableWidget(new Button(left + 106, top + 18, 56, 20, Component.literal("LAUNCH"), btn -> {
            int x = parseIntSafe(xBox.getValue(), initial.getX());
            int y = parseIntSafe(yBox.getValue(), initial.getY());
            int z = parseIntSafe(zBox.getValue(), initial.getZ());
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.LaunchPacket(menu.getPos(), x, y, z));
            this.onClose();
        }));
    }

    private int parseIntSafe(String raw, int fallback) {
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    @Override
    protected void renderBg(PoseStack poseStack, float partialTick, int mouseX, int mouseY) {
        fill(poseStack, leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xCC1B1F2A);
        fill(poseStack, leftPos + 79, topPos + 21, leftPos + 97, topPos + 39, 0xFF3A4154);
    }

    @Override
    protected void renderLabels(PoseStack poseStack, int mouseX, int mouseY) {
        this.font.draw(poseStack, this.title, 8, 6, 0xFFD166);
        this.font.draw(poseStack, "X", 32, 36, 0xFFFFFF);
        this.font.draw(poseStack, "Y", 84, 36, 0xFFFFFF);
        this.font.draw(poseStack, "Z", 136, 36, 0xFFFFFF);
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(poseStack);
        super.render(poseStack, mouseX, mouseY, partialTick);
        this.renderTooltip(poseStack, mouseX, mouseY);
    }
}
