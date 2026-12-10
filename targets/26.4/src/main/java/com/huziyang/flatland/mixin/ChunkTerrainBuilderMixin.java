package com.huziyang.flatland.mixin;

import com.huziyang.flatland.world.FlatMaterialRule;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.levelgen.ChunkTerrainBuilder;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.densityfunction.DensitySamplerSet;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 26.4 hands the surface rule to ChunkTerrainBuilder instead of a buildSurface call, so the sandy
 * variant is decorated here.
 */
@Mixin(ChunkTerrainBuilder.class)
public abstract class ChunkTerrainBuilderMixin {
    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, index = 4, remap = false)
    private static MaterialRule flatland$materialRule(MaterialRule rule) {
        return rule instanceof FlatMaterialRule ? rule : new FlatMaterialRule(rule);
    }
}
