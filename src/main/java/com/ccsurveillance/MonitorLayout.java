package com.ccsurveillance;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

/** Validates a connected, completely filled monitor rectangle. */
public final class MonitorLayout {
    private static final int MAX_SIDE = 10;
    private MonitorLayout() {}

    public static boolean isValidAfterPlacement(Level level, BlockPos placed) {
        Set<BlockPos> connected = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(placed);
        connected.add(placed);

        while (!queue.isEmpty()) {
            BlockPos current = queue.removeFirst();
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos next = current.relative(direction);
                if (!connected.contains(next) && isMonitor(level.getBlockState(next))) {
                    connected.add(next);
                    if (connected.size() > MAX_SIDE * MAX_SIDE) return false;
                    queue.addLast(next);
                }
            }
        }

        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
        int minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE;
        int y = placed.getY();
        for (BlockPos pos : connected) {
            if (pos.getY() != y) return false;
            minX = Math.min(minX, pos.getX()); maxX = Math.max(maxX, pos.getX());
            minZ = Math.min(minZ, pos.getZ()); maxZ = Math.max(maxZ, pos.getZ());
        }
        int width = maxX - minX + 1;
        int height = maxZ - minZ + 1;
        if (width > MAX_SIDE || height > MAX_SIDE || Math.abs(width - height) > 4) return false;
        if (connected.size() != width * height) return false;

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                if (!isMonitor(level.getBlockState(new BlockPos(x, y, z)))) return false;
            }
        }
        return true;
    }

    private static boolean isMonitor(BlockState state) {
        return state.is(ModBlocks.MONITOR.get());
    }
}
