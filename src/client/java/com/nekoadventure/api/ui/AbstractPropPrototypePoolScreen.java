package com.nekoadventure.api.ui;


import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * 道具池预览界面基类。
 *
 * <p>子类继承并传入标题与道具列表即可获得完整的网格显示、滚动、悬停 tooltip、滚动条、
 * 键盘翻页（PgUp/PgDn/Home/End）能力，不需要再写任何渲染逻辑。
 *
 * <p>典型用法：
 * <pre>{@code
 * public class MyPoolScreen extends AbstractPropPrototypePoolScreen {
 *     public MyPoolScreen(List<Item> pool) {
 *         super(Text.literal("我的道具池（" + pool.size() + "）"), pool);
 *     }
 * }
 * }</pre>
 */
public abstract class AbstractPropPrototypePoolScreen extends Screen {

    private static final int ICON_SIZE = PoolPreviewComponent.ICON_SIZE;
    private static final int ICON_GAP = 4;
    private static final int LABEL_GAP = 2;
    private static final int ROW_STRIDE = ICON_SIZE + ICON_GAP;
    private static final int TOP_MARGIN = 8;
    private static final int BOTTOM_AREA = 34;
    private static final int SCROLLBAR_GAP = 4;
    private static final int SCROLLBAR_WIDTH = 2;

    private final List<ItemStack> items;
    private int gridX;
    private int gridY;
    private int gridWidth;
    private int viewportHeight;
    private int columnStride;
    private int totalRows;
    private int visibleRows;
    private int scrollRow;

    /**
     * @param title 屏幕标题，由子类提供
     * @param pool  要显示的道具列表
     */
    protected AbstractPropPrototypePoolScreen(Text title, List<Item> pool) {
        super(title);
        this.items = new ArrayList<>(pool.size());
        for (Item item : pool) {
            this.items.add(new ItemStack(item));
        }
    }

    /**
     * 便捷构造：自动生成标题「道具池（N）」。
     * 子类需要自定义文案时用另一个构造方法。
     */
    protected AbstractPropPrototypePoolScreen(List<Item> pool) {
        this(Text.literal("道具池（" + pool.size() + "）"), pool);
    }

    /**
     * 当前屏幕是否是任意 {@link AbstractPropPrototypePoolScreen} 实例。
     * 子类如果想判断"是否是自己的具体屏幕"，用 {@code instanceof} 自己的类。
     */
    public static boolean isShowing() {
        return MinecraftClient.getInstance().currentScreen instanceof AbstractPropPrototypePoolScreen;
    }

    @Override
    protected void init() {
        super.init();
        int iconsPerRow = PoolPreviewComponent.ICONS_PER_ROW;
        int numberWidth = textRenderer.getWidth(String.valueOf(items.size()));
        int cellWidth = ICON_SIZE + LABEL_GAP + numberWidth;
        int columns = Math.min(items.size(), iconsPerRow);
        totalRows = (items.size() + iconsPerRow - 1) / iconsPerRow;
        gridWidth = columns * cellWidth + Math.max(0, columns - 1) * ICON_GAP;
        columnStride = cellWidth + ICON_GAP;
        // 按可用高度决定能完整显示几行，超出部分通过滚动查看
        int maxVisibleRows = Math.max(1, (height - TOP_MARGIN - BOTTOM_AREA) / ROW_STRIDE);
        visibleRows = Math.min(totalRows, maxVisibleRows);
        viewportHeight = visibleRows * ICON_SIZE + Math.max(0, visibleRows - 1) * ICON_GAP;
        gridX = (width - gridWidth) / 2;
        int blockHeight = viewportHeight + 12 + 20;
        gridY = Math.max(TOP_MARGIN, (height - blockHeight) / 2);
        scrollRow = clampScrollRow(scrollRow);

        addDrawableChild(ButtonWidget.builder(Text.literal("关闭"), button -> close())
                .dimensions(width / 2 - 40, gridY + viewportHeight + 12, 80, 20)
                .build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);

        ItemStack hovered = null;
        if (viewportHeight > 0) {
            context.enableScissor(gridX, gridY, gridX + gridWidth, gridY + viewportHeight);
            int iconsPerRow = PoolPreviewComponent.ICONS_PER_ROW;
            int endRow = Math.min(totalRows, scrollRow + visibleRows);
            for (int row = scrollRow; row < endRow; row++) {
                int iconY = gridY + (row - scrollRow) * ROW_STRIDE;
                for (int column = 0; column < iconsPerRow; column++) {
                    int index = row * iconsPerRow + column;
                    if (index >= items.size()) {
                        break;
                    }
                    int iconX = gridX + column * columnStride;
                    context.drawItem(items.get(index), iconX, iconY);
                    context.drawText(textRenderer, String.valueOf(index + 1),
                            iconX + ICON_SIZE + LABEL_GAP,
                            iconY + (ICON_SIZE - textRenderer.fontHeight) / 2,
                            0xFFB0B0B0, true);
                    if (mouseX >= iconX && mouseX < iconX + columnStride - ICON_GAP
                            && mouseY >= iconY && mouseY < iconY + ICON_SIZE) {
                        hovered = items.get(index);
                    }
                }
            }
            context.disableScissor();
            renderScrollbar(context);
        }

        super.render(context, mouseX, mouseY, delta);
        if (hovered != null) {
            context.drawItemTooltip(textRenderer, hovered, mouseX, mouseY);
        }
    }

    private void renderScrollbar(DrawContext context) {
        int maxScroll = maxScrollRow();
        if (maxScroll <= 0) {
            return;
        }
        int x = Math.min(gridX + gridWidth + SCROLLBAR_GAP, width - SCROLLBAR_WIDTH - 2);
        context.fill(x, gridY, x + SCROLLBAR_WIDTH, gridY + viewportHeight, 0x40FFFFFF);
        int thumbHeight = Math.max(8, viewportHeight * visibleRows / totalRows);
        int thumbY = gridY + (viewportHeight - thumbHeight) * scrollRow / maxScroll;
        context.fill(x, thumbY, x + SCROLLBAR_WIDTH, thumbY + thumbHeight, 0xC0FFFFFF);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (maxScrollRow() > 0 && amount != 0) {
            scrollRow = clampScrollRow(scrollRow - (int) Math.signum(amount));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, amount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        int maxScroll = maxScrollRow();
        if (maxScroll > 0) {
            if (keyCode == GLFW.GLFW_KEY_PAGE_UP) {
                scrollRow = clampScrollRow(scrollRow - visibleRows);
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_PAGE_DOWN) {
                scrollRow = clampScrollRow(scrollRow + visibleRows);
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_HOME) {
                scrollRow = 0;
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_END) {
                scrollRow = maxScroll;
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private int maxScrollRow() {
        return Math.max(0, totalRows - visibleRows);
    }

    private int clampScrollRow(int row) {
        return Math.max(0, Math.min(maxScrollRow(), row));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}