package com.hussain.rocketmod;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mod(RocketMod.MOD_ID)
public class RocketMod {
    public static final String MOD_ID = "rocket_mod";

    public enum MissileType {
        HE(1, "High Explosive", 4.0f, false),
        INCENDIARY(2, "Incendiary", 3.5f, true),
        BUNKER_BUSTER(3, "Bunker Buster", 6.0f, false),
        CLUSTER(4, "Cluster", 2.5f, false),
        SHOCKWAVE(5, "Shockwave", 7.0f, false),
        THERMOBARIC(6, "Thermobaric", 9.0f, true),
        FLASH(7, "Flash", 1.0f, false),
        CRATER(8, "Crater", 11.0f, false),
        SEISMIC(9, "Seismic", 8.0f, false),
        OMEGA(10, "Omega", 16.0f, true);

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

    public static final RegistryObject<Block> LAUNCH_PAD_BLOCK = BLOCKS.register("launch_pad",
        () -> new LaunchPadBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(4.0f))
    );

    public static final RegistryObject<Item> LAUNCH_PAD_ITEM = ITEMS.register("launch_pad",
        () -> new BlockItem(LAUNCH_PAD_BLOCK.get(), new Item.Properties().tab(CreativeModeTab.TAB_MISC))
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
        MinecraftForge.EVENT_BUS.register(new ForgeEvents());
    }

    public static void triggerLaunch(Player p, MissileType type) {
        if (!(p.level instanceof ServerLevel level)) return;

        BlockPos pad = LAUNCH_PADS.getOrDefault(p.getUUID(), p.blockPosition());
        BlockPos target = TARGETS.get(p.getUUID());
        if (target == null) {
            p.sendSystemMessage(Component.literal("Set target first: /rocket target x y z"));
            return;
        }

        p.sendSystemMessage(Component.literal(
            "Launching #" + type.id + " (" + type.label + ") from " + pad.toShortString() + " -> " + target.toShortString()
        ));

        level.explode(
            p,
            target.getX() + 0.5,
            target.getY() + 0.5,
            target.getZ() + 0.5,
            type.power,
            type.fire,
            Explosion.BlockInteraction.DESTROY
        );
    }

    public static class LaunchPadBlock extends Block {
        public LaunchPadBlock(Properties props) {
            super(props);
        }

        @Override
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if (!level.isClientSide && hand == InteractionHand.MAIN_HAND) {
                LAUNCH_PADS.put(player.getUUID(), pos);
                player.sendSystemMessage(Component.literal("Launch pad linked at: " + pos.toShortString()));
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

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide) {
                triggerLaunch(player, type);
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
                    .then(Commands.literal("setpad")
                        .executes(ctx -> {
                            Player p = ctx.getSource().getPlayerOrException();
                            BlockPos pos = p.blockPosition();
                            LAUNCH_PADS.put(p.getUUID(), pos);
                            p.sendSystemMessage(Component.literal("Launch pad set at: " + pos.toShortString()));
                            return 1;
                        })
                    )
                    .then(Commands.literal("target")
                        .then(Commands.argument("x", IntegerArgumentType.integer())
                            .then(Commands.argument("y", IntegerArgumentType.integer())
                                .then(Commands.argument("z", IntegerArgumentType.integer())
                                    .executes(ctx -> {
                                        Player p = ctx.getSource().getPlayerOrException();
                                        BlockPos target = new BlockPos(
                                            IntegerArgumentType.getInteger(ctx, "x"),
                                            IntegerArgumentType.getInteger(ctx, "y"),
                                            IntegerArgumentType.getInteger(ctx, "z")
                                        );
                                        TARGETS.put(p.getUUID(), target);
                                        p.sendSystemMessage(Component.literal("Target set to: " + target.toShortString()));
                                        return 1;
                                    })
                                )
                            )
                        )
                    )
                    .then(Commands.literal("launch")
                        .then(Commands.argument("type", IntegerArgumentType.integer(1, 10))
                            .executes(ctx -> {
                                Player p = ctx.getSource().getPlayerOrException();
                                MissileType type = MissileType.byId(IntegerArgumentType.getInteger(ctx, "type"));
                                triggerLaunch(p, type);
                                return 1;
                            })
                        )
                    )
            );
        }
    }
}
