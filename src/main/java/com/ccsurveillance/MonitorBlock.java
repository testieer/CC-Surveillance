package com.ccsurveillance;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;

public final class MonitorBlock extends BaseEntityBlock {
 public static final MapCodec<MonitorBlock> CODEC=simpleCodec(MonitorBlock::new);
 public static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;
 public MonitorBlock(Properties properties){super(properties);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH));}
 @Override public MapCodec<MonitorBlock> codec(){return CODEC;}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block,BlockState> builder){builder.add(FACING);}

 /**
  * When a monitor is placed beside an existing monitor wall, inherit that
  * wall's facing so the new block snaps into the same display plane.
  * Depth-adjacent monitors are ignored; only side-by-side or vertical neighbors
  * can determine the wall orientation.
  */
 @Override public BlockState getStateForPlacement(BlockPlaceContext context){
  Level level=context.getLevel();
  BlockPos target=context.getClickedPos();
  for(Direction side:Direction.values()){
   BlockState neighbor=level.getBlockState(target.relative(side));
   if(!(neighbor.getBlock() instanceof MonitorBlock))continue;
   Direction neighborFacing=neighbor.getValue(FACING);
   if(side.getAxis()!=neighborFacing.getAxis()){
    return defaultBlockState().setValue(FACING,neighborFacing);
   }
  }
  return defaultBlockState().setValue(FACING,context.getHorizontalDirection().getOpposite());
 }

 @Override public void setPlacedBy(Level level,BlockPos pos,BlockState state,net.minecraft.world.entity.LivingEntity placer,net.minecraft.world.item.ItemStack stack){
  super.setPlacedBy(level,pos,state,placer,stack);
  if(level.isClientSide||!(level.getBlockEntity(pos) instanceof ReceiverBlockEntity placed))return;
  Direction facing=state.getValue(FACING);
  // A newly placed tile joins the camera link of the first compatible tile
  // already in the same display plane. Depth-adjacent monitors are excluded.
  for(Direction side:Direction.values()){
   if(side.getAxis()==facing.getAxis())continue;
   BlockPos neighborPos=pos.relative(side);
   BlockState neighborState=level.getBlockState(neighborPos);
   if(!(neighborState.getBlock() instanceof MonitorBlock)||neighborState.getValue(FACING)!=facing)continue;
   if(level.getBlockEntity(neighborPos) instanceof ReceiverBlockEntity neighbor){
    String linkedId=neighbor.getCameraId();
    if(!linkedId.isEmpty()){
     placed.setCameraId(linkedId);
     break;
    }
   }
  }
 }
 @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new ReceiverBlockEntity(pos,state);}
 @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){return createTickerHelper(type,ModBlockEntities.MONITOR.get(),ReceiverBlockEntity::serverTick);}
 @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
  if(level.isClientSide&&level.getBlockEntity(pos) instanceof ReceiverBlockEntity monitor)
   ClientScreens.openMonitor(pos,monitor.getLinkedCameraCode(),monitor.isCameraOnline());
  return InteractionResult.sidedSuccess(level.isClientSide);
 }
 // Invalid wall shapes remain as individual monitors; no blocks are removed.
 @Override public RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
}
