package teste;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import io.github.miig1.flecheiro.IceologerEntity;

public class Teste implements FabricClientGameTest {
    private static void log(String s) { System.out.println("TESTE " + s); }

    @Override
    public void runTest(ClientGameTestContext ctx) {
        try (TestSingleplayerContext sp = ctx.worldBuilder().create()) {
            var srv = sp.getServer();
            ctx.waitTicks(100);
            for (String c : new String[] {"time set noon", "gamerule spawn_mobs false",
                    "fill -10 99 -5 10 99 25 minecraft:smooth_stone", "fill -10 100 -5 10 110 25 minecraft:air",
                    "tp @a 0.5 100 0.5 0 5", "gamemode creative @a",
                    "summon iceologer:iceologer 0.5 100 4.5 {NoAI:1b,Rotation:[180f,0f]}"}) srv.runCommand(c);
            ctx.waitTicks(40);
            ctx.takeScreenshot("1_iceologer");
            srv.runCommand("tp @a 0.5 100 2.3 0 15");
            ctx.waitTicks(10);
            ctx.takeScreenshot("3_frente");
            srv.runCommand("tp @e[type=iceologer:iceologer] 0.5 100 4.5 140 0");
            ctx.waitTicks(30);
            ctx.takeScreenshot("4_lado");
            srv.runCommand("kill @e[type=iceologer:iceologer]");
            ctx.waitTicks(30);
            srv.runOnServer(s -> {
                for (ItemEntity i : s.overworld().getEntitiesOfClass(ItemEntity.class, new AABB(-10, 99, -5, 10, 105, 25))) log("drop " + i.getItem());
            });
            srv.runCommand("kill @e[type=!minecraft:player]");
            srv.runCommand("gamemode survival @a");
            srv.runCommand("effect give @a minecraft:resistance infinite 2 true");
            srv.runCommand("summon iceologer:iceologer 0.5 100 11.5 {Rotation:[180f,0f]}");
            boolean foto = false;
            for (int t = 0; t < 40; t++) {
                ctx.waitTicks(10);
                final int tt = t;
                final boolean[] bloco = {false};
                srv.runOnServer(s -> {
                    var area = new AABB(-20, 95, -20, 20, 120, 40);
                    var blocos = s.overworld().getEntitiesOfClass(Display.BlockDisplay.class, area);
                    var ice = s.overworld().getEntitiesOfClass(IceologerEntity.class, area);
                    var p = s.getPlayerList().getPlayers().get(0);
                    bloco[0] = !blocos.isEmpty();
                    log("t=" + (tt * 10) + " vida=" + p.getHealth() + " blocos=" + blocos.size()
                            + (blocos.isEmpty() ? "" : " yBloco=" + blocos.get(0).getY())
                            + " iceologers=" + ice.size() + (ice.isEmpty() ? "" : " lancando=" + ice.get(0).isCastingSpell())
                            + " efeitos=" + p.getActiveEffects().size());
                });
                if (bloco[0] && !foto) { ctx.waitTicks(5); ctx.takeScreenshot("2_ataque"); foto = true; }
            }
        }
    }
}
