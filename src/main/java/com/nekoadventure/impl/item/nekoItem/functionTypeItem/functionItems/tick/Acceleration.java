package com.nekoadventure.impl.item.nekoItem.functionTypeItem.functionItems.tick;

import com.nekoadventure.impl.item.nekoItem.functionTypeItem.functionItems.AbstractNekoFunctionItem;
import net.minecraft.text.Text;

public class Acceleration extends AbstractNekoFunctionItem {

    public Acceleration(Settings settings) {
        super(settings);
        text=Text.of("尝试将攻击弹道修正为直线");
    }

    @Override
    public float getCalculateYaw(int t,int maxTime) {
        return 0;
    }
}
