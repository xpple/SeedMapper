package dev.xpple.seedmapper.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import dev.xpple.seedmapper.SeedMapper;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class NoDepthLayer {
    private NoDepthLayer() {
    }

    // mirrors the base of RenderPipelines#lines
    private static final RenderPipeline.Snippet LINES_SNIPPET = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
        .withVertexShader("core/rendertype_lines")
        .withFragmentShader("core/rendertype_lines")
        .withCull(false)
        .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH)
        .withPrimitiveTopology(PrimitiveTopology.LINES)
        .buildSnippet();

    private static final RenderPipeline LINES_NO_DEPTH_PIPELINE = RenderPipeline.builder(LINES_SNIPPET)
        .withLocation(Identifier.fromNamespaceAndPath(SeedMapper.MOD_ID, "pipeline/lines_no_depth"))
        .withColorTargetState(ColorTargetState.DEFAULT)
        .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, true))
        .build();

    private static final Map<OitStage, RenderPipeline> LINES_NO_DEPTH_OIT_PIPELINES = Util.make(new EnumMap<>(OitStage.class), map -> {
        for (OitStage stage : OitStage.values()) {
            RenderPipeline.Snippet stageSnippet = switch (stage) {
                case DEPTH_BOUNDS -> RenderPipelines.OIT_DEPTH_BOUNDS_SNIPPET;
                case TRANSMITTANCE -> RenderPipelines.OIT_TRANSMITTANCE_SNIPPET;
                case ACCUMULATE -> RenderPipelines.OIT_ACCUMULATE_SNIPPET;
            };
            map.put(stage, RenderPipeline.builder(LINES_SNIPPET, stageSnippet)
                .withLocation(Identifier.fromNamespaceAndPath(SeedMapper.MOD_ID, "pipeline/oit_" + stage.name().toLowerCase(Locale.ROOT) + "_lines_no_depth"))
                // must come after the stage snippet, which sets its own depth test
                .withDepthStencilState(Optional.empty())
                .build());
        }
    });

    public static final RenderType LINES_NO_DEPTH_LAYER = RenderType.create(SeedMapper.MOD_ID + "_no_depth",
        RenderSetup.builder(stage -> stage == null ? LINES_NO_DEPTH_PIPELINE : LINES_NO_DEPTH_OIT_PIPELINES.get(stage))
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .createRenderSetup()
    );
}
