package com.ccsurveillance;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;
import java.util.regex.Pattern;

public final class CameraBlockEntity extends BlockEntity {
    public static final Pattern VALID_ID = Pattern.compile("[A-Za-z0-9_:-]{1,32}");
    private String cameraId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    private boolean broadcasting = true;
    private float yaw;
    private float pitch;

    public CameraBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CAMERA.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CameraBlockEntity camera) {
        if (level.getGameTime() % 20L == 0L && camera.broadcasting) CameraNetwork.register(camera);
    }

    public String getCameraId() { return cameraId; }
    public String getCameraCode() { return cameraId; }
    public boolean isBroadcasting() { return broadcasting; }
    public float getYaw() { return yaw; }
    public float getPitch() { return pitch; }

    public boolean setCameraId(String value) {
        if (value == null || !VALID_ID.matcher(value).matches()) return false;
        CameraNetwork.unregister(this);
        cameraId = value;
        setChanged();
        if (broadcasting) CameraNetwork.register(this);
        sync();
        return true;
    }

    /** Aim offsets are relative to the block's placement facing; both axes are limited to +/-90 degrees. */
    public void setAim(float newYaw, float newPitch) {
        yaw = Math.max(-90.0F, Math.min(90.0F, newYaw));
        pitch = Math.max(-90.0F, Math.min(90.0F, newPitch));
        setChanged();
        sync();
    }

    public void toggleBroadcasting() {
        broadcasting = !broadcasting;
        setChanged();
        if (level != null && !level.isClientSide) {
            if (broadcasting) CameraNetwork.register(this);
            else CameraNetwork.unregister(this);
            sync();
        }
    }

    private void sync() {
        if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("CameraId", cameraId);
        tag.putBoolean("Broadcasting", broadcasting);
        tag.putFloat("CameraYaw", yaw);
        tag.putFloat("CameraPitch", pitch);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("CameraId")) cameraId = tag.getString("CameraId");
        broadcasting = !tag.contains("Broadcasting") || tag.getBoolean("Broadcasting");
        yaw = tag.getFloat("CameraYaw");
        pitch = tag.getFloat("CameraPitch");
    }

    @Override
    public void setRemoved() {
        CameraNetwork.unregister(this);
        super.setRemoved();
    }
}
