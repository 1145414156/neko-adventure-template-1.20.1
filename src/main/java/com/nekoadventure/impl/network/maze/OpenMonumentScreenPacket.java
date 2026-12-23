package com.nekoadventure.impl.network.maze;

import com.nekoadventure.api.tool.NekoAdventureConstants;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public class OpenMonumentScreenPacket {
    public static final Identifier OPEN_CREDITS_SCREEN_ID = new Identifier(NekoAdventureConstants.MOD_ID, "open_credits_screen");

    public static void send(ServerPlayerEntity player) {
        ServerPlayNetworking.send(player, OPEN_CREDITS_SCREEN_ID, PacketByteBufs.create());
    }
}
