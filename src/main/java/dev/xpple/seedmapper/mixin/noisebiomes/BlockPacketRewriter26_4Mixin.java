package dev.xpple.seedmapper.mixin.noisebiomes;

import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.minecraft.chunks.DataPalette;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import com.viaversion.viaversion.protocols.v26_3to26_4.rewriter.BlockPacketRewriter26_4;
import dev.xpple.seedmapper.feature.NoiseBiomesCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockPacketRewriter26_4.class)
public class BlockPacketRewriter26_4Mixin {
    @Inject(method = "upgradeBiomes", at = @At("HEAD"))
    private void captureNoiseBiomes(UserConnection connection, DataPalette[] biomes, int chunkX, int chunkZ, CallbackInfo ci) {
        if (connection.getProtocolInfo().serverProtocolVersion().olderThan(ProtocolVersion.v1_15)) {
            return;
        }
        if (connection.getProtocolInfo().serverProtocolVersion().newerThanOrEqualTo(ProtocolVersion.v26_4)) {
            return;
        }

        NoiseBiomesCache.capture(connection, chunkX, chunkZ, biomes);
    }
}
