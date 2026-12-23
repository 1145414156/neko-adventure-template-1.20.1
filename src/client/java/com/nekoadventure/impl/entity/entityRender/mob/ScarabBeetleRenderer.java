package com.nekoadventure.impl.entity.entityRender.mob;

import com.nekoadventure.api.tool.NekoAdventureConstants;
import com.nekoadventure.impl.entity.ModEntityModelLayers;
import com.nekoadventure.impl.entity.mob.ScarabBeetleEntity;
import com.nekoadventure.impl.entity.model.mob.ScarabBeetleEntityModel;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class ScarabBeetleRenderer extends MobEntityRenderer<ScarabBeetleEntity, ScarabBeetleEntityModel> {
    private static final Identifier TEXTURE = new Identifier(NekoAdventureConstants.MOD_ID, "textures/entity/mob/scarab_beetle.png");

    public ScarabBeetleRenderer(EntityRendererFactory.Context context) {
        super(context, new ScarabBeetleEntityModel(context.getPart(ModEntityModelLayers.SCARAB_BEETLE)), 0.8F);
    }

    @Override
    public Identifier getTexture(ScarabBeetleEntity entity) {
        return TEXTURE;
    }
}
