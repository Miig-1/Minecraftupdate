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


    private static net.minecraft.server.level.ServerPlayer jog(net.minecraft.server.MinecraftServer s) {
        return s.getPlayerList().getPlayers().get(0);
    }

    private static net.minecraft.world.item.ItemStack pilha(String id) {
        return new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse(id)));
    }

    @Override
    public void runTest(ClientGameTestContext ctx) {
        try (TestSingleplayerContext sp = ctx.worldBuilder().setUseConsistentSettings(false).create()) {
            var srv = sp.getServer();
            ctx.waitTicks(100);
            for (String c : new String[] {"time set noon", "gamerule spawn_mobs false", "difficulty normal", "gamemode spectator @a"}) srv.runCommand(c);
            srv.runCommand("tp @a 0 200 0");
            ctx.waitTicks(100);
            srv.runCommand("fill -30 180 -30 30 180 30 smooth_stone");
            srv.runCommand("kill @e[type=!player]");
            srv.runCommand("gamemode creative @a");
            // geomante de frente, lado e costas
            srv.runCommand("tp @a 0.5 181 0.5 0 15");
            srv.runCommand("summon vanillalike:geomancer 0.5 181 3 {NoAI:1b,Rotation:[180f,0f]}");
            ctx.waitTicks(30);
            ctx.takeScreenshot("geo_frente");
            srv.runCommand("tp @e[type=vanillalike:geomancer] 0.5 181 3 90 0");
            ctx.waitTicks(20);
            ctx.takeScreenshot("geo_lado");
            srv.runCommand("tp @e[type=vanillalike:geomancer] 0.5 181 3 0 0");
            ctx.waitTicks(20);
            ctx.takeScreenshot("geo_costas");
            srv.runCommand("kill @e[type=!player]");
            ctx.waitTicks(30);
            srv.runCommand("summon vanillalike:polar_mount 0.5 181 3.5 {NoAI:1b,Rotation:[90f,0f]}");
            srv.runCommand("tp @a 3 181 1 40 20");
            ctx.waitTicks(30);
            ctx.takeScreenshot("urso_diagonal");
        }
    }
}
