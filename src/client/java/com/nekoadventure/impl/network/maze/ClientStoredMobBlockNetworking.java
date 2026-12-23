package com.nekoadventure.impl.network.maze;

import com.nekoadventure.impl.block.blockentity.maze.StoredMobBlockEntity;
import com.nekoadventure.impl.ui.StoredMobBlockInputScreen;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EntityType;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;

import java.util.Map;
public class ClientStoredMobBlockNetworking {
    public static void init() {
        ClientPlayNetworking.registerGlobalReceiver(StoredMobBlockNetworking.OPEN_CHANNEL,
                (client, handler, buf, sender) -> {
                    BlockPos pos = buf.readBlockPos();
                    var entries = StoredMobBlockNetworking.readEntries(buf);
                    client.execute(() -> MinecraftClient.getInstance()
                            .setScreen(new StoredMobBlockInputScreen(pos, entries)));
                });

        ClientPlayNetworking.registerGlobalReceiver(StoredMobBlockNetworking.SYNC_CHANNEL,
                (client, handler, buf, sender) -> {
                    var entries = StoredMobBlockNetworking.readEntries(buf);
                    client.execute(() -> {
                        if (MinecraftClient.getInstance().currentScreen instanceof StoredMobBlockInputScreen screen) {
                            screen.updateEntries(entries);
                        }
                    });
                });
    }

    public static void sendAdd(BlockPos pos, Map<EntityType<?>, StoredMobBlockEntity.MobData> mobs, int probability) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBlockPos(pos);
        buf.writeInt(probability);
        buf.writeInt(mobs.size());
        for (var e : mobs.entrySet()) {
            buf.writeString(Registries.ENTITY_TYPE.getId(e.getKey()).toString());
            StoredMobBlockEntity.MobData data = e.getValue();
            buf.writeString(data.min().expression());
            buf.writeString(data.max().expression());
            boolean hasNbt = data.nbt() != null;
            buf.writeBoolean(hasNbt);
            if (hasNbt) buf.writeNbt(data.nbt());
        }
        ClientPlayNetworking.send(StoredMobBlockNetworking.ADD_CHANNEL, buf);
    }

    public static void sendRemove(BlockPos pos, int index) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBlockPos(pos);
        buf.writeInt(index);
        ClientPlayNetworking.send(StoredMobBlockNetworking.REMOVE_CHANNEL, buf);
    }

    public static void sendConfirm(BlockPos pos) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBlockPos(pos);
        ClientPlayNetworking.send(StoredMobBlockNetworking.CONFIRM_CHANNEL, buf);
    }
}