package com.ccsurveillance;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

/** Validates a filled rectangular monitor wall on the north-facing display plane (X/Y). */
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
            for (Direction direction : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.UP, Direction.DOWN}) {
                BlockPos next = current.relative(direction);
                if (!connected.contains(next) && isMonitor(level.getBlockState(next))) {
                    connected.add(next);
                    if (connected.size() > MAX_SIDE * MAX_SIDE) return false;
                    queue.addLast(next);
                }
            }
        }

        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
        int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;
        int minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE;
        int maxZSeen = Integer.MIN_VALUE, minZSeen = Integer.MAX_VALUE;
        for (BlockPos p : connected) {
            minX = Math.min(minX, p.getX()); maxX = Math.max(maxX, p.getX());
            minY = Math.min(minY, p.getY()); maxY = Math.max(maxY, p.getY());
            minZ = Math.min(minZ, p.getZ()); maxZSeen = Math.max(maxZSeen, p.getZ());
        }
        // A monitor wall is a single flat plane. The model's screen faces north.
        if (maxZSeen != minZ) return false;
        int width = maxX - minX + 1, height = maxY - minY + 1;
        if (width > MAX_SIDE || height > MAX_SIDE || Math.abs(width - height) > 4) return false;
        if (connected.size() != width * height) return false;
        for (int x=minX; x<=maxX; x++) for (int y=minY; y<=maxY; y++)
            if (!isMonitor(level.getBlockState(new BlockPos(x,y,minZ)))) return false;
        return true;
    }

    private static boolean isMonitor(BlockState state) { return state.is(ModBlocks.MONITOR.get()); }
}
