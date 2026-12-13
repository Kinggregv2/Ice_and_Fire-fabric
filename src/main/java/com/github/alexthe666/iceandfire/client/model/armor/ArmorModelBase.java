package com.github.alexthe666.iceandfire.client.model.armor;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.jetbrains.annotations.NotNull;


// Port: HumanoidModel is render state based in 26.3 (rendered through the Fabric ArmorRenderer, see IafArmorRenderer)
public class ArmorModelBase extends HumanoidModel<HumanoidRenderState> {
    protected static float INNER_MODEL_OFFSET = 0.38F;
    protected static float OUTER_MODEL_OFFSET = 0.45F;
    public ArmorModelBase(ModelPart p_170677_) {
        super(p_170677_);
    }

    @Override
    public void setupAnim(@NotNull HumanoidRenderState entityIn) {
        if (entityIn instanceof ArmorStandRenderState armorStand) {
            this.head.xRot = ((float) Math.PI / 180F) * armorStand.headPose.x();
            this.head.yRot = ((float) Math.PI / 180F) * armorStand.headPose.y();
            this.head.zRot = ((float) Math.PI / 180F) * armorStand.headPose.z();
            this.body.xRot = ((float) Math.PI / 180F) * armorStand.bodyPose.x();
            this.body.yRot = ((float) Math.PI / 180F) * armorStand.bodyPose.y();
            this.body.zRot = ((float) Math.PI / 180F) * armorStand.bodyPose.z();
            this.leftArm.xRot = ((float) Math.PI / 180F) * armorStand.leftArmPose.x();
            this.leftArm.yRot = ((float) Math.PI / 180F) * armorStand.leftArmPose.y();
            this.leftArm.zRot = ((float) Math.PI / 180F) * armorStand.leftArmPose.z();
            this.rightArm.xRot = ((float) Math.PI / 180F) * armorStand.rightArmPose.x();
            this.rightArm.yRot = ((float) Math.PI / 180F) * armorStand.rightArmPose.y();
            this.rightArm.zRot = ((float) Math.PI / 180F) * armorStand.rightArmPose.z();
            this.leftLeg.xRot = ((float) Math.PI / 180F) * armorStand.leftLegPose.x();
            this.leftLeg.yRot = ((float) Math.PI / 180F) * armorStand.leftLegPose.y();
            this.leftLeg.zRot = ((float) Math.PI / 180F) * armorStand.leftLegPose.z();
            this.rightLeg.xRot = ((float) Math.PI / 180F) * armorStand.rightLegPose.x();
            this.rightLeg.yRot = ((float) Math.PI / 180F) * armorStand.rightLegPose.y();
            this.rightLeg.zRot = ((float) Math.PI / 180F) * armorStand.rightLegPose.z();
            this.hat.loadPose(this.head.storePose());
        } else {
            super.setupAnim(entityIn);
        }
    }

    //this.(?<name>.*).addChild\(this.(?<name2>.*)\);
    //partdefinition.getChild("${name}").addOrReplaceChild("${name2},

    //this.(?<name>.*) = new AdvancedModelBox\(.*, (?<texX>[0-9]*), (?<texY>[0-9]*)\);
    //.addOrReplaceChild("${name}", CubeListBuilder.create().texOffs(${texX}, ${texY})

    //this.(?<name>.*).setPos\((?<x>.*), (?<y>.*), (?<z>.*)\);
    //PartPose.offsetAndRotation(${x}, ${y}, ${z},

    //this.(?<name>.*).addBox\((?<x>.*), (?<y>.*), (?<z>.*), (?<u>.*), (?<v>.*), (?<w>.*), 0.0F\);
    //.addBox(${x}, ${y}, ${z}, ${u}, ${v}, ${w})

    //(?<main>.addOrReplaceChild\("(?<name>.*)", Cube.*)\n.*(?<part>PartPose.*)\n.*(?<box>addBox.*)\n.*this.setRotateAngle\(.*\k<name>.*, (?<aX>.*), (?<aY>.*), (?<aZ>.*)\);
    //${main}.${box}, ${part}${aX}, ${aY}, ${aZ}));

    //(?<main>.addOrReplaceChild\("(?<name>.*)", Cube.*)\n.*(?<part>PartPose.*)\n.*(?<box>addBox.*\));\n
    //${main}.${box}, ${part});
}
