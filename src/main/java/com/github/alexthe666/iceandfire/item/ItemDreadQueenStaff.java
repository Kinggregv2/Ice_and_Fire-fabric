package com.github.alexthe666.iceandfire.item;

import com.github.alexthe666.iceandfire.compat.forge.RegistrationContext;
import net.minecraft.world.item.Item;

// TODO :: Has no usage at the moment
public class ItemDreadQueenStaff extends Item {

    public ItemDreadQueenStaff() {
        super(RegistrationContext.itemProps().stacksTo(1));
    }
}
