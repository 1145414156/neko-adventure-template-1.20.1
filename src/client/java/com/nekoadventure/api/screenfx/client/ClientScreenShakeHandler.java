package com.nekoadventure.api.screenfx.client;

import com.nekoadventure.api.screenfx.ScreenEffects;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.util.math.random.Random;

/**
 * 客户端屏幕震动特效：在世界渲染开始前对模型视图矩阵做随机平移。
 */
public class ClientScreenShakeHandler {

    private static final Random RANDOM = Random.create();

    private static int remainingTicks;
    private static int totalTicks;
    private static float intensity;

    static void init() {
        ClientPlayNetworking.registerGlobalReceiver(ScreenEffects.SCREEN_SHAKE_CHANNEL,
                (client, handler, buf, responseSender) -> {
                    int ticks = buf.readInt();
                    float strength = buf.readFloat();
                    client.execute(() -> startShake(ticks, strength));
                });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (remainingTicks > 0) {
                remainingTicks--;
            }
        });
        WorldRenderEvents.START.register(context -> {
            float currentIntensity = getCurrentIntensity();
            if (currentIntensity <= 0) {
                return;
            }

            double offsetX = (RANDOM.nextDouble() - 0.5) * 2.0 * currentIntensity;
            double offsetY = (RANDOM.nextDouble() - 0.5) * 2.0 * currentIntensity;
            double offsetZ = (RANDOM.nextDouble() - 0.5) * 2.0 * currentIntensity;

            context.matrixStack().translate(offsetX, offsetY, offsetZ);
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> stopShake());
    }

    /** 在本地开始屏幕震动（新的调用会覆盖正在进行的震动） */
    public static void startShake(int ticks, float strength) {
        remainingTicks = Math.max(ticks, 0);
        totalTicks = remainingTicks;
        intensity = Math.max(strength, 0);
    }

    /** 立即停止屏幕震动 */
    public static void stopShake() {
        remainingTicks = 0;
        totalTicks = 0;
        intensity = 0.0F;
    }

    private static float getCurrentIntensity() {
        if (remainingTicks <= 0 || totalTicks <= 0) {
            return 0;
        }
        float progress = (float) remainingTicks / totalTicks;
        return intensity * progress;
    }
}
