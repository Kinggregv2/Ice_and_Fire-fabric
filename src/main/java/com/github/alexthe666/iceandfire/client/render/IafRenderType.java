package com.github.alexthe666.iceandfire.client.render;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.client.render.tile.RenderDreadPortal;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import java.util.function.Function;

/**
 * Port: 1.20.1 RenderType/RenderStateShard composite states became 26.3 render pipelines + render setups.
 * Every pipeline reproduces the shader, blending, culling and depth state of the original composite state.
 */
public class IafRenderType {

    private static final Identifier STONE_TEXTURE = Identifier.parse("textures/block/stone.png");

    // RENDERTYPE_ENTITY_CUTOUT_NO_CULL_SHADER + GHOST_TRANSPARANCY (ONE, ONE_MINUS_SRC_ALPHA, ONE, ONE_MINUS_SRC_ALPHA) + NO_CULL
    public static final RenderPipeline GHOST_PIPELINE = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.ENTITY_SNIPPET)
        .withLocation(Identifier.fromNamespaceAndPath(IceAndFire.MODID, "pipeline/ghost"))
        .withShaderDefine("ALPHA_CUTOUT", 0.1F)
        .withShaderDefine("PER_FACE_LIGHTING")
        .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
        .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA))
        .withCull(false)
        .build());
    // RENDERTYPE_ENTITY_CUTOUT_NO_CULL_SHADER + TRANSLUCENT_TRANSPARENCY + NO_CULL
    public static final RenderPipeline GHOST_DAYTIME_PIPELINE = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.ENTITY_SNIPPET)
        .withLocation(Identifier.fromNamespaceAndPath(IceAndFire.MODID, "pipeline/ghost_day"))
        .withShaderDefine("ALPHA_CUTOUT", 0.1F)
        .withShaderDefine("PER_FACE_LIGHTING")
        .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
        .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
        .withCull(false)
        .build());
    // RENDERTYPE_BEACON_BEAM_SHADER + TRANSLUCENT_TRANSPARENCY + CULL (depth write kept, like the 1.20.1 composite state)
    public static final RenderPipeline ICE_PIPELINE = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.BEACON_BEAM_SNIPPET)
        .withLocation(Identifier.fromNamespaceAndPath(IceAndFire.MODID, "pipeline/ice"))
        .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
        .withCull(true)
        .build());
    // RENDERTYPE_ENTITY_CUTOUT_SHADER + TRANSLUCENT_TRANSPARENCY + EQUAL_DEPTH_TEST + NO_CULL
    public static final RenderPipeline STONE_CRACK_PIPELINE = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.ENTITY_SNIPPET)
        .withLocation(Identifier.fromNamespaceAndPath(IceAndFire.MODID, "pipeline/stone_crack"))
        .withShaderDefine("ALPHA_CUTOUT", 0.1F)
        .withShaderDefine("PER_FACE_LIGHTING")
        .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
        .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
        .withDepthStencilState(new DepthStencilState(CompareOp.EQUAL, true))
        .withCull(false)
        .build());
    // rendertype_dread_portal shader (POSITION_COLOR), TRANSLUCENT blend from the shader json, two textures
    public static final RenderPipeline DREAD_PORTAL_PIPELINE = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
        .withLocation(Identifier.fromNamespaceAndPath(IceAndFire.MODID, "pipeline/dread_portal"))
        .withBindGroupLayout(BindGroupLayouts.PROJECTION)
        .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
        .withVertexShader(Identifier.fromNamespaceAndPath(IceAndFire.MODID, "core/rendertype_dread_portal"))
        .withFragmentShader(Identifier.fromNamespaceAndPath(IceAndFire.MODID, "core/rendertype_dread_portal"))
        .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER1)
        .withShaderDefine("PORTAL_LAYERS", 5)
        .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
        .withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
        .withDepthStencilState(DepthStencilState.DEFAULT)
        .build());

    private static final RenderType DREADLANDS_PORTAL = RenderType.create("dreadlands_portal", RenderSetup.builder(DREAD_PORTAL_PIPELINE)
        .withTexture("Sampler0", RenderDreadPortal.DREAD_PORTAL_BACKGROUND)
        .withTexture("Sampler1", RenderDreadPortal.DREAD_PORTAL)
        .createRenderSetup());

    private static final Function<Identifier, RenderType> GHOST = Util.memoize(locationIn -> RenderType.create("ghost_iaf", RenderSetup.builder(GHOST_PIPELINE)
        .withTexture("Sampler0", locationIn).useLightmap().useOverlay().sortOnUpload().setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE).createRenderSetup()));
    private static final Function<Identifier, RenderType> GHOST_DAY = Util.memoize(locationIn -> RenderType.create("ghost_iaf_day", RenderSetup.builder(GHOST_DAYTIME_PIPELINE)
        .withTexture("Sampler0", locationIn).useLightmap().useOverlay().sortOnUpload().setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE).createRenderSetup()));
    private static final RenderType STONE_MOB = RenderType.create("stone_entity_type", RenderSetup.builder(RenderPipelines.ENTITY_CUTOUT_CULL)
        .withTexture("Sampler0", STONE_TEXTURE).useLightmap().useOverlay().sortOnUpload().setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE).createRenderSetup());
    private static final Function<Identifier, RenderType> ICE = Util.memoize(locationIn -> RenderType.create("ice_texture", RenderSetup.builder(ICE_PIPELINE)
        .withTexture("Sampler0", locationIn).useLightmap().useOverlay().sortOnUpload().setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE).createRenderSetup()));
    private static final Function<Identifier, RenderType> STONE_CRACK = Util.memoize(crackTex -> RenderType.create("stone_entity_type_crack", RenderSetup.builder(STONE_CRACK_PIPELINE)
        .withTexture("Sampler0", crackTex).useLightmap().useOverlay().sortOnUpload().createRenderSetup()));

    /**
     * Loads the class so the pipelines are registered before the game precompiles them.
     */
    public static void init() {
    }

    public static RenderType getGhost(Identifier locationIn) {
        return GHOST.apply(locationIn);
    }

    public static RenderType getGhostDaytime(Identifier locationIn) {
        return GHOST_DAY.apply(locationIn);
    }

    public static RenderType getDreadlandsPortal() {
        return DREADLANDS_PORTAL;
    }

    public static RenderType getStoneMobRenderType(float x, float y) {
        return STONE_MOB;
    }

    public static RenderType getIce(Identifier locationIn) {
        return ICE.apply(locationIn);
    }

    public static RenderType getStoneCrackRenderType(Identifier crackTex) {
        return STONE_CRACK.apply(crackTex);
    }
}
