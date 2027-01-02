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

    @Override
    public void runTest(ClientGameTestContext ctx) {
        try (TestSingleplayerContext sp = ctx.worldBuilder().setUseConsistentSettings(false).create()) {
            var srv = sp.getServer();
            ctx.waitTicks(100);
            for (String c : new String[] {"time set noon", "gamerule spawn_mobs false", "gamemode creative @a"}) srv.runCommand(c);
            srv.runCommand("tp @a 100 182 100");
            ctx.waitTicks(100);
            srv.runCommand("fill 88 174 88 112 174 130 stone");
            srv.runCommand("fill 88 175 88 112 179 130 water");
            srv.runCommand("fill 88 180 88 112 190 130 air");
            ctx.waitTicks(20);
            srv.runCommand("kill @e[type=!player]");
            srv.runCommand("tp @a 100 182 104 0 35");
            srv.runCommand("summon vanillalike:penguin 100 178 110");
            for (int i = 0; i < 12; i++) {
                ctx.waitTicks(15);
                srv.runOnServer(s -> todos(s, "penguin").forEach(e -> {
                    var m = (io.github.miig1.flecheiro.PinguimEntity) e;
                    if (Math.abs(m.getX() - 100) < 14) log("nado " + m.position() + " fim=" + m.getNavigation().isDone() + " alvo=" + m.getNavigation().getTargetPos()
                            + " zza=" + m.zza + " vel=" + m.getSpeed() + " v=" + m.getDeltaMovement() + " parado=" + m.getNoActionTime());
                }));
                if (i % 4 == 0) ctx.takeScreenshot("nado" + i);
            }
            // bloco de gelo que cai, visto de lado
            srv.runCommand("kill @e[type=!player]");
            srv.runCommand("tp @a 100 184 100 0 10");
            srv.runCommand("gamemode spectator @a");
            srv.runCommand("summon minecraft:block_display 99.5 183 106 {block_state:{id:\"vanillalike:gelo_nevado\"}}");
            ctx.waitTicks(30);
            ctx.takeScreenshot("bloco");
        }
    }
}
