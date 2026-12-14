package dev.xpple.seedmapper;

import net.fabricmc.loader.api.FabricLoader;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;

import java.util.Set;

public class MixinConfigPlugin implements IMixinConfigPlugin {

    public static final boolean BARITONE_AVAILABLE = FabricLoader.getInstance().isModLoaded("baritone-meteor");
    public static final boolean VIAFABRICPLUS_AVAILABLE = FabricLoader.getInstance().isModLoaded("viafabricplus");

    private static final boolean IS_DEV_ENV = FabricLoader.getInstance().isDevelopmentEnvironment();

    // if Baritone is not loaded, do not load the Mixin
    private static final Set<String> BARITONE_MIXINS = Set.of(
        "dev.xpple.seedmapper.mixin.baritone.CustomGoalProcessMixin",
        "dev.xpple.seedmapper.mixin.baritone.PathingBehaviorMixin"
    );

    // if ViaFabricPlus is not loaded, do not load the Mixin
    private static final Set<String> VIAFABRICPLUS_MIXINS = Set.of(
        "dev.xpple.seedmapper.mixin.noisebiomes.BlockPacketRewriter26_4Mixin",
        "dev.xpple.seedmapper.mixin.noisebiomes.ClientPacketListenerMixin",
        "dev.xpple.seedmapper.mixin.noisebiomes.DebugEntryBiomeMixin"
    );

    // if not a dev env, do not load the Mixin
    private static final Set<String> DEV_ONLY_MIXINS = Set.of(
        "dev.xpple.seedmapper.mixin.RandomizableContainerMixin",
        "dev.xpple.seedmapper.mixin.ContainerEntityMixin",
        "dev.xpple.seedmapper.mixin.noisebiomes.BlockPacketRewriter26_4Mixin",
        "dev.xpple.seedmapper.mixin.noisebiomes.ClientPacketListenerMixin",
        "dev.xpple.seedmapper.mixin.noisebiomes.DebugEntryBiomeMixin"
    );

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (BARITONE_MIXINS.contains(mixinClassName) && !BARITONE_AVAILABLE) {
            return false;
        }
        if (VIAFABRICPLUS_MIXINS.contains(mixinClassName) && !VIAFABRICPLUS_AVAILABLE) {
            return false;
        }
        if (DEV_ONLY_MIXINS.contains(mixinClassName) && !IS_DEV_ENV) {
            return false;
        }
        return true;
    }
}
