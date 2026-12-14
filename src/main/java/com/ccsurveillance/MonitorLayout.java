package com.ccsurveillance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
public final class MonitorLayout {
 private static final int MAX_SIDE=10;
 private MonitorLayout(){}
 public static void rotateWall(Level level,BlockPos origin){
  BlockState start=level.getBlockState(origin);if(!(start.getBlock() instanceof MonitorBlock))return;
  Direction facing=start.getValue(MonitorBlock.FACING),across=(facing.getAxis()==Direction.Axis.Z)?Direction.EAST:Direction.SOUTH;
  Set<BlockPos> found=new HashSet<>();ArrayDeque<BlockPos> queue=new ArrayDeque<>();found.add(origin);queue.add(origin);
  while(!queue.isEmpty()){BlockPos p=queue.removeFirst();for(Direction d:new Direction[]{across,across.getOpposite(),Direction.UP,Direction.DOWN}){BlockPos n=p.relative(d);BlockState s=level.getBlockState(n);if(s.getBlock() instanceof MonitorBlock&&s.getValue(MonitorBlock.FACING)==facing&&found.add(n))queue.addLast(n);}}
  Direction next=facing.getClockWise();for(BlockPos p:found){BlockState s=level.getBlockState(p);level.setBlock(p,s.setValue(MonitorBlock.FACING,next),3);}
 }
 public static boolean isValidAfterPlacement(Level level,BlockPos placed){
  BlockState origin=level.getBlockState(placed);
  if(!(origin.getBlock() instanceof MonitorBlock))return false;
  Direction facing=origin.getValue(MonitorBlock.FACING);
  Direction across=(facing.getAxis()==Direction.Axis.Z)?Direction.EAST:Direction.SOUTH;
  Set<BlockPos> found=new HashSet<>();ArrayDeque<BlockPos> queue=new ArrayDeque<>();found.add(placed);queue.add(placed);
  while(!queue.isEmpty()){
   BlockPos p=queue.removeFirst();
   for(Direction dir:new Direction[]{across,across.getOpposite(),Direction.UP,Direction.DOWN}){
    BlockPos n=p.relative(dir);BlockState s=level.getBlockState(n);
    if(s.getBlock() instanceof MonitorBlock&&s.getValue(MonitorBlock.FACING)==facing&&!found.contains(n)){
     found.add(n);if(found.size()>100)return false;queue.addLast(n);
    }
   }
  }
  int minAcross=Integer.MAX_VALUE,maxAcross=Integer.MIN_VALUE,minY=Integer.MAX_VALUE,maxY=Integer.MIN_VALUE;
  for(BlockPos p:found){int a=(across.getAxis()==Direction.Axis.X)?p.getX():p.getZ();minAcross=Math.min(minAcross,a);maxAcross=Math.max(maxAcross,a);minY=Math.min(minY,p.getY());maxY=Math.max(maxY,p.getY());}
  int w=maxAcross-minAcross+1,h=maxY-minY+1;
  if(w>MAX_SIDE||h>MAX_SIDE||Math.abs(w-h)>4||found.size()!=w*h)return false;
  for(int a=minAcross;a<=maxAcross;a++)for(int y=minY;y<=maxY;y++){
   BlockPos p=(across.getAxis()==Direction.Axis.X)?new BlockPos(a,y,placed.getZ()):new BlockPos(placed.getX(),y,a);
   BlockState s=level.getBlockState(p);
   if(!(s.getBlock() instanceof MonitorBlock)||s.getValue(MonitorBlock.FACING)!=facing)return false;
  }
  return true;
 }
}
