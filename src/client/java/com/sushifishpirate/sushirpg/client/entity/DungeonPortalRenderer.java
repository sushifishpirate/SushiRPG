package com.sushifishpirate.sushirpg.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sushifishpirate.sushirpg.Sushirpg;
import com.sushifishpirate.sushirpg.dungeon.DungeonPortalEntity;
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
 * 3D Modeled Renderer for {@link DungeonPortalEntity}.
 */
public class DungeonPortalRenderer extends EntityRenderer<DungeonPortalEntity, EntityRenderState> {

    public static final ModelLayerLocation MODEL_LAYER =
            new ModelLayerLocation(Sushirpg.id("dungeon_portal"), "main");

    private static final Identifier TEXTURE = Sushirpg.id("textures/entity/dungeon_portal.png");
    private static final RenderType RENDER_TYPE = RenderTypes.entityCutout(TEXTURE);
    private final DungeonPortalModel model;

    public DungeonPortalRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new DungeonPortalModel(context.bakeLayer(MODEL_LAYER));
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
