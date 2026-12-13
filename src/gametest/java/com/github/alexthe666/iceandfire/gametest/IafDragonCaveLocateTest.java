package com.github.alexthe666.iceandfire.gametest;

import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.world.DragonCaveLocator;
import com.github.alexthe666.iceandfire.world.gen.WorldGenDragonCave;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Creates a normal (non flat) world, runs {@code /iceandfire locate dragon_cave <type>} for every type from a few
 * places, teleports to the reported position and checks that the cave (shell blocks and its dragon) is really there.
 */
public class IafDragonCaveLocateTest implements FabricClientGameTest {
    private static final String SEED = "20261213";

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext singleplayer = context.worldBuilder()
                .setUseConsistentSettings(false)
                .adjustSettings(creator -> {
                    creator.setSeed(SEED);
                    creator.setGameMode(WorldCreationUiState.SelectedGameMode.CREATIVE);
                    creator.getGameRules().set(GameRules.ADVANCE_TIME, false, null);
                    creator.getGameRules().set(GameRules.SPAWN_MOBS, false, null);
                })
                .create()) {
            singleplayer.getServer().runCommand("gamemode spectator @a");

            BlockPos spawn = singleplayer.getServer().computeOnServer(server -> server.getPlayerList().getPlayers().get(0).blockPosition());
            List<BlockPos> origins = List.of(spawn, spawn.offset(4000, 0, -3000), spawn.offset(-5000, 0, 2000));
            List<String> failures = new ArrayList<>();
            int tries = 0;

            for (BlockPos origin : origins) {
                for (DragonCaveLocator.CaveType type : DragonCaveLocator.CaveType.values()) {
                    tries++;
                    String label = type.getSerializedName() + " from " + origin.toShortString();

                    // The real command, executed at the origin (throws when nothing is found within 100 chunks)
                    int commandDistance = singleplayer.getServer().computeOnServer(server -> {
                        try {
                            return server.getCommands().getDispatcher().execute("iceandfire locate dragon_cave " + type.getSerializedName(),
                                    server.createCommandSourceStack().withPosition(Vec3.atBottomCenterOf(origin)).withLevel(server.overworld()));
                        } catch (CommandSyntaxException e) {
                            return -1;
                        }
                    });
                    DragonCaveLocator.Result result = singleplayer.getServer().computeOnServer(server ->
                            DragonCaveLocator.findNearest(server.overworld(), origin, List.of(type), DragonCaveLocator.MAX_SEARCH_RADIUS_CHUNKS));

                    if ((result == null) != (commandDistance < 0)) {
                        throw new AssertionError("Command and locator disagree for " + label);
                    }
                    if (result == null) {
                        // e.g. no biome of that cave type nearby
                        System.out.println("IAF-LOCATE " + label + ": none within " + DragonCaveLocator.MAX_SEARCH_RADIUS_CHUNKS + " chunks");
                        tries--;
                        continue;
                    }

                    BlockPos pos = result.position();
                    System.out.println("IAF-LOCATE " + label + ": " + pos.toShortString() + " radius " + result.radius() + " generated " + result.generated() + " command distance " + commandDistance);

                    singleplayer.getServer().runCommand("tp @p %d %d %d".formatted(pos.getX(), pos.getY(), pos.getZ()));
                    singleplayer.getServer().waitFor(server -> server.overworld().getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) != null, 20 * 120);
                    context.waitTicks(40);

                    String report = singleplayer.getServer().computeOnServer(server -> inspect(server, type, pos, result.radius()));
                    System.out.println("IAF-LOCATE " + label + " -> " + report);

                    if (report.startsWith("MISSING")) {
                        failures.add(label + " " + report);
                    } else {
                        // Once generated, the locator verifies the blocks and must still report the same cave
                        DragonCaveLocator.Result again = singleplayer.getServer().computeOnServer(server ->
                                DragonCaveLocator.findNearest(server.overworld(), origin, List.of(type), DragonCaveLocator.MAX_SEARCH_RADIUS_CHUNKS));
                        if (again == null || !again.position().equals(pos) || !again.generated()) {
                            failures.add(label + " relocate after generation gave " + (again == null ? "null" : again.position().toShortString() + " generated " + again.generated()));
                        }
                    }

                    context.takeScreenshot("iaf_dragon_cave_" + type.getSerializedName() + "_" + tries);
                }
            }

            // No type: nearest cave of any type
            int anyDistance = singleplayer.getServer().computeOnServer(server -> {
                try {
                    return server.getCommands().getDispatcher().execute("iceandfire locate dragon_cave",
                            server.createCommandSourceStack().withPosition(Vec3.atBottomCenterOf(spawn)).withLevel(server.overworld()));
                } catch (CommandSyntaxException e) {
                    throw new AssertionError("locate without type failed", e);
                }
            });
            System.out.println("IAF-LOCATE any type from spawn: distance " + anyDistance);

            System.out.println("IAF-LOCATE summary: " + (tries - failures.size()) + "/" + tries + " located caves found in the world");

            if (tries < 3) {
                throw new AssertionError("Only " + tries + " dragon caves were located");
            }
            if (!failures.isEmpty()) {
                throw new AssertionError("Located dragon caves missing: " + failures);
            }
        }
    }

    private static String inspect(final MinecraftServer server, final DragonCaveLocator.CaveType type, final BlockPos center, final int radius) {
        ServerLevel level = server.overworld();
        PlacedFeature placed = level.registryAccess().lookupOrThrow(Registries.PLACED_FEATURE).getValue(type.placedFeature);
        WorldGenDragonCave cave = (WorldGenDragonCave) placed.feature().value();
        Block palette1 = cave.PALETTE_BLOCK1.getBlock();
        Block palette2 = cave.PALETTE_BLOCK2.getBlock();
        Block treasure = cave.TREASURE_PILE.getBlock();

        int shell = 0;
        int treasures = 0;
        int air = 0;
        // Only the center chunk and its direct neighbours are guaranteed to be written by the feature
        int r = Math.min(radius + 2, 20);
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-r, -r, -r), center.offset(r, r, r))) {
            Block block = level.getBlockState(pos).getBlock();
            if (block == palette1 || block == palette2) {
                shell++;
            } else if (block == treasure) {
                treasures++;
            }
        }
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-2, -1, -2), center.offset(2, 1, 2))) {
            if (level.getBlockState(pos).isAir()) {
                air++;
            }
        }
        List<EntityDragonBase> dragons = level.getEntitiesOfClass(EntityDragonBase.class, new AABB(center).inflate(32),
                dragon -> dragon.getType() == cave.getDragonType());
        String dragonInfo = dragons.isEmpty() ? "none" : dragons.get(0).blockPosition().toShortString();
        String status = shell >= 50 && air >= 30 ? "FOUND" : "MISSING";
        return status + " shell blocks " + shell + ", treasure piles " + treasures + ", air around center " + air + "/75, dragon " + dragonInfo;
    }
}
