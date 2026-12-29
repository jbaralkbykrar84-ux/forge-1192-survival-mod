package com.hussain.orbitalstrike;

import com.hussain.orbitalstrike.blockentity.LaunchPadBlockEntity;
import com.hussain.orbitalstrike.client.LaunchPadBlockEntityRenderer;
import com.hussain.orbitalstrike.client.LaunchPadScreen;
import com.hussain.orbitalstrike.client.Missile3DRenderer;
import com.hussain.orbitalstrike.entity.MissileEntity;
import com.hussain.orbitalstrike.menu.LaunchPadMenu;
import com.hussain.orbitalstrike.network.ModNetwork;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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

// @Mod(OrbitalStrikeMod.MOD_ID) // disabled for GridLine MVP
public class OrbitalStrikeMod {
    public static final String MOD_ID = "orbital_strike";

    public enum MissileType {
        VIPER_HE(1, "Viper HE", 16.0f, false),
        HELLFIRE(2, "Hellfire", 15.0f, true),
        BASTION_BREAKER(3, "Bastion Breaker", 22.0f, false),
        SCATTER_STORM(4, "Scatter Storm", 14.0f, false),
        PULSE_WAVE(5, "Pulse Wave", 24.0f, false),
        FUEL_AIR_TITAN(6, "Fuel-Air Titan", 30.0f, true),
        SOLAR_FLARE(7, "Solar Flare", 12.0f, false),
        ABYSS_CRATER(8, "Abyss Crater", 38.0f, false),
        FAULTLINE(9, "Faultline", 34.0f, false),
        AEGIS_OMEGA(10, "Aegis Omega", 55.0f, true),
        SINGULARITY_CORE(11, "Singularity Core", 70.0f, true);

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
            for (MissileType t : values()) if (t.id == id) return t;
            return VIPER_HE;
        }
    }

    private static final Map<UUID, BlockPos> TARGETS = new HashMap<>();
    private static final Map<UUID, BlockPos> LAUNCH_PADS = new HashMap<>();

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MOD_ID);
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(ForgeRegistries.MENU_TYPES, MOD_ID);

    public static final RegistryObject<Block> LAUNCH_PAD_BLOCK = BLOCKS.register("launch_pad",
        () -> new LaunchPadBlock(BlockBehaviour.Properties.copy(Blocks.NETHERITE_BLOCK).strength(6.0f).noOcclusion())
    );
    public static final RegistryObject<Item> LAUNCH_PAD_ITEM = ITEMS.register("launch_pad",
        () -> new BlockItem(LAUNCH_PAD_BLOCK.get(), new Item.Properties().tab(CreativeModeTab.TAB_MISC))
    );
    public static final RegistryObject<BlockEntityType<LaunchPadBlockEntity>> LAUNCH_PAD_BE = BLOCK_ENTITY_TYPES.register("launch_pad",
        () -> BlockEntityType.Builder.of(LaunchPadBlockEntity::new, LAUNCH_PAD_BLOCK.get()).build(null)
    );
    public static final RegistryObject<EntityType<MissileEntity>> MISSILE_ENTITY = ENTITY_TYPES.register("missile",
        () -> EntityType.Builder.<MissileEntity>of(MissileEntity::new, MobCategory.MISC)
            .sized(0.9f, 2.6f).clientTrackingRange(256).updateInterval(1)
            .build(new ResourceLocation(MOD_ID, "missile").toString())
    );
    public static final RegistryObject<MenuType<LaunchPadMenu>> LAUNCH_PAD_MENU = MENU_TYPES.register("launch_pad",
        () -> IForgeMenuType.create((windowId, inv, data) -> new LaunchPadMenu(windowId, inv, data.readBlockPos()))
    );
    public static final List<RegistryObject<Item>> MISSILE_ITEMS = new ArrayList<>();

    static {
        for (MissileType type : MissileType.values()) {
            MISSILE_ITEMS.add(ITEMS.register("missile_" + type.id, () -> new MissileItem(type)));
        }
    }

    public OrbitalStrikeMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITY_TYPES.register(modBus);
        ENTITY_TYPES.register(modBus);
        MENU_TYPES.register(modBus);
        modBus.addListener(this::commonSetup);
        modBus.addListener(this::clientSetup);
        MinecraftForge.EVENT_BUS.register(new ForgeEvents());
    }

    private void commonSetup(final FMLCommonSetupEvent event) { event.enqueueWork(ModNetwork::register); }
    private void clientSetup(final FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(LAUNCH_PAD_MENU.get(), LaunchPadScreen::new);
            EntityRenderers.register(MISSILE_ENTITY.get(), Missile3DRenderer::new);
            BlockEntityRenderers.register(LAUNCH_PAD_BE.get(), LaunchPadBlockEntityRenderer::new);
        });
    }

    public static Component noMissileMessage() {
        return Component.literal("✦ ").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
            .append(Component.literal("لا يوجد صاروخ").withStyle(ChatFormatting.RED, ChatFormatting.BOLD))
            .append(Component.literal(" ✦").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
    }

    public static void playLaunchSound(ServerLevel level, BlockPos pos, MissileType type) {
        float heavyBoost = type.id >= 10 ? 1.5f : 1.0f;
        level.playSound(null, pos, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.BLOCKS, 6.0f * heavyBoost, 0.55f);
        level.playSound(null, pos, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 5.0f * heavyBoost, 0.65f);
        if (type.id >= 11) {
            level.playSound(null, pos, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.BLOCKS, 3.5f, 0.75f);
        }
    }

    public static void playImpactSound(ServerLevel level, BlockPos pos, MissileType type) {
        float heavyBoost = type.id >= 10 ? 1.8f : 1.2f;
        level.playSound(null, pos, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 8.0f * heavyBoost, 0.45f);
        level.playSound(null, pos, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 8.0f * heavyBoost, 0.7f);
        if (type.id == 10) {
            level.playSound(null, pos, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.BLOCKS, 4.0f, 0.7f);
        } else if (type.id >= 11) {
            level.playSound(null, pos, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.BLOCKS, 6.0f, 0.5f);
            level.playSound(null, pos, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 10.0f, 0.35f);
        }
    }

    public static void spawnMissileFlight(ServerLevel level, Player owner, BlockPos pad, BlockPos target, MissileType type) {
        MissileEntity entity = new MissileEntity(MISSILE_ENTITY.get(), level);
        entity.configure(owner.getUUID(), pad, target, type);
        level.addFreshEntity(entity);
        playLaunchSound(level, pad, type);
        owner.sendSystemMessage(Component.literal("🚀 انطلق " + type.label + " نحو " + target.toShortString()).withStyle(ChatFormatting.AQUA));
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
        if (!player.isCreative()) slotStack.shrink(1);
        padBe.syncToClient();
        spawnMissileFlight((ServerLevel) player.level, player, padPos, target, missileItem.getType());
    }

    public static class LaunchPadBlock extends Block implements EntityBlock {
        public LaunchPadBlock(Properties props) { super(props); }
        @Nullable @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new LaunchPadBlockEntity(pos, state); }
        @Nullable @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
            return level.isClientSide ? null : (lvl, pos, st, be) -> {};
        }
        @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if (!level.isClientSide && hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer sp) {
                LAUNCH_PADS.put(player.getUUID(), pos);
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof LaunchPadBlockEntity padBe) {
                    padBe.syncToClient();
                    NetworkHooks.openScreen(sp, padBe, pos);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }

    public static class MissileItem extends Item {
        private final MissileType type;
        public MissileItem(MissileType type) { super(new Item.Properties().stacksTo(16).tab(CreativeModeTab.TAB_MISC)); this.type = type; }
        public MissileType getType() { return type; }
        @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            return InteractionResultHolder.pass(player.getItemInHand(hand));
        }
    }

    public static class ForgeEvents {
        @net.minecraftforge.eventbus.api.SubscribeEvent
        public void onRegisterCommands(RegisterCommandsEvent event) {
            event.getDispatcher().register(Commands.literal("strike").then(Commands.literal("target")
                .then(Commands.argument("x", IntegerArgumentType.integer()).then(Commands.argument("y", IntegerArgumentType.integer())
                .then(Commands.argument("z", IntegerArgumentType.integer()).executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    BlockPos t = new BlockPos(IntegerArgumentType.getInteger(ctx, "x"), IntegerArgumentType.getInteger(ctx, "y"), IntegerArgumentType.getInteger(ctx, "z"));
                    TARGETS.put(p.getUUID(), t);
                    p.sendSystemMessage(Component.literal("Target set: " + t.toShortString()));
                    return 1;
                }))))));
        }
    }
}
