package com.nekoadventure.impl.entity.entityRender.mob;

import com.nekoadventure.api.tool.NekoAdventureConstants;
import com.nekoadventure.impl.entity.ModEntityModelLayers;
import com.nekoadventure.impl.entity.mob.MiserEntity;
import com.nekoadventure.impl.entity.model.mob.MiserEntityModel;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class MiserEntityModelRenderer extends MobEntityRenderer<MiserEntity, MiserEntityModel> {

    private static final Identifier TEXTURE =
            new Identifier(NekoAdventureConstants.MOD_ID, "textures/entity/mob/miser.png");

    public MiserEntityModelRenderer(EntityRendererFactory.Context context) {
        super(context,
                new MiserEntityModel(context.getPart(ModEntityModelLayers.MISER)),
                0.5F);
    }

    @Override
    public Identifier getTexture(MiserEntity entity) {
        return TEXTURE;
    }
}