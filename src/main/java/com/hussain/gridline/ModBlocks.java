package com.hussain.gridline;

import com.hussain.gridline.blockentity.GeneratorBlockEntity;
import com.hussain.gridline.item.WireSpoolItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Material;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class ModBlocks {
    public static final CreativeModeTab GRIDLINE_TAB = new CreativeModeTab("gridline_tab") {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(GENERATOR.get());
        }
    };

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, GridLineMod.MOD_ID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, GridLineMod.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, GridLineMod.MOD_ID);

    public static final RegistryObject<Block> GENERATOR = registerBlock("generator",
            () -> new GeneratorBlock(BlockBehaviour.Properties.of(Material.METAL)
                    .strength(3.5f).sound(SoundType.METAL)));

    public static final RegistryObject<Block> UTILITY_POLE = registerBlock("utility_pole",
            () -> new PoleBlock(BlockBehaviour.Properties.of(Material.WOOD)
                    .strength(2.0f).sound(SoundType.WOOD)));

    public static final RegistryObject<Block> STREET_LAMP = registerBlock("street_lamp",
            () -> new StreetLampBlock(BlockBehaviour.Properties.of(Material.GLASS)
                    .strength(1.5f).sound(SoundType.LANTERN)
                    .lightLevel(state -> state.getValue(StreetLampBlock.LIT) ? 15 : 0)));

    public static final RegistryObject<Item> WIRE_SPOOL = ITEMS.register("wire_spool",
            () -> new WireSpoolItem(new Item.Properties().tab(GRIDLINE_TAB).stacksTo(1)));

    public static final RegistryObject<BlockEntityType<GeneratorBlockEntity>> GENERATOR_BE =
            BLOCK_ENTITIES.register("generator",
                    () -> BlockEntityType.Builder.of(GeneratorBlockEntity::new, GENERATOR.get()).build(null));

    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block) {
        RegistryObject<T> reg = BLOCKS.register(name, block);
        ITEMS.register(name, () -> new BlockItem(reg.get(), new Item.Properties().tab(GRIDLINE_TAB)));
        return reg;
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
    }
}
