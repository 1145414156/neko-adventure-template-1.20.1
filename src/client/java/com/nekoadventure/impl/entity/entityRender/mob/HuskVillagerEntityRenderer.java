package com.nekoadventure.impl.entity.entityRender.mob;

import com.nekoadventure.api.tool.NekoAdventureConstants;
import com.nekoadventure.impl.entity.ModEntityModelLayers;
import com.nekoadventure.impl.entity.mob.HuskVillagerEntity;
import com.nekoadventure.impl.entity.model.mob.HuskVillagerEntityModel;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class HuskVillagerEntityRenderer extends MobEntityRenderer<HuskVillagerEntity, HuskVillagerEntityModel> {
    private static final Identifier TEXTURE =
            new Identifier(NekoAdventureConstants.MOD_ID, "textures/entity/mob/husk_villager.png");

    public HuskVillagerEntityRenderer(EntityRendererFactory.Context context) {
        super(context, new HuskVillagerEntityModel(context.getPart(ModEntityModelLayers.HUSK_VILLAGER)), 0.5f);
    }

    @Override
    public Identifier getTexture(HuskVillagerEntity entity) {
        return TEXTURE;
    }
}