package com.ccsurveillance;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
public final class SurveillanceNetwork {
 private SurveillanceNetwork(){}
 public static void register(RegisterPayloadHandlersEvent event){PayloadRegistrar r=event.registrar("1");r.playToServer(SurveillanceActionPayload.TYPE,SurveillanceActionPayload.STREAM_CODEC,(p,ctx)->{
  var player=ctx.player();if(player==null||player.level().isClientSide||player.distanceToSqr(p.pos().getX()+.5,p.pos().getY()+.5,p.pos().getZ()+.5)>64)return;
  var level=player.level();var be=level.getBlockEntity(p.pos());
  switch(p.action()){
   case 0->{if(be instanceof CameraBlockEntity c)c.setCameraId(p.text());}
   case 1->{if(be instanceof CameraBlockEntity c)c.toggleBroadcasting();}
   case 2->{if(be instanceof ReceiverBlockEntity m)m.setCameraId(p.text());}
   case 8->{if(be instanceof ReceiverBlockEntity&&level instanceof ServerLevel server)MonitorLayout.rotateWall(server,p.pos());}
   case 6,7->{if(be instanceof ReceiverBlockEntity m&&level instanceof ServerLevel server){CameraBlockEntity c=CameraNetwork.find(server,m.getCameraId());if(c!=null){if(p.action()==6){float pitch;try{pitch=Float.parseFloat(p.text());}catch(NumberFormatException ex){return;}c.setAim(p.value(),pitch);}else c.setZoom(p.value());}}}
   default->{}
  }
 });}
 public static void send(SurveillanceActionPayload p){PacketDistributor.sendToServer(p);}
}
