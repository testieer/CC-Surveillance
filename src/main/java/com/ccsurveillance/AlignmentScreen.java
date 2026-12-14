package com.ccsurveillance;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public final class AlignmentScreen extends Screen {
 private final BlockPos monitorPos;
 private float yaw,pitch,zoom;
 private double lastX,lastY;
 private boolean tracking;

 public AlignmentScreen(BlockPos pos,float yaw,float pitch,float zoom){
  super(Component.literal("Monitor alignment"));
  monitorPos=pos;this.yaw=yaw;this.pitch=pitch;this.zoom=zoom;
 }

 @Override protected void init(){
  int c=width/2;
  addRenderableWidget(Button.builder(Component.literal("Zoom −"),b->{zoom=Math.max(1,zoom-.25F);send(7);})
   .bounds(c-110,height-48,90,20).build());
  addRenderableWidget(Button.builder(Component.literal("Zoom +"),b->{zoom=Math.min(3,zoom+.25F);send(7);})
   .bounds(c+20,height-48,90,20).build());
 }
 private void send(int action){
  SurveillanceNetwork.send(new SurveillanceActionPayload(monitorPos,action,Float.toString(pitch),action==6?yaw:zoom));
 }
 @Override public void mouseMoved(double x,double y){
  if(tracking){yaw=Math.max(-90,Math.min(90,yaw+(float)(x-lastX)*.35F));
   pitch=Math.max(-90,Math.min(90,pitch+(float)(lastY-y)*.35F));send(6);}
  lastX=x;lastY=y;
 }
 @Override public boolean mouseClicked(double x,double y,int button){
  tracking=true;lastX=x;lastY=y;return super.mouseClicked(x,y,button);
 }
 @Override public boolean keyPressed(int key,int scan,int mods){
  if(key==256){send(6);onClose();return true;}
  return super.keyPressed(key,scan,mods);
 }

 @Override public void renderBackground(GuiGraphics g,int mx,int my,float pt){
  super.renderBackground(g,mx,my,pt);
  g.drawCenteredString(font,"MONITOR ALIGNMENT MODE",width/2,20,0xFFFFFFFF);
  g.drawCenteredString(font,"Move your mouse to rotate the remote camera view",width/2,40,0xFFD4DCE8);
  g.drawCenteredString(font,String.format(java.util.Locale.ROOT,"Yaw %.1f°   Pitch %.1f°   Zoom %.2fx",yaw,pitch,zoom),
   width/2,60,0xFF8FCFFF);
  g.drawCenteredString(font,"Click to begin • ESC to save",width/2,height-66,0xFFFFFFFF);
 }

 @Override public void render(GuiGraphics g,int mx,int my,float pt){super.render(g,mx,my,pt);}
 @Override public boolean isPauseScreen(){return false;}
}
