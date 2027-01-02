package io.github.miig1.flecheiro.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Gerado a partir da previa aprovada. */
public final class GeomanteMalha {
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
                .texOffs(44, 0).addBox(-4.0F, -12.0F, -3.0F, 8.0F, 12.0F, 6.0F, new CubeDeformation(0.4F, 0.4F, 0.4F))
                .texOffs(72, 0).addBox(3.5F, -10.9F, -3.1F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.1F, -0.1F, -0.1F))
                .texOffs(80, 0).addBox(2.5F, -8.5F, -4.7F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.1F, -0.1F, -0.1F))
                .texOffs(88, 0).addBox(0.3F, -6.9F, -5.1F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.1F, -0.1F, -0.1F))
                .texOffs(96, 0).addBox(-2.3F, -6.7F, -5.1F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.1F, -0.1F, -0.1F))
                .texOffs(104, 0).addBox(-4.7F, -7.9F, -4.9F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.1F, -0.1F, -0.1F))
                .texOffs(112, 0).addBox(-5.7F, -10.3F, -3.7F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.1F, -0.1F, -0.1F))
                .texOffs(120, 0).addBox(-5.9F, -11.9F, -0.7F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.1F, -0.1F, -0.1F))
                .texOffs(0, 18).addBox(3.9F, -12.7F, -0.7F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.1F, -0.1F, -0.1F))
                .texOffs(8, 18).addBox(3.1F, -11.3F, -4.1F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.1F, -0.1F, -0.1F))
                .texOffs(16, 18).addBox(-5.5F, -11.9F, -3.5F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.1F, -0.1F, -0.1F)),
                PartPose.offsetAndRotation(0.0F,12.0F,0.0F, 0.524F,0.0F,0.0F));
        PartDefinition saia = root.addOrReplaceChild("saia", CubeListBuilder.create()
                .texOffs(24, 18).addBox(-4.0F, -1.0F, -3.0F, 8.0F, 9.0F, 6.0F, new CubeDeformation(0.4F, 0.4F, 0.4F)),
                PartPose.offsetAndRotation(0.0F,12.0F,0.0F, 0.14F,0.0F,0.0F));
        PartDefinition cabeca = root.addOrReplaceChild("cabeca", CubeListBuilder.create()
                .texOffs(52, 18).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.0F, 0.0F, 0.0F))
                .texOffs(84, 18).addBox(-1.0F, -3.0F, -6.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F, 0.0F, 0.0F))
                .texOffs(92, 18).addBox(2.0F, -4.0F, -4.55F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.4F))
                .texOffs(96, 18).addBox(1.0F, -4.0F, -4.55F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.4F))
                .texOffs(100, 18).addBox(2.0F, -6.0F, -5.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, 0.0F))
                .texOffs(106, 18).addBox(1.0F, -5.0F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, 0.0F))
                .texOffs(92, 18).addBox(-3.0F, -4.0F, -4.55F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.4F))
                .texOffs(96, 18).addBox(-2.0F, -4.0F, -4.55F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, -0.4F))
                .texOffs(100, 18).addBox(-4.0F, -6.0F, -5.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, 0.0F))
                .texOffs(106, 18).addBox(-2.0F, -5.0F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F, 0.0F, 0.0F)),
                PartPose.offsetAndRotation(0.0F,5.6F,-9.18F, 0.0F,0.0F,0.0F));
        PartDefinition braco_d = root.addOrReplaceChild("braco_d", CubeListBuilder.create()
                .texOffs(110, 18).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F, 0.0F, 0.0F)),
                PartPose.offsetAndRotation(-6.0F,3.34F,-5.0F, 0.0F,0.0F,0.0F));
        PartDefinition braco_e = root.addOrReplaceChild("braco_e", CubeListBuilder.create()
                .texOffs(110, 18).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F, 0.0F, 0.0F)),
                PartPose.offsetAndRotation(6.0F,3.34F,-5.0F, 0.0F,0.0F,0.0F));
        PartDefinition cajado = root.addOrReplaceChild("cajado", CubeListBuilder.create()
                .texOffs(0, 36).addBox(-0.5F, -11.0F, -0.5F, 1.0F, 24.0F, 1.0F, new CubeDeformation(0.1F, 0.0F, 0.1F)),
                PartPose.offsetAndRotation(-6.0F,12.0F,-5.0F, 0.0F,0.0F,0.0F));
        return LayerDefinition.create(malha, 128, 128);
    }
}
