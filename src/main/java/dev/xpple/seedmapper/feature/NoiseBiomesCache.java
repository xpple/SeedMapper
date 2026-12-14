package dev.xpple.seedmapper.feature;

import com.viaversion.viafabricplus.ViaFabricPlus;
import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.minecraft.chunks.DataPalette;
import dev.xpple.seedmapper.interfaces.ILevelChunk;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

public final class NoiseBiomesCache {
    private NoiseBiomesCache() {
    }

    private static final Map<UserConnection, Map<ChunkPos, Deque<int[][]>>> pending = new WeakHashMap<>();

    public static synchronized void capture(UserConnection connection, int x, int z, DataPalette[] biomes) {
        int[][] samples = new int[biomes.length][64];
        for (int section = 0; section < biomes.length; section++) {
            for (int i = 0; i < 64; i++) {
                samples[section][i] = biomes[section].idAt(i);
            }
        }

        pending.computeIfAbsent(connection, _ -> new HashMap<>())
            .computeIfAbsent(new ChunkPos(x, z), _ -> new ArrayDeque<>())
            .addLast(samples);
    }

    private static synchronized int @Nullable [][] take(UserConnection connection, int x, int z) {
        Map<ChunkPos, Deque<int[][]>> chunks = pending.get(connection);
        if (chunks == null) {
            return null;
        }

        ChunkPos pos = new ChunkPos(x, z);
        Deque<int[][]> queue = chunks.get(pos);
        if (queue == null) {
            return null;
        }

        int[][] samples = queue.removeFirst();
        if (queue.isEmpty()) {
            chunks.remove(pos);
        }
        if (chunks.isEmpty()) {
            pending.remove(connection);
        }
        return samples;
    }

    public static void attach(ClientPacketListener listener, int x, int z) {
        UserConnection connection = ViaFabricPlus.api().protocolTranslation().userConnection(listener.getConnection());
        if (connection == null) {
            return;
        }

        // consume even when vanilla discards the chunk
        int[][] samples = take(connection, x, z);
        ClientLevel level = listener.getLevel();
        if (samples == null || level == null) {
            return;
        }

        LevelChunk chunk = level.getChunkSource().getChunk(x, z, false);
        if (chunk != null) {
            ((ILevelChunk) chunk).seedmapper$setNoiseBiomes(samples);
        }
    }
}
