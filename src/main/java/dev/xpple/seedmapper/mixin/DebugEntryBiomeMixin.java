package dev.xpple.seedmapper.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugEntryBiome;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(DebugEntryBiome.class)
public abstract class DebugEntryBiomeMixin implements DebugScreenEntry {
    @Shadow @Final private static Identifier GROUP;

    @Shadow
    private static String printBiome(Holder<Biome> biome) {
        throw new AssertionError();
    }

    @WrapOperation(method = "display", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/debug/DebugScreenDisplayer;addLine(Ljava/lang/String;)V"))
    private void addNoiseBiomeLine(DebugScreenDisplayer instance, String biomeLine, Operation<Void> original, DebugScreenDisplayer displayer, @Local(name = "minecraft") Minecraft minecraft, @Local(name = "feetPos") BlockPos feetPos) {
        if (!FabricLoader.getInstance().isDevelopmentEnvironment()) {
            original.call(instance, biomeLine);
            return;
        }
        //noinspection DataFlowIssue, target does minecraft.level != null
        displayer.addToGroup(GROUP, List.of(
            biomeLine,
            "Noise Biome: " + printBiome(minecraft.level.getNoiseBiome(QuartPos.fromBlock(feetPos.getX()), QuartPos.fromBlock(feetPos.getY()), QuartPos.fromBlock(feetPos.getZ())))
        ));
    }
}
