package com.github.alexthe666.iceandfire.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.WorldOptions;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Smoke test for the port: creates a world, places every Ice and Fire block, spawns every Ice and Fire creature with
 * AI running and renders them. Any exception in ticking, AI, networking or rendering fails the run.
 */
public class IafClientSmokeTest implements FabricClientGameTest {
    private static final String MODID = "iceandfire";
    /** Helper entities that only exist as parts of others or as projectiles fired by them. */
    private static final Set<String> SKIP = Set.of("dragon_multipart", "slow_multipart", "cyclops_multipart", "hydra_multipart", "hydra_head");

    @Override
    public void runTest(ClientGameTestContext context) {
        context.waitTicks(20);
        context.takeScreenshot("iaf_title_screen");

        try (TestSingleplayerContext singleplayer = context.worldBuilder()
                .adjustSettings(creator -> creator.setSeed(String.valueOf(WorldOptions.randomSeed())))
                .create()) {
            singleplayer.getConnection().waitForChunksRender();
            singleplayer.getServer().runCommand("gamemode creative @a");
            singleplayer.getServer().runCommand("time set day");
            singleplayer.getServer().runCommand("gamerule advance_time false");
            singleplayer.getServer().runCommand("gamerule spawn_mobs false");
            context.takeScreenshot("iaf_world");

            String[] eggs = {"fire_dragon", "ice_dragon", "lightning_dragon", "hippogryph", "pixie", "sea_serpent", "dread_knight", "myrmex_queen", "ghost"};
            for (int i = 0; i < eggs.length; i++) {
                singleplayer.getServer().runCommand("item replace entity @p hotbar.%d with iceandfire:spawn_egg_%s".formatted(i, eggs[i]));
            }
            context.waitTicks(5);
            context.takeScreenshot("iaf_spawn_eggs");

            BlockPos origin = context.computeOnClient(client -> client.player.blockPosition());

            // Every block of the mod, in a grid on a stone floor (exercises block entities and their renderers).
            List<Identifier> blocks = new ArrayList<>();
            for (Block block : BuiltInRegistries.BLOCK) {
                Identifier id = BuiltInRegistries.BLOCK.getKey(block);
                if (id.getNamespace().equals(MODID)) {
                    blocks.add(id);
                }
            }
            int bx = origin.getX() + 4;
            int by = origin.getY() + 30;
            int bz = origin.getZ() + 4;
            singleplayer.getServer().runCommand("fill %d %d %d %d %d %d minecraft:stone".formatted(bx - 8, by - 1, bz - 8, bx + 40, by - 1, bz + 40));
            for (int i = 0; i < blocks.size(); i++) {
                int x = bx + (i % 20) * 2;
                int z = bz + (i / 20) * 2;
                singleplayer.getServer().runCommand("setblock %d %d %d %s".formatted(x, by, z, blocks.get(i)));
            }
            singleplayer.getServer().runCommand("tp @p %d %d %d -45 35".formatted(bx - 4, by, bz - 4));
            context.waitTicks(40);
            singleplayer.getConnection().waitForChunksRender();
            String clientPos = context.computeOnClient(client -> client.player.position().toString());
            String serverPos = singleplayer.getServer().computeOnServer(server -> server.getPlayerList().getPlayers().get(0).position().toString());
            System.out.println("IAF-SMOKE client pos " + clientPos + " server pos " + serverPos);
            singleplayer.getServer().runCommand("summon minecraft:pig %d %d %d".formatted(bx, by + 1, bz));
            context.waitTicks(10);
            context.takeScreenshot("iaf_blocks");

            // Every creature, a few at a time, with AI on.
            List<Identifier> entities = new ArrayList<>();
            for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
                Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
                if (id.getNamespace().equals(MODID) && !SKIP.contains(id.getPath())) {
                    entities.add(id);
                }
            }
            int ex = origin.getX() + 60;
            int ey = origin.getY() + 30;
            int ez = origin.getZ();
            singleplayer.getServer().runCommand("fill %d %d %d %d %d %d minecraft:grass_block".formatted(ex - 16, ey - 1, ez - 20, ex + 16, ey - 1, ez + 12));
            for (int i = 0; i < entities.size(); i += 4) {
                singleplayer.getServer().runCommand("kill @e[type=!minecraft:player]");
                singleplayer.getServer().runCommand("tp @p %d %d %d 0 15".formatted(ex, ey, ez - 14));
                List<Identifier> batch = entities.subList(i, Math.min(entities.size(), i + 4));
                for (int j = 0; j < batch.size(); j++) {
                    String nbt = batch.get(j).getPath().endsWith("_dragon") ? " {AgeTicks:1200000}" : "";
                    singleplayer.getServer().runCommand("summon %s %d %d %d%s".formatted(batch.get(j), ex - 6 + j * 4, ey, ez, nbt));
                }
                context.waitTicks(60);
                context.takeScreenshot("iaf_entities_" + String.join("_", batch.stream().map(Identifier::getPath).toList()));
            }

            context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_BACK));
            context.waitTicks(5);
            context.takeScreenshot("iaf_third_person");
            context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
        }
    }
}
