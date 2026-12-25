package com.nekoadventure.api.ui;


import com.nekoadventure.api.item.other.AbstractProPrototypeItem;
import net.minecraft.client.gui.tooltip.TooltipComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.List;

/**
 * 道具池预览的公共逻辑：判断 ItemStack 是否是道具原型、取出道具池、构造 Tooltip 组件。
 * <p>Mixin 侧只需要负责"拿到 hovered stack"，把 stack 传进来即可。
 */
public final class PoolPreviewHelper {

    private PoolPreviewHelper() {}

    /**
     * 如果 {@code stack} 是 {@link AbstractProPrototypeItem} 且道具池非空，
     * 就向 {@code components} 追加一个 {@link PoolPreviewComponent}。
     */
    public static void tryAppend(List<TooltipComponent> components, ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        if (!(stack.getItem() instanceof AbstractProPrototypeItem prop)) {
            return;
        }
        List<Item> pool = prop.getPoolItems(stack);
        if (pool.isEmpty()) {
            return;
        }
        components.add(new PoolPreviewComponent(pool));
    }
}