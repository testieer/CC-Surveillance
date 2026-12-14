package com.ccsurveillance;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;

@Mod(CCSurveillance.MOD_ID)
public final class CCSurveillance {
    public static final String MOD_ID = "ccsurveillance";
    public CCSurveillance(IEventBus modBus, ModContainer modContainer) {
        ModBlocks.BLOCKS.register(modBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modBus);
        ModBlocks.ITEMS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        modBus.addListener(SurveillanceNetwork::register);
    }
}
