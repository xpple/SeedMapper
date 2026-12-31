package dev.xpple.seedmapper.util;

import com.github.cubiomes.Cubiomes;
import com.google.gson.annotations.JsonAdapter;
import dev.xpple.seedmapper.config.VersionAdapter;
import it.unimi.dsi.fastutil.HashCommon;

// consider adding adapter for `generatorFlags`
public record BiomeSeedIdentifier(long seed, @JsonAdapter(VersionAdapter.class) int version, int generatorFlags) {
    public BiomeSeedIdentifier(long seed) {
        this(seed, Cubiomes.MC_UNDEF());
    }

    public BiomeSeedIdentifier(long seed, int version) {
        this(seed, version, 0);
    }

    public boolean hasVersion() {
        return this.version != Cubiomes.MC_UNDEF();
    }

    public boolean hasFlags() {
        return this.generatorFlags != 0;
    }

    public BiomeSeedIdentifier withVersion(int version) {
        return new BiomeSeedIdentifier(this.seed, version, this.generatorFlags);
    }

    public BiomeSeedIdentifier withGeneratorFlag(int generatorFlag) {
        return new BiomeSeedIdentifier(this.seed, this.version, this.generatorFlags | generatorFlag);
    }

    @Override
    public int hashCode() {
        // Cubiomes.MC_NEWEST() <= 2^6 for the foreseeable future
        long key = this.seed;
        key ^= ((long)this.version & ((1L << 6) - 1)) | ((long)this.generatorFlags << 6);
        return Long.hashCode(HashCommon.murmurHash3(key));
    }
}
