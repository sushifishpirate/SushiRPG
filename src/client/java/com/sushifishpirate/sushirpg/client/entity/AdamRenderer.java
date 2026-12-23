package com.sushifishpirate.sushirpg.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.entity.AdamNpcEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;

/**
 * Direct .bbmodel renderer for Adam NPC.
 */
public class AdamRenderer extends EntityRenderer<AdamNpcEntity, LivingEntityRenderState> {

    private static final Identifier TEXTURE = Sushirpg.id("textures/entity/adam.png");
    private static final RenderType RENDER_TYPE = RenderTypes.entityCutout(TEXTURE);
    private static final BbModel MODEL = BbModel.load("/assets/sushirpg/models/entity/adam.bbmodel");

    public AdamRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5F;
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public void extractRenderState(AdamNpcEntity entity, LivingEntityRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.bodyRot = entity.getYRot();
        state.ageInTicks = entity.tickCount + partialTick;
        state.walkAnimationSpeed = entity.isWalkingPath() ? 1.0F : 0.0F;
        state.isBaby = entity.isQuestStarted();
        state.outlineColor = 0x55FFFF;
    }

    @Override
    public void submit(LivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.mulPose(new org.joml.Matrix4f().rotate(Axis.YP.rotationDegrees(180.0F - state.bodyRot)));
        String anim = state.walkAnimationSpeed > 0.05F ? "walking" : "idle";
        float timeSec = state.ageInTicks / 20.0F;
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
                MODEL.render(inner, consumer, light, anim, timeSec, 0xFF55FFFF);
            });
        }
        poseStack.popPose();

        // Multi-line custom nameplate above Adam (no gap when CLICK TO START QUEST is hidden)
        if (!state.isBaby) {
            renderNameLine(poseStack, collector, camera, net.minecraft.network.chat.Component.literal("§b§lAdam"), 2.65);
            renderNameLine(poseStack, collector, camera, net.minecraft.network.chat.Component.literal("§e§l⚑ The Guide"), 2.40);
            renderNameLine(poseStack, collector, camera, net.minecraft.network.chat.Component.literal("§a§lCLICK TO START QUEST"), 2.15);
        } else {
            renderNameLine(poseStack, collector, camera, net.minecraft.network.chat.Component.literal("§b§lAdam"), 2.40);
            renderNameLine(poseStack, collector, camera, net.minecraft.network.chat.Component.literal("§e§l⚑ The Guide"), 2.15);
        }
    }

    private static void renderNameLine(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera,
                                       net.minecraft.network.chat.Component text, double yOffset) {
        poseStack.pushPose();
        poseStack.translate(0.0, yOffset, 0.0);
        collector.submitNameTag(poseStack, new net.minecraft.world.phys.Vec3(0.0, 0.0, 0.0), 0, text, true, 0xF000F0, camera);
        poseStack.popPose();
    }
}
