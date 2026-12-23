package com.nekoadventure.event;

import com.nekoadventure.event.itemApart.NekoPackageAttackEffectHandler;
import com.nekoadventure.event.itemApart.NekoPackageDamagedHandler;
import com.nekoadventure.event.itemApart.NekoPackageTickHandler;
import com.nekoadventure.event.itemApart.RestrictedInteractionHandler;
import com.nekoadventure.event.maze.MazeRemoveHandler;
import com.nekoadventure.event.maze.PlayerFirstEnterMazeHandler;

public class ModEvents {
    public static void initialize(){
        MazeRemoveHandler.register();
        PlayerFirstEnterMazeHandler.register();
        NekoPackageAttackEffectHandler.register();
        NekoPackageDamagedHandler.register();
        NekoPackageTickHandler.register();
        RestrictedInteractionHandler.register();
    }
}
