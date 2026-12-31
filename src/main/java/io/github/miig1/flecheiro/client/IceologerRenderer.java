package io.github.miig1.flecheiro.client;

import io.github.miig1.flecheiro.IceologerEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EvokerRenderer;
import net.minecraft.client.renderer.entity.state.EvokerRenderState;
import net.minecraft.resources.Identifier;

public class IceologerRenderer extends EvokerRenderer<IceologerEntity> {
    private static final Identifier TEXTURA = Identifier.fromNamespaceAndPath("iceologer", "textures/entity/iceologer.png");

    public IceologerRenderer(EntityRendererProvider.Context contexto) {
        super(contexto);
        model.getHat().visible = true; // o capuz fica na camada de chapeu
    }

    @Override
    public Identifier getTextureLocation(EvokerRenderState estado) {
        return TEXTURA;
    }
}
