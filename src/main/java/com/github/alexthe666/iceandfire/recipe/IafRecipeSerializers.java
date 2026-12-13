package com.github.alexthe666.iceandfire.recipe;

import net.minecraft.core.registries.Registries;
import com.github.alexthe666.iceandfire.IceAndFire;
import net.minecraft.world.item.crafting.RecipeSerializer;
import com.github.alexthe666.iceandfire.compat.forge.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import com.github.alexthe666.iceandfire.compat.forge.RegistryObject;

public class IafRecipeSerializers {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, IceAndFire.MODID);
    public static final RegistryObject<RecipeSerializer<?>> DRAGONFORGE_SERIALIZER = SERIALIZERS.register("dragonforge", DragonForgeRecipe.Serializer::new);

}
