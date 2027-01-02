package io.github.miig1.flecheiro.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Gerado a partir da previa aprovada. */
public final class UrsoMalha {
    public static LayerDefinition criar() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition root = malha.getRoot();
        PartDefinition pelos = root.addOrReplaceChild("pelos", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7.8F, 14.25F, -1.0F, 1.0F, 4.0F, 14.0F, new CubeDeformation(-0.5F, 0.25F, 0.0F))
                .texOffs(30, 0).addBox(-6.8F, 14.25F, -12.0F, 1.0F, 4.0F, 11.0F, new CubeDeformation(-0.5F, 0.25F, 0.0F))
                .texOffs(54, 0).addBox(6.8F, 14.25F, -1.0F, 1.0F, 4.0F, 14.0F, new CubeDeformation(-0.5F, 0.25F, 0.0F))
                .texOffs(84, 0).addBox(5.8F, 14.25F, -12.0F, 1.0F, 4.0F, 11.0F, new CubeDeformation(-0.5F, 0.25F, 0.0F))
                .texOffs(0, 18).addBox(-6.0F, 13.0F, -13.85F, 12.0F, 5.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.5F))
                .texOffs(26, 18).addBox(-7.0F, 13.75F, 12.85F, 14.0F, 4.0F, 1.0F, new CubeDeformation(0.0F, 0.25F, -0.5F))
                .texOffs(56, 18).addBox(-0.5F, 2.0F, 9.0F, 1.0F, 3.0F, 5.0F, new CubeDeformation(-0.5F, 0.0F, 0.0F))
                .texOffs(68, 18).addBox(-2.0F, 6.0F, 13.0F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.0F, 0.0F, 0.0F))
                .texOffs(80, 18).addBox(-2.0F, 8.75F, 14.0F, 4.0F, 2.0F, 1.0F, new CubeDeformation(0.0F, 0.25F, -0.5F)),
                PartPose.offsetAndRotation(0.0F,0.0F,0.0F, 0.0F,0.0F,0.0F));
        PartDefinition sela = root.addOrReplaceChild("sela", CubeListBuilder.create()
                .texOffs(0, 26).addBox(-7.5F, 4.35F, -1.0F, 15.0F, 1.0F, 11.0F, new CubeDeformation(-0.2F, -0.25F, 0.0F))
                .texOffs(52, 26).addBox(-6.5F, 5.35F, -10.0F, 13.0F, 1.0F, 9.0F, new CubeDeformation(-0.2F, -0.25F, 0.0F))
                .texOffs(96, 26).addBox(-7.725F, 5.25F, -1.0F, 1.0F, 6.0F, 11.0F, new CubeDeformation(-0.325F, 0.25F, 0.0F))
                .texOffs(0, 43).addBox(-6.725F, 5.75F, -10.0F, 1.0F, 6.0F, 9.0F, new CubeDeformation(-0.325F, -0.25F, 0.0F))
                .texOffs(20, 43).addBox(-7.925F, 11.35F, 2.0F, 1.0F, 5.0F, 2.0F, new CubeDeformation(-0.225F, -0.15F, 0.0F))
                .texOffs(96, 26).addBox(6.725F, 5.25F, -1.0F, 1.0F, 6.0F, 11.0F, new CubeDeformation(-0.325F, 0.25F, 0.0F))
                .texOffs(0, 43).addBox(5.725F, 5.75F, -10.0F, 1.0F, 6.0F, 9.0F, new CubeDeformation(-0.325F, -0.25F, 0.0F))
                .texOffs(20, 43).addBox(6.925F, 11.35F, 2.0F, 1.0F, 5.0F, 2.0F, new CubeDeformation(-0.225F, -0.15F, 0.0F))
                .texOffs(26, 43).addBox(-7.5F, 15.75F, 2.0F, 15.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F, -0.25F, 0.0F))
                .texOffs(60, 43).addBox(-4.0F, 4.6F, -9.0F, 8.0F, 1.0F, 6.0F, new CubeDeformation(0.0F, 0.2F, 0.0F))
                .texOffs(88, 43).addBox(-4.0F, 2.6F, -4.0F, 8.0F, 2.0F, 1.0F, new CubeDeformation(0.0F, -0.2F, 0.0F))
                .texOffs(106, 43).addBox(-1.0F, 3.3F, -9.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F, 0.1F, 0.0F))
                .texOffs(0, 58).addBox(-4.0F, 3.6F, 3.0F, 8.0F, 1.0F, 6.0F, new CubeDeformation(0.0F, 0.2F, 0.0F))
                .texOffs(88, 43).addBox(-4.0F, 1.6F, 8.0F, 8.0F, 2.0F, 1.0F, new CubeDeformation(0.0F, -0.2F, 0.0F))
                .texOffs(106, 43).addBox(-1.0F, 2.3F, 3.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F, 0.1F, 0.0F)),
                PartPose.offsetAndRotation(0.0F,0.0F,0.0F, 0.0F,0.0F,0.0F));
        return LayerDefinition.create(malha, 128, 128);
    }
}
