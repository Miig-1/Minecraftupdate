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

            final BlockPos[] onde = {null};
            // Iceologer em combate
            srv.runCommand("tp @a 0 200 0");
            ctx.waitTicks(100);
            srv.runCommand("fill -12 180 -12 12 180 12 stone");
            srv.runCommand("gamemode survival @a");
            srv.runCommand("tp @a 0 181 0 0 0");
            srv.runCommand("summon iceologer:iceologer 0 181 10 {PersistenceRequired:1b}");
            for (int i = 0; i < 6; i++) {
                ctx.waitTicks(30);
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
                srv.runCommand("forceload add " + (x - 104) + " " + (z - 104) + " " + (x + 103) + " " + (z + 103));
                ctx.waitTicks(900);
                srv.runOnServer(s -> {
                    var level = s.overworld();
                    Map<String, Integer> m = new TreeMap<>();
                    for (var mob : level.getAllEntities()) if (mob instanceof AbstractIllager)
                        m.merge(mob.getType().toShortString(), 1, Integer::sum);
                    log("mansao mobs " + m);
                });
            }
        }
    }
}
