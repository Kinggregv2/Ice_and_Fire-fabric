package com.github.alexthe666.iceandfire.client.render.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.HumanoidArm;

/**
 * Port: 1.20.1 {@code net.minecraft.client.model.ArmedModel} (entity based models).
 */
public interface ArmedModel {
    void translateToHand(HumanoidArm side, PoseStack poseStack);
}
