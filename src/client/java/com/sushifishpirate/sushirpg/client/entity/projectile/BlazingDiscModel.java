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
 * 3D Modeled Giant Blazing Chakram Sawblade.
 * Features a central molten hub, counter-rotating inner ring, and 4 curved outer scythe blades.
 */
public class BlazingDiscModel extends EntityModel<EntityRenderState> {

    private final ModelPart disc;
    private final ModelPart innerRing;

    public BlazingDiscModel(ModelPart root) {
        super(root);
        this.disc = root.getChild("disc");
        this.innerRing = root.getChild("inner_ring");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition disc = root.addOrReplaceChild("disc", CubeListBuilder.create(), PartPose.ZERO);

        // Central molten hub
        disc.addOrReplaceChild("hub", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), PartPose.ZERO);

        // Outer ring frame (4 segments)
        disc.addOrReplaceChild("rim_n", CubeListBuilder.create().texOffs(36, 44)
                .addBox(-6.0F, -0.8F, -8.0F, 12.0F, 1.6F, 2.5F), PartPose.ZERO);
        disc.addOrReplaceChild("rim_s", CubeListBuilder.create().texOffs(36, 44)
                .addBox(-6.0F, -0.8F, 5.5F, 12.0F, 1.6F, 2.5F), PartPose.ZERO);
        disc.addOrReplaceChild("rim_e", CubeListBuilder.create().texOffs(36, 44)
                .addBox(5.5F, -0.8F, -6.0F, 2.5F, 1.6F, 12.0F), PartPose.ZERO);
        disc.addOrReplaceChild("rim_w", CubeListBuilder.create().texOffs(36, 44)
                .addBox(-8.0F, -0.8F, -6.0F, 2.5F, 1.6F, 12.0F), PartPose.ZERO);

        // 4 Giant Outer Scythe Blades
        disc.addOrReplaceChild("blade_1", CubeListBuilder.create().texOffs(0, 24)
                .addBox(6.5F, -0.5F, -3.0F, 7.5F, 1.0F, 3.5F), PartPose.rotation(0, 0.35F, 0));
        disc.addOrReplaceChild("blade_2", CubeListBuilder.create().texOffs(0, 24)
                .addBox(-14.0F, -0.5F, -0.5F, 7.5F, 1.0F, 3.5F), PartPose.rotation(0, 0.35F, 0));
        disc.addOrReplaceChild("blade_3", CubeListBuilder.create().texOffs(0, 24)
                .addBox(-0.5F, -0.5F, 6.5F, 3.5F, 1.0F, 7.5F), PartPose.rotation(0, 0.35F, 0));
        disc.addOrReplaceChild("blade_4", CubeListBuilder.create().texOffs(0, 24)
                .addBox(-3.0F, -0.5F, -14.0F, 3.5F, 1.0F, 7.5F), PartPose.rotation(0, 0.35F, 0));

        // Counter-rotating inner cross-blades
        PartDefinition innerRing = root.addOrReplaceChild("inner_ring", CubeListBuilder.create(), PartPose.ZERO);
        innerRing.addOrReplaceChild("cross_x", CubeListBuilder.create().texOffs(32, 0)
                .addBox(-5.5F, -1.0F, -1.0F, 11.0F, 2.0F, 2.0F), PartPose.ZERO);
        innerRing.addOrReplaceChild("cross_z", CubeListBuilder.create().texOffs(32, 0)
                .addBox(-1.0F, -1.0F, -5.5F, 2.0F, 2.0F, 11.0F), PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(EntityRenderState state) {
        super.setupAnim(state);
        this.disc.yRot = state.ageInTicks * 0.55F;
        this.innerRing.yRot = -state.ageInTicks * 0.75F;
    }
}
