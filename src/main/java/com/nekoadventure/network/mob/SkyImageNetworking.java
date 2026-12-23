package com.nekoadventure.network.mob;

import com.nekoadventure.NekoAdventure;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public class SkyImageNetworking {
    public static final Identifier CHANNEL = new Identifier(NekoAdventure.MOD_ID, "sky_image");

    public static void sendToPlayer(ServerPlayerEntity player, int ticks, Identifier image,
                                    int fadeInTicks, int fadeOutTicks) {
        if (player == null || image == null) {
            return;
        }
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeInt(ticks);
        buf.writeIdentifier(image);
        buf.writeInt(fadeInTicks);
        buf.writeInt(fadeOutTicks);
        ServerPlayNetworking.send(player, CHANNEL, buf);
    }

    public static void sendToPlayer(ServerPlayerEntity player, int ticks, String imagePath,
                                    int fadeInTicks, int fadeOutTicks) {
        sendToPlayer(player, ticks, parseImagePath(imagePath), fadeInTicks, fadeOutTicks);
    }

    private static Identifier parseImagePath(String imagePath) {
        if (imagePath == null || imagePath.isEmpty()) {
            return null;
        }
        if (imagePath.indexOf(':') >= 0) {
            return Identifier.tryParse(imagePath);
        }
        return Identifier.tryParse(NekoAdventure.MOD_ID + ":" + imagePath);
    }
}
