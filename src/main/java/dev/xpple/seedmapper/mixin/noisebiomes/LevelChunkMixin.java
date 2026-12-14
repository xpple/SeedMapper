package dev.xpple.seedmapper.mixin.noisebiomes;

import dev.xpple.seedmapper.interfaces.ILevelChunk;
import net.minecraft.util.debug.DebugValueSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LevelChunk.class)
public abstract class LevelChunkMixin extends ChunkAccess implements DebugValueSource, ILevelChunk {
    @Unique
    private int @Nullable [][] noiseBiomes = null;

    public LevelChunkMixin(ChunkPos chunkPos, UpgradeData upgradeData, LevelHeightAccessor levelHeightAccessor, PalettedContainerFactory containerFactory, long inhabitedTime, LevelChunkSection @Nullable [] sections, @Nullable BlendingData blendingData) {
        super(chunkPos, upgradeData, levelHeightAccessor, containerFactory, inhabitedTime, sections, blendingData);
    }

    @Override
    public void seedmapper$setNoiseBiomes(int[][] noiseBiomes) {
        this.noiseBiomes = noiseBiomes;
    }

    @Override
    public int @Nullable [][] seedmapper$getNoiseBiomes() {
        return this.noiseBiomes;
    }
}
