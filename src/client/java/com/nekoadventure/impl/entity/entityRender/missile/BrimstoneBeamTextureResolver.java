package com.nekoadventure.impl.entity.entityRender.missile;

import com.nekoadventure.api.tool.NekoAdventureConstants;
import com.nekoadventure.impl.entity.missile.MissileEntity;
import net.minecraft.util.Identifier;

/**
 * 硫磺火光柱的逐帧材质：首节与末节各用一套材质，中段按帧序号循环。
 */
public final class BrimstoneBeamTextureResolver {

    private BrimstoneBeamTextureResolver() {
    }

    public static Identifier resolve(MissileEntity entity, int frame) {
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
