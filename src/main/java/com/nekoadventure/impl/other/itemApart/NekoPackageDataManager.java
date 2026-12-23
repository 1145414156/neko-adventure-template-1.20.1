package com.nekoadventure.impl.other.itemApart;

import net.minecraft.entity.player.PlayerEntity;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class NekoPackageDataManager {
    public static final double MAX_ATTACK_SPEED=24;
    public static final double MAX_ATTACK_RANGE=36;
    public static final double MAX_SPEED=24.0;
    private static final ConcurrentHashMap<UUID, PlayerNekoData> SERVER_DATA = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID, ConcurrentHashMap<UUID, Long>> ENTITY_RECORD = new ConcurrentHashMap<>();
    private static final AtomicLong SESSION_COUNTER = new AtomicLong();
    private static volatile double[] clientFinalData;
    private static volatile int clientLevel = 1;

    public static class PlayerNekoData {
        public boolean recycle = true;
        public double[] nekoData = new double[7];
        public double[] otherData = new double[7];
        // 每tick自动朝零衰减的临时数据（每tick靠近0.05，<=0.05时归零）
        public double[] tickData = new double[7];
        public double[] finalData = new double[7];
        // [0]=health, [1]=speed, [2]=strength，[3]=attackSpeed,
        // [4]=attackRange,[5]=attackMultiplier,[6]=attackSpeedMultiplier
        public int recycleTime = 0;
        public long lastDecayTick = -1;
        //玩家数据生命周期标识，每次重新创建 PlayerNekoData 都会不同，供道具同步自身nbt中依赖本次会话的状态
        public final long sessionId;

        public PlayerNekoData() {
            this.sessionId = SESSION_COUNTER.incrementAndGet();
        }
    }

    public static PlayerNekoData getOrCreate(PlayerEntity player) {
        return SERVER_DATA.computeIfAbsent(player.getUuid(), uuid -> new PlayerNekoData());
    }

    public static PlayerNekoData get(PlayerEntity player) {
        return SERVER_DATA.get(player.getUuid());
    }

    public static void remove(UUID playerUuid) {
        SERVER_DATA.remove(playerUuid);
        ENTITY_RECORD.remove(playerUuid);
    }

    // 记录一次实体处理，有效期内重复调用返回false；过期记录在写入时顺带清理
    public static boolean markEntityProcessed(PlayerEntity player, UUID entityUuid, int expireTicks) {
        ConcurrentHashMap<UUID, Long> records = ENTITY_RECORD.computeIfAbsent(player.getUuid(), uuid -> new ConcurrentHashMap<>());
        long now = player.getWorld().getTime();
        records.entrySet().removeIf(entry -> entry.getValue() <= now);
        if (records.containsKey(entityUuid)) {
            return true;
        }
        records.put(entityUuid, now + expireTicks);
        return false;
    }

    public static double[] getFinalData(PlayerEntity player) {
        if (player.getWorld().isClient) {
            return clientFinalData;
        }
        PlayerNekoData data = SERVER_DATA.get(player.getUuid());
        return data == null ? null : data.finalData;
    }

    public static void addOtherData(PlayerEntity player, double[] otherData1) {
        if (player.getWorld().isClient) {
            return;
        }
        PlayerNekoData data = getOrCreate(player);
        if (otherData1 == null || otherData1.length != data.otherData.length) {
            return;
        }
        for (int i = 0; i < data.otherData.length; i++) {
            data.otherData[i] += otherData1[i];
        }
        data.recycle = true;
    }
public static void addTickData(PlayerEntity player, double[] tickData1) {
        if (player.getWorld().isClient) {
            return;
        }
        PlayerNekoData data = getOrCreate(player);
        if (tickData1 == null || tickData1.length != data.tickData.length) {
            return;
        }
        for (int i = 0; i < data.tickData.length; i++) {
            data.tickData[i] += tickData1[i];
        }
        data.recycle = true;
    }
    public static void decayTickData(PlayerEntity player) {
        if (player.getWorld().isClient) {
            return;
        }
        PlayerNekoData data = getOrCreate(player);
        long now = player.getWorld().getTime();
        if (data.lastDecayTick == now) {
            return;
        }
        data.lastDecayTick = now;
        boolean changed = false;
        for (int i = 0; i < data.tickData.length; i++) {
            double value = data.tickData[i];
            if (value > 0.01) {
                data.tickData[i] = value - 0.01;
                changed = true;
            } else if (value < -0.01) {
                data.tickData[i] = value + 0.01;
                changed = true;
            } else if (value != 0) {
                data.tickData[i] = 0;
                changed = true;
            }
        }
        if (changed) {
            data.recycle = true;
        }
    }

    public static void reset(PlayerEntity player) {
        if (player.getWorld().isClient) {
            return;
        }
        PlayerNekoData data = getOrCreate(player);
        data.recycle = true;
        data.recycleTime = 0;
    }

    public static void setClientFinalData(double[] finalData) {
        clientFinalData = finalData;
    }

    public static void setClientLevel(int level) {
        clientLevel = level;
    }

    public static int getClientLevel() {
        return clientLevel;
    }
}
