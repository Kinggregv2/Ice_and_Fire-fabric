package com.github.alexthe666.iceandfire.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/**
 * Regression test: a player looking straight at a gorgon (creative, then survival) must not crash the game.
 */
public class IafGorgonGazeTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            singleplayer.getConnection().waitForChunksRender();
            singleplayer.getServer().runCommand("time set day");
            for (String mode : new String[]{"creative", "survival"}) {
                singleplayer.getServer().runCommand("kill @e[type=!minecraft:player]");
                singleplayer.getServer().runCommand("gamemode " + mode + " @a");
                singleplayer.getServer().runCommand("fill -10 -61 -10 10 -55 10 minecraft:air");
                singleplayer.getServer().runCommand("tp @p 0 -60 0 0 0");
                singleplayer.getServer().runCommand("summon iceandfire:gorgon 0 -60 5");
                for (int i = 0; i < 40; i++) {
                    // keep the camera on the gorgon's face, like a player staring at her
                    singleplayer.getServer().runCommand("execute as @p at @s run tp @s ~ ~ ~ facing entity @e[type=iceandfire:gorgon,limit=1] eyes");
                    context.waitTicks(5);
                }
                context.takeScreenshot("iaf_gorgon_gaze_" + mode);
                System.out.println("IAF-GORGON " + mode + " done");
            }
        }
    }
}
