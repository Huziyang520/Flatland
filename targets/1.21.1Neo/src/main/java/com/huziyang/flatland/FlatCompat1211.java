package com.huziyang.flatland;

import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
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
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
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
        return server.registryAccess().registryOrThrow(Registries.BIOME).getHolder(key)
                .map(reference -> (Holder<Biome>) reference);
    }

    @Override
    public Holder<Biome> sampleBiome(BiomeSource source, RandomState state, int quartX, int quartY, int quartZ) {
        return source.getNoiseBiome(quartX, quartY, quartZ, state.sampler());
    }

    @Override
    public int baseHeight(ChunkGenerator generator, int x, int z, LevelHeightAccessor level, RandomState state) {
        return generator.getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE, level, state);
    }

    @Override
    public Object biomeSampler(BiomeSource source, RandomState state) {
        return new Object[] {source, state.sampler()};
    }

    @Override
    public Holder<Biome> samplerBiome(Object sampler, int quartX, int quartY, int quartZ) {
        Object[] parts = (Object[]) sampler;
        return ((BiomeSource) parts[0]).getNoiseBiome(quartX, quartY, quartZ, (Climate.Sampler) parts[1]);
    }

    @Override
    public BlockState columnBlockAt(Object column, int y) {
        return ((NoiseColumn) column).getBlock(y);
    }

    @Override
    public Object columnCreate(int minY, int height, BlockState[] blocks) {
        return new NoiseColumn(minY, blocks);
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
    public Predicate<CommandSourceStack> moderatorPredicate() {
        return source -> source.hasPermission(2);
    }
    static final class Flag extends SavedData implements SpawnFlag {
        private boolean applied;

        static Flag load(CompoundTag tag, HolderLookup.Provider registries) {
            Flag flag = new Flag();
            flag.applied = tag.getBoolean("applied");
            return flag;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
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
