package com.huziyang.flatland.mixin;

import com.huziyang.flatland.world.FlatTerrain;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.Holder;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NoiseBasedChunkGenerator.class)
public abstract class NoiseBasedChunkGeneratorMixin {
    private BiomeSource flatland$biomeSource() {
        return ((ChunkGenerator) (Object) this).getBiomeSource();
    }

    /**
     * 26.4 builds terrain asynchronously, so the shave rides on the returned future: downstream
     * stages then observe the already flattened chunk.
     */
    @Inject(method = "buildTerrain(Lnet/minecraft/world/level/chunk/ChunkAccess;Lnet/minecraft/world/level/levelgen/blending/Blender;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/server/level/WorldGenRegion;Ljava/util/Set;)Ljava/util/concurrent/CompletableFuture;",
            at = @At("RETURN"), cancellable = true, remap = false)
    private void flatland$buildTerrain(ChunkAccess chunk, Blender blender, RandomState state,
            StructureManager structureManager, WorldGenRegion region, Set<Holder<Biome>> biomes,
            CallbackInfoReturnable<CompletableFuture<ChunkAccess>> cir) {
        CompletableFuture<ChunkAccess> original = cir.getReturnValue();
        if (original == null) {
            return;
        }
        cir.setReturnValue(original.thenApply(built -> {
            FlatTerrain.shave(built, flatland$biomeSource(), state);
            return built;
        }));
    }

    @Inject(method = "getBaseColumn(IILnet/minecraft/world/level/LevelHeightAccessor;Lnet/minecraft/world/level/levelgen/RandomState;)Lnet/minecraft/world/level/levelgen/NoiseColumn;",
            at = @At("RETURN"), cancellable = true, remap = false)
    private void flatland$baseColumn(int x, int z, net.minecraft.world.level.LevelHeightAccessor level,
            RandomState state, CallbackInfoReturnable<NoiseColumn> cir) {
        Object adjusted = FlatTerrain.adjustColumn(flatland$biomeSource(), state, x, z, cir.getReturnValue(), level);
        if (adjusted != cir.getReturnValue()) {
            cir.setReturnValue((NoiseColumn) adjusted);
        }
    }
}
