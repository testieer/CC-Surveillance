package com.ccsurveillance;

import net.minecraft.server.level.ServerLevel;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/** Server-side wireless directory keyed by the user-editable camera address. */
public final class CameraNetwork {
    private static final Map<ServerLevel, Map<String, CameraBlockEntity>> CAMERAS = new WeakHashMap<>();
    private CameraNetwork() {}

    static synchronized void register(CameraBlockEntity camera) {
        if (!(camera.getLevel() instanceof ServerLevel level) || camera.isRemoved()) return;
        CAMERAS.computeIfAbsent(level, ignored -> new HashMap<>()).put(camera.getCameraId(), camera);
    }

    static synchronized void unregister(CameraBlockEntity camera) {
        if (!(camera.getLevel() instanceof ServerLevel level)) return;
        Map<String, CameraBlockEntity> cameras = CAMERAS.get(level);
        if (cameras != null) {
            cameras.remove(camera.getCameraId(), camera);
            if (cameras.isEmpty()) CAMERAS.remove(level);
        }
    }

    public static synchronized CameraBlockEntity find(ServerLevel level, String id) {
        Map<String, CameraBlockEntity> cameras = CAMERAS.get(level);
        CameraBlockEntity camera = cameras == null ? null : cameras.get(id);
        return camera == null || camera.isRemoved() || !camera.isBroadcasting() ? null : camera;
    }
}
