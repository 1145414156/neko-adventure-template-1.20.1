package com.nekoadventure.network.maze;

import com.nekoadventure.NekoAdventure;
import com.nekoadventure.block.blockentity.maze.StoredMobBlockEntity;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
public class StoredMobBlockNetworking {
    public static final Identifier OPEN_CHANNEL    = new Identifier(NekoAdventure.MOD_ID, "stored_mob_open");
    public static final Identifier SYNC_CHANNEL    = new Identifier(NekoAdventure.MOD_ID, "stored_mob_sync");
    public static final Identifier ADD_CHANNEL     = new Identifier(NekoAdventure.MOD_ID, "stored_mob_add");
    public static final Identifier REMOVE_CHANNEL  = new Identifier(NekoAdventure.MOD_ID, "stored_mob_remove");
    public static final Identifier CONFIRM_CHANNEL = new Identifier(NekoAdventure.MOD_ID, "stored_mob_confirm");

    public static void writeEntries(PacketByteBuf buf, List<StoredMobBlockEntity.MobSpawnEntry> entries) {
        buf.writeInt(entries.size());
        for (var entry : entries) {
            buf.writeInt(entry.probability());
            buf.writeInt(entry.mobs().size());
            for (var e : entry.mobs().entrySet()) {
                Identifier id = Registries.ENTITY_TYPE.getId(e.getKey());
                buf.writeString(id.toString());
                StoredMobBlockEntity.MobData data = e.getValue();
                buf.writeString(data.min().expression());
                buf.writeString(data.max().expression());
                boolean hasNbt = data.nbt() != null;
                buf.writeBoolean(hasNbt);
                if (hasNbt) buf.writeNbt(data.nbt());
            }
        }
    }

    public static List<StoredMobBlockEntity.MobSpawnEntry> readEntries(PacketByteBuf buf) {
        int count = buf.readInt();
        List<StoredMobBlockEntity.MobSpawnEntry> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            int prob = buf.readInt();
            int mobCount = buf.readInt();
            Map<EntityType<?>, StoredMobBlockEntity.MobData> mobs = new LinkedHashMap<>();
            for (int j = 0; j < mobCount; j++) {
                String idStr = buf.readString();
                String minExpr = buf.readString();
                String maxExpr = buf.readString();
                NbtCompound nbt = buf.readBoolean() ? buf.readNbt() : null;
                if (idStr.isEmpty()) continue;
                EntityType<?> type = Registries.ENTITY_TYPE.get(new Identifier(idStr));
                try {
                    mobs.put(type, new StoredMobBlockEntity.MobData(
                            StoredMobBlockEntity.MobCount.parse(minExpr),
                            StoredMobBlockEntity.MobCount.parse(maxExpr), nbt));
                } catch (IllegalArgumentException e) {
                    NekoAdventure.LOGGER.warn("StoredMobBlock sync: 忽略无效数量表达式 min='{}' max='{}': {}",
                            minExpr, maxExpr, e.getMessage());
                }
            }
            if (!mobs.isEmpty()) list.add(new StoredMobBlockEntity.MobSpawnEntry(mobs, prob));
        }
        return list;
    }

    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(ADD_CHANNEL, (server, player, handler, buf, sender) -> {
            BlockPos pos = buf.readBlockPos();
            int probability = buf.readInt();
            int size = buf.readInt();
            Map<EntityType<?>, StoredMobBlockEntity.MobData> mobs = new LinkedHashMap<>();
            for (int i = 0; i < size; i++) {
                Identifier id = new Identifier(buf.readString());
                String minExpr = buf.readString();
                String maxExpr = buf.readString();
                NbtCompound nbt = buf.readBoolean() ? buf.readNbt() : null;
                EntityType<?> type = Registries.ENTITY_TYPE.get(id);
                try {
                    mobs.put(type, new StoredMobBlockEntity.MobData(
                            StoredMobBlockEntity.MobCount.parse(minExpr),
                            StoredMobBlockEntity.MobCount.parse(maxExpr), nbt));
                } catch (IllegalArgumentException e) {
                    NekoAdventure.LOGGER.warn("StoredMobBlock add: 忽略无效数量表达式 min='{}' max='{}': {}",
                            minExpr, maxExpr, e.getMessage());
                }
            }
            server.execute(() -> {
                if (player.getWorld().getBlockEntity(pos) instanceof StoredMobBlockEntity be) {
                    be.addEntry(mobs, probability);
                    syncToPlayer(player, be);
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(REMOVE_CHANNEL, (server, player, handler, buf, sender) -> {
            BlockPos pos = buf.readBlockPos();
            int index = buf.readInt();
            server.execute(() -> {
                if (player.getWorld().getBlockEntity(pos) instanceof StoredMobBlockEntity be) {
                    be.removeEntry(index);
                    syncToPlayer(player, be);
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(CONFIRM_CHANNEL, (server, player, handler, buf, sender) -> {
            BlockPos pos = buf.readBlockPos();
            server.execute(() -> {
                if (player.getWorld().getBlockEntity(pos) instanceof StoredMobBlockEntity be) {
                    be.markDirty();
                }
            });
        });
    }

    private static void syncToPlayer(ServerPlayerEntity player, StoredMobBlockEntity be) {
        PacketByteBuf buf = PacketByteBufs.create();
        writeEntries(buf, be.getEntries());
        ServerPlayNetworking.send(player, SYNC_CHANNEL, buf);
    }
}