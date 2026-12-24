package com.nekoadventure.impl.item.other;

import com.nekoadventure.api.tool.ShiftKeyHelper;
import com.nekoadventure.impl.client.ShowItemPoolKeyHelper;
import net.minecraft.text.Text;

import com.nekoadventure.api.item.other.AbstractProPrototypeItem;
public class PropPrototypeItem extends AbstractProPrototypeItem {

    public PropPrototypeItem(Settings settings) {
        super(settings);
    }

    @Override
    protected boolean isShiftDown() {
        return ShiftKeyHelper.isShiftDown();
    }

    @Override
    protected Text getShowPoolKeyName() {
        return ShowItemPoolKeyHelper.getKeyName();
    }
}