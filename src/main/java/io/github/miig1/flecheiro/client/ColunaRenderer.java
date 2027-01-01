package io.github.miig1.flecheiro.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.miig1.flecheiro.ColunaEntity;
import io.github.miig1.flecheiro.Extras;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;

public class ColunaRenderer extends EntityRenderer<ColunaEntity, ColunaRenderer.Estado> {
    public static class Estado extends EntityRenderState {
        boolean explosiva;
        float idade;
    }

    public static class Modelo extends EntityModel<Estado> {
        public Modelo(ModelPart root) {
            super(root);
        }
    }

    public static LayerDefinition malha() {
        MeshDefinition malha = new MeshDefinition();
        malha.getRoot().addOrReplaceChild("coluna",
                CubeListBuilder.create().texOffs(0, 0).addBox(-7, -26, -7, 14, 50, 14), PartPose.ZERO);
        return LayerDefinition.create(malha, 64, 64);
    }

    private final Modelo modelo;

    public ColunaRenderer(EntityRendererProvider.Context context) {
        super(context);
        modelo = new Modelo(context.bakeLayer(new net.minecraft.client.model.geom.ModelLayerLocation(Extras.id("column"), "main")));
    }

    @Override
    public Estado createRenderState() {
        return new Estado();
    }

    @Override
    public void extractRenderState(ColunaEntity coluna, Estado estado, float parcial) {
        super.extractRenderState(coluna, estado, parcial);
        estado.explosiva = coluna.explosiva();
        estado.idade = coluna.tickCount + parcial;
    }

    @Override
    public void submit(Estado e, PoseStack pose, SubmitNodeCollector coletor, CameraRenderState camera) {
        float sobe = GeomanteModelo.suave(0, 6, e.idade);
        if (!e.explosiva) sobe *= 1 - GeomanteModelo.suave(ColunaEntity.DURACAO - 6, ColunaEntity.DURACAO, e.idade);
        pose.pushPose();
        pose.translate(0.0, -3.125 * (1 - sobe), 0.0);
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.translate(0.0, -1.5, 0.0);
        var textura = Extras.id(e.explosiva ? "textures/entity/column_explosive.png" : "textures/entity/column.png");
        coletor.submitModel(modelo, e, pose, RenderTypes.entityCutout(textura), e.lightCoords, OverlayTexture.NO_OVERLAY, e.outlineColor, null);
        // pisca cada vez mais rapido, do vermelho ao amarelo
        float ritmo = e.idade < 24 ? 4 : 2;
        if (e.explosiva && e.idade > 6 && (int) (e.idade / ritmo) % 2 == 0) {
            int nivel = e.idade < 18 ? 0 : e.idade < 30 ? 1 : 2;
            coletor.submitModel(modelo, e, pose, RenderTypes.entityTranslucentEmissive(Extras.id("textures/entity/column_glow" + nivel + ".png")),
                    e.lightCoords, OverlayTexture.NO_OVERLAY, e.outlineColor, null);
        }
        pose.popPose();
        super.submit(e, pose, coletor, camera);
    }
}
