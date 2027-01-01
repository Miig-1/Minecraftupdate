package io.github.miig1.flecheiro.client;

import io.github.miig1.flecheiro.GeomanteEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;

/** Anda curvado com o cajado em pe; ao conjurar, deita o cajado entre as maos e baixa a cabeca num golpe. */
public class GeomanteModelo extends EntityModel<ConjuradorEstado> {
    private final ModelPart cabeca, bracoD, bracoE, pernaD, pernaE, cajado;

    public GeomanteModelo(ModelPart root) {
        super(root);
        cabeca = root.getChild("cabeca");
        bracoD = root.getChild("braco_d");
        bracoE = root.getChild("braco_e");
        pernaD = root.getChild("perna_d");
        pernaE = root.getChild("perna_e");
        cajado = root.getChild("cajado");
    }

    static float suave(float a, float b, float t) {
        float k = Math.min(1, Math.max(0, (t - a) / (b - a)));
        return k * k * (3 - 2 * k);
    }

    static float rad(float graus) {
        return (float) Math.toRadians(graus);
    }

    @Override
    public void setupAnim(ConjuradorEstado e) {
        super.setupAnim(e);
        float t = Math.min(1, e.conjuro / GeomanteEntity.CONJURO);
        float k = suave(0, .2F, t) * (1 - suave(.8F, 1, t));
        float golpe = 22 * suave(.2F, .42F, t) * (1 - suave(.46F, .56F, t))
                - 26 * suave(.46F, .56F, t) * (1 - suave(.68F, .85F, t));
        float fase = e.walkAnimationPos * 0.6662F;
        float forca = Math.min(1, e.walkAnimationSpeed);
        float passo = (float) Math.cos(fase) * forca;
        pernaE.xRot = rad(-40 * passo);
        pernaD.xRot = rad(40 * passo);
        cabeca.xRot = rad(-golpe);
        cabeca.yRot = rad(e.yRot) * (1 - k);
        float balanco = (float) Math.sin(2 * fase) * 3 * forca;
        bracoD.xRot = rad(-(44 + 34 * k + balanco));
        bracoD.yRot = rad(20 * k);
        bracoD.zRot = rad(44 * (1 - k));
        bracoE.xRot = rad(-(-35 * passo + 78 * k));
        bracoE.yRot = rad(-34 * k);
        // o cajado segue a mao (ponta do braco); deitado, fica centrado
        float mx = 0, my = 8.5F, mz = 0;
        float cx = (float) Math.cos(bracoD.xRot), sx = (float) Math.sin(bracoD.xRot);
        float y1 = my * cx - mz * sx, z1 = my * sx + mz * cx;
        float cy = (float) Math.cos(bracoD.yRot), sy = (float) Math.sin(bracoD.yRot);
        float x2 = mx * cy + z1 * sy, z2 = -mx * sy + z1 * cy;
        float cz = (float) Math.cos(bracoD.zRot), sz = (float) Math.sin(bracoD.zRot);
        float x3 = x2 * cz - y1 * sz, y3 = x2 * sz + y1 * cz;
        cajado.x = (bracoD.x + x3) * (1 - k);
        cajado.y = bracoD.y + y3;
        cajado.z = bracoD.z + z2;
        cajado.xRot = rad(12 * (1 - k));
        cajado.zRot = rad(90 * k);
    }
}
