package com.huziyang.flatland;

import com.mojang.serialization.Codec;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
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
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelData;

public final class FlatCompat2612 implements FlatCompat {
    private static final SavedDataType<Flag> SPAWN = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(Flatland.MOD_ID, "spawn"),
            Flag::new,
            Flag.CODEC,
            DataFixTypes.LEVEL);

    @Override
    public ResourceKey<Biome> biomeKey(String namespace, String path) {
        return ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(namespace, path));
    }

    @Override
    public String keyString(ResourceKey<Biome> key) {
        return key.identifier().toString();
    }

    @Override
    public Optional<Holder<Biome>> lookupBiome(MinecraftServer server, ResourceKey<Biome> key) {
        return server.registryAccess().lookupOrThrow(Registries.BIOME).get(key)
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
        return chunk.getMinY();
    }

    @Override
    public int maxY(ChunkAccess chunk) {
        return chunk.getMinY() + chunk.getHeight();
    }

    @Override
    public int minY(LevelHeightAccessor level) {
        return level.getMinY();
    }

    @Override
    public int height(LevelHeightAccessor level) {
        return level.getHeight();
    }

    @Override
    public void setBlock(ChunkAccess chunk, BlockPos pos, BlockState state) {
        chunk.setBlockState(pos, state, 2);
    }

    @Override
    public BlockPos sharedSpawn(ServerLevel level) {
        return level.getRespawnData().pos();
    }

    @Override
    public void setSpawn(ServerLevel level, BlockPos pos) {
        level.setRespawnData(LevelData.RespawnData.of(level.dimension(), pos, 0.0F, 0.0F));
    }

    @Override
    public SpawnFlag spawnFlag(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(SPAWN);
    }


    @Override
    public Predicate<CommandSourceStack> moderatorPredicate() {
        return Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_MODERATOR));
    }

    static final class Flag extends SavedData implements SpawnFlag {
        static final Codec<Flag> CODEC = Codec.BOOL.xmap(
                applied -> {
                    Flag flag = new Flag();
                    flag.applied = applied;
                    return flag;
                },
                flag -> flag.applied);
        private boolean applied;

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
