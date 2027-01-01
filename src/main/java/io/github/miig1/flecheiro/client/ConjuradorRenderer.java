package io.github.miig1.flecheiro.client;

import io.github.miig1.flecheiro.ConjuradorEntity;
import io.github.miig1.flecheiro.Extras;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class ConjuradorRenderer<T extends ConjuradorEntity> extends MobRenderer<T, ConjuradorEstado, EntityModel<ConjuradorEstado>> {
    private final Identifier textura;

    public ConjuradorRenderer(EntityRendererProvider.Context context, EntityModel<ConjuradorEstado> modelo, String nome) {
        super(context, modelo, 0.5F);
        textura = Extras.id("textures/entity/" + nome + ".png");
        RenderType brilho = RenderTypes.entityTranslucentEmissive(Extras.id("textures/entity/" + nome + "_glow.png"));
        addLayer(new EyesLayer<ConjuradorEstado, EntityModel<ConjuradorEstado>>(this) {
            @Override
            public RenderType renderType() {
                return brilho;
            }
        });
    }

    @Override
    public ConjuradorEstado createRenderState() {
        return new ConjuradorEstado();
    }

    @Override
    public void extractRenderState(T mob, ConjuradorEstado estado, float parcial) {
        super.extractRenderState(mob, estado, parcial);
        estado.conjuro = mob.ticksConjurando > 0 ? mob.ticksConjurando + parcial : 0;
    }

    @Override
    public Identifier getTextureLocation(ConjuradorEstado estado) {
        return textura;
    }
}
