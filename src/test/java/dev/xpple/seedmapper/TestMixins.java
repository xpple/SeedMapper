package dev.xpple.seedmapper;

import org.junit.jupiter.api.Test;
import org.spongepowered.asm.mixin.MixinEnvironment;

public class TestMixins {
    @Test
    public void testMixins() {
        MixinEnvironment.getCurrentEnvironment().audit();
    }
}
