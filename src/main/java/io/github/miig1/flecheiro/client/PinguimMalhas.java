package io.github.miig1.flecheiro.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Gerado a partir do modelo do pinguim (adulto e filhote). */
public final class PinguimMalhas {
    public static LayerDefinition adulto() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition root = malha.getRoot();
        PartDefinition raiz = root.addOrReplaceChild("raiz", CubeListBuilder.create(),
                PartPose.offset(0F, 23F, 0F));
        PartDefinition corpo = raiz.addOrReplaceChild("corpo", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6F, -12F, -4F, 12F, 12F, 8F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition cabeca = corpo.addOrReplaceChild("cabeca", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-5F, -6F, -4F, 10F, 6F, 8F)
                .texOffs(36, 20).addBox(-1F, -3F, -6F, 2F, 3F, 2F)
                .texOffs(44, 20).addBox(-6F, -5F, -4.6F, 5F, 1F, 1F)
                .texOffs(56, 20).addBox(-7F, -8F, -4.6F, 1F, 4F, 1F)
                .texOffs(0, 34).addBox(-6F, -6F, -3.6F, 1F, 1F, 4F)
                .texOffs(10, 34).addBox(1F, -5F, -4.6F, 5F, 1F, 1F)
                .texOffs(22, 34).addBox(6F, -8F, -4.6F, 1F, 4F, 1F)
                .texOffs(26, 34).addBox(5F, -6F, -3.6F, 1F, 1F, 4F),
                PartPose.offset(0F, -12F, 0F));
        PartDefinition asa_e = corpo.addOrReplaceChild("asa_e", CubeListBuilder.create()
                .texOffs(36, 34).addBox(-1F, 0F, -2.5F, 1F, 9F, 5F),
                PartPose.offset(-6F, -11F, 0.5F));
        PartDefinition asa_d = corpo.addOrReplaceChild("asa_d", CubeListBuilder.create()
                .texOffs(48, 34).addBox(0F, 0F, -2.5F, 1F, 9F, 5F),
                PartPose.offset(6F, -11F, 0.5F));
        PartDefinition pe_e = raiz.addOrReplaceChild("pe_e", CubeListBuilder.create()
                .texOffs(0, 48).addBox(-2F, 0F, -5F, 4F, 1F, 6F),
                PartPose.offset(-3F, 0F, 0F));
        PartDefinition pe_d = raiz.addOrReplaceChild("pe_d", CubeListBuilder.create()
                .texOffs(20, 48).addBox(-2F, 0F, -5F, 4F, 1F, 6F),
                PartPose.offset(3F, 0F, 0F));
        return LayerDefinition.create(malha, 64, 64);
    }

    public static LayerDefinition filhote() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition root = malha.getRoot();
        PartDefinition raiz = root.addOrReplaceChild("raiz", CubeListBuilder.create(),
                PartPose.offset(0F, 23F, 0F));
        PartDefinition corpo = raiz.addOrReplaceChild("corpo", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5F, -7F, -4F, 10F, 7F, 8F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition cabeca = corpo.addOrReplaceChild("cabeca", CubeListBuilder.create()
                .texOffs(0, 15).addBox(-4F, -6F, -3.5F, 8F, 6F, 7F)
                .texOffs(30, 15).addBox(-1F, -3F, -5F, 2F, 1F, 2F),
                PartPose.offset(0F, -7F, 0F));
        PartDefinition asa_e = corpo.addOrReplaceChild("asa_e", CubeListBuilder.create()
                .texOffs(38, 15).addBox(-1F, 0F, -1.5F, 1F, 5F, 3F),
                PartPose.offset(-5F, -6F, 0F));
        PartDefinition asa_d = corpo.addOrReplaceChild("asa_d", CubeListBuilder.create()
                .texOffs(46, 15).addBox(0F, 0F, -1.5F, 1F, 5F, 3F),
                PartPose.offset(5F, -6F, 0F));
        PartDefinition pe_e = raiz.addOrReplaceChild("pe_e", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-1.5F, 0F, -4.5F, 3F, 1F, 4F),
                PartPose.offset(-2F, 0F, 0F));
        PartDefinition pe_d = raiz.addOrReplaceChild("pe_d", CubeListBuilder.create()
                .texOffs(14, 28).addBox(-1.5F, 0F, -4.5F, 3F, 1F, 4F),
                PartPose.offset(2F, 0F, 0F));
        return LayerDefinition.create(malha, 64, 64);
    }
}
