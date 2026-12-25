package com.nekoadventure.api.tool.entityApart.mssileRenderer;

import com.nekoadventure.api.entity.missile.AbstractMissileEntity;
import com.nekoadventure.api.tool.NekoAdventureConstants;
import net.minecraft.util.Identifier;

/**
 * 硫磺火光柱的逐帧材质：首节与末节各用一套材质，中段按帧序号循环。
 */
public final class BrimstoneBeamTextureRenderHandler {

    private BrimstoneBeamTextureRenderHandler() {
    }

    public static Identifier resolve(AbstractMissileEntity entity, int frame) {
        if (entity.getFlag() == 1) {
            return texture("brimstone_start" + frame);
        }
        if (entity.getFlag() == entity.getRange()) {
            return texture("brimstone_end" + frame);
        }
        return texture("brimstone" + frame);
    }

    private static Identifier texture(String name) {
        return new Identifier(NekoAdventureConstants.MOD_ID, "textures/entity/missile/" + name + ".png");
    }
}
