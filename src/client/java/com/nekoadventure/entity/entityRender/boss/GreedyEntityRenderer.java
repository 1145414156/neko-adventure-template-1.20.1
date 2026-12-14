package com.nekoadventure.entity.entityRender.boss;

import com.nekoadventure.NekoAdventure;
import com.nekoadventure.entity.ModEntityModelLayers;
import com.nekoadventure.entity.boss.GreedyEntity;
import com.nekoadventure.entity.model.boss.GreedyEntityModel;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;
public class GreedyEntityRenderer extends MobEntityRenderer<GreedyEntity, GreedyEntityModel> {

    private static final Identifier TEXTURE_STAGE_1 =
            new Identifier(NekoAdventure.MOD_ID, "textures/entity/boss/greedy/greedy_stage_1.png");
    private static final Identifier TEXTURE_STAGE_2 =
            new Identifier(NekoAdventure.MOD_ID, "textures/entity/boss/greedy/greedy_stage_2.png");
    private static final Identifier TEXTURE_STAGE_3 =
            new Identifier(NekoAdventure.MOD_ID, "textures/entity/boss/greedy/greedy_stage_3.png");
    private static final Identifier TEXTURE_STAGE_4 =
            new Identifier(NekoAdventure.MOD_ID, "textures/entity/boss/greedy/greedy_stage_4.png");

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