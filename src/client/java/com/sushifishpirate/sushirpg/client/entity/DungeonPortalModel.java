package com.sushifishpirate.sushirpg.client.entity;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

/**
 * 3D Modeled Ancient Runic Dungeon Portal Gate.
 * Auto-synced 1:1 with dungeon_portal.bbmodel (256x256 packed box-UV atlas).
 */
public class DungeonPortalModel extends EntityModel<EntityRenderState> {

    private final ModelPart ring;
    private final ModelPart crystalLeft;
    private final ModelPart crystalRight;

    public DungeonPortalModel(ModelPart root) {
        super(root);
        this.ring = root.getChild("ring");
        this.crystalLeft = root.getChild("crystal_left");
        this.crystalRight = root.getChild("crystal_right");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition frame = root.addOrReplaceChild("frame", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition vortex = root.addOrReplaceChild("vortex", CubeListBuilder.create(), PartPose.offset(0.0F, 22.0F, 0.0F));
        PartDefinition ring = root.addOrReplaceChild("ring", CubeListBuilder.create(), PartPose.offset(0.0F, 22.0F, 0.0F));
        PartDefinition crystal_left = root.addOrReplaceChild("crystal_left", CubeListBuilder.create(), PartPose.offset(-21.0F, 21.0F, 0.0F));
        PartDefinition crystal_right = root.addOrReplaceChild("crystal_right", CubeListBuilder.create(), PartPose.offset(21.0F, 21.0F, 0.0F));

        frame.addOrReplaceChild("altar_base", CubeListBuilder.create().texOffs(0, 0).addBox(-20.0F, 0.0F, -7.0F, 40.0F, 2.0F, 14.0F), PartPose.ZERO);
        frame.addOrReplaceChild("altar_step", CubeListBuilder.create().texOffs(109, 0).addBox(-16.0F, 2.0F, -5.0F, 32.0F, 2.0F, 10.0F), PartPose.ZERO);
        frame.addOrReplaceChild("altar_trim", CubeListBuilder.create().texOffs(0, 17).addBox(-14.0F, 4.0F, -4.0F, 28.0F, 1.0F, 8.0F), PartPose.ZERO);
        frame.addOrReplaceChild("plinth_fl", CubeListBuilder.create().texOffs(73, 17).addBox(-18.0F, 0.0F, -8.0F, 6.0F, 6.0F, 5.0F), PartPose.ZERO);
        frame.addOrReplaceChild("plinth_fr", CubeListBuilder.create().texOffs(96, 17).addBox(12.0F, 0.0F, -8.0F, 6.0F, 6.0F, 5.0F), PartPose.ZERO);
        frame.addOrReplaceChild("plinth_bl", CubeListBuilder.create().texOffs(119, 17).addBox(-18.0F, 0.0F, 3.0F, 6.0F, 6.0F, 5.0F), PartPose.ZERO);
        frame.addOrReplaceChild("plinth_br", CubeListBuilder.create().texOffs(142, 17).addBox(12.0F, 0.0F, 3.0F, 6.0F, 6.0F, 5.0F), PartPose.ZERO);
        frame.addOrReplaceChild("pillar_l", CubeListBuilder.create().texOffs(165, 17).addBox(-15.0F, 5.0F, -3.0F, 5.0F, 32.0F, 6.0F), PartPose.ZERO);
        frame.addOrReplaceChild("pillar_r", CubeListBuilder.create().texOffs(188, 17).addBox(10.0F, 5.0F, -3.0F, 5.0F, 32.0F, 6.0F), PartPose.ZERO);
        frame.addOrReplaceChild("collar_bot_l", CubeListBuilder.create().texOffs(211, 17).addBox(-16.0F, 6.0F, -4.0F, 7.0F, 3.0F, 8.0F), PartPose.ZERO);
        frame.addOrReplaceChild("collar_bot_r", CubeListBuilder.create().texOffs(0, 56).addBox(9.0F, 6.0F, -4.0F, 7.0F, 3.0F, 8.0F), PartPose.ZERO);
        frame.addOrReplaceChild("collar_mid_l", CubeListBuilder.create().texOffs(31, 56).addBox(-16.0F, 20.0F, -4.0F, 7.0F, 3.0F, 8.0F), PartPose.ZERO);
        frame.addOrReplaceChild("collar_mid_r", CubeListBuilder.create().texOffs(62, 56).addBox(9.0F, 20.0F, -4.0F, 7.0F, 3.0F, 8.0F), PartPose.ZERO);
        frame.addOrReplaceChild("capital_l", CubeListBuilder.create().texOffs(93, 56).addBox(-16.0F, 34.0F, -4.0F, 7.0F, 4.0F, 8.0F), PartPose.ZERO);
        frame.addOrReplaceChild("capital_r", CubeListBuilder.create().texOffs(124, 56).addBox(9.0F, 34.0F, -4.0F, 7.0F, 4.0F, 8.0F), PartPose.ZERO);
        frame.addOrReplaceChild("rune_tablet_bot_l", CubeListBuilder.create().texOffs(155, 56).addBox(-14.0F, 10.0F, -4.0F, 3.0F, 9.0F, 8.0F), PartPose.ZERO);
        frame.addOrReplaceChild("rune_tablet_bot_r", CubeListBuilder.create().texOffs(178, 56).addBox(11.0F, 10.0F, -4.0F, 3.0F, 9.0F, 8.0F), PartPose.ZERO);
        frame.addOrReplaceChild("rune_tablet_top_l", CubeListBuilder.create().texOffs(201, 56).addBox(-14.0F, 24.0F, -4.0F, 3.0F, 9.0F, 8.0F), PartPose.ZERO);
        frame.addOrReplaceChild("rune_tablet_top_r", CubeListBuilder.create().texOffs(224, 56).addBox(11.0F, 24.0F, -4.0F, 3.0F, 9.0F, 8.0F), PartPose.ZERO);
        frame.addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(0, 74).addBox(-6.0F, -1.0F, -2.0F, 7.0F, 7.0F, 4.0F), PartPose.offsetAndRotation(-15.0F, 36.0F, 0.0F, 0.0000F, 0.0000F, -0.4887F));
        frame.addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(23, 74).addBox(-1.0F, -1.0F, -2.0F, 7.0F, 7.0F, 4.0F), PartPose.offsetAndRotation(15.0F, 36.0F, 0.0F, 0.0000F, 0.0000F, 0.4887F));
        frame.addOrReplaceChild("arch_beam_l", CubeListBuilder.create().texOffs(46, 74).addBox(0.0F, 0.0F, -3.0F, 14.0F, 6.0F, 6.0F), PartPose.offsetAndRotation(-15.0F, 37.0F, 0.0F, 0.0000F, 0.0000F, 0.3491F));
        frame.addOrReplaceChild("arch_beam_r", CubeListBuilder.create().texOffs(87, 74).addBox(-14.0F, 0.0F, -3.0F, 14.0F, 6.0F, 6.0F), PartPose.offsetAndRotation(15.0F, 37.0F, 0.0F, 0.0000F, 0.0000F, -0.3491F));
        frame.addOrReplaceChild("arch_apex", CubeListBuilder.create().texOffs(128, 74).addBox(-5.0F, 41.0F, -4.0F, 10.0F, 6.0F, 8.0F), PartPose.ZERO);
        frame.addOrReplaceChild("keystone_frame", CubeListBuilder.create().texOffs(165, 74).addBox(-4.0F, -4.0F, -5.0F, 8.0F, 8.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 47.0F, 0.0F, 0.0000F, 0.0000F, 0.7854F));
        frame.addOrReplaceChild("keystone_gem", CubeListBuilder.create().texOffs(202, 74).addBox(-2.0F, -2.0F, -6.0F, 4.0F, 4.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 47.0F, 0.0F, 0.0000F, 0.0000F, 0.7854F));
        vortex.addOrReplaceChild("vortex_plane", CubeListBuilder.create().texOffs(0, 93).addBox(-10.0F, -17.0F, -1.0F, 20.0F, 34.0F, 2.0F), PartPose.ZERO);
        ring.addOrReplaceChild("ring_top", CubeListBuilder.create().texOffs(45, 93).addBox(-5.0F, 5.0F, -2.0F, 10.0F, 2.0F, 4.0F), PartPose.ZERO);
        ring.addOrReplaceChild("ring_bot", CubeListBuilder.create().texOffs(74, 93).addBox(-5.0F, -7.0F, -2.0F, 10.0F, 2.0F, 4.0F), PartPose.ZERO);
        ring.addOrReplaceChild("ring_l", CubeListBuilder.create().texOffs(103, 93).addBox(-7.0F, -5.0F, -2.0F, 2.0F, 10.0F, 4.0F), PartPose.ZERO);
        ring.addOrReplaceChild("ring_r", CubeListBuilder.create().texOffs(116, 93).addBox(5.0F, -5.0F, -2.0F, 2.0F, 10.0F, 4.0F), PartPose.ZERO);
        crystal_left.addOrReplaceChild("cryst_l_core", CubeListBuilder.create().texOffs(129, 93).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 10.0F, 2.0F), PartPose.ZERO);
        crystal_left.addOrReplaceChild("cryst_l_collar", CubeListBuilder.create().texOffs(138, 93).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.ZERO);
        crystal_right.addOrReplaceChild("cryst_r_core", CubeListBuilder.create().texOffs(155, 93).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 10.0F, 2.0F), PartPose.ZERO);
        crystal_right.addOrReplaceChild("cryst_r_collar", CubeListBuilder.create().texOffs(164, 93).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.ZERO);

        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public void setupAnim(EntityRenderState state) {
        super.setupAnim(state);
        float age = state.ageInTicks;
        this.ring.zRot = age * 0.04F;
        this.crystalLeft.y = 21.0F + (float) Math.sin(age * 0.08F) * 2.5F;
        this.crystalLeft.yRot = age * 0.06F;
        this.crystalRight.y = 21.0F + (float) Math.cos(age * 0.08F) * 2.5F;
        this.crystalRight.yRot = -age * 0.06F;
    }
}