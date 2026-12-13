package com.github.alexthe666.iceandfire.item;

import com.github.alexthe666.iceandfire.compat.forge.RegistrationContext;
import net.minecraft.world.item.Item;

public class ItemDragonStaff extends Item {
    public ItemDragonStaff() {
        super(RegistrationContext.itemProps().stacksTo(1));
    }
}
