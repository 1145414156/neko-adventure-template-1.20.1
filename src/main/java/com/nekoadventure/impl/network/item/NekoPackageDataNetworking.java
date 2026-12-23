package com.nekoadventure.impl.network.item;

import com.nekoadventure.api.tool.NekoAdventureConstants;
import com.nekoadventure.impl.item.other.NekoPackageItem;
import com.nekoadventure.impl.other.itemApart.NekoPackageDataManager;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class NekoPackageDataNetworking {
    public static final Identifier DATA_CHANNEL = new Identifier(NekoAdventureConstants.MOD_ID, "neko_package_data");
    public static final Identifier RESET_CHANNEL = new Identifier(NekoAdventureConstants.MOD_ID, "neko_package_reset");
    public static final Identifier MAIN_ATTACK_CHANNEL = new Identifier(NekoAdventureConstants.MOD_ID, "neko_package_main_attack");
    //服务端限频，避免客户端异常或高频请求刷爆主攻击切换
    private static final long MAIN_ATTACK_COOLDOWN_MS = 150L;
    private static final Map<UUID, Long> LAST_MAIN_ATTACK_TIME = new ConcurrentHashMap<>();

    // 给单个玩家同步最终数据（附带当前迷宫楼层）
    public static void sendToPlayer(ServerPlayerEntity player, double[] finalData, int level) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeInt(finalData.length);
        for (double value : finalData) {
            buf.writeDouble(value);
        }
        buf.writeInt(level);
        ServerPlayNetworking.send(player, DATA_CHANNEL, buf);
    }
    public static void registerServerReceivers() {
        // 客户端请求重置纸盒数据
        ServerPlayNetworking.registerGlobalReceiver(RESET_CHANNEL,
                (server, player, handler, buf, responseSender) -> server.execute(() -> NekoPackageDataManager.reset(player)));
        // 客户端请求执行主攻击方式（服务端限频）
        ServerPlayNetworking.registerGlobalReceiver(MAIN_ATTACK_CHANNEL,
                (server, player, handler, buf, responseSender) -> server.execute(() -> {
                    long now = System.currentTimeMillis();
                    UUID playerId = player.getUuid();
                    Long last = LAST_MAIN_ATTACK_TIME.get(playerId);
                    if (last != null && now - last < MAIN_ATTACK_COOLDOWN_MS) {
                        return;
                    }
                    LAST_MAIN_ATTACK_TIME.put(playerId, now);
                    NekoPackageItem.tryApplyMainAttackType(player);
                }));
        // 玩家退出时清理其纸盒数据
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID playerId = handler.getPlayer().getUuid();
            NekoPackageDataManager.remove(playerId);
            LAST_MAIN_ATTACK_TIME.remove(playerId);
        });
    }
}
