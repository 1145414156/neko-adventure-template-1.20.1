package com.nekoadventure.impl.item.nekoItem.functionTypeItem.functionItems.tick;

import com.nekoadventure.impl.item.nekoItem.functionTypeItem.functionItems.AbstractNekoFunctionItem;
import net.minecraft.text.Text;

public class CloudBoots extends AbstractNekoFunctionItem {
    public CloudBoots(Settings settings) {
        super(settings);
        text= Text.of("允许玩家二段跳");
    }

}
