package com.huziyang.flatland;

import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.saveddata.SavedData;

public final class FlatCompat1211 implements FlatCompat {
    private static final String DATA_NAME = "flatland_spawn";
    private static final SavedData.Factory<Flag> FACTORY =
            new SavedData.Factory<>(Flag::new, Flag::load, DataFixTypes.LEVEL);

    @Override
    public ResourceKey<Biome> biomeKey(String namespace, String path) {
        return ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(namespace, path));
    }

    @Override
    public String keyString(ResourceKey<Biome> key) {
        return key.location().toString();
    }

    @Override
    public Optional<Holder<Biome>> lookupBiome(MinecraftServer server, ResourceKey<Biome> key) {
        return server.registryAccess().registryOrThrow(Registries.BIOME).getHolder(key);
    }

    @Override
    public Holder<Biome> sampleBiome(BiomeSource source, RandomState state, int quartX, int quartY, int quartZ) {
        return source.getNoiseBiome(quartX, quartY, quartZ, state.sampler());
    }

    @Override
    public int minY(ChunkAccess chunk) {
        return chunk.getMinBuildHeight();
    }

    @Override
    public int maxY(ChunkAccess chunk) {
        return chunk.getMaxBuildHeight();
    }

    @Override
    public int minY(LevelHeightAccessor level) {
        return level.getMinBuildHeight();
    }

    @Override
    public int height(LevelHeightAccessor level) {
        return level.getHeight();
    }

    @Override
    public void setBlock(ChunkAccess chunk, BlockPos pos, BlockState state) {
        chunk.setBlockState(pos, state, false);
    }

    @Override
    public BlockPos sharedSpawn(ServerLevel level) {
        return level.getSharedSpawnPos();
    }

    @Override
    public void setSpawn(ServerLevel level, BlockPos pos) {
        level.setDefaultSpawnPos(pos, 0.0F);
    }

    @Override
    public SpawnFlag spawnFlag(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, DATA_NAME);
    }

    @Override
    public boolean canModerate(CommandSourceStack source) {
        return source.hasPermission(2);
    }

    static final class Flag extends SavedData implements SpawnFlag {
        private boolean applied;

        static Flag load(CompoundTag tag) {
            Flag flag = new Flag();
            flag.applied = tag.getBoolean("applied");
            return flag;
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
            tag.putBoolean("applied", applied);
            return tag;
        }

        @Override
        public boolean applied() {
            return applied;
        }

        @Override
        public void markApplied() {
            applied = true;
            setDirty();
        }
    }
}
