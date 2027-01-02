package io.github.miig1.flecheiro.client;

import io.github.miig1.flecheiro.Flecheiro;
import io.github.miig1.flecheiro.Tinta;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.WritableRegistry;
import net.minecraft.client.renderer.entity.EntityRenderers;

public class FlecheiroClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRenderers.register((WritableRegistry) BuiltInClientRegistries.ENTITY_RENDERER, Flecheiro.ENTIDADE, FlechaRenderer::new);
        MenuScreens.register((WritableRegistry) BuiltInClientRegistries.MENU_SCREEN, Flecheiro.MENU, FlecheiroScreen::new);
        EntityRenderers.register((WritableRegistry) BuiltInClientRegistries.ENTITY_RENDERER, io.github.miig1.flecheiro.Iceologer.TIPO, IceologerRenderer::new);
        EntityRenderers.register((WritableRegistry) BuiltInClientRegistries.ENTITY_RENDERER, io.github.miig1.flecheiro.Extras.PINGUIM, PinguimRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(PinguimRenderer.ADULTO, PinguimMalhas::adulto);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(PinguimRenderer.FILHOTE, PinguimMalhas::filhote);
        var geomante = new net.minecraft.client.model.geom.ModelLayerLocation(io.github.miig1.flecheiro.Extras.id("geomancer"), "main");
        var encantador = new net.minecraft.client.model.geom.ModelLayerLocation(io.github.miig1.flecheiro.Extras.id("enchanter"), "main");
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(geomante, GeomanteMalha::criar);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(encantador, EncantadorMalha::criar);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                new net.minecraft.client.model.geom.ModelLayerLocation(io.github.miig1.flecheiro.Extras.id("column"), "main"), ColunaRenderer::malha);
        EntityRenderers.register((WritableRegistry) BuiltInClientRegistries.ENTITY_RENDERER, io.github.miig1.flecheiro.Extras.GEOMANTE,
                c -> new ConjuradorRenderer<io.github.miig1.flecheiro.GeomanteEntity>(c, new GeomanteModelo(c.bakeLayer(geomante)), "geomancer"));
        EntityRenderers.register((WritableRegistry) BuiltInClientRegistries.ENTITY_RENDERER, io.github.miig1.flecheiro.Extras.ENCANTADOR,
                c -> new ConjuradorRenderer<io.github.miig1.flecheiro.EncantadorEntity>(c, new EncantadorModelo(c.bakeLayer(encantador)), "enchanter"));
        EntityRenderers.register((WritableRegistry) BuiltInClientRegistries.ENTITY_RENDERER, io.github.miig1.flecheiro.Extras.COLUNA, ColunaRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(UrsoRenderer.ADORNOS,
                () -> UrsoMalha.criar().apply(net.minecraft.client.model.geom.builders.MeshTransformer.scaling(1.2F)));
        EntityRenderers.register((WritableRegistry) BuiltInClientRegistries.ENTITY_RENDERER, io.github.miig1.flecheiro.Extras.URSO, UrsoRenderer::new);
        HudElementRegistry.addLast(Flecheiro.id("tinta"), graphics -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            Tinta t = mc.player.getAttached(Flecheiro.TINTA);
            if (t == null) return;
            long idade = mc.player.level().getGameTime() - t.inicio();
            if (idade < 0 || idade >= 80) return;
            int alfa = idade < 50 ? 235 : (int) (235 * (80 - idade) / 30);
            graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), alfa << 24 | t.cor());
        });
    }
}
