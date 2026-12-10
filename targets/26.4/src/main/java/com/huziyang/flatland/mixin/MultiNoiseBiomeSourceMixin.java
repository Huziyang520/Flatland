package com.huziyang.flatland.mixin;

import com.huziyang.flatland.world.FlatBiomeResolver;
import com.huziyang.flatland.world.FlatRuntime;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.NoiseBiomeResolver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiNoiseBiomeSource.class)
public abstract class MultiNoiseBiomeSourceMixin {
    /**
     * Every consumer (including /locate biome) goes through a NoiseBiomeResolver, so the remap is
     * wrapped at the source instead of patching each biome-fill call site.
     */
    @Inject(method = "createResolver(Lnet/minecraft/world/level/biome/Climate$Sampler;)Lnet/minecraft/world/level/biome/NoiseBiomeResolver;",
            at = @At("RETURN"), cancellable = true, remap = false)
    private void flatland$wrapResolver(Climate.Sampler sampler, CallbackInfoReturnable<NoiseBiomeResolver> cir) {
        flatland$wrap(cir);
    }

    @Inject(method = "createResolverForChunk(Lnet/minecraft/world/level/biome/Climate$Sampler;IIIIII)Lnet/minecraft/world/level/biome/NoiseBiomeResolver;",
            at = @At("RETURN"), cancellable = true, remap = false)
    private void flatland$wrapChunkResolver(Climate.Sampler sampler, int minQuartX, int minQuartY,
            int minQuartZ, int maxQuartX, int maxQuartY, int maxQuartZ,
            CallbackInfoReturnable<NoiseBiomeResolver> cir) {
        flatland$wrap(cir);
    }

    private static void flatland$wrap(CallbackInfoReturnable<NoiseBiomeResolver> cir) {
        NoiseBiomeResolver original = cir.getReturnValue();
        if (original != null && !(original instanceof FlatBiomeResolver)) {
            cir.setReturnValue(new FlatBiomeResolver(original));
        }
    }

    @Inject(method = "collectPossibleBiomes()Ljava/util/stream/Stream;",
            at = @At("RETURN"), cancellable = true, remap = false)
    private void flatland$possibleBiomes(CallbackInfoReturnable<Stream<Holder<Biome>>> cir) {
        cir.setReturnValue(Stream.concat(cir.getReturnValue(), FlatRuntime.possibleBiomes()).distinct());
    }
}
