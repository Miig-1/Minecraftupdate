package io.github.miig1.flecheiro.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.miig1.flecheiro.Extras;
import io.github.miig1.flecheiro.UrsoEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.animal.polarbear.PolarBearModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/** Modelo do urso polar do jogo com a textura gelada, mais uma camada propria de pelos em 2D e a sela de dois lugares. */
public class UrsoRenderer extends MobRenderer<UrsoEntity, UrsoEstado, PolarBearModel> {
    public static final ModelLayerLocation ADORNOS = new ModelLayerLocation(Extras.id("polar_mount"), "main");
    private static final Identifier URSO = Extras.id("textures/entity/polar_mount_body.png");

    public static class Adornos extends EntityModel<UrsoEstado> {
        private final ModelPart sela;

        public Adornos(ModelPart root) {
            super(root);
            sela = root.getChild("sela");
        }

        @Override
        public void setupAnim(UrsoEstado estado) {
            super.setupAnim(estado);
            sela.visible = estado.selado;
        }
    }

    public UrsoRenderer(EntityRendererProvider.Context context) {
        super(context, new PolarBearModel(context.bakeLayer(ModelLayers.POLAR_BEAR)), 0.9F);
        Adornos adornos = new Adornos(context.bakeLayer(ADORNOS));
        Identifier textura = Extras.id("textures/entity/polar_mount.png");
        addLayer(new RenderLayer<UrsoEstado, PolarBearModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector coletor, int luz, UrsoEstado estado, float yRot, float xRot) {
                if (estado.isInvisible) return;
                coletor.submitModel(adornos, estado, pose, RenderTypes.entityCutout(textura), luz,
                        LivingEntityRenderer.getOverlayCoords(estado, 0.0F), estado.outlineColor);
            }
        });
    }

    @Override
    public UrsoEstado createRenderState() {
        return new UrsoEstado();
    }

    @Override
    public void extractRenderState(UrsoEntity urso, UrsoEstado estado, float parcial) {
        super.extractRenderState(urso, estado, parcial);
        estado.selado = urso.isSaddled();
    }

    @Override
    public Identifier getTextureLocation(UrsoEstado estado) {
        return URSO;
    }
}
