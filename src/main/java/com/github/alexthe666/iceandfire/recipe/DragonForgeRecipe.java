package com.github.alexthe666.iceandfire.recipe;

import com.github.alexthe666.iceandfire.entity.tile.TileEntityDragonforge;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;


/**
 * Port: recipes are codec based and no longer know their id (the Identifier recipeId / getId() were dropped; the id is
 * the RecipeHolder key). getToastSymbol / canCraftInDimensions / getResultItem(RegistryAccess) no longer exist.
 */
public class DragonForgeRecipe implements Recipe<TileEntityDragonforge> {
    private final Ingredient input;
    private final Ingredient blood;
    // Port: recipe results are ItemStackTemplate in 26.3 (item components are not bound while recipes load)
    private final ItemStackTemplate result;
    private final String dragonType;
    private final int cookTime;

    public DragonForgeRecipe(Ingredient input, Ingredient blood, ItemStackTemplate result, String dragonType, int cookTime) {
        this.input = input;
        this.blood = blood;
        this.result = result;
        this.dragonType = dragonType;
        this.cookTime = cookTime;
    }

    public Ingredient getInput() {
        return input;
    }

    public Ingredient getBlood() {
        return blood;
    }

    public int getCookTime() {
        return cookTime;
    }

    public String getDragonType() {
        return dragonType;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean matches(TileEntityDragonforge inv, Level worldIn) {
        return this.input.test(inv.getItem(0)) && this.blood.test(inv.getItem(1)) && this.dragonType.equals(inv.getTypeID());
    }

    public boolean isValidInput(ItemStack stack) {
        return this.input.test(stack);
    }

    public boolean isValidBlood(ItemStack blood) {
        return this.blood.test(blood);
    }

    public ItemStackTemplate getResultTemplate() {
        return result;
    }

    public ItemStack getResultItem() {
        return result.create();
    }

    @Override
    public ItemStack assemble(TileEntityDragonforge dragonforge) {
        return result.create();
    }

    @Override
    public boolean showNotification() {
        return true;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

    @Override
    @SuppressWarnings("unchecked")
    public RecipeSerializer<DragonForgeRecipe> getSerializer() {
        return (RecipeSerializer<DragonForgeRecipe>) IafRecipeSerializers.DRAGONFORGE_SERIALIZER.get();
    }

    @Override
    public RecipeType<DragonForgeRecipe> getType() {
        return IafRecipeRegistry.DRAGON_FORGE_TYPE.get();
    }

    /**
     * Port: was a Forge RecipeSerializer (fromJson / fromNetwork / toNetwork); same JSON fields
     * (dragon_type, input, blood, cook_time, result) and the same network field order.
     */
    public static class Serializer {
        public static final MapCodec<DragonForgeRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.STRING.fieldOf("dragon_type").forGetter(DragonForgeRecipe::getDragonType),
            Ingredient.CODEC.fieldOf("input").forGetter(DragonForgeRecipe::getInput),
            Ingredient.CODEC.fieldOf("blood").forGetter(DragonForgeRecipe::getBlood),
            Codec.INT.fieldOf("cook_time").forGetter(DragonForgeRecipe::getCookTime),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(DragonForgeRecipe::getResultTemplate)
        ).apply(i, (dragonType, input, blood, cookTime, result) -> new DragonForgeRecipe(input, blood, result, dragonType, cookTime)));

        public static final StreamCodec<RegistryFriendlyByteBuf, DragonForgeRecipe> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, DragonForgeRecipe::getCookTime,
            ByteBufCodecs.STRING_UTF8, DragonForgeRecipe::getDragonType,
            Ingredient.CONTENTS_STREAM_CODEC, DragonForgeRecipe::getInput,
            Ingredient.CONTENTS_STREAM_CODEC, DragonForgeRecipe::getBlood,
            ItemStackTemplate.STREAM_CODEC, DragonForgeRecipe::getResultTemplate,
            (cookTime, dragonType, input, blood, result) -> new DragonForgeRecipe(input, blood, result, dragonType, cookTime));

        public static RecipeSerializer<DragonForgeRecipe> create() {
            return new RecipeSerializer<>(CODEC, STREAM_CODEC);
        }
    }

}
