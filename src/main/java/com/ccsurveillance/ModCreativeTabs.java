package com.ccsurveillance;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    private ModCreativeTabs() {}

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CCSurveillance.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN =
            CREATIVE_MODE_TABS.register("main", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.ccsurveillance"))
                    .icon(() -> new ItemStack(ModBlocks.CAMERA_ITEM.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModBlocks.CAMERA_ITEM.get());
                        output.accept(ModBlocks.MONITOR_ITEM.get());
                    })
                    .build());
}
