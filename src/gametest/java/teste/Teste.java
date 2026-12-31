package teste;

import io.github.miig1.flecheiro.*;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

public class Teste implements FabricClientGameTest {
    private static void log(String s) { System.out.println("TESTE " + s); }

    private static ServerPlayer jogador(MinecraftServer s) { return s.getPlayerList().getPlayers().get(0); }

    private static void atirar(MinecraftServer s, ItemStack flecha, double x, double y, double z, float vel) {
        var nivel = s.overworld();
        var f = ((FlechaItem) Flecheiro.ITEM).asProjectile(nivel, new net.minecraft.world.phys.Vec3(x, y, z), flecha, Direction.SOUTH);
        f.shoot(0, 0, 1, vel, 0);
        nivel.addFreshEntity(f);
    }

    @Override
    public void runTest(ClientGameTestContext ctx) {
        try (TestSingleplayerContext sp = ctx.worldBuilder().create()) {
            var srv = sp.getServer();
            ctx.waitTicks(100);
            for (String c : new String[] {"gamemode creative @a", "time set noon", "gamerule spawn_mobs false",
                    "fill -10 99 -5 10 99 25 minecraft:smooth_stone", "fill -10 100 -5 10 110 25 minecraft:air",
                    "tp @a 0.5 100 0.5 0 10"}) srv.runCommand(c);
            ctx.waitTicks(20);

            srv.runOnServer(s -> {
                var inv = jogador(s).getInventory();
                String[][] f = {{"stone","none"},{"copper","fire"},{"iron","ice"},{"gold","pearl"},{"diamond","tnt"},
                        {"iron","wind"},{"iron","sonic"},{"iron","glow"},{"iron","dye_red"}};
                for (int i = 0; i < f.length; i++) inv.setItem(i, new Flecha(f[i][0], f[i][1]).pilha(16));
                inv.setItem(9, new Flecha("iron", "potion_normal").pilha(8, new PotionContents(Potions.POISON)));
                inv.setItem(10, new Flecha("diamond", "dye_blue").pilha(4));
            });
            ctx.waitTicks(20);
            ctx.takeScreenshot("1_itens");

            srv.runCommand("setblock 0 101 2 minecraft:fletching_table");
            srv.runCommand("tp @a 0.5 100 0.5 0 15");
            ctx.waitTicks(20);
            srv.runOnServer(s -> jogador(s).getInventory().setSelectedSlot(8));
            ctx.getInput().pressKey(o -> o.keyUse);
            ctx.waitTicks(20);
            srv.runOnServer(s -> {
                var m = jogador(s).containerMenu;
                log("menu aberto pelo bloco: " + m.getClass().getSimpleName());
                if (m instanceof FlecheiroMenu) {
                    m.getSlot(0).set(new ItemStack(Items.DIAMOND, 5));
                    m.getSlot(1).set(new ItemStack(Items.BAMBOO, 5));
                    m.getSlot(2).set(new ItemStack(Items.TNT, 5));
                    m.broadcastChanges();
                    log("resultado: " + m.getSlot(3).getItem() + " " + m.getSlot(3).getItem().get(Flecheiro.FLECHA));
                }
            });
            ctx.waitTicks(20);
            ctx.takeScreenshot("2_mesa");
            srv.runOnServer(s -> jogador(s).closeContainer());
            ctx.waitTicks(10);

            // flechas cravadas na parede, para conferir o visual
            srv.runCommand("fill -5 100 6 5 103 6 minecraft:oak_planks");
            srv.runCommand("tp @a 0.5 100 2.5 0 5");
            srv.runOnServer(s -> {
                String[] e = {"none","fire","ice","glow","dye_red","dye_blue","potion_normal"};
                for (int i = 0; i < e.length; i++) {
                    atirar(s, new Flecha("iron", e[i]).pilha(1, e[i].startsWith("potion") ? new PotionContents(Potions.POISON) : null),
                            -2.1 + i * 0.7, 101.4, 3.5, 1.2F);
                }
            });
            ctx.waitTicks(30);
            ctx.takeScreenshot("3_cravadas");

            // TNT com pedra
            srv.runCommand("fill -5 100 6 5 103 9 minecraft:stone");
            srv.runOnServer(s -> atirar(s, new Flecha("iron", "tnt").pilha(1), 3.5, 101.5, 4.5, 2F));
            ctx.waitTicks(20);
            srv.runOnServer(s -> log("tnt: bloco atingido virou " + s.overworld().getBlockState(new BlockPos(3, 101, 6))));

            // corante e gelo em vaca
            srv.runCommand("fill -5 100 6 5 103 9 minecraft:air");
            srv.runCommand("summon minecraft:cow -3.5 100 8.5 {NoAI:1b}");
            srv.runCommand("summon minecraft:cow 3.5 100 8.5 {NoAI:1b}");
            ctx.waitTicks(10);
            srv.runOnServer(s -> {
                atirar(s, new Flecha("iron", "dye_red").pilha(1), -3.5, 100.8, 6.0, 2F);
                atirar(s, new Flecha("iron", "ice").pilha(1), 3.5, 100.8, 6.0, 2F);
            });
            ctx.waitTicks(15);
            srv.runOnServer(s -> {
                for (LivingEntity v : s.overworld().getEntitiesOfClass(LivingEntity.class, new AABB(-6, 99, 7, 6, 103, 10))) {
                    log("vaca x=" + v.getX() + " vida=" + v.getHealth() + " tinta=" + v.getAttached(Flecheiro.TINTA) + " congelando=" + v.getTicksFrozen());
                }
            });
            // vento, som, perola e pocoes nao podem travar o jogo
            srv.runOnServer(s -> {
                for (String e : new String[] {"wind","sonic","pearl","potion_splash","potion_lingering"}) {
                    atirar(s, new Flecha("iron", e).pilha(1, new PotionContents(Potions.POISON)), 0.5, 101, 5, 1.5F);
                }
            });
            ctx.waitTicks(60);
            ctx.takeScreenshot("4_efeitos");

            srv.runOnServer(s -> jogador(s).setAttached(Flecheiro.TINTA, new Tinta(Tinta.cor("lime"), s.overworld().getGameTime())));
            ctx.waitTicks(15);
            ctx.takeScreenshot("5_tinta");

            for (String tipo : new String[] {"skeleton", "stray", "bogged", "piglin"}) {
                for (int i = 0; i < 40; i++) srv.runCommand("summon minecraft:" + tipo + " " + (i % 10 - 4.5) + " 100 " + (15 + i / 10) + "");
                ctx.waitTicks(5);
                srv.runOnServer(s -> {
                    var mobs = s.overworld().getEntitiesOfClass(Mob.class, new AABB(-10, 99, 12, 10, 104, 24));
                    var com = mobs.stream().filter(m -> m.getAttached(Flecheiro.ALJAVA) != null).toList();
                    log(tipo + ": " + com.size() + "/" + mobs.size() + " com aljava "
                            + (com.isEmpty() ? "" : com.get(0).getAttached(Flecheiro.ALJAVA).get(Flecheiro.FLECHA)));
                    mobs.forEach(m -> m.discard());
                });
            }

            String[] tabelas = {"chests/jungle_temple_dispenser", "chests/bastion_other", "chests/bastion_bridge",
                    "chests/pillager_outpost", "chests/village/village_fletcher", "chests/jungle_temple"};
            for (int i = 0; i < tabelas.length; i++) {
                String t = tabelas[i];
                srv.runCommand("setblock 8 100 0 minecraft:air");
                srv.runCommand("setblock 8 100 0 minecraft:chest");
                srv.runCommand("loot insert 8 100 0 loot minecraft:" + t);
                for (int k = 0; k < 4; k++) srv.runCommand("loot insert 8 100 0 loot minecraft:" + t);
                srv.runOnServer(s -> {
                    var bau = (net.minecraft.world.Container) s.overworld().getBlockEntity(new BlockPos(8, 100, 0));
                    StringBuilder sb = new StringBuilder();
                    for (int j = 0; j < bau.getContainerSize(); j++) {
                        ItemStack it = bau.getItem(j);
                        if (it.getItem() instanceof net.minecraft.world.item.ArrowItem) {
                            sb.append(it.getCount()).append('x').append(it.getItem() == Flecheiro.ITEM ? it.get(Flecheiro.FLECHA).visual() : it.getItem().toString()).append(' ');
                        }
                    }
                    log("loot " + t + ": " + sb);
                });
            }
        }
    }
}
