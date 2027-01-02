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
            for (String c : new String[] {"time set midnight", "gamerule spawn_mobs false", "difficulty normal", "gamemode spectator @a"}) srv.runCommand(c);
            srv.runCommand("effect give @a night_vision infinite");
            srv.runCommand("tp @a 0 200 0");
            ctx.waitTicks(100);
            srv.runCommand("fill -40 180 -40 40 180 40 snow_block");
            srv.runCommand("kill @e[type=!player]");
            srv.runCommand("gamemode creative @a");
            // joquei parado, de lado e de frente
            srv.runCommand("tp @a 0.5 181 -1 0 8");
            srv.runCommand("summon vanillalike:polar_mount 0.5 181 3.5 {NoAI:1b,Rotation:[90f,0f]}");
            srv.runOnServer(s -> {
                var u = urso(s);
                var level = s.overworld();
                var jogador = s.getPlayerList().getPlayers().get(0);
                for (var tipo : new net.minecraft.world.entity.EntityType<?>[] {net.minecraft.world.entity.EntityTypes.FROSTBITE, net.minecraft.world.entity.EntityTypes.STRAY}) {
                    var m = (net.minecraft.world.entity.Mob) tipo.create(level, net.minecraft.world.entity.EntitySpawnReason.JOCKEY);
                    m.snapTo(u.getX(), u.getY(), u.getZ(), 90, 0);
                    m.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new net.minecraft.world.item.ItemStack(
                            tipo == net.minecraft.world.entity.EntityTypes.FROSTBITE ? net.minecraft.world.item.Items.IRON_SPEAR : net.minecraft.world.item.Items.BOW));
                    m.setNoAi(true);
                    m.startRiding(u, true, false);
                    level.addFreshEntity(m);
                }
            });
            ctx.waitTicks(30);
            ctx.takeScreenshot("joquei_lado");
            srv.runCommand("tp @a 4.5 181.5 -0.5 55 10");
            ctx.waitTicks(20);
            ctx.takeScreenshot("joquei_frente");
            srv.runCommand("kill @e[type=!player]");
            ctx.waitTicks(30);
            srv.runCommand("kill @e[type=!player]");
            // joquei do ovo, atacando
            srv.runCommand("tp @a 0.5 181 -12 0 10");
            srv.runCommand("gamemode survival @a");
            srv.runCommand("effect give @a resistance infinite 3");
            srv.runOnServer(s -> {
                var u = io.github.miig1.flecheiro.Extras.URSO.spawn(s.overworld(), new net.minecraft.core.BlockPos(0, 181, 8), net.minecraft.world.entity.EntitySpawnReason.SPAWN_ITEM_USE);
                log("passageiros=" + u.getPassengers().stream().map(e -> e.getType().toShortString()).toList());
            });
            for (int i = 0; i < 10; i++) {
                ctx.waitTicks(15);
                srv.runOnServer(s -> {
                    var j = s.getPlayerList().getPlayers().get(0);
                    var u = urso(s);
                    if (u != null) log("dist=" + u.distanceTo(j) + " vida=" + j.getHealth() + " passageiros=" + u.getPassengers().size());
                });
                if (i % 2 == 0) ctx.takeScreenshot("ataque" + i);
            }
            // sem os dois, sela e vara
            srv.runCommand("gamemode creative @a");
            srv.runCommand("kill @e[type=frostbite]");
            srv.runCommand("kill @e[type=stray]");
            ctx.waitTicks(30);
            srv.runCommand("kill @e[type=item]");
            srv.runCommand("tp @a 0.5 181 0.5 0 20");
            srv.runOnServer(s -> {
                var u = urso(s);
                u.setNoAi(true);
                u.snapTo(0.5, 181, 4, 90, 0);
                u.setYBodyRot(90);
                u.setYHeadRot(90);
                var j = s.getPlayerList().getPlayers().get(0);
                j.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SADDLE));
                var r = j.interactOn(u, net.minecraft.world.InteractionHand.MAIN_HAND, u.position());
                log("sela: " + r + " selado=" + u.isSaddled());
            });
            ctx.waitTicks(20);
            ctx.takeScreenshot("sela");
            srv.runOnServer(s -> s.getPlayerList().getPlayers().get(0).setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY));
            srv.runCommand("tp @a 3.5 182 1 40 20");
            ctx.waitTicks(15);
            ctx.takeScreenshot("sela_diagonal");
            srv.runOnServer(s -> {
                var u = urso(s);
                u.setNoAi(false);
                var j = s.getPlayerList().getPlayers().get(0);
                j.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(io.github.miig1.flecheiro.Extras.VARA_BACALHAU));
                var r = j.interactOn(u, net.minecraft.world.InteractionHand.MAIN_HAND, u.position());
                j.setYRot(0);
                log("controla=" + (u.getControllingPassenger() == j) + " montar=" + r);
            });
            ctx.waitTicks(10);
            ctx.runOnClient(mc -> { mc.player.setYRot(0); mc.player.setXRot(25); mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK); });
            for (int i = 0; i < 3; i++) {
                ctx.waitTicks(25);
                srv.runOnServer(s -> log("montado z=" + s.getPlayerList().getPlayers().get(0).getZ()));
                ctx.takeScreenshot("montado" + i);
            }
            ctx.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
            ctx.takeScreenshot("mao");
        }
    }
}
