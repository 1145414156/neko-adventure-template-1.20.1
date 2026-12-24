package com.nekoadventure.api.entity.missile.attackType;

import com.nekoadventure.api.entity.missile.AbstractMissileEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Box;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class AttackTargetSelector {

    private AttackTargetSelector() {
    }

    //构造与 realOwner 对应的伤害源
    @Nullable
    private static Entity resolveRealOwner(Entity owner) {
        return owner instanceof AbstractMissileEntity missile ? missile.getRealOwner() : owner;
    }

    //构造与 owner 对应的伤害源
    public static DamageSource damageSourceOf(Entity owner) {
        return buildDamageSource(owner, resolveRealOwner(owner));
    }

    private static DamageSource buildDamageSource(Entity owner, @Nullable Entity realOwner) {
        if (owner instanceof AbstractMissileEntity missile) {
            return realOwner instanceof LivingEntity living
                    ? missile.getDamageSources().mobProjectile(missile, living)
                    : missile.getDamageSources().mobProjectile(missile, null);
        }
        if (realOwner instanceof PlayerEntity player) {
            return player.getDamageSources().playerAttack(player);
        }
        if (realOwner instanceof LivingEntity living) {
            return living.getDamageSources().mobAttack(living);
        }
        return owner.getDamageSources().generic();
    }

    // 单个目标是否当前可被伤害（含受伤无敌判定）
    public static boolean canHurt(LivingEntity target, @Nullable Entity owner, DamageSource source) {
        return canHurt(target, owner, source, true);
    }

    private static boolean canHurt(LivingEntity target, @Nullable Entity owner, DamageSource source, boolean checkHurtResistance) {
        if (!target.isAlive() || !target.canTakeDamage() || target.isInvulnerableTo(source)) {
            return false;
        }
        if (checkHurtResistance && target.timeUntilRegen > 10) {
            return false;
        }
        return !(owner instanceof PlayerEntity attacker
                && target instanceof ServerPlayerEntity victim
                && !victim.shouldDamagePlayer(attacker));
    }

    // 在搜索盒内选出所有合法攻击目标，不因目标处于受伤无敌而忽略
    public static List<LivingEntity> findTargets(Entity owner, Box searchBox) {
        return findTargets(owner, searchBox, false);
    }

    // 在搜索盒内选出当前可命中的目标，过滤处于受伤无敌的实体，用于碰撞命中判定
    public static List<LivingEntity> findHittableTargets(Entity owner, Box searchBox) {
        return findTargets(owner, searchBox, true);
    }

    private static List<LivingEntity> findTargets(Entity owner, Box searchBox, boolean checkHurtResistance) {
        Entity realOwner = resolveRealOwner(owner);
        DamageSource source = buildDamageSource(owner, realOwner);
        boolean ownerIsHostile = realOwner instanceof HostileEntity;
        LivingEntity ownerTarget = ownerIsHostile ? ((HostileEntity) realOwner).getTarget() : null;
        return owner.getWorld().getEntitiesByClass(
                LivingEntity.class,
                searchBox,
                e -> e != owner && e != realOwner
                        && canHurt(e, realOwner, source, checkHurtResistance)
                        && (!ownerIsHostile || e == ownerTarget)
        );
    }
}
