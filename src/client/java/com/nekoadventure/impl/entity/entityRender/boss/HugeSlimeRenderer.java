package com.nekoadventure.impl.entity.entityRender.boss;


import com.nekoadventure.api.tool.NekoAdventureConstants;
import com.nekoadventure.impl.entity.ModEntityModelLayers;
import com.nekoadventure.impl.entity.boss.HugeSlimeEntity;
import com.nekoadventure.impl.entity.model.boss.HugeSlimeEntityModel;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class HugeSlimeRenderer extends LivingEntityRenderer<HugeSlimeEntity, HugeSlimeEntityModel> {
    private static final Identifier TEXTURE = new Identifier(NekoAdventureConstants.MOD_ID, "textures/entity/boss/huge_slime.png");

    private final HugeSlimeEntityModel outerModel;

    public HugeSlimeRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new HugeSlimeEntityModel(ctx.getPart(ModEntityModelLayers.HUGE_SLIME_INNER), false), 0.25f);
        this.outerModel = new HugeSlimeEntityModel(ctx.getPart(ModEntityModelLayers.HUGE_SLIME_OUTER), true);
        this.addFeature(new HugeSlimeOuterFeatureRenderer(this));
    }

    @Override
    public Identifier getTexture(HugeSlimeEntity entity) {
        return TEXTURE;
    }

    private class HugeSlimeOuterFeatureRenderer extends FeatureRenderer<HugeSlimeEntity, HugeSlimeEntityModel> {
        public HugeSlimeOuterFeatureRenderer(FeatureRendererContext<HugeSlimeEntity, HugeSlimeEntityModel> context) {
            super(context);
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, HugeSlimeEntity entity, float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
            outerModel.setAngles(entity, limbAngle, limbDistance, animationProgress, headYaw, headPitch);
            VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(TEXTURE));
            outerModel.render(matrices, vertexConsumer, light, getOverlay(entity, 0), 1.0f, 1.0f, 1.0f, 0.8f);
        }
    }
}