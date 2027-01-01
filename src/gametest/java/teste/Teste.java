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
            srv.runCommand("fill -12 180 -12 12 180 12 snow_block");
            srv.runCommand("gamemode creative @a");
            // pose parada: adultos de frente e de lado, e filhote
            srv.runCommand("tp @a 0.5 181 0.5 0 20");
            srv.runCommand("summon vanillalike:penguin -1.0 181 3.5 {NoAI:1b,Rotation:[180f,0f]}");
            srv.runCommand("summon vanillalike:penguin 0.6 181 3.5 {NoAI:1b,Rotation:[100f,0f]}");
            srv.runCommand("summon vanillalike:penguin 2.0 181 3.5 {NoAI:1b,Rotation:[180f,0f],Age:-24000}");
            ctx.waitTicks(60);
            ctx.takeScreenshot("pinguim_parado");
            srv.runCommand("kill @e[type=vanillalike:penguin]");
            // deslizando no gelo
            srv.runCommand("fill -12 180 -12 12 180 12 blue_ice");
            srv.runCommand("tp @a 0.5 182 -2.5 0 25");
            for (int i = 0; i < 4; i++) srv.runCommand("summon vanillalike:penguin " + (i - 2) + " 181 4");
            for (int i = 0; i < 10; i++) {
                ctx.waitTicks(20);
                int n = i;
                srv.runOnServer(s -> {
                    for (var e : s.overworld().getAllEntities()) if (e instanceof io.github.miig1.flecheiro.PinguimEntity p && p.deslizando()) {
                        log("deslizando no tick " + n);
                        break;
                    }
                });
                if (i % 3 == 0) ctx.takeScreenshot("gelo" + i);
            }
            srv.runCommand("kill @e[type=vanillalike:penguin]");
            // barco: dominio e empurrao
            srv.runCommand("gamemode spectator @a");
            srv.runCommand("tp @a 100 200 100");
            ctx.waitTicks(100);
            srv.runCommand("fill 88 178 88 112 178 160 stone");
            srv.runCommand("fill 88 179 88 112 179 160 water");
            srv.runCommand("fill 88 180 88 112 190 160 air");
            ctx.waitTicks(40);
            srv.runCommand("gamemode survival @a");
            srv.runCommand("summon oak_boat 100 180 100 {Rotation:[0f,0f]}");
            srv.runCommand("tp @a 100 181 100 0 20");
            ctx.waitTicks(10);
            srv.runCommand("ride @p mount @e[type=oak_boat,limit=1]");
            ctx.waitTicks(40);
            srv.runOnServer(s -> log("barco sem pinguim z=" + s.getPlayerList().getPlayers().get(0).getZ()));
            srv.runCommand("summon vanillalike:penguin 103 180 97");
            srv.runOnServer(s -> {
                for (var e : s.overworld().getAllEntities()) if (e instanceof io.github.miig1.flecheiro.PinguimEntity p)
                    p.tame(s.getPlayerList().getPlayers().get(0));
            });
            for (int i = 0; i < 8; i++) {
                ctx.waitTicks(20);
                srv.runOnServer(s -> {
                    var j = s.getPlayerList().getPlayers().get(0);
                    for (var e : s.overworld().getAllEntities()) if (e instanceof io.github.miig1.flecheiro.PinguimEntity p)
                        log("barco z=" + j.getZ() + " pinguim dz=" + (p.getZ() - j.getZ()) + " dy=" + (p.getY() - j.getY()) + " empurrando=" + p.empurrando());
                });
                if (i == 2 || i == 5) {
                    ctx.takeScreenshot("barco" + i);
                }
            }
        }
    }
}
