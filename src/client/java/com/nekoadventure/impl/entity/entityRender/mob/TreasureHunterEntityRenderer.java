package com.nekoadventure.impl.entity.entityRender.mob;

import com.nekoadventure.api.tool.NekoAdventureConstants;
import com.nekoadventure.impl.entity.ModEntityModelLayers;
import com.nekoadventure.impl.entity.mob.TreasureHunterEntity;
import com.nekoadventure.impl.entity.model.mob.TreasureHunterEntityModel;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class TreasureHunterEntityRenderer extends MobEntityRenderer<TreasureHunterEntity, TreasureHunterEntityModel> {
    private static final Identifier TEXTURE = new Identifier(NekoAdventureConstants.MOD_ID, "textures/entity/mob/treasure_hunter.png");

    public TreasureHunterEntityRenderer(EntityRendererFactory.Context context) {
        super(context, new TreasureHunterEntityModel(context.getPart(ModEntityModelLayers.TREASURE_HUNTER)), 0.5f);
    }

    @Override
    public Identifier getTexture(TreasureHunterEntity entity) {
        return TEXTURE;
    }
}