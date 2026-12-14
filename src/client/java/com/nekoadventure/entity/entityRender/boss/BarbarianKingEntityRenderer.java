package com.nekoadventure.entity.entityRender.boss;

import com.nekoadventure.entity.ModEntityModelLayers;
import com.nekoadventure.entity.boss.BarbarianKingEntity;
import com.nekoadventure.entity.boss.PriestSkeletonEntity;
import com.nekoadventure.entity.model.boss.BarbarianKingEntityModel;
import com.nekoadventure.entity.model.boss.PriestSkeletonEntityModel;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class BarbarianKingEntityRenderer extends MobEntityRenderer<BarbarianKingEntity, BarbarianKingEntityModel> {
    private static final Identifier TEXTURE = new Identifier("neko-adventure", "textures/entity/boss/barbarian_king.png");

    public BarbarianKingEntityRenderer(EntityRendererFactory.Context context) {
        super(context, new BarbarianKingEntityModel(context.getPart(ModEntityModelLayers.BARBARIAN_KING)), 0.5F);
    }

    @Override
    public Identifier getTexture(BarbarianKingEntity entity) {
        return TEXTURE;
    }

}