package com.vomiter.effectivearmors.compat;

import com.vomiter.effectivearmors.cap.ArmorEffectTracker;
import com.vomiter.effectivearmors.cap.ArmorEffectTrackerProvider;
import com.vomiter.effectivearmors.data.ArmorEffectData;
import com.vomiter.effectivearmors.data.ArmorEffectManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.event.CurioChangeEvent;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class CuriosCompat {
    private CuriosCompat() {}

    public static List<ItemStack> getEquippedCurios(LivingEntity entity) {
        List<ItemStack> out = new ArrayList<>();
        CuriosApi.getCuriosInventory(entity).ifPresent(
            curiosInv -> curiosInv.getCurios().forEach(
                (identifier, slotHandler) -> {
                    var stacks = slotHandler.getStacks();
                    for (int i = 0; i < stacks.getSlots(); i++) {
                        ItemStack s = stacks.getStackInSlot(i);
                        if (!s.isEmpty()) out.add(s);
                    }
                }
            )
        );
        return out;
    }

    public static void onCurioChangeEvent(CurioChangeEvent event){
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide) return;

        Set<ResourceLocation> matches = new HashSet<>();
        for (ArmorEffectData d : ArmorEffectManager.all()) {
            if (d.matches(() -> ArmorEffectManager.getEquippedArmorAndCurios(player))) {
                matches.add(d.id());
            }
        }
        player.getCapability(ArmorEffectTrackerProvider.CAPABILITY).ifPresent(cap -> cap.setActive(matches));
        ArmorEffectTracker.applyEffects(player);
    }

}
