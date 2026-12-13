package com.github.alexthe666.iceandfire.block;

import com.github.alexthe666.iceandfire.compat.forge.RegistrationContext;

import com.github.alexthe666.iceandfire.enums.EnumDragonEgg;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.NotNull;

import org.jspecify.annotations.Nullable;
import java.util.List;

public class BlockDragonScales extends Block implements IDragonProof, IBlockTooltip {
    EnumDragonEgg type;

    public BlockDragonScales(EnumDragonEgg type) {
        super(
            RegistrationContext.blockProps()
                .mapColor(MapColor.STONE)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .dynamicShape()
                .strength(30F, 500)
                .sound(SoundType.STONE)
                .requiresCorrectToolForDrops()
        );

        this.type = type;
    }


    @Override // Port: from IBlockTooltip (Block#appendHoverText was removed)
    public void appendHoverText(@NotNull ItemStack stack, @Nullable BlockGetter worldIn, List<Component> tooltip, @NotNull TooltipFlag flagIn) {
        tooltip.add(Component.translatable("dragon." + type.toString().toLowerCase()).withStyle(type.color));
    }
}
