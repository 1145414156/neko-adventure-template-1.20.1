package com.nekoadventure.impl.entity.entityRender.mob;

import com.nekoadventure.api.tool.NekoAdventureConstants;
import com.nekoadventure.impl.entity.ModEntityModelLayers;
import com.nekoadventure.impl.entity.mob.CobraEntity;
import com.nekoadventure.impl.entity.model.mob.CobraEntityModel;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class CobraEntityRenderer extends MobEntityRenderer<CobraEntity, CobraEntityModel> {

    private static final Identifier TEXTURE = new Identifier(
            NekoAdventureConstants.MOD_ID, "textures/entity/mob/cobra.png");

    public CobraEntityRenderer(EntityRendererFactory.Context context) {
        super(context, new CobraEntityModel(context.getPart(ModEntityModelLayers.COBRA)), 0.4f);
    }

    @Override
    public Identifier getTexture(CobraEntity entity) {
        return TEXTURE;
    }
}