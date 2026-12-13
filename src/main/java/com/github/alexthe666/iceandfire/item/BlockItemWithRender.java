package com.github.alexthe666.iceandfire.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

public class BlockItemWithRender extends BlockItem {
    public BlockItemWithRender(Block p_40565_, Properties p_40566_) {
        super(p_40565_, p_40566_);
    }

    // Port: initializeClient(CitadelItemRenderProperties with the IceAndFireTEISR BEWLR) is replaced by a client
    // "special" item model: assets/iceandfire/items/<id>.json uses {"type": "iceandfire:block_entity_item"}.

}
