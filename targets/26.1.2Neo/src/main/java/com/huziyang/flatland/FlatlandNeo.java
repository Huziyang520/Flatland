package com.huziyang.flatland;

import com.huziyang.flatland.client.FlatlandClient;
import com.huziyang.flatland.config.FlatlandConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;

@Mod(Flatland.MOD_ID)
public final class FlatlandNeo {
    public FlatlandNeo(IEventBus modBus, ModContainer container, Dist dist) {
        FlatCompat.install(new FlatCompat2612());
        container.registerConfig(ModConfig.Type.COMMON, FlatlandConfig.SPEC, "flatland-common.toml");
        modBus.addListener(FlatlandConfigEvents::onConfigLoad);
        modBus.addListener(FlatlandConfigEvents::onConfigReload);
        NeoForge.EVENT_BUS.register(FlatlandEvents.class);
        if (dist.isClient()) {
            FlatlandClient.register(container);
        }
    }
}
