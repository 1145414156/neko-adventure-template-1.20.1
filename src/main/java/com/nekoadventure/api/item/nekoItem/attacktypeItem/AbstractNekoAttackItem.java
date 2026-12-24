package com.nekoadventure.api.item.nekoItem.attacktypeItem;

import com.nekoadventure.api.entity.missile.AbstractMissileEntity;
import com.nekoadventure.api.tool.itemApart.NekoPackageItemToolsManager;
import com.nekoadventure.api.item.nekoItem.AbstractNekoItem;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

import java.util.Map;
import java.util.WeakHashMap;

//全部攻击类型道具的父类

public abstract class AbstractNekoAttackItem extends AbstractNekoItem {
    private final Map<Entity, Long> lastOffAttackTimes = new WeakHashMap<>();
    public AbstractNekoAttackItem(Settings settings, double health, double strength, double speed, double attackSpeed,
                                  double attackRange, double attackMultiplier, double attackSpeedMultiplier) {
        super(settings);
        this.health=health;
        this.attackRange=attackRange;
        this.attackSpeed=attackSpeed;
        this.strength=strength;
        this.speed=speed;
        this.attackSpeedMultiplier=attackSpeedMultiplier;
        this.attackMultiplier=attackMultiplier;
    }
/***
 * @param yaw 表示发射弹幕初始角度(默认为玩家角度)
 * */
    public void changeMainAttackType(PlayerEntity player,float yaw){

    }

    /***
     * @param yaw 表示次弹幕发射初始角度(默认为弹幕的角度)
     * */
    public void changeOffAttackType(PlayerEntity player, AbstractMissileEntity missileEntity, float yaw){

    }

    /*** 做次攻击触发间隔的必须要调用的方法
     * 在 changeOffAttackType(xxx)的需要实际使用的地方调用
     * @param tick 表示触发的间隔(例如0.5s触发一次就填写10)
     * */
    public boolean canExecute(PlayerEntity player, Entity missile, int tick) {
        long now = player.getWorld().getTime();
        Long last = lastOffAttackTimes.get(missile);
        if (last == null || now - last >= tick) {
            lastOffAttackTimes.put(missile, now);
            return true;
        }
        return false;
    }

    //在正常的主攻击的方法最前方必须要调用的方法
    protected boolean isUnFinishedCooldown(PlayerEntity player) {
        return isUnFinishedAttackCooldown(player)||isUnFinishedNekoPackageCooldown(player);
    }

    //在正常的主攻击的方法最前方必须要调用的方法(攻击是否完成冷却)
    protected boolean isUnFinishedAttackCooldown(PlayerEntity player) {
        return player.getAttackCooldownProgress(0.0f) !=1;
    }

    //在正常的主攻击的方法最前方必须要调用的方法(NekoPackage是否完成冷却)
    protected boolean isUnFinishedNekoPackageCooldown(PlayerEntity player) {
        return NekoPackageItemToolsManager.isUnFinishedNekoPackageCooldown(player);
    }
}
