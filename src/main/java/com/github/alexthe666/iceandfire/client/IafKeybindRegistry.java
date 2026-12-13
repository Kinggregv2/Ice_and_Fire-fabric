package com.github.alexthe666.iceandfire.client;

import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;

public class IafKeybindRegistry {
    public static KeyMapping dragon_fireAttack;
    public static KeyMapping dragon_strike;
    public static KeyMapping dragon_down;
    public static KeyMapping dragon_change_view;

    // Port: Fabric KeyMappingHelper instead of appending to Options#keyMappings; key categories are records now
    public static void init() {
        dragon_fireAttack = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.dragon_fireAttack", 82, KeyMapping.Category.GAMEPLAY));
        dragon_strike = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.dragon_strike", 71, KeyMapping.Category.GAMEPLAY));
        dragon_down = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.dragon_down", 88, KeyMapping.Category.GAMEPLAY));
        dragon_change_view = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.dragon_change_view", 296, KeyMapping.Category.MISC));
    }
}
