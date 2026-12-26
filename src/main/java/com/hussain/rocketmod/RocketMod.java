package com.hussain.rocketmod;

import com.hussain.rocketmod.blockentity.LaunchPadBlockEntity;
import com.hussain.rocketmod.client.LaunchPadScreen;
import com.hussain.rocketmod.client.MissileRenderer;
import com.hussain.rocketmod.entity.MissileEntity;
import com.hussain.rocketmod.menu.LaunchPadMenu;
import com.hussain.rocketmod.network.ModNetwork;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mod(RocketMod.MOD_ID)
public class RocketMod {
    public static final String MOD_ID = "rocket_mod";

    public enum MissileType {
        HE(1, "High Explosive", 4.5f, false),
        INCENDIARY(2, "Incendiary", 4.0f, true),
        BUNKER_BUSTER(3, "Bunker Buster", 6.5f, false),
        CLUSTER(4, "Cluster", 3.0f, false),
        SHOCKWAVE(5, "Shockwave", 7.5f, false),
        THERMOBARIC(6, "Thermobaric", 9.5f, true),
        FLASH(7, "Flash", 1.5f, false),
        CRATER(8, "Crater", 12.0f, false),
        SEISMIC(9, "Seismic", 8.5f, false),
        OMEGA(10, "Omega", 17.0f, true);

        public final int id;
        public final String label;
        public final float power;
        public final boolean fire;

        MissileType(int id, String label, float power, boolean fire) {
            this.id = id;
            this.label = label;
            this.power = power;
            this.fire = fire;
        }

        public static MissileType byId(int id) {
            for (MissileType t : values()) {
                if (t.id == id) return t;
            }
            return HE;
        }
    }

    private static final Map<UUID, BlockPos> TARGETS = new HashMap<>();
    private static final Map<UUID, BlockPos> LAUNCH_PADS = new HashMap<>();

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MOD_ID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, MOD_ID);

    public static final RegistryObject<Block> LAUNCH_PAD_BLOCK = BLOCKS.register("launch_pad",
        () -> new LaunchPadBlock(BlockBehaviour.Properties.copy(Blocks.NETHERITE_BLOCK).strength(6.0f).noOcclusion())
    );

    public static final RegistryObject<Item> LAUNCH_PAD_ITEM = ITEMS.register("launch_pad",
        () -> new BlockItem(LAUNCH_PAD_BLOCK.get(), new Item.Properties().tab(CreativeModeTab.TAB_MISC))
    );

    public static final RegistryObject<BlockEntityType<LaunchPadBlockEntity>> LAUNCH_PAD_BE = BLOCK_ENTITIES.register("launch_pad",
        () -> BlockEntityType.Builder.of(LaunchPadBlockEntity::new, LAUNCH_PAD_BLOCK.get()).build(null)
    );

    public static final RegistryObject<EntityType<MissileEntity>> MISSILE_ENTITY = ENTITIES.register("missile",
        () -> EntityType.Builder.<MissileEntity>of(MissileEntity::new, MobCategory.MISC)
            .sized(0.75f, 2.4f)
            .clientTrackingRange(128)
            .updateInterval(1)
            .build(new ResourceLocation(MOD_ID, "missile").toString())
    );

    public static final RegistryObject<MenuType<LaunchPadMenu>> LAUNCH_PAD_MENU = MENUS.register("launch_pad",
        () -> IForgeMenuType.create((windowId, inv, data) -> new LaunchPadMenu(windowId, inv, data.readBlockPos()))
    );

    public static final List<RegistryObject<Item>> MISSILE_ITEMS = new ArrayList<>();

    static {
        for (MissileType type : MissileType.values()) {
            MISSILE_ITEMS.add(
                ITEMS.register("missile_" + type.id, () -> new MissileItem(type))
            );
        }
    }

    public RocketMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        ENTITIES.register(modBus);
        MENUS.register(modBus);

        modBus.addListener(this::commonSetup);
        modBus.addListener(this::clientSetup);
        MinecraftForge.EVENT_BUS.register(new ForgeEvents());
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(LAUNCH_PAD_MENU.get(), LaunchPadScreen::new);
            EntityRenderers.register(MISSILE_ENTITY.get(), MissileRenderer::new);
        });
    }

    public static Component noMissileMessage() {
        return Component.literal("✦ ")
            .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
            .append(Component.literal("لا يوجد صاروخ").withStyle(ChatFormatting.RED, ChatFormatting.BOLD))
            .append(Component.literal(" ✦").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
    }

    public static void spawnMissileFlight(ServerLevel level, Player owner, BlockPos pad, BlockPos target, MissileType type) {
        MissileEntity entity = new MissileEntity(MISSILE_ENTITY.get(), level);
        entity.configure(owner.getUUID(), pad, target, type);
        level.addFreshEntity(entity);

        owner.sendSystemMessage(Component.literal("🚀 انطلق الصاروخ #" + type.id + " (" + type.label + ") نحو " + target.toShortString())
            .withStyle(ChatFormatting.AQUA));
    }

    public static void triggerLaunchFromPad(ServerPlayer player, BlockPos padPos, int tx, int ty, int tz) {
        BlockEntity be = player.level.getBlockEntity(padPos);
        if (!(be instanceof LaunchPadBlockEntity padBe)) return;

        ItemStack slotStack = padBe.getMissileStack();
        if (slotStack.isEmpty() || !(slotStack.getItem() instanceof MissileItem missileItem)) {
            player.sendSystemMessage(noMissileMessage());
            return;
        }

        BlockPos target = new BlockPos(tx, ty, tz);
        TARGETS.put(player.getUUID(), target);
        LAUNCH_PADS.put(player.getUUID(), padPos);
        padBe.setTarget(target);

        if (!player.isCreative()) {
            slotStack.shrink(1);
        }
        padBe.setChanged();

        spawnMissileFlight((ServerLevel) player.level, player, padPos, target, missileItem.getType());
    }

    public static class LaunchPadBlock extends Block implements EntityBlock {
        public LaunchPadBlock(Properties props) {
            super(props);
        }

        @Nullable
        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new LaunchPadBlockEntity(pos, state);
        }

        @Nullable
        @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
            return level.isClientSide ? null : (lvl, pos, st, be) -> {
                if (be instanceof LaunchPadBlockEntity pad) {
                    LaunchPadBlockEntity.serverTick(lvl, pos, st, pad);
                }
            };
        }

        @Override
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if (!level.isClientSide && hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer sp) {
                LAUNCH_PADS.put(player.getUUID(), pos);
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof LaunchPadBlockEntity padBe) {
                    NetworkHooks.openScreen(sp, padBe, pos);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }

    public static class MissileItem extends Item {
        private final MissileType type;

        public MissileItem(MissileType type) {
            super(new Item.Properties().stacksTo(16).tab(CreativeModeTab.TAB_MISC));
            this.type = type;
        }

        public MissileType getType() {
            return type;
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide && level instanceof ServerLevel sl) {
                BlockPos pad = LAUNCH_PADS.getOrDefault(player.getUUID(), player.blockPosition());
                BlockPos target = TARGETS.get(player.getUUID());
                if (target == null) {
                    player.sendSystemMessage(Component.literal("✦ افتح المنصة واكتب الإحداثيات أولاً ✦").withStyle(ChatFormatting.YELLOW));
                    return InteractionResultHolder.fail(stack);
                }
                spawnMissileFlight(sl, player, pad, target, type);
                if (!player.isCreative()) {
                    stack.shrink(1);
                }
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
    }

    public static class ForgeEvents {
        @SubscribeEvent
        public void onRegisterCommands(RegisterCommandsEvent event) {
            event.getDispatcher().register(
                Commands.literal("rocket")
                    .then(Commands.literal("target")
                        .then(Commands.argument("x", IntegerArgumentType.integer())
                            .then(Commands.argument("y", IntegerArgumentType.integer())
                                .then(Commands.argument("z", IntegerArgumentType.integer())
                                    .executes(ctx -> {
                                        ServerPlayer p = ctx.getSource().getPlayerOrException();
                                        BlockPos target = new BlockPos(
                                            IntegerArgumentType.getInteger(ctx, "x"),
                                            IntegerArgumentType.getInteger(ctx, "y"),
                                            IntegerArgumentType.getInteger(ctx, "z")
                                        );
                                        TARGETS.put(p.getUUID(), target);
                                        p.sendSystemMessage(Component.literal("Target set: " + target.toShortString()));
                                        return 1;
                                    })
                                )
                            )
                        )
                    )
            );
        }
    }
}
