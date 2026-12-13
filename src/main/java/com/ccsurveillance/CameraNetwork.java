package com.ccsurveillance;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Server-side wireless directory. Only loaded, broadcasting cameras are discoverable.
 * The directory is deliberately independent of CC:Tweaked.
 */
public final class CameraNetwork {
    private static final Map<ServerLevel, Map<UUID, CameraBlockEntity>> CAMERAS = new WeakHashMap<>();

    private CameraNetwork() {}

    static synchronized void register(CameraBlockEntity camera) {
        if (!(camera.getLevel() instanceof ServerLevel level) || camera.isRemoved()) return;
        CAMERAS.computeIfAbsent(level, ignored -> new HashMap<>()).put(camera.getCameraId(), camera);
    }

    static synchronized void unregister(CameraBlockEntity camera) {
        if (!(camera.getLevel() instanceof ServerLevel level)) return;
        Map<UUID, CameraBlockEntity> cameras = CAMERAS.get(level);
        if (cameras != null) {
            cameras.remove(camera.getCameraId(), camera);
            if (cameras.isEmpty()) CAMERAS.remove(level);
        }
    }

    public static synchronized CameraBlockEntity find(ServerLevel level, UUID id) {
        Map<UUID, CameraBlockEntity> cameras = CAMERAS.get(level);
        CameraBlockEntity camera = cameras == null ? null : cameras.get(id);
        if (camera == null || camera.isRemoved() || !camera.isBroadcasting()) return null;
        return camera;
    }

    public static synchronized CameraBlockEntity findNearest(ServerLevel level, BlockPos origin, double range) {
        Map<UUID, CameraBlockEntity> cameras = CAMERAS.get(level);
        if (cameras == null) return null;
        Vec3 center = Vec3.atCenterOf(origin);
        double bestDistance = range * range;
        CameraBlockEntity best = null;
        for (CameraBlockEntity camera : cameras.values()) {
            if (camera.isRemoved() || !camera.isBroadcasting() || camera.getLevel() != level) continue;
            double distance = camera.getBlockPos().distToCenterSqr(center);
            if (distance <= bestDistance) {
                bestDistance = distance;
                best = camera;
            }
        }
        return best;
    }
}
