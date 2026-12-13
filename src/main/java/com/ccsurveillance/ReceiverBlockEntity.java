package com.ccsurveillance;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;

import java.util.UUID;

public final class ReceiverBlockEntity extends BlockEntity {
    public static final double LINK_RANGE = 128.0D;
    private UUID linkedCamera;
    private boolean cameraOnline;

    public ReceiverBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RECEIVER.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ReceiverBlockEntity receiver) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        boolean online = receiver.linkedCamera != null
                && CameraNetwork.find(serverLevel, receiver.linkedCamera) != null;
        if (online != receiver.cameraOnline) {
            receiver.cameraOnline = online;
            receiver.setChanged();
            level.sendBlockUpdated(pos, state, state, 3);
        }
    }

    public boolean connectNearest() {
        if (!(level instanceof ServerLevel serverLevel)) return false;
        CameraBlockEntity camera = CameraNetwork.findNearest(serverLevel, worldPosition, LINK_RANGE);
        if (camera == null) return false;
        linkedCamera = camera.getCameraId();
        cameraOnline = true;
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        return true;
    }

    public void disconnect() {
        linkedCamera = null;
        cameraOnline = false;
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    public UUID getLinkedCamera() {
        return linkedCamera;
    }

    public String getLinkedCameraCode() {
        return linkedCamera == null ? "NONE" : linkedCamera.toString().substring(0, 8).toUpperCase();
    }

    public boolean isCameraOnline() {
        return cameraOnline;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (linkedCamera != null) tag.putUUID("LinkedCamera", linkedCamera);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        linkedCamera = tag.hasUUID("LinkedCamera") ? tag.getUUID("LinkedCamera") : null;
        cameraOnline = false;
    }
}
