package com.ccsurveillance;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

public final class ModBlocks {
    private ModBlocks() {}

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CCSurveillance.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CCSurveillance.MOD_ID);

    public static final DeferredBlock<CameraBlock> CAMERA = BLOCKS.register("camera",
            () -> new CameraBlock(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ)
                    .strength(2.0F).noOcclusion()));
    public static final DeferredItem<BlockItem> CAMERA_ITEM = ITEMS.register("camera",
            () -> new BlockItem(CAMERA.get(), new Item.Properties()));

    public static final DeferredBlock<ReceiverBlock> RECEIVER = BLOCKS.register("receiver",
            () -> new ReceiverBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .strength(2.0F).noOcclusion()));
    public static final DeferredItem<BlockItem> RECEIVER_ITEM = ITEMS.register("receiver",
            () -> new BlockItem(RECEIVER.get(), new Item.Properties()));
}
