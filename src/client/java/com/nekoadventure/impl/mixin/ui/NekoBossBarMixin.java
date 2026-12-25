package com.nekoadventure.impl.mixin.ui;

import com.nekoadventure.api.ui.AbstractCustomBossBar;
import com.nekoadventure.api.ui.CustomBossBarRegistry;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.BossBarHud;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BossBarHud.class)
public class NekoBossBarMixin {

    @Inject(method = "renderBossBar(Lnet/minecraft/client/gui/DrawContext;IILnet/minecraft/entity/boss/BossBar;)V",
            at = @At("HEAD"), cancellable = true)
    private void nekoRenderSpecialBossBar(DrawContext context, int x, int y, BossBar bossBar, CallbackInfo ci) {
        AbstractCustomBossBar custom = nekoFindCustomBossBar(bossBar.getName());
        if (custom == null) {
            return;
        }

        float percent = MathHelper.clamp(bossBar.getPercent(), 0.0F, 1.0F);
        int textureWidth = custom.getTextureWidth();
        int textureHeight = custom.getTextureHeight();
        int stripHeight = custom.getStripHeight();
        int barWidth = custom.getBarWidth();
        int barHeight = custom.getBarHeight();
        int barX = custom.getBarX(x);
        int barY = custom.getBarTopY();

        int filledTextureWidth = Math.round(percent * textureWidth);
        int filledBarWidth = Math.round(filledTextureWidth * ((float) barWidth / textureWidth));

        context.drawTexture(custom.getTexture(), barX, barY, barWidth, barHeight,
                0.0F, (float) custom.getTrackStripV(), textureWidth, stripHeight,
                textureWidth, textureHeight);

        if (filledBarWidth > 0) {
            context.drawTexture(custom.getTexture(), barX, barY, filledBarWidth, barHeight,
                    0.0F, (float) custom.getFillStripV(), filledTextureWidth, stripHeight,
                    textureWidth, textureHeight);
        }

        ci.cancel();
    }

    @Unique
    @Nullable
    private static AbstractCustomBossBar nekoFindCustomBossBar(Text name) {
        String nameString = name.getString();
        for (AbstractCustomBossBar bar : CustomBossBarRegistry.values()) {
            if (nameString.equals(Text.translatable(bar.getDisplayNameKey()).getString())) {
                return bar;
            }
        }
        return null;
    }
}