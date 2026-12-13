package com.github.alexthe666.iceandfire.command;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.world.DragonCaveLocator;
import com.google.common.base.Stopwatch;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

import java.util.Arrays;
import java.util.List;

/**
 * {@code /iceandfire locate dragon_cave [fire|ice|lightning]}: like vanilla {@code /locate structure}, but for the dragon
 * caves, which are features and therefore invisible to vanilla's locate (see {@link DragonCaveLocator}).
 */
public class IafLocateCommand {
    private static final DynamicCommandExceptionType ERROR_NOT_FOUND = new DynamicCommandExceptionType(
            value -> Component.translatableEscape("commands.iceandfire.locate.dragon_cave.not_found", value)
    );

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> register(dispatcher));
    }

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> dragonCave = Commands.literal("dragon_cave")
                .executes(c -> locateDragonCave(c.getSource(), Arrays.asList(DragonCaveLocator.CaveType.values())));

        for (DragonCaveLocator.CaveType type : DragonCaveLocator.CaveType.values()) {
            dragonCave.then(Commands.literal(type.getSerializedName()).executes(c -> locateDragonCave(c.getSource(), List.of(type))));
        }

        dispatcher.register(Commands.literal(IceAndFire.MODID)
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("locate").then(dragonCave)));
    }

    private static int locateDragonCave(final CommandSourceStack source, final List<DragonCaveLocator.CaveType> types) throws CommandSyntaxException {
        BlockPos sourcePos = BlockPos.containing(source.getPosition());
        Stopwatch stopwatch = Stopwatch.createStarted(Util.TICKER);
        DragonCaveLocator.Result result = DragonCaveLocator.findNearest(source.getLevel(), sourcePos, types, DragonCaveLocator.MAX_SEARCH_RADIUS_CHUNKS);
        stopwatch.stop();

        String name = types.size() == 1 ? caveName(types.get(0)) : IceAndFire.MODID + ":dragon_cave";

        if (result == null) {
            throw ERROR_NOT_FOUND.create(name);
        }

        if (types.size() != 1) {
            name = name + " (" + caveName(result.type()) + ")";
        }

        // Port of LocateCommand#showLocateResult (structure style: horizontal distance), the Y is shown because it is known exactly
        BlockPos foundPos = result.position();
        int distance = Mth.floor(dist(sourcePos.getX(), sourcePos.getZ(), foundPos.getX(), foundPos.getZ()));
        Component coordinates = ComponentUtils.wrapInSquareBrackets(Component.translatable("chat.coordinates", foundPos.getX(), foundPos.getY(), foundPos.getZ()))
                .withStyle(s -> s.withColor(ChatFormatting.GREEN)
                        .withClickEvent(new ClickEvent.SuggestCommand("/tp @s " + foundPos.getX() + " " + foundPos.getY() + " " + foundPos.getZ()))
                        .withHoverEvent(new HoverEvent.ShowText(Component.translatable("chat.coordinates.tooltip"))));
        String foundName = name;
        source.sendSuccess(() -> Component.translatable("commands.locate.structure.success", foundName, coordinates, distance), false);
        IceAndFire.LOGGER.info("Locating element {} took {} ms", foundName, stopwatch.elapsed().toMillis());
        return distance;
    }

    private static String caveName(final DragonCaveLocator.CaveType type) {
        return IceAndFire.MODID + ":" + type.getSerializedName() + "_dragon_cave";
    }

    private static float dist(final int x1, final int z1, final int x2, final int z2) {
        int dx = x2 - x1;
        int dz = z2 - z1;
        return Mth.sqrt(dx * dx + dz * dz);
    }
}
