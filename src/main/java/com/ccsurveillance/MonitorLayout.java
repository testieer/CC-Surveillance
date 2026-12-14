package com.ccsurveillance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public final class MonitorLayout {
 private static final int MAX_SIDE=10;
 private MonitorLayout(){}
 /**
  * Returns the whole adjacent, same-facing component only when it forms a valid
  * filled rectangle. If it is irregular, too large, or mixed-facing, the placed
  * monitor is treated as a standalone display; no blocks are removed.
  */
 public static Set<BlockPos> getConnectedWall(Level level,BlockPos origin){
  BlockState originState=level.getBlockState(origin);
  if(!(originState.getBlock() instanceof MonitorBlock))return Collections.emptySet();
  Direction facing=originState.getValue(MonitorBlock.FACING);
  Direction across=(facing.getAxis()==Direction.Axis.Z)?Direction.EAST:Direction.SOUTH;
  Set<BlockPos> found=new HashSet<>();
  ArrayDeque<BlockPos> queue=new ArrayDeque<>();
  found.add(origin);queue.add(origin);
  while(!queue.isEmpty()){
   BlockPos p=queue.removeFirst();
   for(Direction dir:new Direction[]{across,across.getOpposite(),Direction.UP,Direction.DOWN}){
    BlockPos n=p.relative(dir);BlockState s=level.getBlockState(n);
    if(s.getBlock() instanceof MonitorBlock&&s.getValue(MonitorBlock.FACING)==facing&&!found.contains(n)){
     found.add(n);
     if(found.size()>MAX_SIDE*MAX_SIDE)return Collections.singleton(origin);
     queue.addLast(n);
    }
   }
  }
  int minAcross=Integer.MAX_VALUE,maxAcross=Integer.MIN_VALUE,minY=Integer.MAX_VALUE,maxY=Integer.MIN_VALUE;
  for(BlockPos p:found){int a=(across.getAxis()==Direction.Axis.X)?p.getX():p.getZ();minAcross=Math.min(minAcross,a);maxAcross=Math.max(maxAcross,a);minY=Math.min(minY,p.getY());maxY=Math.max(maxY,p.getY());}
  int w=maxAcross-minAcross+1,h=maxY-minY+1;
  if(w>MAX_SIDE||h>MAX_SIDE||Math.abs(w-h)>4||found.size()!=w*h)return Collections.singleton(origin);
  for(int a=minAcross;a<=maxAcross;a++)for(int y=minY;y<=maxY;y++){
   BlockPos p=(across.getAxis()==Direction.Axis.X)?new BlockPos(a,y,origin.getZ()):new BlockPos(origin.getX(),y,a);
   BlockState s=level.getBlockState(p);
   if(!(s.getBlock() instanceof MonitorBlock)||s.getValue(MonitorBlock.FACING)!=facing)return Collections.singleton(origin);
  }
  return Collections.unmodifiableSet(found);
 }
 public static boolean isValidAfterPlacement(Level level,BlockPos placed){
  Set<BlockPos> wall=getConnectedWall(level,placed);
  return wall.size()>1 || (level.getBlockState(placed).getBlock() instanceof MonitorBlock);
 }
}
