package com.ccsurveillance;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class ReceiverBlockEntity extends BlockEntity {
    private String cameraId="";
    private boolean cameraOnline;
    public ReceiverBlockEntity(BlockPos pos,BlockState state){super(ModBlockEntities.MONITOR.get(),pos,state);}
    public static void serverTick(Level level,BlockPos pos,BlockState state,ReceiverBlockEntity monitor){
        if(!(level instanceof ServerLevel server))return;
        boolean online=!monitor.cameraId.isEmpty()&&CameraNetwork.find(server,monitor.cameraId)!=null;
        if(online!=monitor.cameraOnline){monitor.cameraOnline=online;monitor.setChanged();level.sendBlockUpdated(pos,state,state,3);}
    }
    /**
     * Link every tile in a valid connected monitor wall to the same camera.
     * Each tile still stores the ID, so the link survives chunk saves/reloads.
     */
    public boolean setCameraId(String id){
        if(id==null||id.length()>32||(!id.isEmpty()&&!CameraBlockEntity.VALID_ID.matcher(id).matches()))return false;
        if(level==null||level.isClientSide){
            setCameraIdLocal(id);
            return true;
        }
        java.util.Set<BlockPos> wall=MonitorLayout.getConnectedWall(level,worldPosition);
        if(wall.isEmpty())wall=java.util.Collections.singleton(worldPosition);
        for(BlockPos pos:wall){
            if(level.getBlockEntity(pos) instanceof ReceiverBlockEntity tile)tile.setCameraIdLocal(id);
        }
        return true;
    }
    private void setCameraIdLocal(String id){
        cameraId=id;
        cameraOnline=level instanceof ServerLevel server&&!id.isEmpty()&&CameraNetwork.find(server,id)!=null;
        setChanged();
        sync();
    }
    private void sync(){if(level!=null)level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),3);}
    public String getCameraId(){return cameraId;}
    public String getLinkedCameraCode(){return cameraId.isEmpty()?"NOT SET":cameraId;}
    public boolean isCameraOnline(){return cameraOnline;}
        @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider registries){super.saveAdditional(tag,registries);tag.putString("CameraId",cameraId);}
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider registries){super.loadAdditional(tag,registries);cameraId=tag.getString("CameraId");cameraOnline=false;}
}
