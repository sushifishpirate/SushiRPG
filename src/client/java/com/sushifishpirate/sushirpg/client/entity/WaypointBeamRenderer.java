package com.sushifishpirate.sushirpg.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.entity.WaypointBeamEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;

/**
 * Renders a smooth, fullbright, translucent double-layer vertical Waypoint Beam
 * (bright inner core + soft wide outer glow), similar to a beacon/waypoint pillar.
 */
public class WaypointBeamRenderer extends EntityRenderer<WaypointBeamEntity, WaypointBeamRenderer.BeamState> {

    private static final Identifier BEAM_TEX = Sushirpg.id("textures/entity/waypoint_beam.png");
    private static final RenderType INNER_TYPE = RenderTypes.beaconBeam(BEAM_TEX, true);
    private static final RenderType OUTER_TYPE = RenderTypes.beaconBeam(BEAM_TEX, true);
    private static final float BEAM_HEIGHT = 256.0F;
    private static final int FULL_BRIGHT = 0x00F000F0;

    @Override
    public boolean shouldRender(WaypointBeamEntity entity, Frustum frustum, double camX, double camY, double camZ, float partialTick) {
        return true;
    }

    @Override
    protected boolean affectedByCulling(WaypointBeamEntity entity) {
        return false;
    }

    @Override
    protected AABB getBoundingBoxForCulling(WaypointBeamEntity entity, float partialTick) {
        double x = entity.getX();
        double y = entity.getY();
        double z = entity.getZ();
        return new AABB(x - 1.0, y - 4.0, z - 1.0, x + 1.0, y + BEAM_HEIGHT, z + 1.0);
    }

    public static final class BeamState extends EntityRenderState {
        public int color = 0x55FF55;
        public float timeSec = 0.0F;
    }

    public WaypointBeamRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public BeamState createRenderState() {
        return new BeamState();
    }

    @Override
    public void extractRenderState(WaypointBeamEntity entity, BeamState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.color = entity.getBeamColor();
        state.timeSec = (entity.tickCount + partialTick) / 20.0F;
    }

    @Override
    public void submit(BeamState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        int rgb = state.color & 0xFFFFFF;
        float r = ((rgb >> 16) & 0xFF) / 255.0F;
        float g = ((rgb >> 8) & 0xFF) / 255.0F;
        float b = (rgb & 0xFF) / 255.0F;
        float spin = (state.timeSec * 45.0F) % 360.0F;
        float vScroll = -(state.timeSec * 0.5F);

        int innerColor = (0xE6 << 24) | rgb;
        int outerColor = (0x55 << 24) | rgb;

        // Inner bright core
        poseStack.pushPose();
        poseStack.mulPose(new org.joml.Matrix4f().rotate(Axis.YP.rotationDegrees(spin)));
        collector.submitCustomGeometry(poseStack, INNER_TYPE, (pose, consumer) -> {
            renderColumn(pose, consumer, innerColor, 0.16F, BEAM_HEIGHT, vScroll);
        });
        poseStack.popPose();

        // Outer soft wide glow halo
        poseStack.pushPose();
        poseStack.mulPose(new org.joml.Matrix4f().rotate(Axis.YP.rotationDegrees(-spin * 0.5F)));
        collector.submitCustomGeometry(poseStack, OUTER_TYPE, (pose, consumer) -> {
            renderColumn(pose, consumer, outerColor, 0.34F, BEAM_HEIGHT, vScroll * 0.5F);
        });
        poseStack.popPose();
    }

    private static void renderColumn(PoseStack.Pose pose, VertexConsumer vc, int color, float radius, float height, float vScroll) {
        float v0 = vScroll;
        float v1 = vScroll + height * 0.5F;
        float n = radius;

        // 4 vertical sides of the glowing pillar
        quad(pose, vc, color, -n, 0, -n, n, 0, -n, n, height, -n, -n, height, -n, v0, v1, 0, 0, -1);
        quad(pose, vc, color, n, 0, -n, n, 0, n, n, height, n, n, height, -n, v0, v1, 1, 0, 0);
        quad(pose, vc, color, n, 0, n, -n, 0, n, -n, height, n, n, height, n, v0, v1, 0, 0, 1);
        quad(pose, vc, color, -n, 0, n, -n, 0, -n, -n, height, -n, -n, height, n, v0, v1, -1, 0, 0);
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer vc, int color,
                             float x0, float y0, float z0,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float x3, float y3, float z3,
                             float v0, float v1,
                             float nx, float ny, float nz) {
        vc.addVertex(pose, x0, y0, z0).setColor(color).setUv(0.0F, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x1, y1, z1).setColor(color).setUv(1.0F, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x2, y2, z2).setColor(color).setUv(1.0F, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x3, y3, z3).setColor(color).setUv(0.0F, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, nx, ny, nz);
    }
}
