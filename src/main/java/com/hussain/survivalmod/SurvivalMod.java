package com.hussain.survivalmod;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(SurvivalMod.MOD_ID)
public class SurvivalMod {
    public static final String MOD_ID = "survival_mod";

    public SurvivalMod() {
        FMLJavaModLoadingContext.get().getModEventBus().register(this);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;
        if (player.level.isClientSide) return;
        if (player.isCreative() || player.isSpectator()) return;

        // كل 40 تيك (حوالي ثانيتين) فحص الجوع وتطبيق ضرر يتجاوز الدروع حسب قوتها
        if (player.tickCount % 40 != 0) return;

        int foodLevel = player.getFoodData().getFoodLevel();
        if (foodLevel > 0) return;

        float baseDamage = 2.0f;
        float armorPenetrationDamage = calculateArmorBypassDamage(player, baseDamage);

        DamageSource armorPiercingStarve = new DamageSource("survival_starvation")
                .bypassArmor()
                .bypassMagic();

        player.hurt(armorPiercingStarve, armorPenetrationDamage);
    }

    private float calculateArmorBypassDamage(Player player, float baseDamage) {
        // قيمة الدروع في ماينكرافت تتراوح عادة بين 0 و 20
        int armorValue = Math.max(0, Math.min(20, player.getArmorValue()));
        float armorRatio = armorValue / 20.0f;

        // كلما زادت الدروع صعُب الاختراق: من 1.0 (بلا دروع) إلى 0.15 (دروع كاملة)
        float penetrationFactor = 1.0f - (armorRatio * 0.85f);
        float minDamage = 0.25f;

        return Math.max(minDamage, baseDamage * penetrationFactor);
    }
}
