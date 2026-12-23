package com.nekoadventure.other.mobApart;

import com.nekoadventure.entity.missile.MissileEntity;

//让生物的弹幕拥有自定义效果的必须要继承的类
//抽象方法中写弹幕的自定义效果就行
public interface BulletEffectHandler {
    void applyBulletEffect(MissileEntity missile);
}
