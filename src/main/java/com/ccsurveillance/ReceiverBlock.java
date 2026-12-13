package com.ccsurveillance;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class ReceiverBlock extends BaseEntityBlock {
    public static final MapCodec<ReceiverBlock> CODEC = simpleCodec(ReceiverBlock::new);

    public ReceiverBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<ReceiverBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ReceiverBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                Player player, BlockHitResult hit) {
        BlockEntity entity = level.getBlockEntity(pos);
        if (!(entity instanceof ReceiverBlockEntity receiver)) return InteractionResult.PASS;
        if (!level.isClientSide) {
            if (player.isShiftKeyDown()) {
                receiver.disconnect();
                player.displayClientMessage(Component.literal("Receiver disconnected."), true);
            } else if (receiver.connectNearest()) {
                player.displayClientMessage(Component.literal("Receiver linked to camera "
                        + receiver.getLinkedCameraCode() + "."), true);
            } else {
                player.displayClientMessage(Component.literal("No broadcasting camera found within "
                        + (int) ReceiverBlockEntity.LINK_RANGE + " blocks."), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
}
