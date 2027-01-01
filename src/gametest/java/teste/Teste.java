package teste;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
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
            for (String c : new String[] {"time set noon", "gamerule spawn_mobs false", "gamemode survival @a",
                    "item replace entity @a weapon.offhand with iceologer:totem_congelado", "damage @p 100"}) srv.runCommand(c);
            ctx.waitTicks(10);
            srv.runOnServer(s -> {
                var p = s.getPlayerList().getPlayers().get(0);
                log("totem vida=" + p.getHealth() + " absorcao=" + p.getAbsorptionAmount() + " congela=" + p.canFreeze()
                        + " mao=" + p.getOffhandItem() + " efeitos=" + p.getActiveEffects());
            });
            ctx.takeScreenshot("0_totem");
            srv.runCommand("effect clear @a");
            srv.runCommand("gamemode spectator @a");
            var tipos = Map.of("betula", Biomes.OLD_GROWTH_BIRCH_FOREST, "nevada", Biomes.SNOWY_TAIGA, "badlands", Biomes.WOODED_BADLANDS);
            for (var e : new TreeMap<>(tipos).entrySet()) {
                String nome = e.getKey();
                final BlockPos[] onde = {null};
                srv.runOnServer(s -> {
                    var level = s.overworld();
                    var achado = level.getChunkSource().getGenerator().getBiomeSource().findClosestBiome3d(
                            BlockPos.ZERO.above(80), 12000, 48, 64, h -> h.is(e.getValue()),
                            level.getChunkSource().randomState(), level);
                    if (achado != null) onde[0] = achado.getFirst();
                });
                if (onde[0] == null) { log(nome + " bioma nao achado"); continue; }
                int x = onde[0].getX(), z = onde[0].getZ();
                log(nome + " bioma em " + x + " " + z);
                srv.runCommand("tp @a " + x + " 180 " + z + " 0 90");
                srv.runCommand("forceload add " + (x - 112) + " " + (z - 112) + " " + (x + 111) + " " + (z + 111));
                ctx.waitTicks(400);
                srv.runCommand("place structure minecraft:mansion " + x + " 90 " + z);
                ctx.waitTicks(100);
                srv.runOnServer(s -> {
                    var level = s.overworld();
                    Map<String, Integer> conta = new TreeMap<>();
                    var pos = new BlockPos.MutableBlockPos();
                    int x1 = 9999999, x2 = -9999999, z1 = 9999999, z2 = -9999999, y2 = 0;
                    for (int bx = x - 100; bx <= x + 100; bx++)
                        for (int bz = z - 100; bz <= z + 100; bz++)
                            for (int y = 60; y < 150; y++) {
                                String n = BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos.set(bx, y, bz)).getBlock()).getPath();
                                if (n.endsWith("planks") || n.equals("cobblestone") || n.startsWith("stripped")) {
                                    conta.merge(n, 1, Integer::sum);
                                    x1 = Math.min(x1, bx); x2 = Math.max(x2, bx); z1 = Math.min(z1, bz); z2 = Math.max(z2, bz); y2 = Math.max(y2, y);
                                }
                            }
                    log(nome + " blocos " + conta + " x=" + x1 + ".." + x2 + " z=" + z1 + ".." + z2 + " topo=" + y2);
                    var mobs = level.getEntitiesOfClass(AbstractIllager.class, new AABB(x - 100, 50, z - 100, x + 100, 160, z + 100));
                    Map<String, Integer> m = new TreeMap<>();
                    for (var mob : mobs) m.merge(mob.getType().toShortString(), 1, Integer::sum);
                    log(nome + " mobs " + m);
                    onde[0] = new BlockPos((x1 + x2) / 2, y2, (z1 + z2) / 2);
                });
                var c = onde[0];
                srv.runCommand("tp @a " + (c.getX() - 45) + " " + (c.getY() + 12) + " " + (c.getZ() - 45) + " -45 28");
                ctx.waitTicks(200);
                ctx.takeScreenshot("mansao_" + nome);
                srv.runCommand("forceload remove all");
            }
        }
    }
}
