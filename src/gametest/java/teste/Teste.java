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
            // geomante de varios angulos, parado
            srv.runCommand("tp @a 0.5 181 0.5 0 25");
            srv.runCommand("summon vanillalike:geomancer 0.5 181 3 {NoAI:1b,Rotation:[180f,0f]}");
            ctx.waitTicks(40);
            ctx.takeScreenshot("geo_frente");
            for (int ang : new int[] {90, 0, 225}) {
                srv.runCommand("tp @e[type=vanillalike:geomancer] 0.5 181 3 " + ang + " 0");
                ctx.waitTicks(20);
                ctx.takeScreenshot("geo_" + ang);
            }
            srv.runCommand("kill @e[type=!player]");
            ctx.waitTicks(30);
            // itens novos na mao
            srv.runCommand("item replace entity @a hotbar.0 with vanillalike:magnetic_stone");
            srv.runCommand("item replace entity @a hotbar.1 with vanillalike:winter_gem");
            ctx.waitTicks(20);
            ctx.takeScreenshot("itens");
            // aldeao desempregado pega a colmeia do jogo (colocada agora)
            srv.runCommand("fill -6 181 12 6 182 12 glass");
            srv.runCommand("time set 2000");
            srv.runCommand("setblock 0 181 6 beehive[facing=north]");
            srv.runCommand("summon villager 3 181 6 {VillagerData:{profession:'minecraft:none',level:1,type:'minecraft:plains'}}");
            ctx.waitTicks(200);
            srv.runOnServer(s -> {
                for (var e : todos(s, "villager")) {
                    var v = (net.minecraft.world.entity.npc.villager.Villager) e;
                    log("profissao=" + v.getVillagerData().profession().getRegisteredName());
                    for (var o : v.getOffers()) log("troca " + o.getBaseCostA() + " -> " + o.getResult());
                }
            });
            srv.runCommand("tp @a 0.5 182 2 0 20");
            ctx.waitTicks(20);
            ctx.takeScreenshot("apicultor");
        }
    }
}
