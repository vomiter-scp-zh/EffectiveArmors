package com.vomiter.effectivearmors.cap;

import com.vomiter.effectivearmors.EffectiveArmors;
import com.vomiter.effectivearmors.data.ArmorEffectData;
import com.vomiter.effectivearmors.data.ArmorEffectManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

public class ArmorEffectTracker implements IArmorEffectTracker {
    private final Set<ResourceLocation> active = new HashSet<>();

    @Override public Set<ResourceLocation> active() { return active; }

    @Override public void setActive(Set<ResourceLocation> ids) {
        active.clear();
        active.addAll(ids);
    }

    private static final Map<Player, IArmorEffectTracker> CACHE = new WeakHashMap<>();

    public static final EntityCapability<IArmorEffectTracker, Void> CAPABILITY =
            EntityCapability.createVoid(
                    ResourceLocation.fromNamespaceAndPath(EffectiveArmors.MOD_ID, "armor_effect_tracker"),
                    IArmorEffectTracker.class
            );

    public static IArmorEffectTracker get(Player player){
        IArmorEffectTracker cap = player.getCapability(CAPABILITY);
        if (cap == null) {
            throw new IllegalStateException("ArmorEffectTracker capability missing");
        }
        return cap;
    }

    public static void onRegisterCaps(RegisterCapabilitiesEvent event) {
        event.registerEntity(CAPABILITY, EntityType.PLAYER,
                (player, ctx) -> CACHE.computeIfAbsent(player, p -> new ArmorEffectTracker())
        );
    }

    private static final int EFFECT_DURATION_TICKS = 200;
    public static void applyEffects(Player p){
        var cap = p.getCapability(CAPABILITY);
        if(cap == null) return;
        if (cap.active().isEmpty()) return;
        Set<ResourceLocation> stillMatches = new HashSet<>();
        for (ArmorEffectData d : ArmorEffectManager.all()) {
            if (cap.active().contains(d.id()) && d.matches(() -> ArmorEffectManager.getEquippedArmorAndCurios(p))) {
                stillMatches.add(d.id());
                for (MobEffectInstance inst : d.effects()) {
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
        cap.setActive(stillMatches);
    }


}
