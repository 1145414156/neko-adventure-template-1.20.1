package com.nekoadventure.impl.item.nekoItem.functionTypeItem.functionItems;

import com.nekoadventure.impl.item.nekoItem.AbstractNekoItem;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;


//全部功能类型道具的父类，没有自定义属性(strength等)
//包括受伤触发道具和每tick触发道具
//他的注解是在构造函数中给text设置值来实现的
public class AbstractNekoFunctionItem extends AbstractNekoItem {

    public AbstractNekoFunctionItem(Settings settings) {
        super(settings);
    }
    public boolean applyDamagedFunction(PlayerEntity player){return false;}
    public void applyTickFunction(PlayerEntity player){}
    //带物品堆的重载，供需要读写自身nbt的道具使用
    public boolean applyDamagedFunction(PlayerEntity player, ItemStack stack){
        return applyDamagedFunction(player);
    }
    public void applyTickFunction(PlayerEntity player, ItemStack stack){
        applyTickFunction(player);
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        super.appendTooltip(stack, world, tooltip, context);
    }
}
