package com.nekoadventure.impl.entity.entityRender.mob;

import com.nekoadventure.api.tool.NekoAdventureConstants;
import com.nekoadventure.impl.entity.ModEntityModelLayers;
import com.nekoadventure.impl.entity.mob.DustHuskEntity;
import com.nekoadventure.impl.entity.model.mob.DustHuskEntityModel;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class DustHuskEntityRenderer extends MobEntityRenderer<DustHuskEntity, DustHuskEntityModel> {

    private static final Identifier TEXTURE =
            new Identifier(NekoAdventureConstants.MOD_ID, "textures/entity/mob/dust_husk.png");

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