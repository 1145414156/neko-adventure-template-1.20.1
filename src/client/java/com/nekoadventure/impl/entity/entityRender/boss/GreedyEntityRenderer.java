package com.nekoadventure.impl.entity.entityRender.boss;

import com.nekoadventure.api.tool.NekoAdventureConstants;
import com.nekoadventure.impl.entity.ModEntityModelLayers;
import com.nekoadventure.impl.entity.boss.GreedyEntity;
import com.nekoadventure.impl.entity.model.boss.GreedyEntityModel;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;
public class GreedyEntityRenderer extends MobEntityRenderer<GreedyEntity, GreedyEntityModel> {

    private static final Identifier TEXTURE_STAGE_1 =
            new Identifier(NekoAdventureConstants.MOD_ID, "textures/entity/boss/greedy/greedy_stage_1.png");
    private static final Identifier TEXTURE_STAGE_2 =
            new Identifier(NekoAdventureConstants.MOD_ID, "textures/entity/boss/greedy/greedy_stage_2.png");
    private static final Identifier TEXTURE_STAGE_3 =
            new Identifier(NekoAdventureConstants.MOD_ID, "textures/entity/boss/greedy/greedy_stage_3.png");
    private static final Identifier TEXTURE_STAGE_4 =
            new Identifier(NekoAdventureConstants.MOD_ID, "textures/entity/boss/greedy/greedy_stage_4.png");

    public GreedyEntityRenderer(EntityRendererFactory.Context context) {
        super(context, new GreedyEntityModel(context.getPart(ModEntityModelLayers.GREEDY)), 0.6F);
    }

    @Override
    public Identifier getTexture(GreedyEntity entity) {
        return switch (entity.getGreedyStage()) {
            case 2 -> TEXTURE_STAGE_2;
            case 3 -> TEXTURE_STAGE_3;
            case 4 -> TEXTURE_STAGE_4;
            default -> TEXTURE_STAGE_1;
        };
    }
}