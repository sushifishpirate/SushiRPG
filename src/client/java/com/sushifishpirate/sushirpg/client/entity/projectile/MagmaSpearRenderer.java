package com.sushifishpirate.sushirpg.client.entity.projectile;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.entity.projectile.MagmaSpearEntity;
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

public class MagmaSpearRenderer extends EntityRenderer<MagmaSpearEntity, EntityRenderState> {

    public static final ModelLayerLocation MODEL_LAYER =
            new ModelLayerLocation(Sushirpg.id("magma_spear"), "main");

    private static final Identifier TEXTURE = Sushirpg.id("textures/entity/wildfire_boss.png");
    private static final RenderType RENDER_TYPE = RenderTypes.entityCutout(TEXTURE);
    private final MagmaSpearModel model;

    public MagmaSpearRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new MagmaSpearModel(context.bakeLayer(MODEL_LAYER));
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }

    @Override
    public void submit(EntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.scale(1.8F, 1.8F, 1.8F);
        collector.submitModel(this.model, state, poseStack, RENDER_TYPE, 0xF000F0, 0, -1);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
