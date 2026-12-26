package com.hussain.survivalmod;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod(SurvivalMod.MOD_ID)
public class SurvivalMod {
    public static final String MOD_ID = "survival_mod";

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);

    public static final RegistryObject<Item> BANDAGE = ITEMS.register("bandage",
            () -> new Item(new Item.Properties().tab(CreativeModeTab.TAB_MISC).stacksTo(16)) {
                @Override
                public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
                    ItemStack stack = player.getItemInHand(hand);
                    if (!level.isClientSide) {
                        PlayerState s = getState(player.getUUID());
                        if (s.bleeding > 0) {
                            s.bleeding = 0;
                            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0));
                            if (!player.getAbilities().instabuild) stack.shrink(1);
                            player.sendSystemMessage(Component.literal("Bandage applied: bleeding stopped."));
                        } else {
                            player.sendSystemMessage(Component.literal("No bleeding to treat."));
                        }
                    }
                    return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
                }
            });

    public static final RegistryObject<Item> SPLINT = ITEMS.register("splint",
            () -> new Item(new Item.Properties().tab(CreativeModeTab.TAB_MISC).stacksTo(8)) {
                @Override
                public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
                    ItemStack stack = player.getItemInHand(hand);
                    if (!level.isClientSide) {
                        PlayerState s = getState(player.getUUID());
                        if (s.fracture > 0) {
                            s.fracture = 0;
                            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 0));
                            if (!player.getAbilities().instabuild) stack.shrink(1);
                            player.sendSystemMessage(Component.literal("Splint applied: fracture healed."));
                        } else {
                            player.sendSystemMessage(Component.literal("No fracture to treat."));
                        }
                    }
                    return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
                }
            });

    public static final RegistryObject<Item> WATER_FLASK = ITEMS.register("water_flask",
            () -> new Item(new Item.Properties().tab(CreativeModeTab.TAB_MISC).stacksTo(1)) {
                @Override
                public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
                    ItemStack stack = player.getItemInHand(hand);
                    if (!level.isClientSide) {
                        PlayerState s = getState(player.getUUID());
                        s.thirst = Math.min(100f, s.thirst + 45f);
                        s.temp = Math.max(15f, s.temp - 6f);
                        player.sendSystemMessage(Component.literal("Drank Water Flask (+45 H2O, -6C)."));
                    }
                    return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
                }
            });

    private static final Map<UUID, PlayerState> STATES = new HashMap<>();

    public static PlayerState getState(UUID id) {
        return STATES.computeIfAbsent(id, k -> new PlayerState());
    }

    public SurvivalMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level.isClientSide) return;
        PlayerState s = getState(player.getUUID());
        if (event.getSource().isFall() && event.getAmount() >= 4f) {
            s.fracture = 18;
            player.sendSystemMessage(Component.literal("Leg fractured! Use Splint."));
        } else if (Math.random() < 0.35) {
            s.bleeding = 10;
            player.sendSystemMessage(Component.literal("Bleeding! Use Bandage."));
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level.isClientSide) return;
        Player p = event.player;
        if (p.tickCount % 40 != 0) return;

        PlayerState s = getState(p.getUUID());
        float biomeTemp = p.level.getBiome(p.blockPosition()).value().getBaseTemperature();
        float targetTemp = (biomeTemp - 0.5f) * 35f + 25f;
        s.temp += (targetTemp - s.temp) * 0.2f;

        float drain = p.isSprinting() ? 1.8f : 0.4f;
        if (s.temp > 34f) drain += 0.8f;
        s.thirst = Math.max(0f, s.thirst - drain);

        if (s.thirst <= 0f) {
            p.hurt(DamageSource.STARVATION, 1.0f);
        }
        if (s.temp >= 40f) {
            p.hurt(DamageSource.ON_FIRE, 1.0f);
        }
        if (s.bleeding > 0) {
            s.bleeding = Math.max(0, s.bleeding - 2);
            p.hurt(DamageSource.GENERIC, 1.0f);
        }
        if (s.fracture > 0) {
            s.fracture = Math.max(0, s.fracture - 2);
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
        }

        p.displayClientMessage(
                Component.literal(String.format("H2O: %.0f%% | TEMP: %.0fC | BLEED: %ds | BREAK: %ds",
                        s.thirst, s.temp, s.bleeding, s.fracture)),
                true
        );
    }

    public static class PlayerState {
        public float thirst = 100f;
        public float temp = 25f;
        public int bleeding = 0;
        public int fracture = 0;
    }
}
