package com.sushifishpirate.sushirpg.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.entity.ShadowburstEffectEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;

/**
 * Renderer for {@link ShadowburstEffectEntity}.
 */
public class ShadowburstEffectRenderer extends EntityRenderer<ShadowburstEffectEntity, EntityRenderState> {

    public static final ModelLayerLocation MODEL_LAYER =
            new ModelLayerLocation(Sushirpg.id("shadowburst_effect"), "main");

    private static final Identifier TEXTURE = Sushirpg.id("textures/entity/shadowburst.png");
    private static final RenderType RENDER_TYPE = RenderTypes.entityTranslucent(TEXTURE);
    private final ShadowburstEffectModel model;

    public ShadowburstEffectRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ShadowburstEffectModel(context.bakeLayer(MODEL_LAYER));
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }

    @Override
    public void submit(EntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        collector.submitModel(this.model, state, poseStack, RENDER_TYPE, 0xF000F0, 0, -1);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
