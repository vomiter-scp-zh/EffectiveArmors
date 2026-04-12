package com.vomiter.effectivearmors;

import com.vomiter.effectivearmors.cap.ArmorEffectTracker;
import com.vomiter.effectivearmors.compat.CuriosCompat;
import com.vomiter.effectivearmors.data.ArmorEffectManager;
import com.vomiter.effectivearmors.data.ModItemTagProvider;
import com.vomiter.effectivearmors.event.CommonEvents;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(EffectiveArmors.MOD_ID)
public class EffectiveArmors {
    // Define mod id in a common place for everything to reference
    public static final String MOD_ID = "effectivearmors";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    private void onAddReloadListeners(AddReloadListenerEvent e) {
        e.addListener(new ArmorEffectManager());
    }

    public EffectiveArmors(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(ArmorEffectTracker::onRegisterCaps);
        modEventBus.addListener(ModItemTagProvider::onGatherData);
        NeoForge.EVENT_BUS.addListener(this::onAddReloadListeners);
        new CommonEvents().init();
        //modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            IEventBus forgeBus = NeoForge.EVENT_BUS;
            if(ModList.get().isLoaded("curios")){
                forgeBus.addListener(CuriosCompat::onCurioChangeEvent);
            }
        });

    }
}
