package com.ccsurveillance;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class ReceiverBlockEntity extends BlockEntity {
    private String cameraId = "";
    private boolean cameraOnline;
    private float zoom = 1.0F;

    public ReceiverBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MONITOR.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ReceiverBlockEntity monitor) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        boolean online = !monitor.cameraId.isEmpty() && CameraNetwork.find(serverLevel, monitor.cameraId) != null;
        if (online != monitor.cameraOnline) {
            monitor.cameraOnline = online;
            monitor.setChanged();
            level.sendBlockUpdated(pos, state, state, 3);
        }
    }

    public boolean setCameraId(String id) {
        if (id == null || id.length() > 32 || (!id.isEmpty() && !CameraBlockEntity.VALID_ID.matcher(id).matches())) return false;
        cameraId = id;
        cameraOnline = level instanceof ServerLevel server && CameraNetwork.find(server, id) != null;
        setChanged();
        sync();
        return true;
    }

    public boolean setZoom(float value) {
        if (!Float.isFinite(value)) return false;
        zoom = Math.max(1.0F, Math.min(3.0F, value));
        setChanged();
        sync();
        return true;
    }

    private void sync() {
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    public String getCameraId() { return cameraId; }
    public String getLinkedCameraCode() { return cameraId.isEmpty() ? "NOT SET" : cameraId; }
    public boolean isCameraOnline() { return cameraOnline; }
    public float getZoom() { return zoom; }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("CameraId", cameraId);
        tag.putFloat("Zoom", zoom);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        cameraId = tag.getString("CameraId");
        zoom = tag.contains("Zoom") ? Math.max(1.0F, Math.min(3.0F, tag.getFloat("Zoom"))) : 1.0F;
        cameraOnline = false;
    }
}
