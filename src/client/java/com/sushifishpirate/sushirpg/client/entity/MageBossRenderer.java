package com.sushifishpirate.sushirpg.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.client.entity.mageboss.MageBossBbModel;
import com.sushifishpirate.sushirpg.entity.MageBossEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;

public class MageBossRenderer extends EntityRenderer<MageBossEntity, LivingEntityRenderState> {

    private static final Identifier TEXTURE = Sushirpg.id("textures/entity/boss_mage.png");
    private static final RenderType RENDER_TYPE = RenderTypes.entityCutout(TEXTURE);
    private static final MageBossBbModel MODEL = MageBossBbModel.load("/assets/sushirpg/models/entity/boss_mage.bbmodel");

    private String lastAnim = "idle_prebattle";
    private int lastStartTick = 0;

    public MageBossRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.7F;
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public void extractRenderState(MageBossEntity entity, LivingEntityRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.bodyRot = entity.yBodyRot;
        this.lastAnim = entity.getCurrentAnim();
        this.lastStartTick = entity.getAnimStartTick();
        state.ageInTicks = (entity.tickCount - this.lastStartTick) + partialTick;
    }

    @Override
    public void submit(LivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.mulPose(new org.joml.Matrix4f().rotate(Axis.YP.rotationDegrees(180.0F - state.bodyRot)));
        String anim = this.lastAnim;
        float timeSec = Math.max(0.0F, state.ageInTicks / 20.0F);
        int light = state.lightCoords;
        collector.submitCustomGeometry(poseStack, RENDER_TYPE, (pose, consumer) -> {
            PoseStack inner = new PoseStack();
            inner.last().pose().set(pose.pose());
            inner.last().normal().set(pose.normal());
            MODEL.render(inner, consumer, light, anim, timeSec);
        });
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
