package com.ccsurveillance;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public final class CameraScreen extends Screen {
    private final BlockPos pos;
    private final boolean broadcasting;
    private final String initialId;
    private EditBox idField;

    public CameraScreen(BlockPos pos,String id,boolean broadcasting){
        super(Component.literal("CC: Surveillance — Camera"));
        this.pos=pos; this.broadcasting=broadcasting; this.initialId=id;
    }
    @Override protected void init(){
        int left=(width-280)/2,top=(height-174)/2;
        idField=new EditBox(font,left+18,top+56,244,20,Component.literal("Camera ID"));
        idField.setMaxLength(32); idField.setValue(initialId);
        idField.setHint(Component.literal("Letters, numbers, _ - :"));
        addRenderableWidget(idField);
        addRenderableWidget(Button.builder(Component.literal("Save camera ID"),b ->
                SurveillanceNetwork.send(new SurveillanceActionPayload(pos,0,idField.getValue(),0)))
                .bounds(left+18,top+84,244,20).build());
        addRenderableWidget(Button.builder(Component.literal(broadcasting?"Stop broadcasting":"Start broadcasting"),b ->
                SurveillanceNetwork.send(new SurveillanceActionPayload(pos,1,"",0)))
                .bounds(left+18,top+112,244,20).build());
        addRenderableWidget(Button.builder(Component.literal("Enter alignment mode"),b ->
                minecraft.setScreen(new AlignmentScreen(pos)))
                .bounds(left+18,top+140,244,20).build());
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partialTick){
        g.fill(0,0,width,height,0xFF10151D);
        int left=(width-280)/2,top=(height-174)/2;
        g.fill(left,top,left+280,top+174,0xFF202A37);
        g.fill(left,top,left+280,top+2,0xFF65B8E8);
        g.drawCenteredString(font,title,width/2,top+14,0xFFFFFFFF);
        g.drawString(font,"Unique camera ID",left+18,top+42,0xFFD4DCE8);
        super.render(g,mouseX,mouseY,partialTick);
    }
    @Override public boolean isPauseScreen(){return false;}
}
