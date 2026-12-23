package com.sushifishpirate.sushirpg.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.entity.SebastianNpcEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

/**
 * Direct .bbmodel renderer for Sebastian, The Master Smith.
 */
public class SebastianRenderer extends EntityRenderer<SebastianNpcEntity, LivingEntityRenderState> {

    private static final Identifier TEXTURE = Sushirpg.id("textures/entity/sebastian.png");
    private static final RenderType RENDER_TYPE = RenderTypes.entityCutout(TEXTURE);
    private static final com.sushifishpirate.sushirpg.client.entity.sebastian.SebastianBbModel MODEL =
            com.sushifishpirate.sushirpg.client.entity.sebastian.SebastianBbModel.load("/assets/sushirpg/models/entity/sebastian.bbmodel");

    private String lastAnim = "alone";
    private int lastStartTick = 0;

    public SebastianRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5F;
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public void extractRenderState(SebastianNpcEntity entity, LivingEntityRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.bodyRot = entity.getYRot();
        this.lastAnim = entity.getCurrentAnim();
        this.lastStartTick = entity.getAnimStartTick();
        state.ageInTicks = (entity.tickCount - this.lastStartTick) + partialTick;
        state.outlineColor = 0x55FF55;
    }

    @Override
    public void submit(LivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.mulPose(new org.joml.Matrix4f().rotate(Axis.YP.rotationDegrees(180.0F - state.bodyRot)));
        String anim = this.lastAnim;
        float timeSec = Math.max(0.0F, state.ageInTicks / 20.0F);
        int rawLight = state.lightCoords;
        int blk = Math.max((rawLight >> 4) & 0xF, 10);
        int sky = Math.max((rawLight >> 20) & 0xF, 10);
        int light = (sky << 20) | (blk << 4);
        collector.submitCustomGeometry(poseStack, RENDER_TYPE, (pose, consumer) -> {
            PoseStack inner = new PoseStack();
            inner.last().pose().set(pose.pose());
            inner.last().normal().set(pose.normal());
            MODEL.render(inner, consumer, light, anim, timeSec);
        });
        if (state.appearsGlowing()) {
            collector.submitCustomGeometry(poseStack, RenderTypes.outline(TEXTURE), (pose, consumer) -> {
                PoseStack inner = new PoseStack();
                inner.last().pose().set(pose.pose());
                inner.last().normal().set(pose.normal());
                MODEL.render(inner, consumer, light, anim, timeSec, 0xFF55FF55);
            });
        }
        poseStack.popPose();

        renderNameLine(poseStack, collector, camera, Component.literal("§a§lSebastian"), 2.40);
        renderNameLine(poseStack, collector, camera, Component.literal("§e§l⚒ The Master Smith"), 2.15);
    }

    private static void renderNameLine(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera,
                                       Component text, double yOffset) {
        poseStack.pushPose();
        poseStack.translate(0.0, yOffset, 0.0);
        collector.submitNameTag(poseStack, new Vec3(0.0, 0.0, 0.0), 0, text, true, 0xF000F0, camera);
        poseStack.popPose();
    }
}
