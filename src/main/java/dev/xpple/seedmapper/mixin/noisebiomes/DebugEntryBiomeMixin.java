package dev.xpple.seedmapper.mixin.noisebiomes;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.viaversion.viaversion.api.Via;
import dev.xpple.seedmapper.command.CustomClientCommandSource;
import dev.xpple.seedmapper.interfaces.ILevelChunk;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugEntryBiome;
import net.minecraft.client.gui.components.debug.DebugFact;
import net.minecraft.client.gui.components.debug.DebugGroup;
import net.minecraft.client.gui.components.debug.DebugGroups;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

import java.util.OptionalLong;
import java.util.function.Consumer;

@Mixin(DebugEntryBiome.class)
public abstract class DebugEntryBiomeMixin implements DebugScreenEntry {
    @Shadow
    private static String printBiome(Holder<Biome> biome) {
        throw new AssertionError();
    }

    @WrapOperation(method = "display", slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=Biome")), at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/debug/DebugScreenDisplayer;addFactToGroup(Lnet/minecraft/client/gui/components/debug/DebugGroup;Ljava/lang/String;Ljava/util/function/Consumer;)V"))
    private void addNoiseBiomeLine(DebugScreenDisplayer displayer, DebugGroup debugGroup, String name, Consumer<DebugFact> debugFact, Operation<Void> original, @Local(name = "minecraft") Minecraft minecraft, @Local(name = "feetPos") BlockPos feetPos) {
        if (Via.getConfig().emulate26_3BiomeZoom()) {
            addNoiseBiomeLineBiomeZoom(displayer, debugGroup, name, debugFact, original, minecraft, feetPos);
        } else {
            addNoiseBiomeLineNoBiomeZoom(displayer, debugGroup, name, debugFact, original, minecraft, feetPos);
        }
    }

    @Unique
    private void addNoiseBiomeLineBiomeZoom(DebugScreenDisplayer displayer, DebugGroup debugGroup, String name, Consumer<DebugFact> debugFact, Operation<Void> original, Minecraft minecraft, BlockPos feetPos) {
        // when the config is enabled
        // - to get noise biomes, use the biomes stored on the chunk (`seedmapper$getNoiseBiomes`)
        // - to get 1:1 biomes, use the approximation from `getBiome`

        ChunkPos chunkPos = ChunkPos.containing(feetPos);
        assert minecraft.level != null; // target does minecraft.level != null
        LevelChunk levelChunk = minecraft.level.getChunkSource().getChunk(chunkPos.x(), chunkPos.z(), false);
        if (levelChunk == null) {
            original.call(displayer, debugGroup, name, debugFact);
            return;
        }
        int[][] noiseBiomes = ((ILevelChunk) levelChunk).seedmapper$getNoiseBiomes();
        if (noiseBiomes == null) {
            original.call(displayer, debugGroup, name, debugFact);
            return;
        }
        int sectionIndex = levelChunk.getSectionIndex(feetPos.getY());
        if (sectionIndex < 0 || sectionIndex >= noiseBiomes.length) {
            original.call(displayer, debugGroup, name, debugFact);
            return;
        }
        int quartX = QuartPos.quartLocal(QuartPos.fromBlock(feetPos.getX()));
        int quartY = QuartPos.quartLocal(QuartPos.fromBlock(feetPos.getY()));
        int quartZ = QuartPos.quartLocal(QuartPos.fromBlock(feetPos.getZ()));

        int biomeIndex = (quartY << 4) | (quartZ << 2) | quartX;
        int biomeId = noiseBiomes[sectionIndex][biomeIndex];
        levelChunk.getLevel().registryAccess().lookupOrThrow(Registries.BIOME).get(biomeId)
            .ifPresent(biome -> displayer.addFactToGroup(DebugGroups.POSITION, "Noise Biome", fact -> fact.value(printBiome(biome))));
        original.call(displayer, debugGroup, name, debugFact);
    }

    @Unique
    private void addNoiseBiomeLineNoBiomeZoom(DebugScreenDisplayer displayer, DebugGroup debugGroup, String name, Consumer<DebugFact> debugFact, Operation<Void> original, Minecraft minecraft, BlockPos feetPos) {
        // when the config is disabled
        // - to get noise biomes, just call `getBiome`, since the entire 4x4x4 quart is filled with the noise biome
        // - to get 1:1 biomes, use biome zoom seed and noise biomes from above

        OptionalLong optionalBiomeZoomSeed = CustomClientCommandSource.getBiomeZoomSeed();
        if (optionalBiomeZoomSeed.isEmpty()) {
            original.call(displayer, debugGroup, name, debugFact);
            return;
        }
        ClientLevel level = minecraft.level;
        assert level != null; // target does minecraft.level != null
        BiomeManager biomeManager = new BiomeManager((quartX, quartY, quartZ) -> level.getBiome(QuartPos.toBlock(quartX), QuartPos.toBlock(quartY), QuartPos.toBlock(quartZ)), optionalBiomeZoomSeed.getAsLong());
        Holder<Biome> biome = biomeManager.getBiome(feetPos);
        displayer.addFactToGroup(DebugGroups.POSITION, "Noise Biome", fact -> fact.value(printBiome(level.getBiome(feetPos))));
        displayer.addFactToGroup(DebugGroups.POSITION, "Biome", fact -> fact.value(printBiome(biome)));
    }
}
