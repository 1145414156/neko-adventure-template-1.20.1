package com.nekoadventure.entity.entityRender.mob;

import com.nekoadventure.NekoAdventure;
import com.nekoadventure.entity.ModEntityModelLayers;
import com.nekoadventure.entity.mob.HuskVillagerEntity;
import com.nekoadventure.entity.model.mob.HuskVillagerEntityModel;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class HuskVillagerEntityRenderer extends MobEntityRenderer<HuskVillagerEntity, HuskVillagerEntityModel> {
    private static final Identifier TEXTURE =
            new Identifier(NekoAdventure.MOD_ID, "textures/entity/mob/husk_villager.png");

    public HuskVillagerEntityRenderer(EntityRendererFactory.Context context) {
        super(context, new HuskVillagerEntityModel(context.getPart(ModEntityModelLayers.HUSK_VILLAGER)), 0.5f);
    }

    @Override
    public Identifier getTexture(HuskVillagerEntity entity) {
        return TEXTURE;
    }
}