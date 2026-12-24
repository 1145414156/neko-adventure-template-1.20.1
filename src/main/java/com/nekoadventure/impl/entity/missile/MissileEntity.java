package com.nekoadventure.impl.entity.missile;

import com.nekoadventure.api.entity.missile.AbstractMissileEntity;
import com.nekoadventure.api.entity.missile.attackType.AttackType;
import com.nekoadventure.impl.other.mobApart.AttackTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * 主模组默认弹幕实体，实现自 API 抽象基类 {@link AbstractMissileEntity}。
 * 所有弹幕基础逻辑均定义在 {@link AbstractMissileEntity} 中且为 final，本类只负责构造转发。
 */
public class MissileEntity extends AbstractMissileEntity {

    static {
        //确保内置攻击类型与主模组弹幕钩子已注册
        AttackTypes.ensureBuiltinRegistered();
        MissileHooksRegistrar.ensureRegistered();
    }

    // 攻击弹幕构造1
    public MissileEntity(EntityType<? extends AbstractMissileEntity> entityType, World world, Entity owner,
                         AttackType attackType, boolean isTreadable, double range, double time, double damage) {
        super(entityType, world, owner, attackType, isTreadable, range, time, damage);
    }

    public MissileEntity(EntityType<? extends AbstractMissileEntity> entityType, World world, Entity owner,
                         AttackType attackType, boolean isTreadable, double range, double time, double damage,
                         @Nullable Entity realOwner) {
        super(entityType, world, owner, attackType, isTreadable, range, time, damage, realOwner);
    }

    // 攻击弹幕构造2
    public MissileEntity(EntityType<? extends AbstractMissileEntity> entityType, World world, Entity owner,
                         AttackType attackType, boolean isTreadable, double range, double time, double damage, int flag) {
        super(entityType, world, owner, attackType, isTreadable, range, time, damage, flag);
    }

    public MissileEntity(EntityType<? extends AbstractMissileEntity> entityType, World world, Entity owner,
                         AttackType attackType, boolean isTreadable, double range, double time, double damage, int flag,
                         @Nullable Entity realOwner) {
        super(entityType, world, owner, attackType, isTreadable, range, time, damage, flag, realOwner);
    }

    public MissileEntity(EntityType<? extends AbstractMissileEntity> entityType, World world) {
        super(entityType, world);
    }
}
