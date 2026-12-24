package com.nekoadventure.impl.item.nekoItem;

import com.nekoadventure.api.item.nekoItem.AbstractNekoItem;

public class NumItem extends AbstractNekoItem {
    public NumItem(Settings settings, double health, double strength, double speed, double attackSpeed,double attackRange,double attackMultiplier,double attackSpeedMultiplier) {
        super(settings.maxCount(1));
        this.health=health;
        this.strength=strength;
        this.speed=speed;
        this.attackSpeed=attackSpeed;
        this.attackRange=attackRange;
        this.attackMultiplier=attackMultiplier;
        this.attackSpeedMultiplier=attackSpeedMultiplier;
    }

}
