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
            for (String c : new String[] {"time set noon", "gamerule spawn_mobs false", "gamemode spectator @a"}) srv.runCommand(c);
            srv.runCommand("tp @a 0 200 0");
            ctx.waitTicks(100);
            srv.runCommand("fill -20 180 -20 20 180 20 smooth_stone");
            srv.runCommand("kill @e[type=!player]");
            String[] tipos = {"plains", "desert", "savanna", "taiga", "snow", "jungle", "swamp"};
            for (int i = 0; i < 7; i++) {
                double x = i < 4 ? 1.9 - i * 1.25 : 1.3 - (i - 4) * 1.25;
                double z = i < 4 ? 3.2 : 5.4;
                double y = i < 4 ? 181 : 182;
                if (i == 4) srv.runCommand("fill -4 181 5 4 181 6 smooth_stone");
                srv.runCommand("summon villager " + x + " " + y + " " + z + " {NoAI:1b,Rotation:[180f,0f],VillagerData:{profession:'vanillalike:beekeeper',level:2,type:'minecraft:" + tipos[i] + "'}}");
            }
            srv.runCommand("tp @a 0.5 181.3 -0.3 0 10");
            ctx.waitTicks(40);
            ctx.takeScreenshot("biomas");
            srv.runCommand("tp @a 3.4 181.4 1.2 45 8");
            ctx.waitTicks(20);
            ctx.takeScreenshot("chapeu");
        }
    }
}
