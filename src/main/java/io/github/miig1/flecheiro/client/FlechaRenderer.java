package io.github.miig1.flecheiro.client;

import io.github.miig1.flecheiro.FlechaEntity;
import io.github.miig1.flecheiro.Flecheiro;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class FlechaRenderer extends ArrowRenderer<FlechaEntity, FlechaRenderState> {
    public FlechaRenderer(EntityRendererProvider.Context contexto) {
        super(contexto);
    }

    @Override
    protected Identifier getTextureLocation(FlechaRenderState estado) {
        String v = estado.visual.replace("/potion", "/none").replace('/', '_');
        return Flecheiro.id("textures/entity/" + v + ".png");
    }

    @Override
    public FlechaRenderState createRenderState() {
        return new FlechaRenderState();
    }

    @Override
    public void extractRenderState(FlechaEntity flecha, FlechaRenderState estado, float parcial) {
        super.extractRenderState(flecha, estado, parcial);
        estado.visual = flecha.visual();
    }
}
