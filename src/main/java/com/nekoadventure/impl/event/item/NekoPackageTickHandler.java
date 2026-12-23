package com.nekoadventure.impl.event.item;

import com.nekoadventure.impl.item.other.NekoPackageItem;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;

//在服务端世界tick结束时统一处理玩家身上的纸盒数据
public class NekoPackageTickHandler {
    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            for (ServerPlayerEntity player : world.getPlayers()) {
                NekoPackageItem.tickPlayer(player);
            }
        });
    }
}
