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

    private static java.util.List<net.minecraft.world.entity.Entity> todos(net.minecraft.server.MinecraftServer s, String tipo) {
        var l = new java.util.ArrayList<net.minecraft.world.entity.Entity>();
        for (var e : s.overworld().getAllEntities()) if (e.getType().toShortString().equals(tipo)) l.add(e);
        return l;
    }

    private static io.github.miig1.flecheiro.UrsoEntity urso(net.minecraft.server.MinecraftServer s) {
        for (var e : todos(s, "polar_mount")) return (io.github.miig1.flecheiro.UrsoEntity) e;
        return null;
    }

    @Override
    public void runTest(ClientGameTestContext ctx) {
        try (TestSingleplayerContext sp = ctx.worldBuilder().setUseConsistentSettings(false).create()) {
            var srv = sp.getServer();
            ctx.waitTicks(100);
            for (String c : new String[] {"time set noon", "gamerule spawn_mobs false", "gamemode spectator @a"}) srv.runCommand(c);
            srv.runCommand("tp @a 0 200 0");
            ctx.waitTicks(100);
            srv.runCommand("fill -20 180 -20 20 180 20 smooth_stone");
            srv.runCommand("kill @e[type=!player]");
            srv.runCommand("gamemode creative @a");
            srv.runCommand("item replace entity @a hotbar.0 with vanillalike:illusioner_spawn_egg");
            srv.runCommand("item replace entity @a hotbar.1 with iceologer:iceologer_spawn_egg");
            srv.runCommand("tp @a 0.5 181 0 0 10");
            srv.runCommand("summon illusioner -0.8 181 3 {NoAI:1b,Rotation:[180f,0f]}");
            srv.runCommand("summon illusioner 1.2 181 3 {NoAI:1b,Rotation:[135f,0f]}");
            ctx.waitTicks(40);
            ctx.takeScreenshot("ilusionista");
        }
    }
}
