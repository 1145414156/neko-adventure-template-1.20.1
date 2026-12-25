package com.nekoadventure.impl.ui;


import com.nekoadventure.api.ui.AbstractPropPrototypePoolScreen;
import net.minecraft.item.Item;
import net.minecraft.text.Text;

import java.util.List;

/**
 * 道具原胚储存道具池的预览界面。
 * 逻辑全部由 {@link AbstractPropPrototypePoolScreen} 提供，这里只负责标题文案。
 */
public class PropPrototypePoolScreen extends AbstractPropPrototypePoolScreen {

    public PropPrototypePoolScreen(List<Item> pool) {
        super(Text.literal("道具原胚：储存的道具池（" + pool.size() + "）"), pool);
    }
}