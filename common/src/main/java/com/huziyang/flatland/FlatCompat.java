package com.huziyang.flatland;

import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;

/**
 * The only place where a Minecraft version difference is allowed to surface. Every method here
 * has a different name or signature between the supported version lines; the shared core calls
 * them instead of the raw API.
 */
public interface FlatCompat {

    ResourceKey<Biome> biomeKey(String namespace, String path);

    String keyString(ResourceKey<Biome> key);

    Optional<Holder<Biome>> lookupBiome(MinecraftServer server, ResourceKey<Biome> key);

    Holder<Biome> sampleBiome(BiomeSource source, RandomState state, int quartX, int quartY, int quartZ);

    /**
     * Reusable sampler for bulk queries. Building one costs real work on some versions, so
     * per-column loops must hoist it instead of calling {@link #sampleBiome} each time.
     */
    Object biomeSampler(BiomeSource source, RandomState state);

    Holder<Biome> samplerBiome(Object sampler, int quartX, int quartY, int quartZ);

    int baseHeight(ChunkGenerator generator, int x, int z, LevelHeightAccessor level, RandomState state);

    int minY(ChunkAccess chunk);

    int maxY(ChunkAccess chunk);

    int minY(LevelHeightAccessor level);

    int height(LevelHeightAccessor level);

    void setBlock(ChunkAccess chunk, BlockPos pos, BlockState state);

    /**
     * Column value used by {@code getBaseColumn}; the concrete type moved between versions.
     * A null result means "solid, exact block unknown": newer versions keep only a solid/fluid
     * flag per cell, so callers must read null as a non-air, non-fluid block.
     */
    BlockState columnBlockAt(Object column, int y);

    /** Rebuilds a column from {@link #columnBlockAt} values; null entries stay solid. */
    Object columnCreate(int minY, int height, BlockState[] blocks);

    BlockPos sharedSpawn(ServerLevel level);

    void setSpawn(ServerLevel level, BlockPos pos);

    SpawnFlag spawnFlag(ServerLevel level);

    /**
     * Command gate for /flatland. Versions before the permission rewrite only expose
     * {@code hasPermission(int)}, and the rewritten ones reject plain lambdas, so each line
     * hands back the predicate its command system accepts.
     */
    Predicate<CommandSourceStack> moderatorPredicate();


    static FlatCompat get() {
        FlatCompat value = Inst.INSTANCE;
        if (value == null) {
            throw new IllegalStateException("Flatland platform adapter is not installed");
        }
        return value;
    }

    static void install(FlatCompat value) {
        Inst.INSTANCE = value;
    }

    /** Writable "spawn already handled" flag; the storage format differs per version. */
    interface SpawnFlag {
        boolean applied();

        void markApplied();
    }

    final class Inst {
        private static volatile FlatCompat INSTANCE;

        private Inst() {
        }
    }
}
