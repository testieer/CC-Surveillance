package com.ccsurveillance;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
public final class CameraScreen extends Screen {
 private final BlockPos pos;private final boolean broadcasting;private final String initialId;private final float yaw,pitch,zoom;private EditBox idField;
 public CameraScreen(BlockPos pos,String id,boolean broadcasting,float yaw,float pitch,float zoom){super(Component.literal("CC: Surveillance — Camera"));this.pos=pos;this.broadcasting=broadcasting;this.initialId=id;this.yaw=yaw;this.pitch=pitch;this.zoom=zoom;}
 @Override protected void init(){int l=(width-280)/2,t=(height-174)/2;idField=new EditBox(font,l+18,t+56,244,20,Component.literal("Camera ID"));idField.setMaxLength(32);idField.setValue(initialId);idField.setHint(Component.literal("Letters, numbers, _ - :"));addRenderableWidget(idField);
 addRenderableWidget(Button.builder(Component.literal("Save camera ID"),b->SurveillanceNetwork.send(new SurveillanceActionPayload(pos,0,idField.getValue(),0))).bounds(l+18,t+84,244,20).build());
 addRenderableWidget(Button.builder(Component.literal(broadcasting?"Stop broadcasting":"Start broadcasting"),b->SurveillanceNetwork.send(new SurveillanceActionPayload(pos,1,"",0))).bounds(l+18,t+112,244,20).build());
 addRenderableWidget(Button.builder(Component.literal("Enter alignment mode"),b->minecraft.setScreen(new AlignmentScreen(pos,yaw,pitch,zoom))).bounds(l+18,t+140,244,20).build());}
 @Override public void render(GuiGraphics g,int mx,int my,float pt){g.fill(0,0,width,height,0xFF10151D);int l=(width-280)/2,t=(height-174)/2;g.fill(l,t,l+280,t+174,0xFF202A37);g.fill(l,t,l+280,t+2,0xFF65B8E8);g.drawCenteredString(font,title,width/2,t+14,0xFFFFFFFF);g.drawString(font,"Unique camera ID",l+18,t+42,0xFFD4DCE8);super.render(g,mx,my,pt);}
 @Override public boolean isPauseScreen(){return false;}
}
