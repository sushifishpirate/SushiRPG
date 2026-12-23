package com.sushifishpirate.sushirpg.client.entity.projectile;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.entity.projectile.FlameOrbEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;

public class FlameOrbRenderer extends EntityRenderer<FlameOrbEntity, EntityRenderState> {

    public static final ModelLayerLocation MODEL_LAYER =
            new ModelLayerLocation(Sushirpg.id("flame_orb"), "main");

    private static final Identifier TEXTURE = Sushirpg.id("textures/entity/wildfire_boss.png");
    private static final RenderType RENDER_TYPE = RenderTypes.entityTranslucent(TEXTURE);
    private final FlameOrbModel model;

    public FlameOrbRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new FlameOrbModel(context.bakeLayer(MODEL_LAYER));
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }

    @Override
    public void submit(EntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.scale(1.5F, 1.5F, 1.5F);
        collector.submitModel(this.model, state, poseStack, RENDER_TYPE, 0xF000F0, 0, -1);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
