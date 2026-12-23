package com.nekoadventure.impl.event;

import com.nekoadventure.impl.event.item.NekoPackageAttackEffectHandler;
import com.nekoadventure.impl.event.item.NekoPackageDamagedHandler;
import com.nekoadventure.impl.event.item.NekoPackageTickHandler;
import com.nekoadventure.impl.event.item.RestrictedInteractionHandler;
import com.nekoadventure.api.event.maze.MazeRemoveHandler;
import com.nekoadventure.impl.event.maze.PlayerFirstEnterMazeHandler;

public class ModEvents {
    public static void initialize(){
        MazeRemoveHandler.register();
        PlayerFirstEnterMazeHandler.INSTANCE.register();
        NekoPackageAttackEffectHandler.register();
        NekoPackageDamagedHandler.register();
        NekoPackageTickHandler.register();
        RestrictedInteractionHandler.register();
    }
}
