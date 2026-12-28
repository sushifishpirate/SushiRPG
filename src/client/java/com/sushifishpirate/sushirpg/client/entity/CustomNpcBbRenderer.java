package com.sushifishpirate.sushirpg.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.entity.CustomNpcEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Renders any of the 22 fantasy_npc_bundle NPCs using their .bbmodel and extracted PNG texture.
 */
public class CustomNpcBbRenderer extends EntityRenderer<CustomNpcEntity, CustomNpcBbRenderer.NpcState> {

    public static final class NpcState extends LivingEntityRenderState {
        public String npcType = "adventurer";
    }

    private static final Map<String, BbModel> MODEL_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, ObjModel> OBJ_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, RenderType> RENDER_TYPE_CACHE = new ConcurrentHashMap<>();

    public CustomNpcBbRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.45F;
    }

    @Override
    public NpcState createRenderState() {
        return new NpcState();
    }

    @Override
    public void extractRenderState(CustomNpcEntity entity, NpcState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.bodyRot = entity.yBodyRot;
        state.ageInTicks = entity.tickCount + partialTick;
        state.npcType = entity.getNpcType();
    }

    @Override
    public void submit(NpcState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        String name = (state.npcType == null || state.npcType.isEmpty()) ? "adventurer" : state.npcType;
        RenderType renderType = RENDER_TYPE_CACHE.computeIfAbsent(name, n -> {
            Identifier tex = Sushirpg.id("textures/entity/npcs/" + n + ".png");
            return RenderTypes.entityCutout(tex);
        });

        int rawLight = state.lightCoords;
        int blk = Math.max((rawLight >> 4) & 0xF, 8);
        int sky = Math.max((rawLight >> 20) & 0xF, 8);
        int light = (sky << 20) | (blk << 4);

        if ("mage".equals(name)) {
            ObjModel obj = OBJ_CACHE.computeIfAbsent(name,
                    n -> ObjModel.load("/assets/sushirpg/models/entity/npcs/" + n + ".obj"));
            if (obj != null) {
                poseStack.pushPose();
                poseStack.mulPose(new org.joml.Matrix4f().rotate(Axis.YP.rotationDegrees(180.0F - state.bodyRot)));
                collector.submitCustomGeometry(poseStack, renderType, (pose, consumer) -> {
                    PoseStack inner = new PoseStack();
                    inner.last().pose().set(pose.pose());
                    inner.last().normal().set(pose.normal());
                    obj.render(inner, consumer, light);
                });
                poseStack.popPose();
                return;
            }
        }

        BbModel model = MODEL_CACHE.computeIfAbsent(name,
                n -> BbModel.load("/assets/sushirpg/models/entity/npcs/" + n + ".bbmodel"));
        if (model == null) return;

        poseStack.pushPose();
        poseStack.mulPose(new org.joml.Matrix4f().rotate(Axis.YP.rotationDegrees(180.0F - state.bodyRot)));

        String anim = model.animations.containsKey("idle") ? "idle" : "";
        float timeSec = state.ageInTicks / 20.0F;

        final String finalAnim = anim;
        collector.submitCustomGeometry(poseStack, renderType, (pose, consumer) -> {
            PoseStack inner = new PoseStack();
            inner.last().pose().set(pose.pose());
            inner.last().normal().set(pose.normal());
            model.render(inner, consumer, light, finalAnim, timeSec);
        });
        poseStack.popPose();
    }
}
