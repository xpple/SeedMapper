package dev.xpple.seedmapper.mixin.noisebiomes;

import dev.xpple.seedmapper.feature.NoiseBiomesCache;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundChunksBiomesPacket;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    @Inject(method = "handleLevelChunkWithLight", slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V", shift = At.Shift.AFTER)), at = @At("RETURN"))
    private void afterChunk(ClientboundLevelChunkWithLightPacket packet, CallbackInfo ci) {
        NoiseBiomesCache.attach((ClientPacketListener) (Object) this, packet.x(), packet.z());
    }

    @Inject(method = "handleChunksBiomes", slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V", shift = At.Shift.AFTER)), at = @At("RETURN"))
    private void afterBiomes(ClientboundChunksBiomesPacket packet, CallbackInfo ci) {
        ClientPacketListener listener = (ClientPacketListener) (Object) this;
        for (ClientboundChunksBiomesPacket.ChunkBiomeData entry : packet.chunkBiomeData()) {
            NoiseBiomesCache.attach(listener, entry.pos().x(), entry.pos().z());
        }
    }
}
