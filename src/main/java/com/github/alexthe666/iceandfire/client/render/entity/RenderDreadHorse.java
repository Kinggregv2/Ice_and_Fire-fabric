package com.github.alexthe666.iceandfire.client.render.entity;

import com.github.alexthe666.iceandfire.entity.EntityDreadHorse;
import net.minecraft.client.model.animal.equine.HorseModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.AbstractHorseRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

/**
 * Port: the vanilla HorseModel is render state based in 26.3, so this renderer is a vanilla horse renderer (same
 * model layer and texture). The 1.20.1 LayerGenericGlowing (eyes render type with the parent model) is the vanilla
 * EyesLayer. The adult model is also used for babies, like the 1.20.1 renderer did (no separate baby model).
 */
public class RenderDreadHorse extends AbstractHorseRenderer<EntityDreadHorse, EquineRenderState, HorseModel> {
    public static final Identifier TEXTURE = Identifier.parse("iceandfire:textures/models/dread/dread_knight_horse.png");
    public static final Identifier TEXTURE_EYES = Identifier.parse("iceandfire:textures/models/dread/dread_knight_horse_eyes.png");
    private static final RenderType EYES = RenderTypes.eyes(TEXTURE_EYES);

    public RenderDreadHorse(EntityRendererProvider.Context context) {
        super(context, new HorseModel(context.bakeLayer(ModelLayers.HORSE)), new HorseModel(context.bakeLayer(ModelLayers.HORSE)));
        this.addLayer(new EyesLayer<>(this) {
            @Override
            public @NotNull RenderType renderType() {
                return EYES;
            }
        });
    }

    @Override
    public EquineRenderState createRenderState() {
        return new EquineRenderState();
    }

    @Override
    public @NotNull Identifier getTextureLocation(@NotNull EquineRenderState state) {
        return TEXTURE;
    }
}
