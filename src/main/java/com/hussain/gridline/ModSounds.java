package com.hussain.gridline;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, GridLineMod.MOD_ID);

    public static final RegistryObject<SoundEvent> GENERATOR_START =
            SOUNDS.register("generator_start", () -> new SoundEvent(new ResourceLocation(GridLineMod.MOD_ID, "generator_start")));

    public static void register(IEventBus bus) {
        SOUNDS.register(bus);
    }
}
