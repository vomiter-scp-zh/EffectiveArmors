package com.vomiter.effectivearmors.cap;

import com.vomiter.effectivearmors.EffectiveArmors;
import net.minecraft.resources.ResourceLocation;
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

}
