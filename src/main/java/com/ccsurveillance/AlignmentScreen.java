package com.ccsurveillance;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public final class AlignmentScreen extends Screen {
    private final BlockPos pos;
    private float yaw, pitch, zoom=1.0F;
    private double lastX,lastY;
    private boolean tracking;

    public AlignmentScreen(BlockPos pos){super(Component.literal("Camera alignment"));this.pos=pos;}
    @Override protected void init(){
        int center=width/2;
        addRenderableWidget(Button.builder(Component.literal("Zoom −"),b->{zoom=Math.max(1F,zoom-0.25F);sendZoom();})
                .bounds(center-110,height-48,90,20).build());
        addRenderableWidget(Button.builder(Component.literal("Zoom +"),b->{zoom=Math.min(3F,zoom+0.25F);sendZoom();})
                .bounds(center+20,height-48,90,20).build());
    }
    private void sendAim(){SurveillanceNetwork.send(new SurveillanceActionPayload(pos,4,"",yaw));}
    private void sendZoom(){SurveillanceNetwork.send(new SurveillanceActionPayload(pos,5,"",zoom));}
    @Override public void mouseMoved(double x,double y){
        if(tracking){
            yaw=Math.max(-90F,Math.min(90F,yaw+(float)(x-lastX)*0.35F));
            pitch=Math.max(-90F,Math.min(90F,pitch+(float)(lastY-y)*0.35F));
            sendAim();
        }
        lastX=x;lastY=y;
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        tracking=true;lastX=x;lastY=y;
        return super.mouseClicked(x,y,button);
    }
    @Override public boolean keyPressed(int key,int scan,int modifiers){
        if(key==256){sendAim();onClose();return true;}
        return super.keyPressed(key,scan,modifiers);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        g.fill(0,0,width,height,0xFF080D14);
        g.drawCenteredString(font,"CAMERA ALIGNMENT",width/2,20,0xFFFFFFFF);
        g.drawCenteredString(font,"Move your mouse to aim. Horizontal and vertical limits: ±90°",width/2,40,0xFFD4DCE8);
        g.drawCenteredString(font,String.format(java.util.Locale.ROOT,"Yaw %.1f°   Pitch %.1f°   Zoom %.2fx",yaw,pitch,zoom),width/2,60,0xFF8FCFFF);
        g.drawCenteredString(font,"Click to begin tracking • Press ESC to save alignment",width/2,height-66,0xFFFFFFFF);
        super.render(g,mx,my,partial);
    }
    @Override public boolean isPauseScreen(){return false;}
}
