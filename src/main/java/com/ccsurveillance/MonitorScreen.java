package com.ccsurveillance;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;

public final class MonitorScreen extends Screen {
    private final BlockPos pos;
    private final String initialId;
    private final float initialZoom;
    private final boolean online;
    private EditBox idField;
    public MonitorScreen(BlockPos pos, String id, float zoom, boolean online) {
        super(Component.literal("CC: Surveillance — Monitor"));
        this.pos = pos; this.initialId = id; this.initialZoom = zoom; this.online = online;
    }
    @Override protected void init() {
        int left = (width - 260) / 2, top = (height - 180) / 2;
        idField = new EditBox(font, left + 12, top + 52, 236, 20, Component.literal("Camera ID"));
        idField.setMaxLength(32); idField.setValue(initialId.equals("NOT SET") ? "" : initialId);
        idField.setHint(Component.literal("Enter the camera's ID"));
        addRenderableWidget(idField);
        addRenderableWidget(Button.builder(Component.literal("Link camera"), b ->
                SurveillanceNetwork.send(new SurveillanceActionPayload(pos, 2, idField.getValue(), 0)))
                .bounds(left + 12, top + 82, 236, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Zoom −"), b ->
                SurveillanceNetwork.send(new SurveillanceActionPayload(pos, 3, "", Math.max(1.0F, initialZoom - 0.25F))))
                .bounds(left + 12, top + 110, 112, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Zoom +"), b ->
                SurveillanceNetwork.send(new SurveillanceActionPayload(pos, 3, "", Math.min(3.0F, initialZoom + 0.25F))))
                .bounds(left + 136, top + 110, 112, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(left + 12, top + 140, 236, 20).build());
    }
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        int left = (width - 260) / 2, top = (height - 180) / 2;
        graphics.fill(left, top, left + 260, top + 170, 0xEE171C25);
        graphics.drawCenteredString(font, title, width / 2, top + 12, 0xFFFFFF);
        graphics.fill(left + 12, top + 32, left + 248, top + 46, 0xFF080B10);
        graphics.drawCenteredString(font, online ? "CAMERA ONLINE" : "NO SIGNAL", width / 2, top + 35, online ? 0x65E68B : 0xFF7777);
        graphics.drawString(font, "Link by camera ID", left + 12, top + 42, 0xBFC9D8);
        graphics.drawString(font, "Zoom: " + String.format(java.util.Locale.ROOT, "%.2fx", initialZoom), left + 12, top + 166, 0xBFC9D8);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
    @Override public boolean isPauseScreen() { return false; }
}
