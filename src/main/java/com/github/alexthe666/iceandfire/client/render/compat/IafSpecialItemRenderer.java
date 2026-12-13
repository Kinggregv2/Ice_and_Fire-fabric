package com.github.alexthe666.iceandfire.client.render.compat;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Port: Forge's {@code IClientItemExtensions#getCustomRenderer} (BlockEntityWithoutLevelRenderer) became a 26.3
 * special item model ({@code "type": "iceandfire:legacy_item"} inside a {@code minecraft:special} item model).
 * <p>
 * Item model JSON: {@code {"type":"minecraft:special","base":"iceandfire:item/<item>","model":{"type":"iceandfire:legacy_item","renderer":"<name>","display_context":"gui"}}}.
 * 26.3 no longer passes the display context to special renderers, so the item model selects on
 * {@code minecraft:display_context} and passes it here ({@code display_context}, default {@code none}).
 */
public class IafSpecialItemRenderer implements SpecialModelRenderer<ItemStack> {
    private static final Map<String, Supplier<BlockEntityWithoutLevelRenderer>> RENDERERS = new HashMap<>();
    private final BlockEntityWithoutLevelRenderer renderer;
    private final ItemDisplayContext context;

    public IafSpecialItemRenderer(BlockEntityWithoutLevelRenderer renderer, ItemDisplayContext context) {
        this.renderer = renderer;
        this.context = context;
    }

    public static void registerRenderer(String name, Supplier<BlockEntityWithoutLevelRenderer> renderer) {
        RENDERERS.put(name, renderer);
    }

    public static void bootstrap() {
        SpecialModelRenderers.ID_MAPPER.put(Identifier.fromNamespaceAndPath(IceAndFire.MODID, "legacy_item"), Unbaked.MAP_CODEC);
    }

    @Override
    public void submit(@Nullable ItemStack stack, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor) {
        if (stack == null) {
            return;
        }
        SubmitBufferSource buffer = new SubmitBufferSource(submitNodeCollector, poseStack, null, outlineColor);
        renderer.renderByItem(stack, context, new PoseStack(), buffer, lightCoords, overlayCoords);
        buffer.flush();
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        output.accept(new Vector3f(0.0F, 0.0F, 0.0F));
        output.accept(new Vector3f(1.0F, 1.0F, 1.0F));
    }

    @Override
    public @Nullable ItemStack extractArgument(ItemStack stack) {
        return stack.copy();
    }

    public record Unbaked(String renderer, ItemDisplayContext displayContext) implements SpecialModelRenderer.Unbaked<ItemStack> {
        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.STRING.fieldOf("renderer").forGetter(Unbaked::renderer),
                ItemDisplayContext.CODEC.optionalFieldOf("display_context", ItemDisplayContext.NONE).forGetter(Unbaked::displayContext)
        ).apply(instance, Unbaked::new));

        @Override
        public @Nullable SpecialModelRenderer<ItemStack> bake(SpecialModelRenderer.BakingContext context) {
            Supplier<BlockEntityWithoutLevelRenderer> supplier = RENDERERS.get(renderer);
            if (supplier == null) {
                IceAndFire.LOGGER.warn("Unknown Ice and Fire item renderer {}", renderer);
                return null;
            }
            return new IafSpecialItemRenderer(supplier.get(), displayContext);
        }

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }
    }
}
