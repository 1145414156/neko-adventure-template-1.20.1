package com.nekoadventure.item.nekoItem.attackTypeItem;

import com.nekoadventure.item.nekoItem.AbstractNekoItem;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;


//全部特效类型道具的父类
public abstract class AbstractNekoSpecificItem extends AbstractNekoItem {
    public AbstractNekoSpecificItem(Settings settings, double health, double strength, double speed, double attackSpeed,
                                    double attackRange, double attackMultiplier, double attackSpeedMultiplier, boolean isSpecific) {
        super(settings);
        this.health=health;
        this.attackRange=attackRange;
        this.attackSpeed=attackSpeed;
        this.strength=strength;
        this.speed=speed;
        this.attackSpeedMultiplier=attackSpeedMultiplier;
        this.attackMultiplier=attackMultiplier;
    }
    //无物品堆上下文时默认不处理，纸盒内触发会走带物品堆的重载
    public void applySpecificItem(PlayerEntity player, LivingEntity target){}

    //带物品堆的重载，供需要读写自身nbt的道具使用
    public void applySpecificItem(PlayerEntity player, LivingEntity target, ItemStack stack){
        applySpecificItem(player, target);
    }

    //这个方法是为了让一些数据可以在tick中自行计算用的
    public void calculateOnTick(PlayerEntity player){}
    public void calculateOnTick(PlayerEntity player, ItemStack stack){
        calculateOnTick(player);
    }
}
