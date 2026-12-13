package com.ccsurveillance;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    private ModBlockEntities() {}
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CCSurveillance.MOD_ID);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CameraBlockEntity>> CAMERA =
            BLOCK_ENTITIES.register("camera", () ->
                    BlockEntityType.Builder.of(CameraBlockEntity::new, ModBlocks.CAMERA.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ReceiverBlockEntity>> MONITOR =
            BLOCK_ENTITIES.register("monitor", () ->
                    BlockEntityType.Builder.of(ReceiverBlockEntity::new, ModBlocks.MONITOR.get()).build(null));
}
