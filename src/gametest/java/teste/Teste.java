package teste;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.phys.AABB;
import java.util.Map;
import java.util.TreeMap;

public class Teste implements FabricClientGameTest {
    private static void log(String s) { System.out.println("TESTE " + s); }

    @Override
    public void runTest(ClientGameTestContext ctx) {
        try (TestSingleplayerContext sp = ctx.worldBuilder().setUseConsistentSettings(false).create()) {
            var srv = sp.getServer();
            ctx.waitTicks(100);
            for (String c : new String[] {"time set noon", "gamerule spawn_mobs false", "difficulty normal", "gamemode spectator @a"}) srv.runCommand(c);
            srv.runCommand("tp @a 0 200 0");
            ctx.waitTicks(100);
            srv.runCommand("fill -14 180 -14 14 180 14 grass_block");
            srv.runCommand("gamemode creative @a");
            srv.runCommand("tp @a 0.5 181 0.5 0 5");
            srv.runCommand("summon vanillalike:geomancer -1.0 181 4 {NoAI:1b,Rotation:[180f,0f]}");
            srv.runCommand("summon vanillalike:enchanter 1.0 181 4 {NoAI:1b,Rotation:[180f,0f]}");
            srv.runCommand("summon vanillalike:enchanter 3.0 181 4 {NoAI:1b,Rotation:[90f,0f]}");
            srv.runCommand("summon vanillalike:geomancer -3.0 181 4 {NoAI:1b,Rotation:[90f,0f]}");
            ctx.waitTicks(60);
            ctx.takeScreenshot("novos_parados");
            srv.runCommand("kill @e[type=!player]");
            for (String mob : new String[] {"geomancer", "enchanter"}) {
                srv.runCommand("gamemode survival @a");
                srv.runCommand("tp @a 0.5 181 -3 0 10");
                srv.runCommand("effect give @a resistance infinite 3");
                srv.runCommand("effect give @a instant_health 1 10");
                srv.runCommand("summon vanillalike:" + mob + " 0.5 181 7 {PersistenceRequired:1b}");
                for (int i = 0; i < 24; i++) {
                    ctx.waitTicks(6);
                    if (i % 2 == 1) ctx.takeScreenshot(mob + (10 + i));
                    if (i % 4 == 0) srv.runOnServer(s -> log("vida=" + s.getPlayerList().getPlayers().get(0).getHealth()
                            + " colunas=" + s.overworld().getEntitiesOfClass(io.github.miig1.flecheiro.ColunaEntity.class, new AABB(-20, 170, -20, 20, 200, 20)).size()));
                }
                srv.runCommand("gamemode creative @a");
                srv.runCommand("kill @e[type=vanillalike:" + mob + "]");
                ctx.waitTicks(10);
                srv.runOnServer(s -> {
                    for (var e : s.overworld().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(-20, 170, -20, 20, 200, 20)))
                        log("drop " + e.getItem() + " " + e.getItem().getComponents().get(net.minecraft.core.component.DataComponents.STORED_ENCHANTMENTS));
                });
                srv.runCommand("kill @e[type=!player]");
            }
        }
    }
}
