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
        public ItemStack makeIcon() { return new ItemStack(GENERATOR.get()); }
    };

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, GridLineMod.MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, GridLineMod.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, GridLineMod.MOD_ID);

    // 4 Generators
    public static final RegistryObject<Block> GENERATOR = regBlock("generator", () -> new GeneratorBlock(metalProps(), 20));
    public static final RegistryObject<Block> DIESEL_GENERATOR = regBlock("diesel_generator", () -> new GeneratorBlock(metalProps(), 60));
    public static final RegistryObject<Block> SOLAR_PANEL = regBlock("solar_panel", () -> new Block(metalProps()));
    public static final RegistryObject<Block> WIND_TURBINE = regBlock("wind_turbine", () -> new Block(metalProps()));

    // 5 Grid & Control
    public static final RegistryObject<Block> UTILITY_POLE = regBlock("utility_pole", () -> new PoleBlock(woodProps()));
    public static final RegistryObject<Block> TRANSFORMER = regBlock("transformer", () -> new Block(metalProps()));
    public static final RegistryObject<Block> BREAKER_BOX = regBlock("breaker_box", () -> new BreakerBlock(metalProps()));
    public static final RegistryObject<Block> BATTERY_BANK = regBlock("battery_bank", () -> new Block(metalProps()));
    public static final RegistryObject<Block> JUNCTION_BOX = regBlock("junction_box", () -> new Block(metalProps()));

    // 5 Street & Appliances
    public static final RegistryObject<Block> STREET_LAMP = regBlock("street_lamp", () -> new StreetLampBlock(lampProps()));
    public static final RegistryObject<Block> FLOODLIGHT = regBlock("floodlight", () -> new StreetLampBlock(lampProps()));
    public static final RegistryObject<Block> TRAFFIC_LIGHT = regBlock("traffic_light", () -> new StreetLampBlock(lampProps()));
    public static final RegistryObject<Block> NEON_SIGN = regBlock("neon_sign", () -> new StreetLampBlock(lampProps()));
    public static final RegistryObject<Block> BEACON_LAMP = regBlock("beacon_lamp", () -> new StreetLampBlock(lampProps()));
    public static final RegistryObject<Block> WALL_SCONCE = regBlock("wall_sconce", () -> new StreetLampBlock(lampProps()));
    public static final RegistryObject<Block> RELAY_TOWER = regBlock("relay_tower", () -> new PoleBlock(woodProps()));
    public static final RegistryObject<Block> SMART_METER = regBlock("smart_meter", () -> new Block(metalProps()));
    public static final RegistryObject<Block> ELECTRIC_FENCE = regBlock("electric_fence", () -> new Block(metalProps()));

    // 6 Tools & Parts (Total = 20 items)
    public static final RegistryObject<Item> WIRE_SPOOL = ITEMS.register("wire_spool", () -> new WireSpoolItem(itemProps(), 1));
    public static final RegistryObject<Item> COPPER_WIRE_SPOOL = ITEMS.register("copper_wire_spool", () -> new WireSpoolItem(itemProps(), 2));
    public static final RegistryObject<Item> MULTIMETER = ITEMS.register("multimeter", () -> new Item(itemProps()));
    public static final RegistryObject<Item> WRENCH = ITEMS.register("wrench", () -> new Item(itemProps()));
    public static final RegistryObject<Item> CIRCUIT_BOARD = ITEMS.register("circuit_board", () -> new Item(itemProps()));
    public static final RegistryObject<Item> FUSE_ITEM = ITEMS.register("fuse_item", () -> new Item(itemProps()));

    public static final RegistryObject<BlockEntityType<GeneratorBlockEntity>> GENERATOR_BE =
            BLOCK_ENTITIES.register("generator", () -> BlockEntityType.Builder.of(GeneratorBlockEntity::new, GENERATOR.get(), DIESEL_GENERATOR.get()).build(null));

    private static BlockBehaviour.Properties metalProps() {
        return BlockBehaviour.Properties.of(Material.METAL).strength(3.5f).sound(SoundType.METAL);
    }
    private static BlockBehaviour.Properties woodProps() {
        return BlockBehaviour.Properties.of(Material.WOOD).strength(2.0f).sound(SoundType.WOOD);
    }
    private static BlockBehaviour.Properties lampProps() {
        return BlockBehaviour.Properties.of(Material.GLASS).strength(1.5f).sound(SoundType.LANTERN)
                .lightLevel(s -> s.getValue(StreetLampBlock.LIT) ? 14 : 0);
    }
    private static Item.Properties itemProps() {
        return new Item.Properties().tab(GRIDLINE_TAB);
    }
    private static <T extends Block> RegistryObject<T> regBlock(String name, Supplier<T> block) {
        RegistryObject<T> reg = BLOCKS.register(name, block);
        ITEMS.register(name, () -> new BlockItem(reg.get(), itemProps()));
        return reg;
    }
    public static void register(IEventBus bus) {
        BLOCKS.register(bus); ITEMS.register(bus); BLOCK_ENTITIES.register(bus);
    }
}
