package com.nekoadventure.impl.entity.entityRender.boss;

import com.nekoadventure.api.tool.NekoAdventureConstants;
import com.nekoadventure.impl.entity.ModEntityModelLayers;
import com.nekoadventure.impl.entity.boss.GrandKnightEntity;
import com.nekoadventure.impl.entity.model.boss.GrandKnightEntityModel;
import com.nekoadventure.impl.entity.model.boss.GrandKnightLevelTwoEntityModel;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class GrandKnightRenderer extends LivingEntityRenderer<GrandKnightEntity, EntityModel<GrandKnightEntity>> {

    private static final String TEXTURE_ROOT = "textures/entity/boss/grand_knight/";
    private static final Identifier TEXTURE_STAGE_1 =
            new Identifier(NekoAdventureConstants.MOD_ID, TEXTURE_ROOT + "grand_knight_stage_1.png");
    private static final Identifier TEXTURE_STAGE_2 =
            new Identifier(NekoAdventureConstants.MOD_ID, TEXTURE_ROOT + "grand_knight_stage_2.png");
    private static final Identifier TEXTURE_STAGE_2_LIGHT =
            new Identifier(NekoAdventureConstants.MOD_ID, TEXTURE_ROOT + "grand_knight_stage_2_light.png");

    private final GrandKnightEntityModel normalModel;
    private final GrandKnightLevelTwoEntityModel levelTwoModel;

    public GrandKnightRenderer(EntityRendererFactory.Context ctx) {
        this(ctx, new GrandKnightEntityModel(ctx.getPart(ModEntityModelLayers.GRAND_KNIGHT_1)),
                new GrandKnightLevelTwoEntityModel(ctx.getPart(ModEntityModelLayers.GRAND_KNIGHT_2)));
    }

    private GrandKnightRenderer(EntityRendererFactory.Context ctx,
                                GrandKnightEntityModel normalModel,
                                GrandKnightLevelTwoEntityModel levelTwoModel) {
        super(ctx, normalModel, 0.5F);
        this.normalModel = normalModel;
        this.levelTwoModel = levelTwoModel;
        this.addFeature(new GrandKnightLightFeatureRenderer(this));
    }

    @Override
    public Identifier getTexture(GrandKnightEntity entity) {
        return entity.getStage() == 1 ? TEXTURE_STAGE_1 : TEXTURE_STAGE_2;
    }

    @Override
    public void render(GrandKnightEntity entity, float yaw, float tickDelta,
                       MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        this.model = entity.getStage() == 1 ? normalModel : levelTwoModel;
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    private class GrandKnightLightFeatureRenderer
            extends FeatureRenderer<GrandKnightEntity, EntityModel<GrandKnightEntity>> {

        public GrandKnightLightFeatureRenderer(FeatureRendererContext<GrandKnightEntity, EntityModel<GrandKnightEntity>> context) {
            super(context);
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, GrandKnightEntity entity,
                           float limbAngle, float limbDistance, float tickDelta, float animationProgress,
                           float headYaw, float headPitch) {
            if (entity.getStage() == 1) {
                return;
            }
            VertexConsumer vertexConsumer = vertexConsumers.getBuffer(
                    RenderLayer.getEntityTranslucentEmissive(TEXTURE_STAGE_2_LIGHT, false));
            levelTwoModel.render(matrices, vertexConsumer, LightmapTextureManager.MAX_LIGHT_COORDINATE,
                    OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
