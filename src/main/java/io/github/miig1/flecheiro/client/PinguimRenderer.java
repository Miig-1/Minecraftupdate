package io.github.miig1.flecheiro.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.miig1.flecheiro.Extras;
import io.github.miig1.flecheiro.PinguimEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;

public class PinguimRenderer extends MobRenderer<PinguimEntity, PinguimRenderer.Estado, PinguimRenderer.Modelo> {
    public static final ModelLayerLocation ADULTO = new ModelLayerLocation(Extras.id("penguin"), "main");
    public static final ModelLayerLocation FILHOTE = new ModelLayerLocation(Extras.id("penguin"), "baby");

    private final Modelo adulto;
    private final Modelo filhote;

    public PinguimRenderer(EntityRendererProvider.Context context) {
        super(context, new Modelo(context.bakeLayer(ADULTO)), 0.4F);
        adulto = model;
        filhote = new Modelo(context.bakeLayer(FILHOTE));
    }

    public static class Estado extends LivingEntityRenderState {
        boolean deslizando, empurrando;
    }

    /** As mesmas animacoes da previa: parado, andar, deslizar, nadar e empurrar. */
    public static class Modelo extends EntityModel<Estado> {
        private final ModelPart raiz, cabeca, corpo, asaE, asaD, peE, peD;

        public Modelo(ModelPart root) {
            super(root);
            raiz = root.getChild("raiz");
            corpo = raiz.getChild("corpo");
            cabeca = corpo.getChild("cabeca");
            asaE = corpo.getChild("asa_e");
            asaD = corpo.getChild("asa_d");
            peE = raiz.getChild("pe_e");
            peD = raiz.getChild("pe_d");
        }

        // graus e pixels no mesmo sistema da previa (y para cima); aqui convertidos para o do jogo
        private static void gira(ModelPart p, float x, float y, float z) {
            p.xRot += (float) Math.toRadians(-x);
            p.yRot += (float) Math.toRadians(-y);
            p.zRot += (float) Math.toRadians(z);
        }

        private static void move(ModelPart p, float x, float y, float z) {
            p.x -= x;
            p.y -= y;
            p.z += z;
        }

        private static float sin(float a) {
            return (float) Math.sin(a);
        }

        private static float cos(float a) {
            return (float) Math.cos(a);
        }

        @Override
        public void setupAnim(Estado e) {
            super.setupAnim(e);
            cabeca.yRot += (float) Math.toRadians(e.yRot) * 0.6F;
            if (e.empurrando) {
                float a = e.ageInTicks * 0.6F, s = sin(a), c = cos(a);
                gira(raiz, -24, 0, 4 * s);
                move(raiz, 0, .5F * Math.abs(c), -.8F * Math.max(0, s));
                gira(cabeca, 20, 0, 0);
                gira(asaE, -35, 0, 22);
                gira(asaD, -35, 0, -22);
                gira(peE, 25 * s, 0, 0);
                gira(peD, -25 * s, 0, 0);
                move(peE, 0, 1.2F * Math.max(0, c), -2 * s + 2);
                move(peD, 0, 1.2F * Math.max(0, -c), 2 * s + 2);
            } else if (e.isInWater) {
                float a = e.ageInTicks * 0.35F, s = sin(a);
                gira(raiz, -78, 7 * s, 0);
                move(raiz, 0, 7 + .8F * sin(2 * a), 8);
                gira(cabeca, 75, 0, 0);
                move(cabeca, 0, 3, -3);
                gira(asaE, 0, 0, 55 + 38 * sin(2 * a));
                gira(asaD, 0, 0, -55 - 38 * sin(2 * a));
                gira(peE, -80 + 22 * s, 0, 0);
                gira(peD, -80 - 22 * s, 0, 0);
            } else if (e.deslizando) {
                float a = e.ageInTicks * 0.3F, s = sin(a);
                gira(raiz, -90, 3 * s, 4 * sin(2 * a));
                move(raiz, 0, 3, 8);
                gira(cabeca, 80, 0, 0);
                move(cabeca, 0, 3, -3);
                gira(asaE, -12, 0, 26 + 10 * s);
                gira(asaD, -12, 0, -26 - 10 * s);
                gira(peE, -85, 0, 0);
                gira(peD, -85, 0, 0);
            } else if (e.walkAnimationSpeed > 0.05F) {
                float a = e.walkAnimationPos * 1.6F, s = sin(a), c = cos(a);
                float k = Math.min(1.0F, e.walkAnimationSpeed * 2.5F);
                gira(raiz, 0, 4 * c * k, 9 * s * k);
                move(raiz, 0, .7F * Math.abs(c) * k, 0);
                gira(cabeca, 0, -3 * c * k, -2 * s * k);
                gira(asaE, 0, 0, (16 + 8 * c) * k);
                gira(asaD, 0, 0, (-16 + 8 * c) * k);
                gira(peE, 22 * s * k, 0, -9 * s * k);
                gira(peD, -22 * s * k, 0, -9 * s * k);
                move(peE, 0, 1.4F * Math.max(0, c) * k, -1.8F * s * k);
                move(peD, 0, 1.4F * Math.max(0, -c) * k, 1.8F * s * k);
            } else {
                float a = e.ageInTicks * 0.08F, s = sin(a);
                gira(cabeca, 0, 5 * s, 0);
                move(corpo, 0, .35F * Math.max(0, sin(2 * a)), 0);
                gira(asaE, 0, 0, 4 + 4 * s);
                gira(asaD, 0, 0, -4 - 4 * s);
            }
        }
    }

    @Override
    public Estado createRenderState() {
        return new Estado();
    }

    @Override
    public void extractRenderState(PinguimEntity pinguim, Estado estado, float parcial) {
        super.extractRenderState(pinguim, estado, parcial);
        estado.deslizando = pinguim.deslizando();
        estado.empurrando = pinguim.empurrando();
        if (!estado.empurrando && (estado.deslizando || pinguim.isInWater())) {
            double dx = pinguim.getX() - pinguim.xo, dz = pinguim.getZ() - pinguim.zo;
            if (dx * dx + dz * dz > 0.0004) {
                estado.bodyRot = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
                estado.yRot = 0;
            }
        }
        if (estado.empurrando) {
            // o barco anda no computador de quem pilota; o pinguim e desenhado colado nele
            for (var barco : pinguim.level().getEntitiesOfClass(net.minecraft.world.entity.vehicle.boat.AbstractBoat.class,
                    pinguim.getBoundingBox().inflate(4.0))) {
                if (barco.getControllingPassenger() == null) continue;
                var popa = barco.getPosition(parcial).subtract(
                        net.minecraft.world.phys.Vec3.directionFromRotation(0.0F, barco.getViewYRot(parcial)).scale(1.05));
                estado.x = popa.x;
                estado.y = popa.y - 0.3;
                estado.z = popa.z;
                estado.bodyRot = barco.getViewYRot(parcial);
                estado.yRot = 0;
                break;
            }
        }
    }

    @Override
    public void submit(Estado estado, PoseStack pose, SubmitNodeCollector coletor, CameraRenderState camera) {
        model = estado.isBaby ? filhote : adulto;
        super.submit(estado, pose, coletor, camera);
    }

    @Override
    public Identifier getTextureLocation(Estado estado) {
        return Extras.id(estado.isBaby ? "textures/entity/penguin_baby.png" : "textures/entity/penguin.png");
    }
}
