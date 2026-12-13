package com.github.alexthe666.iceandfire.item;

import com.github.alexthe666.iceandfire.compat.forge.RegistrationContext;
import net.minecraft.world.item.Item;

public class ItemFishingSpear extends Item {

    public ItemFishingSpear() {
        super(RegistrationContext.itemProps().durability(64));
    }
}
