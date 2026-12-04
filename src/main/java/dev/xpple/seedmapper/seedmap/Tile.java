package dev.xpple.seedmapper.seedmap;

import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureResources;

public record Tile(TilePos pos, TextureHandle texture) {
    public void close() {
        if (this.texture instanceof TextureResources textureResources) {
            textureResources.close();
        }
    }
}
