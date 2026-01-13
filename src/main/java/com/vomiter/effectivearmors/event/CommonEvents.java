package com.vomiter.effectivearmors.event;

import com.vomiter.effectivearmors.EffectiveArmors;
import com.vomiter.effectivearmors.cap.ArmorEffectTracker;
import com.vomiter.effectivearmors.cap.IArmorEffectTracker;
import com.vomiter.effectivearmors.data.ArmorEffectData;
import com.vomiter.effectivearmors.data.ArmorEffectManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashSet;
import java.util.Set;

public class CommonEvents {
    private static final int APPLY_INTERVAL_TICKS = 100;
    private static final int EFFECT_DURATION_TICKS = 200;
    public void init(){
        IEventBus bus = NeoForge.EVENT_BUS;
        bus.addListener(this::onEquipChanged);
        bus.addListener(this::onPlayerTick);
    }

    public void applyEffects(Player p){
        IArmorEffectTracker cap = ArmorEffectTracker.get(p);
        if (cap.active().isEmpty()) return;
        Set<ResourceLocation> stillMatches = new HashSet<>();
        for (ArmorEffectData d : ArmorEffectManager.all()) {
            if (cap.active().contains(d.id()) && d.matches(() -> ArmorEffectManager.getEquippedFour(p))) {
                stillMatches.add(d.id());
                for (MobEffectInstance inst : d.effects()) {
                    // 以 20 秒時長重貼；放大器與是否顯示粒子沿用資料
                    MobEffectInstance toApply = new MobEffectInstance(
                            inst.getEffect(),
                            EFFECT_DURATION_TICKS,
                            inst.getAmplifier(),
                            inst.isAmbient(),
                            inst.isVisible(),
                            inst.showIcon()
                    );
                    p.addEffect(toApply);
                }
            }
        }
        cap.setActive(stillMatches); // 清掉已不再符合的 id
    };

    public void onEquipChanged(LivingEquipmentChangeEvent e) {
        if (!(e.getEntity() instanceof Player p) || p.level().isClientSide) return;
        EffectiveArmors.LOGGER.debug("debug equipment change");

        Set<ResourceLocation> matches = new HashSet<>();
        for (ArmorEffectData d : ArmorEffectManager.all()) {
            EffectiveArmors.LOGGER.debug("Testing: {}", d.id());
            if (d.matches(() -> ArmorEffectManager.getEquippedFour(p))) {
                matches.add(d.id());
                EffectiveArmors.LOGGER.debug("Matched: {}", d.id());
            }
        }
        IArmorEffectTracker cap = ArmorEffectTracker.get(p);
        cap.setActive(matches);
        applyEffects(p);
    }

    public void onPlayerTick(PlayerTickEvent.Post e) {
        if (e.getEntity().level().isClientSide) return;
        Player p = e.getEntity();
        if (p.tickCount % APPLY_INTERVAL_TICKS != 0) return;
        applyEffects(p);
    }
}
