package dev.xpple.seedmapper.interfaces;

import org.jspecify.annotations.Nullable;

public interface ILevelChunk {
    default void seedmapper$setNoiseBiomes(int[][] noiseBiomes) {
        throw new AssertionError();
    }

    default int @Nullable [][] seedmapper$getNoiseBiomes() {
        throw new AssertionError();
    }
}
