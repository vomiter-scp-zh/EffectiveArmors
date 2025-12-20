package com.vomiter.effectivearmors.event;

import com.vomiter.effectivearmors.cap.ArmorEffectTrackerProvider;
import com.vomiter.effectivearmors.data.ArmorEffectData;
import com.vomiter.effectivearmors.data.ArmorEffectManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashSet;
import java.util.Set;

import static com.vomiter.effectivearmors.cap.ArmorEffectTracker.applyEffects;

public class ForgeEventHandler {
    private static final int APPLY_INTERVAL_TICKS = 100;

    @SubscribeEvent
    public void onEquipChanged(LivingEquipmentChangeEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide) return;

        Set<ResourceLocation> matches = new HashSet<>();
        for (ArmorEffectData d : ArmorEffectManager.all()) {
            if (d.matches(() -> ArmorEffectManager.getEquippedArmorAndCurios(player))) {
                matches.add(d.id());
            }
        }
        player.getCapability(ArmorEffectTrackerProvider.CAPABILITY).ifPresent(cap -> cap.setActive(matches));
        applyEffects(player);
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        Player player = event.player;

        if (player.tickCount % APPLY_INTERVAL_TICKS != 0) return;
        applyEffects(player);
    }
}
