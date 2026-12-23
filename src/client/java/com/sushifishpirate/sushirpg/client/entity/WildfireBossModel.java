package com.sushifishpirate.sushirpg.client.entity;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Animated Java Entity Model for the Wildfire Boss.
 * Includes:
 * - Floating core (torso) with rhythmic bobbing and breathing
 * - Head with menacing swivel and articulated roaring underbite jaw
 * - 4 orbiting floating shields with undulating vertical waves
 * - Custom death animation sequence (disintegrates, collapses, and flings shields outward)
 * - 5 Custom Attack stances
 */
public class WildfireBossModel extends EntityModel<WildfireBossRenderer.WildfireRenderState> {

    private final ModelPart root;
    private final ModelPart torso;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart shields;
    private final ModelPart shieldA;
    private final ModelPart shieldB;
    private final ModelPart shieldC;
    private final ModelPart shieldD;

    public WildfireBossModel(ModelPart root) {
        super(root);
        this.root     = root.getChild("root");
        this.torso    = this.root.getChild("torso");
        this.head     = this.root.getChild("head");
        this.jaw      = this.head.getChild("jaw");
        this.shields  = this.root.getChild("shields");
        this.shieldA  = this.shields.getChild("shield_a");
        this.shieldB  = this.shields.getChild("shield_b");
        this.shieldC  = this.shields.getChild("shield_c");
        this.shieldD  = this.shields.getChild("shield_d");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition modelRoot = mesh.getRoot();

        // ── Root Bone ──
        PartDefinition root = modelRoot.addOrReplaceChild("root",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F)
        );

        // ── Torso ──
        root.addOrReplaceChild("torso",
                CubeListBuilder.create()
                        .texOffs(32, 12)
                        .addBox(-2.0F, -10.5F, -2.0F, 4.0F, 21.0F, 4.0F),
                PartPose.offset(0.0F, 12.5F, 0.0F)
        );

        // ── Head & Helmet with Horns ──
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                        .texOffs(0, 16)
                        .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                        .texOffs(32, 0)
                        .addBox(-8.0F, -8.0F, 0.0F, 16.0F, 12.0F, 0.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F)
        );

        // ── Articulated Jaw ──
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(0, 32)
                        .addBox(-4.0F, -7.0F, -7.0F, 8.0F, 9.0F, 8.0F),
                PartPose.offset(0.0F, 2.0F, 3.0F)
        );

        // ── Shields Group: Orbiting Ring ──
        PartDefinition shields = root.addOrReplaceChild("shields",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 11.0F, 0.0F)
        );

        shields.addOrReplaceChild("shield_a",
                CubeListBuilder.create()
                        .texOffs(34, 41)
                        .addBox(-6.0F, -10.0F, -1.5F, 12.0F, 20.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -10.5F, 0.1309F, 0.0F, 0.0F)
        );

        shields.addOrReplaceChild("shield_b",
                CubeListBuilder.create()
                        .texOffs(34, 41)
                        .addBox(-6.0F, -10.0F, -1.5F, 12.0F, 20.0F, 3.0F),
                PartPose.offsetAndRotation(-10.5F, 0.0F, 0.0F, 0.0F, 1.5708F, -0.1309F)
        );

        shields.addOrReplaceChild("shield_c",
                CubeListBuilder.create()
                        .texOffs(34, 41)
                        .addBox(-6.0F, -10.0F, -1.5F, 12.0F, 20.0F, 3.0F),
                PartPose.offsetAndRotation(10.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.1309F)
        );

        shields.addOrReplaceChild("shield_d",
                CubeListBuilder.create()
                        .texOffs(34, 41)
                        .addBox(-6.0F, -10.0F, -1.5F, 12.0F, 20.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 10.5F, -3.0107F, 0.0F, 3.14159F)
        );

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(WildfireBossRenderer.WildfireRenderState state) {
        super.setupAnim(state);

        float age = state.ageInTicks;
        float walk = state.walkAnimationPos;
        float speed = Math.min(state.walkAnimationSpeed, 1.0F);

        // ==========================================
        // DEATH ANIMATION (Smooth 50-tick sequence)
        // ==========================================
        if (state.deathTime > 0.0F) {
            float deathProgress = Math.min(state.deathTime / 45.0F, 1.0F);

            // Shudder violently
            float shudder = (1.0F - deathProgress) * Mth.sin(state.deathTime * 1.5F) * 0.25F;
            this.root.zRot = shudder;
            this.root.xRot = 0.4F * deathProgress;
            this.root.y = deathProgress * 12.0F; // Collapse downwards

            // Head thrown back, jaw agape
            this.head.xRot = -0.6F * deathProgress;
            this.jaw.xRot = 0.8F * deathProgress;

            // Shields fling outward and fall
            float flingDist = deathProgress * 25.0F;
            this.shieldA.z = -10.5F - flingDist;
            this.shieldD.z = 10.5F + flingDist;
            this.shieldB.x = -10.5F - flingDist;
            this.shieldC.x = 10.5F + flingDist;

            this.shieldA.xRot = deathProgress * 1.5F;
            this.shieldD.xRot = -deathProgress * 1.5F;
            this.shieldB.zRot = -deathProgress * 1.5F;
            this.shieldC.zRot = deathProgress * 1.5F;
            return;
        }

        // ==========================================
        // NORMAL LIVING ANIMATIONS
        // ==========================================

        // 1. Head Tracking
        this.head.yRot = state.yRot * ((float) Math.PI / 180F);
        this.head.xRot = state.xRot * ((float) Math.PI / 180F);

        // 2. Continuous Floating Bobbing
        float floatBob = Mth.sin(age * 0.08F) * 2.5F;
        this.root.y = floatBob;
        this.root.zRot = Mth.cos(age * 0.06F) * 0.04F;

        // 3. Torso Fiery Breathing
        this.torso.yRot = Mth.sin(age * 0.05F) * 0.15F;

        // 4. Orbiting Shield Vortex
        float orbitSpeed = 0.06F + speed * 0.08F;
        this.shields.yRot = age * orbitSpeed;

        this.shieldA.y = Mth.sin(age * 0.12F + 0.0F) * 2.0F;
        this.shieldB.y = Mth.sin(age * 0.12F + (float) Math.PI * 0.5F) * 2.0F;
        this.shieldC.y = Mth.sin(age * 0.12F + (float) Math.PI) * 2.0F;
        this.shieldD.y = Mth.sin(age * 0.12F + (float) Math.PI * 1.5F) * 2.0F;

        // 5. Attack Animation Stances
        byte attack = state.attackState;
        switch (attack) {
            case 1 -> { // FLAME ORB BARRAGE
                this.head.xRot = -0.45F;
                this.jaw.xRot = 0.55F;
                this.shieldA.z = -14.0F;
                this.shieldD.z = 14.0F;
                this.shieldB.x = -14.0F;
                this.shieldC.x = 14.0F;
            }
            case 2 -> { // MAGMA SPEAR THRUST
                this.root.xRot = 0.4F;
                this.head.xRot = 0.2F;
                this.jaw.xRot = 0.4F;
                this.shieldA.z = -18.0F; // Spear shields forward
            }
            case 3 -> { // BLAZING DISCS
                this.root.xRot = 0.2F;
                this.shieldB.x = -16.0F;
                this.shieldC.x = 16.0F;
                this.jaw.xRot = 0.3F;
            }
            case 4 -> { // METEOR RAIN
                this.head.xRot = -0.7F; // Looks straight to the skies!
                this.jaw.xRot = 0.75F;
                this.root.y = floatBob - 4.0F; // Rises into the air
            }
            case 5 -> { // SHIELD SHOCKWAVE BURST
                this.root.xRot = 0.5F;
                this.jaw.xRot = 0.6F;
                this.shieldA.z = -16.0F;
                this.shieldD.z = 16.0F;
                this.shieldB.x = -16.0F;
                this.shieldC.x = 16.0F;
            }
            default -> { // IDLE
                this.jaw.xRot = 0.05F + Mth.sin(age * 0.1F) * 0.06F;
                this.shieldA.z = -10.5F;
                this.shieldD.z = 10.5F;
                this.shieldB.x = -10.5F;
                this.shieldC.x = 10.5F;
                this.root.xRot = speed * 0.25F;
            }
        }
    }
}
