package com.nekoadventure.api.screenfx.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.VertexSorter;
import com.nekoadventure.api.screenfx.ScreenEffects;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * 客户端天空贴图替换特效：将天空渲染逐渐切换为指定图片，结束后恢复原版天空。
 */
public class ClientSkyImageHandler {

    private static int totalTicks;
    private static int remainingTicks;
    private static int fadeInTicks;
    private static int fadeOutTicks;
    @Nullable
    private static Identifier skyImage;

    static void init() {
        ClientPlayNetworking.registerGlobalReceiver(ScreenEffects.SKY_IMAGE_CHANNEL,
                (client, handler, buf, responseSender) -> {
                    int ticks = buf.readInt();
                    Identifier image = buf.readIdentifier();
                    int fadeIn = buf.readInt();
                    int fadeOut = buf.readInt();
                    client.execute(() -> startSkyImage(ticks, image, fadeIn, fadeOut));
                });
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (remainingTicks > 0) {
                remainingTicks--;
            }
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> stopSkyImage());
    }

    /** 在本地开始天空贴图替换，新的调用直接覆盖旧的渲染（优先取新的渲染） */
    public static void startSkyImage(int ticks, @Nullable Identifier image, int fadeIn, int fadeOut) {
        totalTicks = Math.max(ticks, 0);
        remainingTicks = totalTicks;
        fadeInTicks = Math.max(fadeIn, 0);
        fadeOutTicks = Math.max(fadeOut, 0);
        skyImage = totalTicks > 0 ? image : null;
    }

    /** 立即停止天空贴图替换 */
    public static void stopSkyImage() {
        totalTicks = 0;
        remainingTicks = 0;
        fadeInTicks = 0;
        fadeOutTicks = 0;
        skyImage = null;
    }

    private static boolean isActive() {
        return remainingTicks > 0 && totalTicks > 0 && skyImage != null;
    }

    //计算当前图片叠加透明度：淡入阶段 0 -> 1，中间保持 1，最后淡出阶段 1 -> 0
    private static float getCurrentAlpha(float tickDelta) {
        float elapsed = (totalTicks - remainingTicks) + tickDelta;
        float remain = remainingTicks - tickDelta;
        float fadeInAlpha = fadeInTicks <= 0
                ? 1.0F
                : MathHelper.clamp(elapsed / fadeInTicks, 0.0F, 1.0F);
        float fadeOutAlpha = fadeOutTicks <= 0
                ? 1.0F
                : MathHelper.clamp(remain / fadeOutTicks, 0.0F, 1.0F);
        return Math.min(fadeInAlpha, fadeOutAlpha);
    }

    /** 由 WorldRenderer.renderSky 返回前的 Mixin 调用，在原版天空之上叠加图片 */
    public static void renderSkyOverlay(float tickDelta) {
        if (!isActive()) {
            return;
        }
        float alpha = getCurrentAlpha(tickDelta);
        if (alpha <= 0.0F) {
            return;
        }

        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0, skyImage);

        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(new Matrix4f(), VertexSorter.BY_Z);
        MatrixStack modelViewStack = RenderSystem.getModelViewStack();
        modelViewStack.push();
        modelViewStack.loadIdentity();
        RenderSystem.applyModelViewMatrix();

        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        Matrix4f identity = new Matrix4f();
        buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        buffer.vertex(identity, -1.0F, -1.0F, 0.0F)
                .texture(0.0F, 1.0F).color(1.0F, 1.0F, 1.0F, alpha).next();
        buffer.vertex(identity, 1.0F, -1.0F, 0.0F)
                .texture(1.0F, 1.0F).color(1.0F, 1.0F, 1.0F, alpha).next();
        buffer.vertex(identity, 1.0F, 1.0F, 0.0F)
                .texture(1.0F, 0.0F).color(1.0F, 1.0F, 1.0F, alpha).next();
        buffer.vertex(identity, -1.0F, 1.0F, 0.0F)
                .texture(0.0F, 0.0F).color(1.0F, 1.0F, 1.0F, alpha).next();
        BufferRenderer.drawWithGlobalProgram(buffer.end());

        modelViewStack.pop();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.restoreProjectionMatrix();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    }
}
