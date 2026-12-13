package com.github.alexthe666.iceandfire.loot;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;

public class IafLootRegistry {

    // Port: LootItemFunctionType was removed; loot function types are now registered as their MapCodec
    public static MapCodec<? extends LootItemFunction> CUSTOMIZE_TO_DRAGON;
    public static MapCodec<? extends LootItemFunction> CUSTOMIZE_TO_SERPENT;

    private static MapCodec<? extends LootItemFunction> register(String p_237451_0_, MapCodec<? extends LootItemFunction> p_237451_1_) {
        return Registry.register(BuiltInRegistries.LOOT_FUNCTION_TYPE, Identifier.parse(p_237451_0_), p_237451_1_);
    }

    public static void init() {
        CUSTOMIZE_TO_DRAGON = register("iceandfire:customize_to_dragon", CustomizeToDragon.CODEC);
        CUSTOMIZE_TO_SERPENT = register("iceandfire:customize_to_sea_serpent", CustomizeToSeaSerpent.CODEC);
    }

}
