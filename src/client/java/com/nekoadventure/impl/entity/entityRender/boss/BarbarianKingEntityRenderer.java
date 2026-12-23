package com.nekoadventure.impl.entity.entityRender.boss;

import com.nekoadventure.impl.entity.ModEntityModelLayers;
import com.nekoadventure.impl.entity.boss.BarbarianKingEntity;
import com.nekoadventure.impl.entity.model.boss.BarbarianKingEntityModel;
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