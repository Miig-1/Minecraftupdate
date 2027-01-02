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
                .texOffs(0, 0).addBox(-6F, -12F, -4F, 12F, 12F, 8F)
                .texOffs(68, 20).addBox(-5F, -4.4F, -4.6F, 10F, 5F, 0F)
                .texOffs(88, 20).addBox(-4F, -12F, -4.15F, 8F, 3F, 0F)
                .texOffs(104, 20).addBox(-6F, -2.6F, 4.15F, 12F, 3F, 0F)
                .texOffs(0, 33).addBox(-6.6F, -4.6F, -4.5F, 0F, 5F, 9F)
                .texOffs(18, 33).addBox(6.6F, -4.6F, -4.5F, 0F, 5F, 9F)
                .texOffs(36, 33).addBox(-4F, -1F, 4F, 8F, 0F, 6F)
                .texOffs(64, 33).addBox(-2F, -2F, 4F, 4F, 2F, 2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition cabeca = corpo.addOrReplaceChild("cabeca", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-5F, -6F, -4F, 10F, 6F, 8F)
                .texOffs(76, 0).addBox(-1F, -3F, -6F, 2F, 3F, 2F)
                .texOffs(84, 0).addBox(-6F, -5F, -4.6F, 5F, 1F, 1F)
                .texOffs(96, 0).addBox(-10F, -9F, -4.3F, 6F, 6F, 0F)
                .texOffs(108, 0).addBox(-5.2F, -7F, -3.5F, 0F, 5F, 8F)
                .texOffs(0, 20).addBox(1F, -5F, -4.6F, 5F, 1F, 1F)
                .texOffs(12, 20).addBox(4F, -9F, -4.3F, 6F, 6F, 0F)
                .texOffs(24, 20).addBox(5.2F, -7F, -3.5F, 0F, 5F, 8F)
                .texOffs(40, 20).addBox(-4F, -8F, -1F, 8F, 2F, 0F)
                .texOffs(56, 20).addBox(-3F, -8F, 2F, 6F, 2F, 0F),
                PartPose.offset(0F, -12F, 0F));
        PartDefinition asa_e = corpo.addOrReplaceChild("asa_e", CubeListBuilder.create()
                .texOffs(76, 33).addBox(-1F, 0F, -2.5F, 1F, 9F, 5F)
                .texOffs(100, 33).addBox(-0.5F, 9F, -2.5F, 0F, 2F, 5F),
                PartPose.offset(-6F, -11F, 0.5F));
        PartDefinition asa_d = corpo.addOrReplaceChild("asa_d", CubeListBuilder.create()
                .texOffs(88, 33).addBox(0F, 0F, -2.5F, 1F, 9F, 5F)
                .texOffs(110, 33).addBox(0.5F, 9F, -2.5F, 0F, 2F, 5F),
                PartPose.offset(6F, -11F, 0.5F));
        PartDefinition pe_e = raiz.addOrReplaceChild("pe_e", CubeListBuilder.create()
                .texOffs(0, 47).addBox(-2F, 0F, -5F, 4F, 1F, 6F),
                PartPose.offset(-3F, 0F, 0F));
        PartDefinition pe_d = raiz.addOrReplaceChild("pe_d", CubeListBuilder.create()
                .texOffs(20, 47).addBox(-2F, 0F, -5F, 4F, 1F, 6F),
                PartPose.offset(3F, 0F, 0F));
        return LayerDefinition.create(malha, 128, 128);
    }

    public static LayerDefinition filhote() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition root = malha.getRoot();
        PartDefinition raiz = root.addOrReplaceChild("raiz", CubeListBuilder.create(),
                PartPose.offset(0F, 23F, 0F));
        PartDefinition corpo = raiz.addOrReplaceChild("corpo", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5F, -7F, -4F, 10F, 7F, 8F)
                .texOffs(102, 0).addBox(-5.6F, -3.2F, -4.5F, 0F, 4F, 9F)
                .texOffs(0, 15).addBox(5.6F, -3.2F, -4.5F, 0F, 4F, 9F)
                .texOffs(18, 15).addBox(-5F, -3.2F, -4.6F, 10F, 4F, 0F)
                .texOffs(38, 15).addBox(-5F, -2.3F, 4.15F, 10F, 3F, 0F)
                .texOffs(58, 15).addBox(-5F, -8.5F, -4.3F, 10F, 3F, 0F)
                .texOffs(78, 15).addBox(-3F, -0.5F, 4F, 6F, 0F, 3F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition cabeca = corpo.addOrReplaceChild("cabeca", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-4F, -6F, -3.5F, 8F, 6F, 7F)
                .texOffs(66, 0).addBox(-1F, -3F, -5F, 2F, 1F, 2F)
                .texOffs(90, 0).addBox(-2F, -8F, -0.5F, 4F, 2F, 0F)
                .texOffs(98, 0).addBox(-6F, -5F, -2.5F, 2F, 5F, 0F)
                .texOffs(120, 0).addBox(4F, -5F, -2.5F, 2F, 5F, 0F),
                PartPose.offset(0F, -7F, 0F));
        PartDefinition asa_e = corpo.addOrReplaceChild("asa_e", CubeListBuilder.create()
                .texOffs(74, 0).addBox(-1F, 0F, -1.5F, 1F, 5F, 3F),
                PartPose.offset(-5F, -6F, 0F));
        PartDefinition asa_d = corpo.addOrReplaceChild("asa_d", CubeListBuilder.create()
                .texOffs(82, 0).addBox(0F, 0F, -1.5F, 1F, 5F, 3F),
                PartPose.offset(5F, -6F, 0F));
        PartDefinition pe_e = raiz.addOrReplaceChild("pe_e", CubeListBuilder.create()
                .texOffs(96, 15).addBox(-1.5F, 0F, -4.5F, 3F, 1F, 4F),
                PartPose.offset(-2F, 0F, 0F));
        PartDefinition pe_d = raiz.addOrReplaceChild("pe_d", CubeListBuilder.create()
                .texOffs(110, 15).addBox(-1.5F, 0F, -4.5F, 3F, 1F, 4F),
                PartPose.offset(2F, 0F, 0F));
        return LayerDefinition.create(malha, 128, 128);
    }
}
