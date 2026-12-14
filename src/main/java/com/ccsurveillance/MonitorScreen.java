package com.ccsurveillance;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public final class MonitorScreen extends Screen {
    private final BlockPos pos;
    private final String initialId;
    private final boolean online;
    private EditBox idField;

    public MonitorScreen(BlockPos pos, String id, float ignoredZoom, boolean online) {
        super(Component.literal("CC: Surveillance — Monitor"));
        this.pos = pos; this.initialId = id; this.online = online;
    }

    @Override protected void init() {
        int left=(width-280)/2, top=(height-150)/2;
        idField=new EditBox(font,left+18,top+64,244,20,Component.literal("Camera ID"));
        idField.setMaxLength(32);
        idField.setValue(initialId.equals("NOT SET") ? "" : initialId);
        idField.setHint(Component.literal("Enter camera ID"));
        addRenderableWidget(idField);
        addRenderableWidget(Button.builder(Component.literal("Link camera"), b ->
                SurveillanceNetwork.send(new SurveillanceActionPayload(pos,2,idField.getValue(),0)))
                .bounds(left+18,top+94,244,20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(left+18,top+122,244,20).build());
    }

    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partialTick) {
        g.fill(0,0,width,height,0xFF10151D);
        int left=(width-280)/2, top=(height-150)/2;
        g.fill(left,top,left+280,top+150,0xFF202A37);
        g.fill(left,top,left+280,top+2,0xFF65B8E8);
        g.drawCenteredString(font,title,width/2,top+14,0xFFFFFFFF);
        g.drawCenteredString(font,online ? "CAMERA ONLINE" : "NO SIGNAL",width/2,top+38,online?0xFF65E68B:0xFFFF7777);
        g.drawString(font,"Link this monitor to a camera ID",left+18,top+52,0xFFD4DCE8);
        super.render(g,mouseX,mouseY,partialTick);
    }
    @Override public boolean isPauseScreen(){return false;}
}
