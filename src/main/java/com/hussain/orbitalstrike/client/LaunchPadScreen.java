package com.hussain.orbitalstrike.client;

import com.hussain.orbitalstrike.menu.LaunchPadMenu;
import com.hussain.orbitalstrike.network.ModNetwork;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class LaunchPadScreen extends AbstractContainerScreen<LaunchPadMenu> {
    private EditBox xBox, yBox, zBox;

    public LaunchPadScreen(LaunchPadMenu menu, Inventory inv, Component title) {
        super(menu, inv, title); this.imageWidth = 184; this.imageHeight = 172;
    }
    @Override protected void init() {
        super.init();
        BlockPos initial = menu.getInitialTarget();
        int l = this.leftPos, t = this.topPos;
        xBox = new EditBox(this.font, l + 14, t + 50, 48, 16, Component.literal("X"));
        yBox = new EditBox(this.font, l + 68, t + 50, 48, 16, Component.literal("Y"));
        zBox = new EditBox(this.font, l + 122, t + 50, 48, 16, Component.literal("Z"));
        xBox.setValue(String.valueOf(initial.getX())); yBox.setValue(String.valueOf(initial.getY())); zBox.setValue(String.valueOf(initial.getZ()));
        this.addRenderableWidget(xBox); this.addRenderableWidget(yBox); this.addRenderableWidget(zBox);
        this.addRenderableWidget(new Button(l + 108, t + 19, 62, 20, Component.literal("FIRE"), btn -> {
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.LaunchPacket(
                menu.getPos(), parseInt(xBox.getValue(), initial.getX()), parseInt(yBox.getValue(), initial.getY()), parseInt(zBox.getValue(), initial.getZ())
            ));
            this.onClose();
        }));
    }
    private int parseInt(String s, int fb) { try { return Integer.parseInt(s.trim()); } catch (Exception e) { return fb; } }
    @Override protected void renderBg(PoseStack ps, float pt, int mx, int my) {
        fill(ps, leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xE6121620);
        fill(ps, leftPos, topPos, leftPos + imageWidth, topPos + 2, 0xFFFFB703);
        fill(ps, leftPos + 79, topPos + 21, leftPos + 97, topPos + 39, 0xFF2B3445);
    }
    @Override protected void renderLabels(PoseStack ps, int mx, int my) {
        this.font.draw(ps, this.title, 8, 6, 0xFFB703);
        this.font.draw(ps, "X", 35, 39, 0xFF4CC9F0); this.font.draw(ps, "Y", 89, 39, 0xFF4CC9F0); this.font.draw(ps, "Z", 143, 39, 0xFF4CC9F0);
    }
    @Override public void render(PoseStack ps, int mx, int my, float pt) {
        this.renderBackground(ps); super.render(ps, mx, my, pt); this.renderTooltip(ps, mx, my);
    }
}
