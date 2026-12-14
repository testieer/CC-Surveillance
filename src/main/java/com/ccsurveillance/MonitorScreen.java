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

 public MonitorScreen(BlockPos pos,String id,boolean online){
  super(Component.literal("CC: Surveillance — Monitor"));
  this.pos=pos;this.initialId=id;this.online=online;
 }

 @Override protected void init(){
  int l=(width-286)/2,t=(height-156)/2;
  idField=new EditBox(font,l+20,t+66,246,20,Component.literal("Camera ID"));
  idField.setMaxLength(32);
  idField.setValue(initialId.equals("NOT SET")?"":initialId);
  idField.setHint(Component.literal("Enter camera ID"));
  addRenderableWidget(idField);
  addRenderableWidget(Button.builder(Component.literal("Link camera"),b->
   SurveillanceNetwork.send(new SurveillanceActionPayload(pos,2,idField.getValue(),0)))
   .bounds(l+20,t+94,246,20).build());
  addRenderableWidget(Button.builder(Component.literal("Alignment mode"),b->
   minecraft.setScreen(new AlignmentScreen(pos,0,0,1)))
   .bounds(l+20,t+122,246,20).build());
 }

 // Screen.render calls renderBackground first and then draws widgets. Keeping the
 // panel and labels here guarantees that they sit above the blur and below controls.
 @Override public void renderBackground(GuiGraphics g,int mx,int my,float pt){
  super.renderBackground(g,mx,my,pt);
  int l=(width-286)/2,t=(height-156)/2;
  g.fill(l,t,l+286,t+156,0xF0202A37);
  g.fill(l,t,l+286,t+2,0xFF65B8E8);
  g.drawCenteredString(font,title,width/2,t+14,0xFFFFFFFF);
  g.drawCenteredString(font,online?"CAMERA ONLINE":"NO SIGNAL",width/2,t+39,
   online?0xFF65E68B:0xFFFF7777);
  g.drawString(font,"Camera ID",l+20,t+53,0xFFD4DCE8);
 }

 @Override public void render(GuiGraphics g,int mx,int my,float pt){super.render(g,mx,my,pt);}
 @Override public boolean isPauseScreen(){return false;}
}
