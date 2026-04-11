package com.vomiter.effectivearmors.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.vomiter.effectivearmors.EffectiveArmors;
import com.vomiter.effectivearmors.compat.CuriosCompat;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class ArmorEffectManager extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new GsonBuilder().create();
    private static final String FOLDER = "effectivearmors/armor_effects";

    private static Map<ResourceLocation, ArmorEffectData> ENTRIES = Map.of();

    public ArmorEffectManager() {
        super(GSON, FOLDER);
    }

    public static Collection<ArmorEffectData> all() { return ENTRIES.values(); }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> jsons, @NotNull ResourceManager manager, @NotNull ProfilerFiller profiler) {
        Map<ResourceLocation, ArmorEffectData> temp = new HashMap<>();
        jsons.forEach((rl, json) -> {
            try {
                JsonObject obj = json.getAsJsonObject();
                ArmorEffectData data = ArmorEffectData.fromJson(rl, obj);
                temp.put(data.id(), data);
            } catch (Exception ex) {
                EffectiveArmors.LOGGER.error("Effective Armor Parsing Error at {}", rl);
            }
        });
        ENTRIES = Map.copyOf(temp);
    }

    public static ItemStack[] getEquippedArmorAndCurios(LivingEntity living) {
        List<ItemStack> out = new ArrayList<>(8);

        // vanilla armor
        out.add(living.getItemBySlot(EquipmentSlot.HEAD));
        out.add(living.getItemBySlot(EquipmentSlot.CHEST));
        out.add(living.getItemBySlot(EquipmentSlot.LEGS));
        out.add(living.getItemBySlot(EquipmentSlot.FEET));

        // curios (optional)
        if (ModList.get().isLoaded("curios")) {
            out.addAll(CuriosCompat.getEquippedCurios(living));
        }

        return out.toArray(ItemStack[]::new);
    }
}
