package io.github.miig1.flecheiro.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Gerado a partir da previa aprovada. */
public final class EncantadorMalha {
    public static LayerDefinition criar() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition root = malha.getRoot();
        PartDefinition perna_d = root.addOrReplaceChild("perna_d", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F, 0.0F, 0.0F)),
                PartPose.offsetAndRotation(-2.0F,12.0F,0.0F, 0.0F,0.0F,0.0F));
        PartDefinition perna_e = root.addOrReplaceChild("perna_e", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F, 0.0F, 0.0F)),
                PartPose.offsetAndRotation(2.0F,12.0F,0.0F, 0.0F,0.0F,0.0F));
        PartDefinition tronco = root.addOrReplaceChild("tronco", CubeListBuilder.create()
                .texOffs(16, 0).addBox(-4.0F, -12.0F, -3.0F, 8.0F, 12.0F, 6.0F, new CubeDeformation(0.0F, 0.0F, 0.0F))
                .texOffs(44, 0).addBox(-4.0F, -12.0F, -3.0F, 8.0F, 12.0F, 6.0F, new CubeDeformation(0.4F, 0.4F, 0.4F)),
                PartPose.offsetAndRotation(0.0F,12.0F,0.0F, 0.0F,0.0F,0.0F));
        PartDefinition saia = root.addOrReplaceChild("saia", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 8.0F, 6.0F, new CubeDeformation(0.4F, 0.4F, 0.4F)),
                PartPose.offsetAndRotation(0.0F,12.0F,0.0F, 0.0F,0.0F,0.0F));
        PartDefinition capa = tronco.addOrReplaceChild("capa", CubeListBuilder.create()
                .texOffs(100, 0).addBox(-5.0F, 0.0F, -0.45F, 10.0F, 18.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.25F)),
                PartPose.offsetAndRotation(0.0F,-11.0F,3.6F, 0.0F,0.0F,0.0F));
        PartDefinition cabeca = tronco.addOrReplaceChild("cabeca", CubeListBuilder.create()
                .texOffs(0, 19).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.0F, 0.0F, 0.0F))
                .texOffs(32, 19).addBox(-1.0F, -3.0F, -6.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F, 0.0F, 0.0F))
                .texOffs(40, 19).addBox(2.0F, -5.0F, -4.55F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.4F))
                .texOffs(44, 19).addBox(1.0F, -5.0F, -4.55F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.4F))
                .texOffs(48, 19).addBox(1.0F, -6.0F, -4.8F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.2F))
                .texOffs(48, 19).addBox(2.0F, -7.0F, -4.8F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.2F))
                .texOffs(40, 19).addBox(-3.0F, -5.0F, -4.55F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.4F))
                .texOffs(44, 19).addBox(-2.0F, -5.0F, -4.55F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.4F))
                .texOffs(48, 19).addBox(-3.0F, -6.0F, -4.8F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.2F))
                .texOffs(48, 19).addBox(-4.0F, -7.0F, -4.8F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.2F))
                .texOffs(54, 19).addBox(-4.5F, -15.75F, -4.5F, 9.0F, 8.0F, 9.0F, new CubeDeformation(0.0F, 0.25F, 0.0F))
                .texOffs(90, 19).addBox(-4.5F, -9.3F, -4.5F, 9.0F, 2.0F, 9.0F, new CubeDeformation(0.2F, -0.2F, 0.2F))
                .texOffs(0, 37).addBox(-2.0F, -14.0F, -5.2F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.3F))
                .texOffs(10, 37).addBox(-1.0F, -13.0F, -5.45F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.35F)),
                PartPose.offsetAndRotation(0.0F,-12.0F,0.0F, 0.0F,0.0F,0.0F));
        PartDefinition braco_d = root.addOrReplaceChild("braco_d", CubeListBuilder.create()
                .texOffs(16, 37).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F, 0.0F, 0.0F)),
                PartPose.offsetAndRotation(-6.0F,2.0F,0.0F, 0.0F,0.0F,0.0F));
        PartDefinition braco_e = root.addOrReplaceChild("braco_e", CubeListBuilder.create()
                .texOffs(16, 37).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F, 0.0F, 0.0F)),
                PartPose.offsetAndRotation(6.0F,2.0F,0.0F, 0.0F,0.0F,0.0F));
        PartDefinition livro = root.addOrReplaceChild("livro", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F,6.4F,-10.5F, 0.0F,0.0F,0.0F));
        PartDefinition lombada = livro.addOrReplaceChild("lombada", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F,0.0F,0.0F, 0.0F,0.0F,0.0F));
        PartDefinition capa_a = lombada.addOrReplaceChild("capa_a", CubeListBuilder.create()
                .texOffs(32, 37).addBox(-6.25F, 0.65F, -4.5F, 6.0F, 1.0F, 9.0F, new CubeDeformation(0.25F, -0.15F, 0.0F))
                .texOffs(62, 37).addBox(-6.0F, -0.1F, -4.0F, 6.0F, 1.0F, 8.0F, new CubeDeformation(0.0F, -0.1F, 0.0F)),
                PartPose.offsetAndRotation(0.0F,-0.8F,0.0F, 0.0F,0.0F,0.0F));
        PartDefinition capa_b = lombada.addOrReplaceChild("capa_b", CubeListBuilder.create()
                .texOffs(32, 37).addBox(0.25F, 0.65F, -4.5F, 6.0F, 1.0F, 9.0F, new CubeDeformation(0.25F, -0.15F, 0.0F))
                .texOffs(62, 37).addBox(0.0F, -0.1F, -4.0F, 6.0F, 1.0F, 8.0F, new CubeDeformation(0.0F, -0.1F, 0.0F)),
                PartPose.offsetAndRotation(0.0F,-0.8F,0.0F, 0.0F,0.0F,0.0F));
        return LayerDefinition.create(malha, 128, 128);
    }
}
