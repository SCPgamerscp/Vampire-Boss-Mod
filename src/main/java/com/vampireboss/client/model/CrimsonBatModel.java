package com.vampireboss.client.model;

import com.vampireboss.VampireBossMod;
import com.vampireboss.entity.CrimsonBatEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class CrimsonBatModel extends HierarchicalModel<CrimsonBatEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(VampireBossMod.MOD_ID, "crimson_bat"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart rightWing;
    private final ModelPart leftWing;
    private final ModelPart rightWingTip;
    private final ModelPart leftWingTip;

    public CrimsonBatModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.rightWing = this.body.getChild("right_wing");
        this.rightWingTip = this.rightWing.getChild("right_wing_tip");
        this.leftWing = this.body.getChild("left_wing");
        this.leftWingTip = this.leftWing.getChild("left_wing_tip");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F),
                PartPose.offset(0.0F, 14.0F, 0.0F));
        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create().texOffs(24, 0).addBox(-4.0F, -6.0F, -1.0F, 3.0F, 4.0F, 1.0F),
                PartPose.ZERO);
        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create().texOffs(24, 0).mirror().addBox(1.0F, -6.0F, -1.0F, 3.0F, 4.0F, 1.0F),
                PartPose.ZERO);

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 16).addBox(-3.0F, 0.0F, -2.5F, 6.0F, 9.0F, 5.0F),
                PartPose.offset(0.0F, 16.0F, 0.0F));

        PartDefinition rightWing = body.addOrReplaceChild("right_wing",
                CubeListBuilder.create().texOffs(0, 32).addBox(-11.0F, -2.0F, 0.0F, 10.0F, 11.0F, 1.0F),
                PartPose.offset(-2.5F, 1.0F, 0.5F));
        rightWing.addOrReplaceChild("right_wing_tip",
                CubeListBuilder.create().texOffs(32, 32).addBox(-8.0F, -1.0F, 0.0F, 8.0F, 9.0F, 1.0F),
                PartPose.offset(-11.0F, 0.0F, 0.0F));

        PartDefinition leftWing = body.addOrReplaceChild("left_wing",
                CubeListBuilder.create().texOffs(0, 32).mirror().addBox(1.0F, -2.0F, 0.0F, 10.0F, 11.0F, 1.0F),
                PartPose.offset(2.5F, 1.0F, 0.5F));
        leftWing.addOrReplaceChild("left_wing_tip",
                CubeListBuilder.create().texOffs(32, 32).mirror().addBox(0.0F, -1.0F, 0.0F, 8.0F, 9.0F, 1.0F),
                PartPose.offset(11.0F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(CrimsonBatEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F);
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        this.body.xRot = 0.65F + Mth.cos(ageInTicks * 0.25F) * 0.12F;
        float flap = Mth.cos(ageInTicks * 1.15F) * 0.95F;
        this.rightWing.yRot = flap;
        this.leftWing.yRot = -flap;
        this.rightWingTip.yRot = flap * 0.55F;
        this.leftWingTip.yRot = -flap * 0.55F;
    }
}
