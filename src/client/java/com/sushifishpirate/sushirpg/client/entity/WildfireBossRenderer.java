package com.sushifishpirate.sushirpg.client.entity;

import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.entity.WildfireBossEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.vertex.PoseStack;

/**
 * Client Renderer for the Wildfire Boss.
 * Scaled 1.4x (40% bigger).
 * Disables vanilla sideways flip on death to play custom death collapse animation.
 */
public class WildfireBossRenderer extends MobRenderer<WildfireBossEntity, WildfireBossRenderer.WildfireRenderState, WildfireBossModel> {

    public static final ModelLayerLocation MODEL_LAYER =
            new ModelLayerLocation(Sushirpg.id("wildfire_boss"), "main");

    private static final Identifier TEXTURE =
            Sushirpg.id("textures/entity/wildfire_boss.png");

    public static class WildfireRenderState extends LivingEntityRenderState {
        public byte attackState = 0;
    }

    public WildfireBossRenderer(EntityRendererProvider.Context context) {
        super(context, new WildfireBossModel(context.bakeLayer(MODEL_LAYER)), 1.6F);
    }

    @Override
    public WildfireRenderState createRenderState() {
        return new WildfireRenderState();
    }

    @Override
    public void extractRenderState(WildfireBossEntity entity, WildfireRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.attackState = entity.getAttackState();
    }

    @Override
    protected void scale(WildfireRenderState state, PoseStack poseStack) {
        super.scale(state, poseStack);
        // Scaled up by an additional 40% (1.4 * 1.4 = 1.96x base size)
        poseStack.scale(1.96F, 1.96F, 1.96F);
    }

    @Override
    protected float getFlipDegrees() {
        // Return 0 so Minecraft does NOT flip the boss onto its side on death!
        // This lets the custom 3D death animation play upright.
        return 0.0F;
    }

    @Override
    public Identifier getTextureLocation(WildfireRenderState state) {
        return TEXTURE;
    }
}
