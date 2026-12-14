package com.ccsurveillance;

import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class SurveillanceNetwork {
    private SurveillanceNetwork() {}
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(SurveillanceActionPayload.TYPE, SurveillanceActionPayload.STREAM_CODEC,
                (payload, context) -> {
                    var player = context.player();
                    if (player == null || player.level().isClientSide || player.distanceToSqr(
                            payload.pos().getX() + 0.5, payload.pos().getY() + 0.5, payload.pos().getZ() + 0.5) > 64.0) return;
                    var level = player.level();
                    var entity = level.getBlockEntity(payload.pos());
                    switch (payload.action()) {
                        case 0 -> { if (entity instanceof CameraBlockEntity camera) camera.setCameraId(payload.text()); }
                        case 1 -> { if (entity instanceof CameraBlockEntity camera) camera.toggleBroadcasting(); }
                        case 2 -> { if (entity instanceof ReceiverBlockEntity monitor) monitor.setCameraId(payload.text()); }
                        case 3 -> { if (entity instanceof ReceiverBlockEntity monitor) monitor.setZoom(payload.value()); }
                        default -> { }
                    }
                });
    }
    public static void send(SurveillanceActionPayload payload) {
        PacketDistributor.sendToServer(payload);
    }
}
