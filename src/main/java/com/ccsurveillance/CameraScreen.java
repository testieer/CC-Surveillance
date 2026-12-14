package com.ccsurveillance;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;

public final class CameraScreen extends Screen {
    private final BlockPos pos;
    private final boolean broadcasting;
    private EditBox idField;
    public CameraScreen(BlockPos pos, String id, boolean broadcasting) {
        super(Component.literal("CC: Surveillance — Camera"));
        this.pos = pos; this.broadcasting = broadcasting;
        this.initialId = id;
    }
    private final String initialId;
    @Override protected void init() {
        int left = (width - 240) / 2, top = (height - 150) / 2;
        idField = new EditBox(font, left + 12, top + 48, 216, 20, Component.literal("Camera ID"));
        idField.setMaxLength(32); idField.setValue(initialId);
        idField.setHint(Component.literal("Letters, numbers, _ - :"));
        addRenderableWidget(idField);
        addRenderableWidget(Button.builder(Component.literal("Save camera ID"), b ->
                SurveillanceNetwork.send(new SurveillanceActionPayload(pos, 0, idField.getValue(), 0)))
                .bounds(left + 12, top + 78, 216, 20).build());
        addRenderableWidget(Button.builder(Component.literal(broadcasting ? "Stop broadcasting" : "Start broadcasting"), b ->
                SurveillanceNetwork.send(new SurveillanceActionPayload(pos, 1, "", 0)))
                .bounds(left + 12, top + 104, 216, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(left + 12, top + 130, 216, 20).build());
    }
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        int left = (width - 240) / 2, top = (height - 150) / 2;
        graphics.fill(left, top, left + 240, top + 158, 0xEE171C25);
        graphics.drawCenteredString(font, title, width / 2, top + 12, 0xFFFFFF);
        graphics.drawString(font, "Unique camera ID", left + 12, top + 35, 0xBFC9D8);
        graphics.drawString(font, "Aim: use Alignment mode (coming next)", left + 12, top + 145, 0x8995A5);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
    @Override public boolean isPauseScreen() { return false; }
}
