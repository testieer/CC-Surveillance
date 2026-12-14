package com.ccsurveillance;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

public final class ClientScreens {
    private ClientScreens() {}
    public static void openCamera(BlockPos pos, String id, boolean broadcasting) {
        Minecraft.getInstance().setScreen(new CameraScreen(pos, id, broadcasting));
    }
    public static void openMonitor(BlockPos pos, String id, float zoom, boolean online) {
        Minecraft.getInstance().setScreen(new MonitorScreen(pos, id, zoom, online));
    }
}
