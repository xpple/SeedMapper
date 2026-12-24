package dev.xpple.seedmapper.seedmap;

import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;

public record Tile(TilePos pos, AbstractTexture texture) {

    public Tile(TilePos pos, long seed, int dimension) {
        this(pos, new DynamicTexture("Tile %s %s (%d/%d)".formatted(pos.x(), pos.z(), seed, dimension), TilePos.SIZE_PIXELS, TilePos.SIZE_PIXELS, true));
    }

    public void close() {
        if (this.texture instanceof DynamicTexture dynamicTexture) {
            dynamicTexture.close();
        }
    }
}
