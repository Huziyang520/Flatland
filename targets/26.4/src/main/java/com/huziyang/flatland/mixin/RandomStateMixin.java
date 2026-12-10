package com.huziyang.flatland.mixin;

import com.huziyang.flatland.world.FlatRuntime;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.levelgen.NoiseRouter;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Gives the flatness band field the world seed. Every dimension of a world shares that seed, so
 * seeding unconditionally is equivalent to seeding only for the overworld.
 */
@Mixin(RandomState.class)
public abstract class RandomStateMixin {
    @Inject(
            method = "<init>(Lnet/minecraft/core/HolderGetter;JZLnet/minecraft/world/level/levelgen/NoiseRouter;Lnet/minecraft/world/level/levelgen/VerticalAnchor$Context;)V",
            at = @At("TAIL"), remap = false)
    private void flatland$seed(HolderGetter<NormalNoise> noises, long seed, boolean something,
            NoiseRouter router, VerticalAnchor.Context context, CallbackInfo ci) {
        FlatRuntime.seed(seed);
    }
}
