package com.github.alexthe666.iceandfire.client.model;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.jetbrains.annotations.NotNull;

// Port: HumanoidModel is render state based in 26.3; the statue keeps the (unanimated) default pose
public class ModelStonePlayer extends HumanoidModel<HumanoidRenderState> {

    public ModelStonePlayer(ModelPart p_170677_) {
        super(p_170677_);
    }

    @Override
    public void setupAnim(@NotNull HumanoidRenderState state) {
    }
}
