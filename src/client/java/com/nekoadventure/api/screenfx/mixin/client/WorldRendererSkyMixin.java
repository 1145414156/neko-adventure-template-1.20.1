package com.nekoadventure.api.screenfx.mixin.client;

import com.nekoadventure.api.screenfx.client.ClientSkyImageHandler;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//在天空渲染完成后叠加天空替换图片
@Mixin(WorldRenderer.class)
public class WorldRendererSkyMixin {
    @Inject(
            method = "renderSky(Lnet/minecraft/client/util/math/MatrixStack;Lorg/joml/Matrix4f;FLnet/minecraft/client/render/Camera;ZLjava/lang/Runnable;)V",
            at = @At("RETURN")
    )
    private void nekoRenderSkyImage(MatrixStack matrices, Matrix4f projectionMatrix, float tickDelta,
                                    Camera camera, boolean thickFog, Runnable fogCallback, CallbackInfo ci) {
        ClientSkyImageHandler.renderSkyOverlay(tickDelta);
    }
}
