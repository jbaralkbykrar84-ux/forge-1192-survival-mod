package com.hussain.gridline;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod("rocket_mod")
public class GridLineMod {
    public static final String MOD_ID = "rocket_mod";

    public GridLineMod() {
        ModBlocks.register(FMLJavaModLoadingContext.get().getModEventBus());
    }
}
