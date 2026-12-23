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
 * 3D Modeled Infernal Solar Orb.
 * Features a glowing molten core, two counter-rotating gyroscopic magma rings,
 * and 6 orbiting ember spikes for a dramatic, unmistakable 3D silhouette.
 */
public class FlameOrbModel extends EntityModel<EntityRenderState> {

    private final ModelPart core;
    private final ModelPart innerRing;
    private final ModelPart outerRing;

    public FlameOrbModel(ModelPart root) {
        super(root);
        this.core = root.getChild("core");
        this.innerRing = root.getChild("inner_ring");
        this.outerRing = root.getChild("outer_ring");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Central molten core
        PartDefinition core = root.addOrReplaceChild("core",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.5F, -4.5F, -4.5F, 9.0F, 9.0F, 9.0F),
                PartPose.ZERO
        );

        // 6 protruding core spikes
        core.addOrReplaceChild("spike_top", CubeListBuilder.create().texOffs(0, 18)
                .addBox(-1.5F, -8.5F, -1.5F, 3.0F, 4.0F, 3.0F), PartPose.ZERO);
        core.addOrReplaceChild("spike_bot", CubeListBuilder.create().texOffs(0, 18)
                .addBox(-1.5F, 4.5F, -1.5F, 3.0F, 4.0F, 3.0F), PartPose.ZERO);
        core.addOrReplaceChild("spike_n", CubeListBuilder.create().texOffs(0, 18)
                .addBox(-1.5F, -1.5F, -8.5F, 3.0F, 3.0F, 4.0F), PartPose.ZERO);
        core.addOrReplaceChild("spike_s", CubeListBuilder.create().texOffs(0, 18)
                .addBox(-1.5F, -1.5F, 4.5F, 3.0F, 3.0F, 4.0F), PartPose.ZERO);
        core.addOrReplaceChild("spike_e", CubeListBuilder.create().texOffs(0, 18)
                .addBox(4.5F, -1.5F, -1.5F, 4.0F, 3.0F, 3.0F), PartPose.ZERO);
        core.addOrReplaceChild("spike_w", CubeListBuilder.create().texOffs(0, 18)
                .addBox(-8.5F, -1.5F, -1.5F, 4.0F, 3.0F, 3.0F), PartPose.ZERO);

        // Inner gyroscopic ring (4 segments)
        PartDefinition innerRing = root.addOrReplaceChild("inner_ring", CubeListBuilder.create(), PartPose.ZERO);
        innerRing.addOrReplaceChild("ir_n", CubeListBuilder.create().texOffs(32, 0)
                .addBox(-6.0F, -1.5F, -7.5F, 12.0F, 3.0F, 2.0F), PartPose.ZERO);
        innerRing.addOrReplaceChild("ir_s", CubeListBuilder.create().texOffs(32, 0)
                .addBox(-6.0F, -1.5F, 5.5F, 12.0F, 3.0F, 2.0F), PartPose.ZERO);
        innerRing.addOrReplaceChild("ir_e", CubeListBuilder.create().texOffs(32, 0)
                .addBox(5.5F, -1.5F, -6.0F, 2.0F, 3.0F, 12.0F), PartPose.ZERO);
        innerRing.addOrReplaceChild("ir_w", CubeListBuilder.create().texOffs(32, 0)
                .addBox(-7.5F, -1.5F, -6.0F, 2.0F, 3.0F, 12.0F), PartPose.ZERO);

        // Outer gyroscopic ring (4 larger segments)
        PartDefinition outerRing = root.addOrReplaceChild("outer_ring", CubeListBuilder.create(), PartPose.ZERO);
        outerRing.addOrReplaceChild("or_n", CubeListBuilder.create().texOffs(16, 20)
                .addBox(-8.0F, -1.0F, -10.5F, 16.0F, 2.0F, 2.0F), PartPose.ZERO);
        outerRing.addOrReplaceChild("or_s", CubeListBuilder.create().texOffs(16, 20)
                .addBox(-8.0F, -1.0F, 8.5F, 16.0F, 2.0F, 2.0F), PartPose.ZERO);
        outerRing.addOrReplaceChild("or_e", CubeListBuilder.create().texOffs(16, 20)
                .addBox(8.5F, -1.0F, -8.0F, 2.0F, 2.0F, 16.0F), PartPose.ZERO);
        outerRing.addOrReplaceChild("or_w", CubeListBuilder.create().texOffs(16, 20)
                .addBox(-10.5F, -1.0F, -8.0F, 2.0F, 2.0F, 16.0F), PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(EntityRenderState state) {
        super.setupAnim(state);
        float age = state.ageInTicks;
        this.core.yRot = age * 0.22F;
        this.core.xRot = age * 0.15F;

        this.innerRing.xRot = age * 0.28F;
        this.innerRing.yRot = -age * 0.20F;

        this.outerRing.zRot = age * 0.24F;
        this.outerRing.xRot = -age * 0.18F;
    }
}
