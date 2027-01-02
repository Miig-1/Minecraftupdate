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
            srv.runCommand("tp @a 0 200 0");
            ctx.waitTicks(100);
            srv.runCommand("fill -4 180 -4 4 180 4 stone");
            srv.runCommand("gamemode creative @a");
            srv.runCommand("tp @a 0.5 181 -3");
            srv.runCommand("summon vanillalike:enchanter 0.5 181 2 {NoAI:1b}");
            ctx.waitTicks(20);
            srv.runCommand("kill @e[type=vanillalike:enchanter]");
            ctx.waitTicks(5);
            srv.runOnServer(s -> {
                for (var e : s.overworld().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(-20, 170, -20, 20, 200, 20)))
                    log("drop " + e.getItem() + " " + e.getItem().getComponents().get(net.minecraft.core.component.DataComponents.STORED_ENCHANTMENTS));
            });
        }
    }
}
