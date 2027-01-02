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
            for (String c : new String[] {"time set noon", "gamerule spawn_mobs false", "difficulty normal", "gamemode survival @a"}) srv.runCommand(c);
            String[] eggs = {"vanillalike:geomancer", "vanillalike:enchanter", "iceologer:iceologer", "vanillalike:illusioner", "vanillalike:penguin", "minecraft:evoker", "minecraft:chicken"};
            for (int i = 0; i < eggs.length; i++) srv.runCommand("item replace entity @a hotbar." + i + " with " + eggs[i] + "_spawn_egg");
            ctx.waitTicks(20);
            ctx.takeScreenshot("ovos");
            srv.runCommand("clear @a");
            srv.runCommand("gamemode spectator @a");
            srv.runCommand("tp @a 0 200 0");
            ctx.waitTicks(100);
            // pinguim parado
            srv.runCommand("fill -12 180 -12 12 180 12 snow_block");
            srv.runCommand("gamemode creative @a");
            srv.runCommand("tp @a 0.5 181 0.5 0 22");
            srv.runCommand("summon vanillalike:penguin -0.8 181 3 {NoAI:1b,Rotation:[160f,0f]}");
            srv.runCommand("summon vanillalike:penguin 0.8 181 3 {NoAI:1b,Rotation:[230f,0f]}");
            srv.runCommand("summon vanillalike:penguin 2.4 181 3 {NoAI:1b,Rotation:[180f,0f],Age:-24000}");
            ctx.waitTicks(40);
            ctx.takeScreenshot("pinguim");
            srv.runCommand("kill @e[type=!player]");
            // iceologer: pingentes e bloco de gelo
            srv.runCommand("gamemode survival @a");
            srv.runCommand("effect give @a resistance infinite 3");
            srv.runCommand("tp @a 0.5 181 0.5 0 25");
            srv.runCommand("summon iceologer:iceologer 0.5 181 4.5 {PersistenceRequired:1b}");
            for (int i = 0; i < 20; i++) {
                ctx.waitTicks(5);
                ctx.takeScreenshot("gelo" + (10 + i));
            }
            srv.runCommand("kill @e[type=!player]");
            ctx.waitTicks(10);
            srv.runCommand("kill @e[type=!player]");
            // ilusionista e clones
            srv.runCommand("gamemode creative @a");
            srv.runCommand("tp @a 0.5 183 -5 0 20");
            srv.runCommand("summon illusioner 0.5 181 4 {PersistenceRequired:1b}");
            ctx.waitTicks(20);
            srv.runCommand("effect give @e[type=illusioner] invisibility 60");
            ctx.waitTicks(20);
            srv.runOnServer(s -> log("ilusionistas=" + todos(s, "illusioner").size() + " clones=" + todos(s, "illusioner").stream().filter(e -> e.entityTags().contains("vl_clone")).count()));
            ctx.takeScreenshot("clones");
            srv.runCommand("damage @e[type=illusioner,tag=vl_clone,limit=1] 1");
            ctx.waitTicks(4);
            ctx.takeScreenshot("fumaca");
            srv.runOnServer(s -> log("depois do golpe=" + todos(s, "illusioner").size()));
            srv.runCommand("kill @e[type=illusioner,tag=!vl_clone]");
            ctx.waitTicks(30);
            srv.runOnServer(s -> log("sem o verdadeiro=" + todos(s, "illusioner").size()));
            srv.runCommand("kill @e[type=!player]");
            // pinguim nadando
            srv.runCommand("gamemode spectator @a");
            srv.runCommand("tp @a 100 200 100");
            ctx.waitTicks(100);
            srv.runCommand("fill 88 174 88 112 174 180 stone");
            srv.runCommand("fill 88 175 88 112 179 180 water");
            srv.runCommand("fill 88 180 88 112 190 180 air");
            ctx.waitTicks(20);
            srv.runCommand("kill @e[type=!player]");
            srv.runCommand("summon vanillalike:penguin 100 178 110");
            for (int i = 0; i < 6; i++) {
                ctx.waitTicks(30);
                srv.runOnServer(s -> todos(s, "penguin").forEach(e -> { if (Math.abs(e.getX() - 100) < 14) log("nado " + e.position() + " agua=" + e.isInWater()); }));
            }
            srv.runCommand("kill @e[type=!player]");
            // barco
            srv.runCommand("gamemode survival @a");
            srv.runCommand("summon oak_boat 100 180 100 {Rotation:[0f,0f]}");
            srv.runCommand("tp @a 100 181 100 0 30");
            ctx.waitTicks(10);
            srv.runCommand("ride @p mount @e[type=oak_boat,limit=1]");
            srv.runCommand("summon vanillalike:penguin 102 179 97");
            srv.runOnServer(s -> todos(s, "penguin").forEach(e -> ((io.github.miig1.flecheiro.PinguimEntity) e).tame(s.getPlayerList().getPlayers().get(0))));
            ctx.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK));
            for (int i = 0; i < 6; i++) {
                ctx.waitTicks(20);
                ctx.takeScreenshot("barco" + i);
                srv.runOnServer(s -> {
                    var j = s.getPlayerList().getPlayers().get(0);
                    todos(s, "penguin").forEach(e -> { if (e.distanceTo(j) < 20) log("barco z=" + j.getZ() + " dz=" + (e.getZ() - j.getZ())
                            + " emp=" + ((io.github.miig1.flecheiro.PinguimEntity) e).empurrando()); });
                });
            }
        }
    }
}
