package com.nekoadventure.impl.entity.entityRender.boss;

import com.nekoadventure.api.tool.NekoAdventureConstants;
import com.nekoadventure.impl.entity.ModEntityModelLayers;
import com.nekoadventure.impl.entity.boss.HorusEyeEntity;
import com.nekoadventure.impl.entity.model.boss.HorusEyeEntityModel;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.util.Identifier;

public class HorusEyeEntityRenderer extends LivingEntityRenderer<HorusEyeEntity, HorusEyeEntityModel> {

    private static final String TEXTURE_ROOT = "textures/entity/boss/horus_eye/";
    private static final Identifier TEXTURE_DEFAULT =
            new Identifier(NekoAdventureConstants.MOD_ID, TEXTURE_ROOT + "horus_eye_default.png");
    private static final Identifier TEXTURE_OTHER =
            new Identifier(NekoAdventureConstants.MOD_ID, TEXTURE_ROOT + "horus_eye_other.png");
    private static final Identifier TEXTURE_LASER =
            new Identifier(NekoAdventureConstants.MOD_ID, TEXTURE_ROOT + "horus_eye_laser.png");
    private static final Identifier TEXTURE_DIVINE_AUTHORITY =
            new Identifier(NekoAdventureConstants.MOD_ID, TEXTURE_ROOT + "horus_eye_divine_authority.png");

    public HorusEyeEntityRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new HorusEyeEntityModel(ctx.getPart(ModEntityModelLayers.HORUS_EYE)), 1.0F);
    }

    @Override
    public Identifier getTexture(HorusEyeEntity entity) {
        // 0.弹幕 1.激光 2.召唤 3.石柱 4.神权 5.旋转弹幕 6.压制弹幕 7.圣光
        return switch (entity.getActiveSkill()) {
            case 0, 2, 3, 5, 6 -> TEXTURE_OTHER;
            case 1, 7 -> TEXTURE_LASER;
            case 4 -> TEXTURE_DIVINE_AUTHORITY;
            default -> TEXTURE_DEFAULT;
        };
    }
}
