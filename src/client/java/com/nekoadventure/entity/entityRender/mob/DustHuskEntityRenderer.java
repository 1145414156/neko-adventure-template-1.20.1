package com.nekoadventure.entity.entityRender.mob;

import com.nekoadventure.NekoAdventure;
import com.nekoadventure.entity.ModEntityModelLayers;
import com.nekoadventure.entity.mob.DustHuskEntity;
import com.nekoadventure.entity.model.mob.DustHuskEntityModel;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.ZombieVillagerEntityModel;
import net.minecraft.util.Identifier;

public class DustHuskEntityRenderer extends MobEntityRenderer<DustHuskEntity, DustHuskEntityModel> {

    private static final Identifier TEXTURE =
            new Identifier(NekoAdventure.MOD_ID, "textures/entity/mob/dust_husk.png");

    public DustHuskEntityRenderer(EntityRendererFactory.Context context) {
        super(context,
                new DustHuskEntityModel(context.getPart(ModEntityModelLayers.DUST_HUSK)),
                0.5f);
    }

    @Override
    public Identifier getTexture(DustHuskEntity entity) {
        return TEXTURE;
    }
}