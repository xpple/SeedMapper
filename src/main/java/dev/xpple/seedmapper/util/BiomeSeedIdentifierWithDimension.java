package dev.xpple.seedmapper.util;

import it.unimi.dsi.fastutil.HashCommon;

public record BiomeSeedIdentifierWithDimension(BiomeSeedIdentifier biomeSeedIdentifier, int dimension) {
    public BiomeSeedIdentifierWithDimension(long seed, int dimension, int version, int generatorFlags) {
        this(new BiomeSeedIdentifier(seed, version, generatorFlags), dimension);
    }

    public long seed() {
        return this.biomeSeedIdentifier.seed();
    }

    public int version() {
        return this.biomeSeedIdentifier.version();
    }

    public int generatorFlags() {
        return this.biomeSeedIdentifier.generatorFlags();
    }

    @Override
    public int hashCode() {
        long key = ((long)this.biomeSeedIdentifier.hashCode() << 32) + this.dimension;
        return Long.hashCode(HashCommon.murmurHash3(key));
    }
}
