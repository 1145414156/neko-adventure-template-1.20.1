package com.nekoadventure.entity.entityRender.mob;

import com.nekoadventure.NekoAdventure;
import com.nekoadventure.entity.ModEntityModelLayers;
import com.nekoadventure.entity.mob.MiserEntity;
import com.nekoadventure.entity.model.mob.MiserEntityModel;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class MiserEntityModelRenderer extends MobEntityRenderer<MiserEntity, MiserEntityModel> {

    private static final Identifier TEXTURE =
            new Identifier(NekoAdventure.MOD_ID, "textures/entity/mob/miser.png");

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