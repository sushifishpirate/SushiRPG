package com.sushifishpirate.sushirpg.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.entity.GoblinMobEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;

/**
 * Reusable direct .bbmodel renderer for all Goblin Pack 3D mobs.
 */
public class GoblinBbRenderer extends EntityRenderer<GoblinMobEntity, GoblinBbRenderer.GoblinState> {

    public static final class GoblinState extends LivingEntityRenderState {
        public String actionAnim = "";
        public float actionTimeSec = 0.0F;
        public boolean isDead = false;
        public float deathTimeSec = 0.0F;
    }

    private final BbModel model;
    private final RenderType renderType;
    private final boolean isShaman;
    private final boolean isKing;

    public GoblinBbRenderer(EntityRendererProvider.Context context, String modelName, String textureName, float shadowRadius) {
        super(context);
        this.shadowRadius = shadowRadius;
        this.isShaman = modelName.contains("shaman");
        this.isKing = modelName.contains("king");
        Identifier tex = Sushirpg.id("textures/entity/goblins/" + textureName);
        this.renderType = RenderTypes.entityCutout(tex);
        this.model = BbModel.load("/assets/sushirpg/models/entity/goblins/" + modelName);
    }

    @Override
    public GoblinState createRenderState() {
        return new GoblinState();
    }

    @Override
    public void extractRenderState(GoblinMobEntity entity, GoblinState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.bodyRot = entity.yBodyRot;
        state.ageInTicks = entity.tickCount + partialTick;
        state.walkAnimationSpeed = entity.walkAnimation.speed(partialTick);
        state.actionAnim = entity.getActionAnim();
        state.actionTimeSec = Math.max(0.0F, (entity.getActionDuration() - entity.getActionTicks() + partialTick) / 20.0F);
        state.isDead = entity.isDeadOrDying();
        state.deathTimeSec = (entity.deathTime + partialTick) / 20.0F;
    }

    @Override
    public void submit(GoblinState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.mulPose(new org.joml.Matrix4f().rotate(Axis.YP.rotationDegrees(180.0F - state.bodyRot)));

        String anim;
        float timeSec;
        if (state.isDead && model.animations.containsKey("death")) {
            anim = "death";
            timeSec = state.deathTimeSec;
        } else if (state.actionAnim != null && !state.actionAnim.isEmpty() && model.animations.containsKey(state.actionAnim)) {
            anim = state.actionAnim;
            timeSec = state.actionTimeSec;
        } else if (state.walkAnimationSpeed > 0.08F && model.animations.containsKey("walk")) {
            anim = "walk";
            timeSec = state.ageInTicks / 20.0F;
        } else {
            anim = this.isShaman ? "" : "idle";
            timeSec = state.ageInTicks / 20.0F;
        }

        int rawLight = state.lightCoords;
        int blk = Math.max((rawLight >> 4) & 0xF, 8);
        int sky = Math.max((rawLight >> 20) & 0xF, 8);
        int light = (sky << 20) | (blk << 4);

        final String finalAnim = anim;
        final float finalTime = timeSec;
        if (this.isShaman && "".equals(finalAnim)) {
            poseStack.translate(0.0F, 0.45F, 0.0F);
        }
        if (this.isKing) {
            poseStack.scale(1.69F, 1.69F, 1.69F);
        }
        collector.submitCustomGeometry(poseStack, this.renderType, (pose, consumer) -> {
            PoseStack inner = new PoseStack();
            inner.last().pose().set(pose.pose());
            inner.last().normal().set(pose.normal());
            this.model.render(inner, consumer, light, finalAnim, finalTime);
        });
        poseStack.popPose();
    }
}
