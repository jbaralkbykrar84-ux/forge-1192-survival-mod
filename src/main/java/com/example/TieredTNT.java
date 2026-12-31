package com.example.tieredtnt;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Material;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

@Mod(TieredTNT.MODID)
public class TieredTNT {
    public static final String MODID = "tieredtnt";
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);

    public static final String[] NAMES = {"tiny_tnt", "weak_tnt", "light_tnt", "normal_plus_tnt", "strong_tnt", "mega_tnt", "giga_tnt", "nuclear_tnt", "planet_tnt", "cosmic_tnt"};
    public static final float[] RADII = {1.5F, 2.5F, 3.5F, 4.5F, 6.0F, 8.0F, 11.0F, 15.0F, 20.0F, 28.0F};
    @SuppressWarnings("unchecked")
    public static final RegistryObject<EntityType<TieredPrimedTnt>> PRIMED_TNT = ENTITIES.register("primed_tnt",
            () -> EntityType.Builder.<TieredPrimedTnt>of(TieredPrimedTnt::new, MobCategory.MISC)
                    .sized(0.98F, 0.98F).clientTrackingRange(10).updateInterval(10).build("tieredtnt:primed_tnt"));

    public static final RegistryObject<Block>[] TNT_BLOCKS = new RegistryObject[NAMES.length];
    public static final RegistryObject<Item>[] TNT_ITEMS = new RegistryObject[NAMES.length];

    static {
        for (int i = 0; i < NAMES.length; i++) {
            final int tier = i;
            TNT_BLOCKS[i] = BLOCKS.register(NAMES[i], () -> new TieredTntBlock(
                    BlockBehaviour.Properties.of(Material.EXPLOSIVE).instabreak().sound(SoundType.GRASS), RADII[tier]));
            TNT_ITEMS[i] = ITEMS.register(NAMES[i], () -> new BlockItem(TNT_BLOCKS[tier].get(), new Item.Properties().tab(net.minecraft.world.item.CreativeModeTab.TAB_REDSTONE)));
        }
    }

    public TieredTNT() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
            }

    }
