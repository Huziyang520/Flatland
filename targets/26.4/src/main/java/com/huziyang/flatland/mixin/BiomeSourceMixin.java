package com.huziyang.flatland.mixin;

import com.huziyang.flatland.world.FlatRuntime;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * possibleBiomes() is memoized while the biome registry is still empty, so it freezes without
 * the flatland biomes and /locate biome then refuses to search for them.
 */
@Mixin(BiomeSource.class)
public abstract class BiomeSourceMixin {
    @Inject(method = "possibleBiomes()Ljava/util/Set;", at = @At("RETURN"), cancellable = true, remap = false)
    private void flatland$possibleBiomes(CallbackInfoReturnable<Set<Holder<Biome>>> cir) {
        Set<Holder<Biome>> original = cir.getReturnValue();
        if (original == null || !FlatRuntime.sharesScope(original)) {
            return;
        }
        Set<Holder<Biome>> merged = new LinkedHashSet<>(original);
        FlatRuntime.possibleBiomes().forEach(merged::add);
        cir.setReturnValue(merged);
    }
}
