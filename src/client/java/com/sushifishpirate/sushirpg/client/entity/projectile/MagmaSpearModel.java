package com.sushifishpirate.sushirpg.client.entity.projectile;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

/**
 * 3D Modeled Judgment Magma Spear.
 * Features a long molten shaft, 4-way flanged crossguard, 3-tiered jagged spearhead,
 * and spinning energy fins.
 */
public class MagmaSpearModel extends EntityModel<EntityRenderState> {

    private final ModelPart spear;
    private final ModelPart fins;

    public MagmaSpearModel(ModelPart root) {
        super(root);
        this.spear = root.getChild("spear");
        this.fins = this.spear.getChild("fins");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition spear = root.addOrReplaceChild("spear", CubeListBuilder.create(), PartPose.ZERO);

        // Long molten shaft (along Z axis)
        spear.addOrReplaceChild("shaft", CubeListBuilder.create().texOffs(32, 16)
                .addBox(-1.2F, -1.2F, -12.0F, 2.4F, 2.4F, 22.0F), PartPose.ZERO);

        // Pommel crystal at the back
        spear.addOrReplaceChild("pommel", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-2.2F, -2.2F, -15.0F, 4.4F, 4.4F, 3.0F), PartPose.ZERO);

        // 4-way flanged crossguard
        spear.addOrReplaceChild("guard_h", CubeListBuilder.create().texOffs(36, 44)
                .addBox(-6.0F, -1.5F, 5.0F, 12.0F, 3.0F, 2.5F), PartPose.ZERO);
        spear.addOrReplaceChild("guard_v", CubeListBuilder.create().texOffs(36, 44)
                .addBox(-1.5F, -6.0F, 5.0F, 3.0F, 12.0F, 2.5F), PartPose.ZERO);

        // 3-tiered jagged spearhead
        spear.addOrReplaceChild("head_base", CubeListBuilder.create().texOffs(0, 8)
                .addBox(-3.0F, -3.0F, 7.5F, 6.0F, 6.0F, 5.0F), PartPose.ZERO);
        spear.addOrReplaceChild("head_mid", CubeListBuilder.create().texOffs(0, 8)
                .addBox(-2.0F, -2.0F, 12.5F, 4.0F, 4.0F, 5.0F), PartPose.ZERO);
        spear.addOrReplaceChild("head_tip", CubeListBuilder.create().texOffs(8, 8)
                .addBox(-1.0F, -1.0F, 17.5F, 2.0F, 2.0F, 5.0F), PartPose.ZERO);

        // Spinning energy fins around the shaft
        PartDefinition fins = spear.addOrReplaceChild("fins", CubeListBuilder.create(), PartPose.ZERO);
        fins.addOrReplaceChild("fin_1", CubeListBuilder.create().texOffs(0, 24)
                .addBox(-5.0F, -0.5F, -6.0F, 10.0F, 1.0F, 7.0F), PartPose.ZERO);
        fins.addOrReplaceChild("fin_2", CubeListBuilder.create().texOffs(0, 24)
                .addBox(-0.5F, -5.0F, -6.0F, 1.0F, 10.0F, 7.0F), PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(EntityRenderState state) {
        super.setupAnim(state);
        this.spear.zRot = state.ageInTicks * 0.35F;
        this.fins.zRot = -state.ageInTicks * 0.55F;
    }
}
