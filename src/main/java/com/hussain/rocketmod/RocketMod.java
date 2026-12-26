package com.hussain.rocketmod;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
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

    public RocketMod() {
        MinecraftForge.EVENT_BUS.register(new ForgeEvents());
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
                                if (!(p.level instanceof ServerLevel level)) return 0;

                                BlockPos pad = LAUNCH_PADS.getOrDefault(p.getUUID(), p.blockPosition());
                                BlockPos target = TARGETS.get(p.getUUID());
                                if (target == null) {
                                    p.sendSystemMessage(Component.literal("Set target first: /rocket target x y z"));
                                    return 0;
                                }

                                MissileType type = MissileType.byId(IntegerArgumentType.getInteger(ctx, "type"));
                                p.sendSystemMessage(Component.literal("Launching #" + type.id + " (" + type.label + ") from " + pad.toShortString() + " -> " + target.toShortString()));

                                level.explode(p, target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5, type.power, type.fire, Explosion.BlockInteraction.DESTROY);
                                return 1;
                            })
                        )
                    )
            );
        }
    }
}
