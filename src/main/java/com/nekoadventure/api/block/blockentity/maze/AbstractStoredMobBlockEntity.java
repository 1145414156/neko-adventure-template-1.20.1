package com.nekoadventure.api.block.blockentity.maze;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.InvalidIdentifierException;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 存怪方块的 BlockEntity 抽象基类。
 * 管理一组 {@link MobSpawnEntry}（按概率抽取一个条目，条目里是若干种怪物及其数量规则）。
 */
public abstract class AbstractStoredMobBlockEntity extends BlockEntity {

    private static final Logger LOGGER = LoggerFactory.getLogger(AbstractStoredMobBlockEntity.class);

    public static final int TOTAL_PROBABILITY = 100;

    // ==================== 公共数据结构 ====================

    /**
     * 数量表达式：普通整数（如 3）或按楼层结算的表达式（*、*+2、*-1、**2）。
     * 其中 * 表示方块所在楼层，表达式在生成怪物时结算，结果最低为 1。
     */
    public record MobCount(String expression) {
        public MobCount {
            expression = expression == null ? "1" : expression.trim();
        }

        public static MobCount literal(int value) {
            return new MobCount(Integer.toString(Math.max(1, value)));
        }

        public static MobCount parse(String raw) {
            String s = raw == null ? "" : raw.replace(" ", "");
            if (s.isEmpty()) throw new IllegalArgumentException("数量不能为空");
            if (!s.startsWith("*")) {
                int value;
                try {
                    value = Integer.parseInt(s);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("数量必须为整数或楼层表达式(*): " + s);
                }
                if (value < 1) throw new IllegalArgumentException("数量必须 >= 1");
                return new MobCount(Integer.toString(value));
            }
            if (s.length() == 1) return new MobCount("*");
            char op = s.charAt(1);
            if ("+-*/".indexOf(op) < 0)
                throw new IllegalArgumentException("楼层表达式格式应为 *、*+n、*-n、**n 或 */n");
            int value;
            try {
                value = Integer.parseInt(s.substring(2));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("楼层表达式缺少有效数字: " + s);
            }
            if (value < 0) throw new IllegalArgumentException("楼层表达式后的数字不能为负数");
            if (op == '/' && value == 0) throw new IllegalArgumentException("楼层表达式不能除以 0");
            return new MobCount("*" + op + value);
        }

        public boolean isLiteral() {
            return !expression.startsWith("*");
        }

        public int resolve(int floor) {
            if (isLiteral()) {
                try {
                    return Integer.parseInt(expression);
                } catch (NumberFormatException e) {
                    return 1;
                }
            }
            if (expression.length() == 1) return Math.max(1, floor);
            char op = expression.charAt(1);
            long value;
            try {
                value = Long.parseLong(expression.substring(2));
            } catch (NumberFormatException e) {
                return Math.max(1, floor);
            }
            long result = switch (op) {
                case '+' -> floor + value;
                case '-' -> floor - value;
                case '*' -> floor * value;
                case '/' -> value == 0 ? floor : floor / value;
                default -> floor;
            };
            return (int) Math.min(Integer.MAX_VALUE, Math.max(1L, result));
        }
    }

    public record MobData(MobCount min, MobCount max, NbtCompound nbt) {
        public MobData {
            min = min == null ? MobCount.literal(1) : min;
            max = max == null ? min : max;
            if (min.isLiteral() && max.isLiteral() && max.resolve(1) < min.resolve(1)) {
                max = min;
            }
            nbt = nbt == null ? null : nbt.copy();
        }

        public int randomCount(Random random, int floor) {
            int minCount = min.resolve(floor);
            int maxCount = Math.max(minCount, max.resolve(floor));
            int span = maxCount - minCount + 1;
            if (span <= 0) return minCount;
            return minCount + random.nextInt(span);
        }
    }

    public record MobSpawnEntry(Map<EntityType<?>, MobData> mobs, int probability) {
        public MobSpawnEntry {
            mobs = Map.copyOf(mobs);
        }
    }

    // ==================== 实例状态 ====================

    private final List<MobSpawnEntry> entries = new ArrayList<>();

    public AbstractStoredMobBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    // ==================== 公共 API ====================

    public void addEntry(Map<EntityType<?>, MobData> mobs, int probability) {
        if (mobs == null || mobs.isEmpty() || probability <= 0) return;
        for (MobData data : mobs.values()) {
            if (data == null) return;
        }
        if (getTotalProbability() + probability > TOTAL_PROBABILITY) return;
        entries.add(new MobSpawnEntry(mobs, probability));
        markDirty();
        syncToClient();
    }

    public void removeEntry(int index) {
        if (index < 0 || index >= entries.size()) return;
        entries.remove(index);
        markDirty();
        syncToClient();
    }

    public List<MobSpawnEntry> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    public int getTotalProbability() {
        int sum = 0;
        for (MobSpawnEntry entry : entries) sum += entry.probability();
        return sum;
    }

    // ==================== NBT ====================

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        NbtList entriesList = new NbtList();
        for (MobSpawnEntry entry : entries) {
            NbtCompound entryNbt = new NbtCompound();
            entryNbt.putInt("Probability", entry.probability());

            NbtList mobsList = new NbtList();
            for (Map.Entry<EntityType<?>, MobData> mob : entry.mobs().entrySet()) {
                Identifier id = Registries.ENTITY_TYPE.getId(mob.getKey());
                MobData data = mob.getValue();

                NbtCompound mobNbt = new NbtCompound();
                mobNbt.putString("Type", id.toString());
                mobNbt.putString("MinCount", data.min().expression());
                mobNbt.putString("MaxCount", data.max().expression());
                if (data.nbt() != null) {
                    mobNbt.put("Nbt", data.nbt().copy());
                }
                mobsList.add(mobNbt);
            }

            if (mobsList.isEmpty()) continue;
            entryNbt.put("Mobs", mobsList);
            entriesList.add(entryNbt);
        }
        nbt.put("Entries", entriesList);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        entries.clear();

        NbtList entriesList = nbt.getList("Entries", NbtCompound.COMPOUND_TYPE);
        int total = 0;

        for (int i = 0; i < entriesList.size(); i++) {
            NbtCompound entryNbt = entriesList.getCompound(i);
            int probability = entryNbt.getInt("Probability");
            if (probability <= 0) continue;

            NbtList mobsList = entryNbt.getList("Mobs", NbtCompound.COMPOUND_TYPE);
            Map<EntityType<?>, MobData> mobs = new LinkedHashMap<>();
            for (int j = 0; j < mobsList.size(); j++) {
                NbtCompound mobNbt = mobsList.getCompound(j);
                String typeStr = mobNbt.getString("Type");
                if (typeStr.isEmpty()) continue;

                Identifier id;
                try {
                    id = new Identifier(typeStr);
                } catch (InvalidIdentifierException e) {
                    LOGGER.warn("{} at {}: 无效实体ID '{}'", getClass().getSimpleName(), pos, typeStr);
                    continue;
                }
                EntityType<?> type = Registries.ENTITY_TYPE.get(id);

                MobCount minCount, maxCount;
                if (mobNbt.contains("MinCount", NbtElement.STRING_TYPE)) {
                    try {
                        minCount = MobCount.parse(mobNbt.getString("MinCount"));
                        maxCount = mobNbt.contains("MaxCount", NbtElement.STRING_TYPE)
                                ? MobCount.parse(mobNbt.getString("MaxCount")) : minCount;
                    } catch (IllegalArgumentException e) {
                        LOGGER.warn("{} at {}: 无效数量表达式: {}", getClass().getSimpleName(), pos, e.getMessage());
                        continue;
                    }
                } else {
                    int legacyMin = mobNbt.contains("MinCount") ? mobNbt.getInt("MinCount") : mobNbt.getInt("Count");
                    int legacyMax = mobNbt.contains("MaxCount") ? mobNbt.getInt("MaxCount") : legacyMin;
                    if (legacyMax < 1) continue;
                    minCount = MobCount.literal(legacyMin);
                    maxCount = MobCount.literal(legacyMax);
                }

                NbtCompound dataNbt = mobNbt.contains("Nbt", NbtCompound.COMPOUND_TYPE)
                        ? mobNbt.getCompound("Nbt").copy() : null;

                mobs.put(type, new MobData(minCount, maxCount, dataNbt));
            }

            if (mobs.isEmpty()) continue;
            if (total + probability > TOTAL_PROBABILITY) {
                LOGGER.warn("{} at {}: 概率总和超过100，截断于第{}项", getClass().getSimpleName(), pos, i);
                break;
            }
            total += probability;
            entries.add(new MobSpawnEntry(mobs, probability));
        }

        if (total != TOTAL_PROBABILITY && !entries.isEmpty()) {
            LOGGER.info("{} at {}: 当前总概率={}（未填满100）", getClass().getSimpleName(), pos, total);
        }
    }

    // ==================== 客户端同步 ====================

    @Override
    public NbtCompound toInitialChunkDataNbt() {
        NbtCompound nbt = new NbtCompound();
        writeNbt(nbt);
        return nbt;
    }

    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    private void syncToClient() {
        if (world instanceof ServerWorld serverWorld) {
            serverWorld.getChunkManager().markForUpdate(pos);
        }
    }
}