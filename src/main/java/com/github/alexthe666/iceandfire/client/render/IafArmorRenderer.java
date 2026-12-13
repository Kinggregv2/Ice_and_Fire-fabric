package com.github.alexthe666.iceandfire.client.render;

import com.github.alexthe666.iceandfire.client.model.armor.ArmorModelBase;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Port: Forge's {@code IClientItemExtensions#getHumanoidArmorModel} for the Ice and Fire armors with custom models.
 * Like the 1.20.1 HumanoidArmorLayer, the wearer's model pose is copied onto the armor model (inner model for
 * helmet and leggings, outer model for chestplate and boots) and only the parts of the slot are visible.
 * <p>
 * The texture comes from the item's getArmorTexture (Forge {@code Item#getArmorTexture}); without one, the item's
 * equipment asset texture ({@code textures/entity/equipment/humanoid(_leggings)/<asset>.png}) is used.
 */
public class IafArmorRenderer implements ArmorRenderer {
    private final Function<Boolean, ? extends ArmorModelBase> modelFactory;
    // one model per slot: rendering is deferred and visibility is set per slot
    private final Map<EquipmentSlot, ArmorModelBase> models = new EnumMap<>(EquipmentSlot.class);

    private final java.util.function.BiFunction<ItemStack, EquipmentSlot, String> textureFunction;

    /**
     * @param textureFunction the item's getArmorTexture(stack, entity, slot, type) (Forge Item#getArmorTexture)
     */
    public IafArmorRenderer(Function<Boolean, ? extends ArmorModelBase> modelFactory, java.util.function.BiFunction<ItemStack, EquipmentSlot, String> textureFunction) {
        this.modelFactory = modelFactory;
        this.textureFunction = textureFunction;
    }

    private ArmorModelBase getModel(EquipmentSlot slot) {
        return models.computeIfAbsent(slot, s -> {
            ArmorModelBase model = modelFactory.apply(s == EquipmentSlot.LEGS || s == EquipmentSlot.HEAD);
            setPartVisibility(model, s);
            return model;
        });
    }

    // 1.20.1 HumanoidArmorLayer#setPartVisibility
    protected static void setPartVisibility(HumanoidModel<?> model, EquipmentSlot slot) {
        model.head.visible = false;
        model.hat.visible = false;
        model.body.visible = false;
        model.rightArm.visible = false;
        model.leftArm.visible = false;
        model.rightLeg.visible = false;
        model.leftLeg.visible = false;
        switch (slot) {
            case HEAD:
                model.head.visible = true;
                model.hat.visible = true;
                break;
            case CHEST:
                model.body.visible = true;
                model.rightArm.visible = true;
                model.leftArm.visible = true;
                break;
            case LEGS:
                model.body.visible = true;
                model.rightLeg.visible = true;
                model.leftLeg.visible = true;
                break;
            case FEET:
                model.rightLeg.visible = true;
                model.leftLeg.visible = true;
            default:
                break;
        }
    }

    public static Identifier getArmorTexture(ItemStack stack, EquipmentSlot slot) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable == null || equippable.assetId().isEmpty()) {
            return null;
        }
        String layer = slot == EquipmentSlot.LEGS ? "humanoid_leggings" : "humanoid";
        return equippable.assetId().get().identifier().withPath(path -> "textures/entity/equipment/" + layer + "/" + path + ".png");
    }

    @Override
    public void render(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, ItemStack stack, HumanoidRenderState humanoidRenderState, EquipmentSlot slot, int light, HumanoidModel<HumanoidRenderState> contextModel) {
        String path = textureFunction != null ? textureFunction.apply(stack, slot) : null;
        Identifier texture = path != null ? Identifier.parse(path) : getArmorTexture(stack, slot);
        if (texture == null) {
            return;
        }
        ArmorModelBase model = getModel(slot);
        boolean glint = stack.hasFoil();
        ArmorRenderer.submitTransformCopyingModel(contextModel, humanoidRenderState, model, humanoidRenderState, false, submitNodeCollector, poseStack,
            glint ? RenderTypes.armorCutoutNoCullGlint(texture) : RenderTypes.armorCutoutNoCull(texture), light, OverlayTexture.NO_OVERLAY, humanoidRenderState.outlineColor);
    }
}
