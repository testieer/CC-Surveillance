package com.ccsurveillance;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

public final class CameraBlockEntity extends BlockEntity {
    private UUID cameraId = UUID.randomUUID();
    private boolean broadcasting = true;

    public CameraBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CAMERA.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CameraBlockEntity camera) {
        if (level.getGameTime() % 20L == 0L) CameraNetwork.register(camera);
    }

    public UUID getCameraId() {
        return cameraId;
    }

    public String getCameraCode() {
        return cameraId.toString().substring(0, 8).toUpperCase();
    }

    public boolean isBroadcasting() {
        return broadcasting;
    }

    public void toggleBroadcasting() {
        broadcasting = !broadcasting;
        setChanged();
        if (level != null && !level.isClientSide) {
            if (broadcasting) CameraNetwork.register(this);
            else CameraNetwork.unregister(this);
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putUUID("CameraId", cameraId);
        tag.putBoolean("Broadcasting", broadcasting);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.hasUUID("CameraId")) cameraId = tag.getUUID("CameraId");
        broadcasting = !tag.contains("Broadcasting") || tag.getBoolean("Broadcasting");
    }

    @Override
    public void setRemoved() {
        CameraNetwork.unregister(this);
        super.setRemoved();
    }
}
