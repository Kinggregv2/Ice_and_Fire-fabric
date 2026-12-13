package com.github.alexthe666.iceandfire.world;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.world.gen.processor.DreadRuinProcessor;
import com.github.alexthe666.iceandfire.world.gen.processor.GorgonTempleProcessor;
import com.github.alexthe666.iceandfire.world.gen.processor.GraveyardProcessor;
import com.github.alexthe666.iceandfire.world.gen.processor.VillageHouseProcessor;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import com.mojang.serialization.MapCodec;
import com.github.alexthe666.iceandfire.compat.forge.DeferredRegister;
import com.github.alexthe666.iceandfire.compat.forge.RegistryObject;

import java.util.function.Supplier;

public class IafProcessors {
    public static final DeferredRegister<MapCodec<? extends StructureProcessor>> PROCESSORS = DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, IceAndFire.MODID);

    public static final RegistryObject<MapCodec<DreadRuinProcessor>> DREADRUINPROCESSOR = registerProcessor("dread_mausoleum_processor", () -> DreadRuinProcessor.CODEC);
    public static final RegistryObject<MapCodec<GorgonTempleProcessor>> GORGONTEMPLEPROCESSOR = registerProcessor("gorgon_temple_processor", () -> GorgonTempleProcessor.CODEC);
    public static final RegistryObject<MapCodec<GraveyardProcessor>> GRAVEYARDPROCESSOR = registerProcessor("graveyard_processor", () -> GraveyardProcessor.CODEC);
    public static final RegistryObject<MapCodec<VillageHouseProcessor>> VILLAGEHOUSEPROCESSOR = registerProcessor("village_house_processor", () -> VillageHouseProcessor.CODEC);

    // Port: StructureProcessorType is now the processor MapCodec itself
    private static <P extends StructureProcessor> RegistryObject<MapCodec<P>> registerProcessor(String name, Supplier<MapCodec<P>> processor) {
        return PROCESSORS.register(name, processor);
    }
}
