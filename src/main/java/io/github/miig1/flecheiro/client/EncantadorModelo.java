package io.github.miig1.flecheiro.client;

import io.github.miig1.flecheiro.EncantadorEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;

/** Segura o livro deitado; ao conjurar, o livro flutua aberto na frente, ele se curva e ergue os bracos em V. */
public class EncantadorModelo extends EntityModel<ConjuradorEstado> {
    private final ModelPart tronco, cabeca, capa, saia, bracoD, bracoE, pernaD, pernaE, livro, lombada, capaA, capaB;

    public EncantadorModelo(ModelPart root) {
        super(root);
        tronco = root.getChild("tronco");
        cabeca = tronco.getChild("cabeca");
        capa = tronco.getChild("capa");
        saia = root.getChild("saia");
        bracoD = root.getChild("braco_d");
        bracoE = root.getChild("braco_e");
        pernaD = root.getChild("perna_d");
        pernaE = root.getChild("perna_e");
        livro = root.getChild("livro");
        lombada = livro.getChild("lombada");
        capaA = lombada.getChild("capa_a");
        capaB = lombada.getChild("capa_b");
    }

    /** Interpola entre quadros-chave {tempo, valor}. */
    private static float quadros(float t, float... p) {
        for (int i = 0; i + 3 < p.length; i += 2) {
            if (t >= p[i] && t <= p[i + 2]) {
                float k = GeomanteModelo.suave(p[i], p[i + 2], t);
                return p[i + 1] * (1 - k) + p[i + 3] * k;
            }
        }
        return p[p.length - 1];
    }

    private static float rad(float graus) {
        return GeomanteModelo.rad(graus);
    }

    @Override
    public void setupAnim(ConjuradorEstado e) {
        super.setupAnim(e);
        float t = Math.min(1, e.conjuro / EncantadorEntity.CONJURO);
        float fase = e.walkAnimationPos * 0.6662F;
        float passo = (float) Math.cos(fase) * Math.min(1, e.walkAnimationSpeed);
        pernaE.xRot = rad(-38 * passo);
        pernaD.xRot = rad(38 * passo);

        float dx = quadros(t, 0, 62, .08F, 62, .2F, 40, .3F, 85, .38F, 25, .48F, 150, .6F, 155, .68F, 165, .8F, 160, .92F, 62, 1, 62);
        float dz = quadros(t, 0, -22, .08F, -22, .2F, -10, .3F, 55, .38F, 8, .48F, 14, .6F, 12, .68F, -52, .8F, -55, .92F, -22, 1, -22);
        float ex = quadros(t, 0, 62, .08F, 62, .2F, 40, .3F, 55, .38F, 25, .48F, 150, .6F, 155, .68F, 165, .8F, 160, .92F, 62, 1, 62);
        float ez = quadros(t, 0, 22, .08F, 22, .2F, 10, .3F, 18, .38F, -8, .48F, -14, .6F, -12, .68F, 52, .8F, 55, .92F, 22, 1, 22);
        float curva = quadros(t, 0, 0, .28F, 0, .38F, -38, .48F, 10, .66F, 8, .72F, -6, .9F, 0, 1, 0);
        float vento = quadros(t, 0, 8, .42F, 10, .52F, 60, .7F, 35, .9F, 8, 1, 8);

        tronco.xRot = rad(-curva);
        cabeca.xRot = rad(curva * .55F);
        cabeca.yRot = rad(e.yRot) * (t > 0 ? 0 : 1);
        capa.xRot = rad(vento);
        saia.xRot = rad(-curva * .25F);
        // os ombros acompanham a inclinacao do tronco
        float oy = 12 - 10 * (float) Math.cos(tronco.xRot), oz = -10 * (float) Math.sin(tronco.xRot);
        bracoD.y = bracoE.y = oy;
        bracoD.z = bracoE.z = oz;
        bracoD.xRot = rad(-dx);
        bracoD.zRot = rad(dz);
        bracoE.xRot = rad(-ex);
        bracoE.zRot = rad(ez);

        float aberto = quadros(t, 0, 0, .12F, 0, .28F, 1, .8F, 1, .92F, 0, 1, 0);
        float by = quadros(t, 0, 17.6F, .08F, 17.6F, .28F, 15, .5F, 16, .64F, 14, .78F, 16, .94F, 17.6F, 1, 17.6F);
        float bz = quadros(t, 0, -10.5F, .08F, -10.5F, .28F, -14, .94F, -10.5F, 1, -10.5F);
        float flutua = (float) Math.sin(e.ageInTicks * .3F) * .6F * aberto;
        livro.y = 24 - by - flutua;
        livro.z = bz;
        livro.xRot = rad(-(8 * (1 - aberto) + 34 * aberto));
        lombada.yRot = rad(-90 * (1 - aberto));
        float pagina = quadros(t, 0, 0, .5F, 0, .56F, 30, .62F, 0, 1, 0);
        float bate = (float) Math.sin(e.ageInTicks * .5F) * 4 * aberto;
        float angulo = aberto * (8 + pagina + bate);
        capaA.x = capaB.x = 3.25F * (1 - aberto);
        capaA.zRot = rad(angulo);
        capaB.zRot = rad(-(angulo + 180 * (1 - aberto)));
    }
}
