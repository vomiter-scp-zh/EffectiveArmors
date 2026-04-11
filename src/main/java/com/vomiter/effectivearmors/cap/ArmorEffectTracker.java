package com.vomiter.effectivearmors.cap;

import com.vomiter.effectivearmors.data.ArmorEffectData;
import com.vomiter.effectivearmors.data.ArmorEffectManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.HashSet;
import java.util.Set;

public class ArmorEffectTracker implements IArmorEffectTracker {
    private final Set<ResourceLocation> active = new HashSet<>();

    @Override public Set<ResourceLocation> active() { return active; }

    @Override public void setActive(Set<ResourceLocation> ids) {
        active.clear();
        active.addAll(ids);
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        for (ResourceLocation rl : active) {
            CompoundTag t = new CompoundTag();
            t.putString("id", rl.toString());
            list.add(t);
        }
        tag.put("list", list);
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        active.clear();
        ListTag list = tag.getList("list", Tag.TAG_COMPOUND);
        for (Tag t : list) {
            if (t instanceof CompoundTag c) {
                String s = c.getString("id");
                if (!s.isEmpty()) active.add(new ResourceLocation(s));
            }
        }
    }

    private static final int EFFECT_DURATION_TICKS = 200;
    public static void applyEffects(LivingEntity living){
        living.getCapability(ArmorEffectTrackerProvider.CAPABILITY).ifPresent(cap -> {
            if (cap.active().isEmpty()) return;
            Set<ResourceLocation> stillMatches = new HashSet<>();
            for (ArmorEffectData d : ArmorEffectManager.all()) {
                if (cap.active().contains(d.id()) && d.matches(() -> ArmorEffectManager.getEquippedArmorAndCurios(living))) {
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
                        living.addEffect(toApply);
                    }
                }
            }
            cap.setActive(stillMatches);
        });

    }

}
