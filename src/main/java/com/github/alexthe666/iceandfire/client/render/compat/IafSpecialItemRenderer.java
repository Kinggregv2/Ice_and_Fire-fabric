package com.github.alexthe666.iceandfire.client.render.compat;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Port: Forge's {@code IClientItemExtensions#getCustomRenderer} (BlockEntityWithoutLevelRenderer) became a 26.3
 * special item model ({@code "type": "iceandfire:<name>"} inside a {@code minecraft:special} item model).
 * <p>
 * 26.3 no longer passes the display context to special renderers; {@code SpecialModelWrapperMixin} stores it in
 * {@link #CURRENT_CONTEXT} while the item model is resolved, so it is part of the extracted argument.
 */
public class IafSpecialItemRenderer implements SpecialModelRenderer<IafSpecialItemRenderer.Argument> {
    public static final ThreadLocal<ItemDisplayContext> CURRENT_CONTEXT = ThreadLocal.withInitial(() -> ItemDisplayContext.NONE);
    private final BlockEntityWithoutLevelRenderer renderer;

    public record Argument(ItemStack stack, ItemDisplayContext context) {
    }

    public IafSpecialItemRenderer(BlockEntityWithoutLevelRenderer renderer) {
        this.renderer = renderer;
    }

    /**
     * Registers a special model renderer type {@code iceandfire:<name>}.
     */
    public static void register(String name, Supplier<BlockEntityWithoutLevelRenderer> renderer) {
        Unbaked unbaked = new Unbaked(renderer);
        unbaked.codec = MapCodec.unit(unbaked);
        SpecialModelRenderers.ID_MAPPER.put(Identifier.fromNamespaceAndPath(IceAndFire.MODID, name), unbaked.codec);
    }

    @Override
    public void submit(@Nullable Argument argument, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor) {
        if (argument == null) {
            return;
        }
        SubmitBufferSource buffer = new SubmitBufferSource(outlineColor);
        renderer.renderByItem(argument.stack(), argument.context(), new PoseStack(), buffer, lightCoords, overlayCoords);
        buffer.flush(submitNodeCollector, poseStack, null);
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        output.accept(new Vector3f(0.0F, 0.0F, 0.0F));
        output.accept(new Vector3f(1.0F, 1.0F, 1.0F));
    }

    @Override
    public @Nullable Argument extractArgument(ItemStack stack) {
        return new Argument(stack.copy(), CURRENT_CONTEXT.get());
    }

    public static final class Unbaked implements SpecialModelRenderer.Unbaked<Argument> {
        private final Supplier<BlockEntityWithoutLevelRenderer> renderer;
        private MapCodec<Unbaked> codec;

        private Unbaked(Supplier<BlockEntityWithoutLevelRenderer> renderer) {
            this.renderer = renderer;
        }

        @Override
        public @Nullable SpecialModelRenderer<Argument> bake(SpecialModelRenderer.BakingContext context) {
            return new IafSpecialItemRenderer(renderer.get());
        }

        @Override
        public MapCodec<Unbaked> type() {
            return codec;
        }
    }
}
