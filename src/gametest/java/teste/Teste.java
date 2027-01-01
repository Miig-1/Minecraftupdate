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

            // fossil
            final BlockPos[] onde = {null};
            for (String nome : new String[] {"fossil", "fossil_cavernas"}) {
                onde[0] = null;
                srv.runOnServer(s -> {
                    var level = s.overworld();
                    var h = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).get(ResourceKey.create(Registries.STRUCTURE,
                            Identifier.fromNamespaceAndPath("vanillalike", nome))).orElseThrow();
                    var r = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(h), BlockPos.ZERO, 100, false);
                    if (r != null) onde[0] = r.getFirst();
                });
                log(nome + " locate " + onde[0]);
                if (onde[0] == null) continue;
                int x = onde[0].getX(), z = onde[0].getZ();
                srv.runCommand("tp @a " + x + " 120 " + z + " 0 90");
                ctx.waitTicks(200);
                srv.runOnServer(s -> {
                    var level = s.overworld();
                    int ossos = 0, ovos = 0, topo = -99;
                    var p = new BlockPos.MutableBlockPos();
                    for (int a = x - 24; a <= x + 24; a++)
                        for (int b = z - 24; b <= z + 24; b++)
                            for (int y = -40; y < 140; y++) {
                                String n = BuiltInRegistries.BLOCK.getKey(level.getBlockState(p.set(a, y, b)).getBlock()).getPath();
                                if (n.equals("bone_block")) { ossos++; if (y > topo) { topo = y; onde[0] = p.immutable(); } }
                                if (n.equals("sniffer_egg")) ovos++;
                            }
                    log(nome + " ossos=" + ossos + " ovos=" + ovos + " em " + onde[0]);
                });
                srv.runCommand("tp @a " + (onde[0].getX() + 8) + " " + (onde[0].getY() + 6) + " " + (onde[0].getZ() + 8) + " 135 30");
                ctx.waitTicks(100);
                ctx.takeScreenshot(nome);
            }

            // Iceologer em combate
            srv.runCommand("tp @a 0 200 0");
            srv.runCommand("fill -12 180 -12 12 180 12 stone");
            srv.runCommand("gamemode survival @a");
            srv.runCommand("tp @a 0 181 0 0 0");
            srv.runCommand("summon iceologer:iceologer 0 181 10 {PersistenceRequired:1b}");
            for (int i = 0; i < 6; i++) {
                ctx.waitTicks(40);
                if (i % 2 == 0) ctx.takeScreenshot("luta" + i);
                srv.runOnServer(s -> log("vida=" + s.getPlayerList().getPlayers().get(0).getHealth()));
            }
            srv.runCommand("kill @e[type=iceologer:iceologer]");
            srv.runCommand("gamemode spectator @a");

            // mansao nevada gerada naturalmente
            srv.runOnServer(s -> {
                var level = s.overworld();
                var res = level.getChunkSource().getGenerator().getBiomeSource().createUncachedResolver(level.getChunkSource().randomState());
                onde[0] = null;
                int tentativas = 0;
                for (int r = 0; r < 40000 && onde[0] == null && tentativas < 40; r += 1500)
                    for (int x = -r; x <= r && onde[0] == null && tentativas < 40; x += 1500)
                        for (int z = -r; z <= r && onde[0] == null && tentativas < 40; z += 1500) {
                            if (Math.max(Math.abs(x), Math.abs(z)) != r || !res.getNoiseBiome(x >> 2, 25, z >> 2).is(Biomes.SNOWY_TAIGA)) continue;
                            tentativas++;
                            var mh = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).get(ResourceKey.create(Registries.STRUCTURE,
                                    Identifier.withDefaultNamespace("mansion"))).orElseThrow();
                            var rr = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(mh), new BlockPos(x, 64, z), 60, false);
                            BlockPos m = rr == null ? null : rr.getFirst();
                            if (m != null && res.getNoiseBiome((m.getX() + 7) >> 2, 20, (m.getZ() + 7) >> 2).is(Biomes.SNOWY_TAIGA)) onde[0] = m;
                        }
                log("mansao nevada natural em " + onde[0]);
            });
            if (onde[0] != null) {
                int x = onde[0].getX(), z = onde[0].getZ();
                srv.runCommand("tp @a " + x + " 140 " + z + " 0 90");
                ctx.waitTicks(600);
                srv.runOnServer(s -> {
                    var level = s.overworld();
                    Map<String, Integer> m = new TreeMap<>();
                    for (var mob : level.getEntitiesOfClass(AbstractIllager.class, new AABB(x - 100, 40, z - 100, x + 100, 180, z + 100)))
                        m.merge(mob.getType().toShortString(), 1, Integer::sum);
                    log("mansao mobs " + m);
                });
            }
        }
    }
}
