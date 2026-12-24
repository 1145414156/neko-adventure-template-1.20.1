package com.nekoadventure.impl.network.maze;

import com.nekoadventure.api.screenfx.ScreenBlackEffectPacket;
import com.nekoadventure.api.tool.mazeApart.PlayerBlackScreenState;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

//突然发现好像直接写一个失明效果就挺好的，如果说后续玩家有意见的话我就把这段改成自定义的效果啦（反正接口做好了）
public class ClientScreenEffectHandler {
    private static final int BLACK_SCREEN_AMPLIFIER = 255;
    private static final int BLACK_SCREEN_DURATION = 200;
    //剩余时长低于该阈值时续期，避免黑屏期间失明提前到期闪烁
    private static final int BLACK_SCREEN_REFRESH_THRESHOLD = 40;
    protected static boolean isScreenBlack = false;
    //记录黑屏前已有的失明效果，解除黑屏时恢复，避免误清玩家原有失明
    private static StatusEffectInstance savedBlindness;

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(ScreenBlackEffectPacket.SCREEN_BLACK_EFFECT_ID,
                (client, handler, buf, responseSender) -> {
                    boolean isBlack = buf.readBoolean();

                    client.execute(() -> {
                        if (client.player != null) {
                            PlayerBlackScreenState.setBlackScreen(client.player.getUuid(), isBlack);
                        }
                        if (isBlack) {
                            if (client.player != null && !client.player.isSpectator() && !client.player.isCreative()) {
                                applyBlackScreenBlindness(client.player);
                            }
                            isScreenBlack = true;
                        } else {
                            if (client.player != null) {
                                clearBlackScreenBlindness(client.player);
                            }
                            isScreenBlack = false;
                        }
                    });
                });
        //黑屏状态期间持续续期失明，避免 200 tick 后提前恢复视野
        ClientTickEvents.END_CLIENT_TICK.register(ClientScreenEffectHandler::keepBlackScreenBlindness);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            PlayerBlackScreenState.setBlackScreen(handler.getProfile().getId(), false);
            isScreenBlack = false;
            savedBlindness = null;
        });
    }

    private static void applyBlackScreenBlindness(ClientPlayerEntity player) {
        StatusEffectInstance current = player.getStatusEffect(StatusEffects.BLINDNESS);
        if (current != null && current.getAmplifier() != BLACK_SCREEN_AMPLIFIER) {
            savedBlindness = new StatusEffectInstance(
                    current.getEffectType(),
                    current.getDuration(),
                    current.getAmplifier(),
                    current.isAmbient(),
                    current.shouldShowParticles(),
                    current.shouldShowIcon());
        } else if (current == null) {
            savedBlindness = null;
        }
        player.addStatusEffect(new StatusEffectInstance(
                StatusEffects.BLINDNESS,
                BLACK_SCREEN_DURATION,
                BLACK_SCREEN_AMPLIFIER,
                false,
                false,
                false
        ));
    }

    private static void clearBlackScreenBlindness(ClientPlayerEntity player) {
        StatusEffectInstance current = player.getStatusEffect(StatusEffects.BLINDNESS);
        if (current != null && current.getAmplifier() == BLACK_SCREEN_AMPLIFIER) {
            player.removeStatusEffect(StatusEffects.BLINDNESS);
            if (savedBlindness != null) {
                player.addStatusEffect(savedBlindness);
            }
        }
        savedBlindness = null;
    }

    private static void keepBlackScreenBlindness(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null) {
            return;
        }
        if (!PlayerBlackScreenState.isBlackScreen(player.getUuid())) {
            return;
        }
        if (player.isSpectator() || player.isCreative()) {
            return;
        }
        StatusEffectInstance current = player.getStatusEffect(StatusEffects.BLINDNESS);
        if (current == null
                || current.getAmplifier() != BLACK_SCREEN_AMPLIFIER
                || current.getDuration() <= BLACK_SCREEN_REFRESH_THRESHOLD) {
            applyBlackScreenBlindness(player);
        }
    }
}
