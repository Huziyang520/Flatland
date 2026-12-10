package com.huziyang.flatland.fabric;

import com.huziyang.flatland.FlatCompat;
import com.huziyang.flatland.FlatCompat264;
import com.huziyang.flatland.Flatland;
import com.huziyang.flatland.FlatlandServerHooks;
import com.huziyang.flatland.world.FlatRuntime;
import fuzs.forgeconfigapiport.fabric.api.v6.ConfigRegistry;
import fuzs.forgeconfigapiport.fabric.api.v6.ModConfigEvents;
import fuzs.forgeconfigapiport.fabric.fml.config.ModConfig;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public final class FlatlandFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        FlatCompat.install(new FlatCompat264());
        ConfigRegistry.INSTANCE.register(Flatland.MOD_ID, ModConfig.Type.LOCAL,
                FlatlandFabricConfig.SPEC, "flatland-common.toml");

        ModConfigEvents.loading(Flatland.MOD_ID).register(config ->
                FlatRuntime.applyConfig(FlatlandFabricConfig.read()));
        ModConfigEvents.reloading(Flatland.MOD_ID).register(config ->
                FlatRuntime.applyConfig(FlatlandFabricConfig.read()));

        ServerLifecycleEvents.SERVER_STARTING.register(FlatlandServerHooks::serverStarting);
        ServerLifecycleEvents.SERVER_STARTED.register(FlatlandServerHooks::serverStarted);
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) ->
                FlatlandServerHooks.registerCommands(dispatcher));
    }
}
