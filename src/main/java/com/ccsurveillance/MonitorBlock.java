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
 @Override public BlockState getStateForPlacement(BlockPlaceContext context){return defaultBlockState().setValue(FACING,context.getHorizontalDirection().getOpposite());}
 @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new ReceiverBlockEntity(pos,state);}
 @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){return createTickerHelper(type,ModBlockEntities.MONITOR.get(),ReceiverBlockEntity::serverTick);}
 @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
  if(level.isClientSide&&level.getBlockEntity(pos) instanceof ReceiverBlockEntity monitor)
   ClientScreens.openMonitor(pos,monitor.getLinkedCameraCode(),monitor.isCameraOnline());
  return InteractionResult.sidedSuccess(level.isClientSide);
 }
 // Placement is intentionally never rejected. Invalid wall shapes remain as individual monitors.
 @Override public RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
}
