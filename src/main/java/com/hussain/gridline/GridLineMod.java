package com.hussain.gridline;

import com.hussain.gridline.client.GeneratorScreen;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod("rocket_mod")
public class GridLineMod {
    public static final String MOD_ID = "rocket_mod";

    public GridLineMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.register(bus);
        ModMenus.register(bus);
        ModSounds.register(bus);
        bus.addListener(this::onClientSetup);
    }

    private void onClientSetup(final FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(ModMenus.GENERATOR_MENU.get(), GeneratorScreen::new));
    }
}
