package com.nekoadventure.impl.item.nekoItem.functionTypeItem.functionItems.tick;

import com.nekoadventure.impl.item.nekoItem.functionTypeItem.functionItems.AbstractNekoFunctionItem;
import net.minecraft.text.Text;

public class Battery extends AbstractNekoFunctionItem {
    public Battery(Settings settings) {
        super(settings);
        text= Text.of("清理房间时，有1/2几率会使魂石额外获得一次充能");
    }
}
