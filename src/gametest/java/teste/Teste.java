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
            // urso de perto
            srv.runCommand("summon vanillalike:polar_mount 0.5 181 3.5 {NoAI:1b,Rotation:[90f,0f]}");
            ctx.waitTicks(20);
            ctx.takeScreenshot("urso_lado");
            srv.runCommand("tp @a 3 181 1 40 20");
            ctx.waitTicks(20);
            ctx.takeScreenshot("urso_diagonal");
            srv.runCommand("kill @e[type=!player]");
            // pinguim deslizando: angulo entre o corpo e o movimento
            srv.runCommand("fill -12 180 -12 12 180 12 packed_ice");
            srv.runCommand("tp @a 0.5 186 -6 0 40");
            srv.runCommand("summon vanillalike:penguin 0.5 181 3");
            srv.runCommand("summon vanillalike:penguin -3 181 5");
            for (int i = 0; i < 40; i++) {
                ctx.waitTicks(5);
                srv.runOnServer(s -> {
                    for (var e : todos(s, "penguin")) {
                        var v = e.getDeltaMovement();
                        if (v.horizontalDistance() > 0.03) {
                            double rumo = Math.toDegrees(Math.atan2(v.z, v.x)) - 90;
                            log("pinguim desliza=" + ((io.github.miig1.flecheiro.PinguimEntity) e).deslizando()
                                    + " erro=" + Math.round(net.minecraft.util.Mth.wrapDegrees(e.getYRot() - rumo)));
                        }
                    }
                });
                if (i % 13 == 0) ctx.takeScreenshot("pinguim" + i);
            }
            srv.runCommand("kill @e[type=!player]");
            srv.runCommand("fill -30 180 -30 30 180 30 smooth_stone");
            // colunas do geomante
            srv.runCommand("gamemode survival @a");
            srv.runCommand("effect give @a resistance infinite 4");
            srv.runCommand("tp @a 0.5 181 0.5 0 5");
            srv.runCommand("summon vanillalike:geomancer 0.5 181 10");
            for (int i = 0; i < 16; i++) {
                ctx.waitTicks(10);
                srv.runOnServer(s -> log("colunas=" + todos(s, "column").size()));
                if (i == 5 || i == 7 || i == 9) ctx.takeScreenshot("colunas" + i);
            }
            srv.runCommand("gamemode creative @a");
            srv.runCommand("effect clear @a");
            srv.runCommand("kill @e[type=!player]");
            ctx.waitTicks(40);
            srv.runCommand("kill @e[type=!player]");
            // pedra magnetica na moldura
            srv.runCommand("tp @a 20.5 181 20.5");
            srv.runCommand("setblock 0 181 5 stone");
            srv.runCommand("summon item_frame 0 181 4 {Facing:2b,Item:{id:'vanillalike:magnetic_stone',count:1}}");
            srv.runCommand("summon item 6.5 181 4 {Item:{id:'diamond',count:1}}");
            ctx.waitTicks(80);
            srv.runOnServer(s -> { for (var e : todos(s, "item")) log("item perto da moldura: x=" + e.getX() + " z=" + e.getZ()); });
            srv.runCommand("kill @e[type=!player]");
            srv.runCommand("setblock 0 181 5 air");
            // livro e gema
            srv.runCommand("tp @a 0.5 181 0.5 0 20");
            srv.runCommand("summon iron_golem 3 181 3 {NoAI:1b}");
            srv.runCommand("summon pig -3 181 3 {NoAI:1b}");
            srv.runCommand("setblock 2 180 0 water");
            ctx.waitTicks(10);
            srv.runOnServer(s -> {
                var j = jog(s);
                for (String id : new String[] {"vanillalike:blessing_book", "vanillalike:winter_gem"}) {
                    j.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, pilha(id));
                    j.gameMode.useItem(j, s.overworld(), j.getMainHandItem(), net.minecraft.world.InteractionHand.MAIN_HAND);
                }
                for (var e : todos(s, "iron_golem")) log("golem efeitos=" + ((net.minecraft.world.entity.LivingEntity) e).getActiveEffects());
                for (var e : todos(s, "pig")) log("porco congelado=" + e.getTicksFrozen() + " efeitos=" + ((net.minecraft.world.entity.LivingEntity) e).getActiveEffects());
                log("agua virou " + s.overworld().getBlockState(new net.minecraft.core.BlockPos(2, 180, 0)).getBlock());
            });
            srv.runCommand("item replace entity @a hotbar.0 with vanillalike:blessing_book");
            srv.runCommand("item replace entity @a hotbar.1 with vanillalike:magnetic_stone");
            srv.runCommand("item replace entity @a hotbar.2 with vanillalike:winter_gem");
            srv.runCommand("item replace entity @a hotbar.3 with vanillalike:artificial_hive");
            ctx.waitTicks(20);
            ctx.takeScreenshot("itens");
            // drops
            srv.runCommand("kill @e[type=!player]");
            ctx.waitTicks(30);
            for (String mob : new String[] {"vanillalike:geomancer", "vanillalike:enchanter", "iceologer:iceologer", "illusioner"}) {
                srv.runCommand("kill @e[type=item]");
                srv.runCommand("summon " + mob + " 8 181 8 {NoAI:1b}");
                ctx.waitTicks(5);
                srv.runCommand("execute as @e[type=" + mob + "] run damage @s 500 player_attack by @p");
                ctx.waitTicks(10);
                srv.runOnServer(s -> log("drop " + mob + " " + todos(s, "item").stream().map(e -> ((net.minecraft.world.entity.item.ItemEntity) e).getItem().toString()).toList()));
                ctx.waitTicks(25);
            }
            // apicultor: um aldeao desempregado pega a colmeia; outro no nivel 5
            srv.runCommand("kill @e[type=!player]");
            srv.runCommand("time set 2000");
            srv.runCommand("fill -6 181 -6 6 183 12 air");
            srv.runCommand("fill -6 181 12 6 182 12 glass");
            srv.runCommand("setblock 0 181 6 vanillalike:artificial_hive[facing=north]");
            srv.runCommand("summon villager 3 181 6 {VillagerData:{profession:'minecraft:none',level:1,type:'minecraft:plains'}}");
            ctx.waitTicks(200);
            srv.runOnServer(s -> {
                for (var e : todos(s, "villager")) {
                    var v = (net.minecraft.world.entity.npc.villager.Villager) e;
                    log("profissao=" + v.getVillagerData().profession().getRegisteredName());
                    for (var o : v.getOffers()) log("troca1 " + o.getBaseCostA() + " -> " + o.getResult());
                }
            });
            srv.runCommand("kill @e[type=villager]");
            for (int n = 2; n <= 5; n++) {
                final int nivel = n;
                srv.runCommand("summon villager " + (n - 4) + " 181 4 {NoAI:1b,Rotation:[180f,0f],VillagerData:{profession:'vanillalike:beekeeper',level:" + n + ",type:'minecraft:plains'},Xp:1}");
                ctx.waitTicks(5);
            }
            srv.runOnServer(s -> {
                for (var e : todos(s, "villager")) {
                    var v = (net.minecraft.world.entity.npc.villager.Villager) e;
                    for (var o : v.getOffers()) log("nivel" + v.getVillagerData().level() + " " + o.getBaseCostA() + " -> " + o.getResult());
                }
            });
            srv.runCommand("tp @a 0.5 181 0 0 12");
            ctx.waitTicks(20);
            ctx.takeScreenshot("apicultores");
            srv.runCommand("kill @e[type=villager]");
            srv.runCommand("tp @a 2.2 181.6 3.5 40 30");
            ctx.waitTicks(30);
            ctx.takeScreenshot("colmeia");
        }
    }
}
