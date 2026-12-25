package com.nekoadventure.impl.mixin.client;

import com.nekoadventure.api.tool.ShiftKeyHelper;
import com.nekoadventure.api.ui.PoolPreviewHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.tooltip.TooltipComponent;
import net.minecraft.client.gui.tooltip.TooltipPositioner;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * 在 tooltip 渲染时，若按住 Shift 且 hovered slot 是道具原型，追加道具池预览组件。
 * <p>所有"物品判断 + 组件构造"逻辑在 {@link PoolPreviewHelper}，本 Mixin 只负责
 * 从 Minecraft 客户端环境获取 hovered {@code ItemStack}。
 */
@Mixin(DrawContext.class)
public abstract class DrawContextMixin {

    @Unique
    private static int nekoTooltipDepth;

    @Inject(
            method = "drawTooltip(Lnet/minecraft/client/font/TextRenderer;Ljava/util/List;IILnet/minecraft/client/gui/tooltip/TooltipPositioner;)V",
            at = @At("HEAD")
    )
    private void nekoAppendPoolPreview(TextRenderer textRenderer, List<TooltipComponent> components,
                                       int x, int y, TooltipPositioner positioner, CallbackInfo ci) {
        nekoTooltipDepth++;
        if (nekoTooltipDepth != 1 || !ShiftKeyHelper.isShiftDown()) {
            return;
        }
        Screen screen = MinecraftClient.getInstance().currentScreen;
        if (!(screen instanceof HandledScreen<?> handledScreen)) {
            return;
        }
        Slot slot = ((HandledScreenAccessor) handledScreen).nekoGetFocusedSlot();
        if (slot == null) {
            return;
        }
        PoolPreviewHelper.tryAppend(components, slot.getStack());
    }

    @Inject(
            method = "drawTooltip(Lnet/minecraft/client/font/TextRenderer;Ljava/util/List;IILnet/minecraft/client/gui/tooltip/TooltipPositioner;)V",
            at = @At("TAIL")
    )
    private void neko$popTooltipDepth(CallbackInfo ci) {
        nekoTooltipDepth--;
    }
}