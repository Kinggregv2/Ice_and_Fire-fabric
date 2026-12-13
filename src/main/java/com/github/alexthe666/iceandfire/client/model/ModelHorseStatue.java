package com.github.alexthe666.iceandfire.client.model;

import net.minecraft.client.model.animal.equine.HorseModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import org.jetbrains.annotations.NotNull;

// Port: HorseModel is render state based in 26.3
public class ModelHorseStatue extends HorseModel {

    public ModelHorseStatue(ModelPart part) {
        super(part);
    }

    @Override
    public void setupAnim(@NotNull EquineRenderState state) {

    }
}
