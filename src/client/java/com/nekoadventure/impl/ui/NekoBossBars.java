package com.nekoadventure.impl.ui;

import com.nekoadventure.api.tool.NekoAdventureConstants;
import com.nekoadventure.api.ui.AbstractCustomBossBar;
import com.nekoadventure.api.ui.CustomBossBarRegistry;
import net.minecraft.util.Identifier;

public final class NekoBossBars {

    private NekoBossBars() {}

    public static void init() {
        registerBar("grand_knight", "grand_knight_boss_bar.png");
        registerBar("priest_skeleton", "priest_skeleton_boss_bar.png");
        registerBar("huge_slime", "huge_slime_boss_bar.png");
        registerBar("sand_worm", "sand_worm_boss_bar.png");
        registerBar("barbarian_king", "barbarian_king_boss_bar.png");
        registerBar("horus_eye", "horus_eye_boss_bar.png");
    }

    private static void registerBar(String bossPath, String textureFile) {
        CustomBossBarRegistry.register(new AbstractCustomBossBar(
                new Identifier(NekoAdventureConstants.MOD_ID, bossPath),
                new Identifier(NekoAdventureConstants.MOD_ID,
                        "textures/ui/boss_bar/" + textureFile)) {
        });
    }
}