package com.hussain.orbitalstrike.client;

import com.hussain.orbitalstrike.OrbitalStrikeMod;
import com.hussain.orbitalstrike.blockentity.LaunchPadBlockEntity;
import com.hussain.orbitalstrike.menu.LaunchPadMenu;
import com.hussain.orbitalstrike.network.ModNetwork;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public class LaunchPadScreen extends AbstractContainerScreen<LaunchPadMenu> {
    private EditBox xBox, yBox, zBox;
    private Button launchBtn;

    public LaunchPadScreen(LaunchPadMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 212;
        this.imageHeight = 228;
    }

    private BlockPos getInitialTarget() {
        if (minecraft != null && minecraft.level != null) {
            BlockEntity be = minecraft.level.getBlockEntity(menu.getPos());
            if (be instanceof LaunchPadBlockEntity padBe) {
                return padBe.getTarget();
            }
        }
        return new BlockPos(0, 70, 0);
    }

    @Override
    protected void init() {
        super.init();
        // Shift panel slightly upward for a cleaner, balanced position
        this.topPos = Math.max(8, (this.height - this.imageHeight) / 2 - 8);
        this.leftPos = (this.width - this.imageWidth) / 2;

        BlockPos t = getInitialTarget();
        int fieldY = this.topPos + 46;
        this.xBox = makeCoordBox(this.leftPos + 20, fieldY, String.valueOf(t.getX()));
        this.yBox = makeCoordBox(this.leftPos + 84, fieldY, String.valueOf(t.getY()));
        this.zBox = makeCoordBox(this.leftPos + 148, fieldY, String.valueOf(t.getZ()));

        addRenderableWidget(this.xBox);
        addRenderableWidget(this.yBox);
        addRenderableWidget(this.zBox);

        this.launchBtn = addRenderableWidget(new Button(
            this.leftPos + 54, this.topPos + 76, 104, 22,
            Component.literal("LAUNCH STRIKE"),
            btn -> sendLaunch()
        ));
    }

    private EditBox makeCoordBox(int x, int y, String initial) {
        EditBox box = new EditBox(this.font, x, y, 44, 18, Component.empty());
        box.setMaxLength(8);
        box.setValue(initial);
        box.setBordered(true);
        return box;
    }

    private int parseIntSafe(EditBox box, int fallback) {
        try {
            return Integer.parseInt(box.getValue().trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private void sendLaunch() {
        BlockPos fallback = getInitialTarget();
        int tx = parseIntSafe(xBox, fallback.getX());
        int ty = parseIntSafe(yBox, fallback.getY());
        int tz = parseIntSafe(zBox, fallback.getZ());
        try {
            java.lang.reflect.Method m = ModNetwork.class.getMethod("sendLaunchPacket", BlockPos.class, int.class, int.class, int.class);
            m.invoke(null, menu.getPos(), tx, ty, tz);
        } catch (Exception ex) {
            try {
                java.lang.reflect.Field f = ModNetwork.class.getField("CHANNEL");
                Object ch = f.get(null);
                for (Class<?> cls : ModNetwork.class.getDeclaredClasses()) {
                    if (cls.getSimpleName().toLowerCase().contains("launch")) {
                        Object pkt = cls.getConstructor(BlockPos.class, int.class, int.class, int.class).newInstance(menu.getPos(), tx, ty, tz);
                        ch.getClass().getMethod("sendToServer", Object.class).invoke(ch, pkt);
                        break;
                    }
                }
            } catch (Exception ignored) {}
        }
        if (minecraft != null && minecraft.player != null) {
            minecraft.player.closeContainer();
        }
    }

    @Override
    protected void renderBg(PoseStack ps, float pt, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        int x0 = this.leftPos;
        int y0 = this.topPos;
        int x1 = x0 + this.imageWidth;
        int y1 = y0 + this.imageHeight;

        // Outer neon-gold/cyan console frame + dark slate body
        fill(ps, x0 - 2, y0 - 2, x1 + 2, y1 + 2, 0xFF0E1624);
        fill(ps, x0, y0, x1, y1, 0xF2151C2B);
        fill(ps, x0, y0, x1, y0 + 2, 0xFFFFB703);
        fill(ps, x0, y1 - 2, x1, y1, 0xFF00E5FF);

        // Header bar
        fill(ps, x0 + 8, y0 + 8, x1 - 8, y0 + 28, 0xFF1F2A3F);

        // Coordinate group card
        fill(ps, x0 + 10, y0 + 34, x1 - 10, y0 + 70, 0xCC101622);

        // Missile slot highlight frame
        int slotX = x0 + 16;
        int slotY = y0 + 98;
        fill(ps, slotX - 2, slotY - 2, slotX + 20, slotY + 20, 0xFFFFB703);
        fill(ps, slotX, slotY, slotX + 18, slotY + 18, 0xFF0B0F17);

        // Player inventory backdrop
        fill(ps, x0 + 10, y0 + 122, x1 - 10, y1 - 10, 0xCC101622);
    }

    @Override
    protected void renderLabels(PoseStack ps, int mouseX, int mouseY) {
        drawString(ps, this.font, "ORBITAL CONSOLE", 16, 14, 0xFFFFD166);

        ItemStack stack = menu.getSlot(0).getItem();
        String status = stack.getItem() instanceof OrbitalStrikeMod.MissileItem m
            ? m.getType().label + " (" + (int) m.getType().power + ")"
            : "NO MISSILE";
        int statusColor = stack.isEmpty() ? 0xFFFF595E : 0xFF00F5D4;
        drawCenteredString(ps, this.font, status, this.imageWidth - 52, 14, statusColor);

        drawString(ps, this.font, "X", 38, 36, 0xFFFF6B6B);
        drawString(ps, this.font, "Y", 102, 36, 0xFF6BCB77);
        drawString(ps, this.font, "Z", 166, 36, 0xFF4D96FF);
        drawString(ps, this.font, "INVENTORY", 16, 124, 0xFF94A3B8);
    }

    @Override
    public void render(PoseStack ps, int mouseX, int mouseY, float pt) {
        renderBackground(ps);
        super.render(ps, mouseX, mouseY, pt);
        renderTooltip(ps, mouseX, mouseY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (xBox.isFocused() || yBox.isFocused() || zBox.isFocused()) {
            if (keyCode == 257 || keyCode == 335) { // Enter
                sendLaunch();
                return true;
            }
            if (keyCode == 256) { // Esc
                minecraft.player.closeContainer();
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
