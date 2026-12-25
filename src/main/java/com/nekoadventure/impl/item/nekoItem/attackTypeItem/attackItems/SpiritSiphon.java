package com.nekoadventure.impl.item.nekoItem.attackTypeItem.attackItems;

import com.nekoadventure.api.entity.missile.AbstractMissileEntity;
import com.nekoadventure.api.tool.ShiftKeyHelper;
import com.nekoadventure.api.tool.itemApart.NekoPackageItemToolsManager;
import com.nekoadventure.impl.entity.ModEntities;
import com.nekoadventure.impl.entity.missile.MissileEntity;
import com.nekoadventure.api.item.nekoItem.attacktypeItem.AbstractNekoAttackItem;
import com.nekoadventure.impl.item.other.NekoPackageItem;
import com.nekoadventure.impl.other.itemApart.NekoPackageDataManager;
import com.nekoadventure.impl.other.mobApart.AttackTypes;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;


public class SpiritSiphon extends AbstractNekoAttackItem {

    /** 次攻击触发间隔（tick） */
    private static final int OFF_ATTACK_INTERVAL = 5;
    /** 次攻击对周围生物的伤害半径 */
    private static final double OFF_ATTACK_DAMAGE_RADIUS = 4.0;
    /** 弹幕检测死亡生物的碰撞箱扩展 */
    private static final double DEAD_ENTITY_DETECT_RADIUS = 0.5;

    public SpiritSiphon(Settings settings, double health, double strength, double speed,
                        double attackSpeed, double attackRange, double attackMultiplier,
                        double attackSpeedMultiplier) {
        super(settings, health, strength, speed, attackSpeed, attackRange,
                attackMultiplier, attackSpeedMultiplier);
    }

    // ==================== 主攻击 ====================

    @Override
    public void changeMainAttackType(PlayerEntity player, float yaw) {
        if (isUnFinishedNekoPackageCooldown(player)) {
            return;
        }

        int range = 0;
        double damage = 0;
        if (NekoPackageItemToolsManager.isCanUseNekoPackage(player)) {
            NekoPackageItem nekoPackage =
                    (NekoPackageItem) NekoPackageItemToolsManager.getNekoPackage(player).getItem();
            damage = nekoPackage.getStrength(player);
            range = (int) nekoPackage.getAttackRange(player);
        }
        if (range <= 0) {
            return;
        }

        LivingEntity target = this.getDeadEntity(player, range);
        if (target == null) {
            return;
        }
        Vec3d deathPos = target.getPos();
        World world = player.getWorld();

        if (world instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(
                    ParticleTypes.SOUL,
                    deathPos.x, deathPos.y + 0.5, deathPos.z,
                    30, 0.4, 0.6, 0.4, 0.05);
            serverWorld.spawnParticles(
                    ParticleTypes.SOUL_FIRE_FLAME,
                    deathPos.x, deathPos.y + 0.5, deathPos.z,
                    15, 0.3, 0.5, 0.3, 0.02);
            serverWorld.playSound(
                    null, deathPos.x, deathPos.y, deathPos.z,
                    SoundEvents.PARTICLE_SOUL_ESCAPE, SoundCategory.PLAYERS,
                    1.5F, 0.8F + player.getRandom().nextFloat() * 0.4F);
        }

        target.remove(Entity.RemovalReason.DISCARDED);

        player.addStatusEffect(new StatusEffectInstance(
                StatusEffects.SPEED, 60, 1, false, true, true));
        player.heal(5);

        MissileEntity missile = new MissileEntity(ModEntities.MISSILE, world, player,
                AttackTypes.BULLET, false, range, 100, damage, player);
        missile.setPosition(deathPos.x, deathPos.y, deathPos.z);

        Vec3d dir = player.getEyePos().subtract(deathPos);
        if (dir.lengthSquared() > 1.0E-4) {
            Vec3d dirN = dir.normalize();
            float missileYaw = (float) Math.toDegrees(Math.atan2(-dirN.x, dirN.z));
            float missilePitch = (float) -Math.toDegrees(Math.asin(dirN.y));
            missile.setYaw(missileYaw);
            missile.setPitch(missilePitch);
        }
        world.spawnEntity(missile);

        world.playSound(
                null, player.getBlockPos(),
                SoundEvents.BLOCK_DISPENSER_LAUNCH, SoundCategory.PLAYERS,
                1.0F, 1.0F);

        double[] finalData = NekoPackageDataManager.getFinalData(player);
        double attackSpeed = finalData != null ? finalData[3] : 0;
        int cooldown = (int) (240 - (attackSpeed / NekoPackageDataManager.MAX_ATTACK_SPEED) * 240);
        cooldown = Math.max(80, Math.min(240, cooldown));
        player.getItemCooldownManager().set(
                NekoPackageItemToolsManager.getNekoPackage(player).getItem(), cooldown);
    }

    @Override
    public void changeOffAttackType(PlayerEntity player, AbstractMissileEntity missileEntity, float yaw) {
        if (!canExecute(player, missileEntity, OFF_ATTACK_INTERVAL)) {
            return;
        }
        World world = missileEntity.getWorld();
        if (!(world instanceof ServerWorld serverWorld)) {
            return;
        }
        Box deadSearchBox = missileEntity.getBoundingBox().expand(DEAD_ENTITY_DETECT_RADIUS);
        List<LivingEntity> deadEntities = world.getEntitiesByClass(
                LivingEntity.class,
                deadSearchBox,
                e -> !e.isAlive()
        );
        if (deadEntities.isEmpty()) {
            return;
        }

        Vec3d center = missileEntity.getPos();
        for (LivingEntity dead : deadEntities) {
            center = dead.getPos();
            dead.remove(Entity.RemovalReason.DISCARDED);
        }

        Box damageBox = new Box(
                center.x - OFF_ATTACK_DAMAGE_RADIUS,
                center.y - OFF_ATTACK_DAMAGE_RADIUS,
                center.z - OFF_ATTACK_DAMAGE_RADIUS,
                center.x + OFF_ATTACK_DAMAGE_RADIUS,
                center.y + OFF_ATTACK_DAMAGE_RADIUS,
                center.z + OFF_ATTACK_DAMAGE_RADIUS
        );
        double rawDamage = missileEntity.getDamage();
        if (rawDamage > 0) {
            DamageSource source =
                    missileEntity.getDamageSources().mobProjectile(missileEntity, player);
            List<LivingEntity> nearby = world.getEntitiesByClass(
                    LivingEntity.class,
                    damageBox,
                    e -> e.isAlive() && e != player
            );
            float damage = (float) rawDamage;
            for (LivingEntity victim : nearby) {
                victim.damage(source, damage);
            }
        }
        missileEntity.setDamage(rawDamage + 1);
        serverWorld.spawnParticles(
                ParticleTypes.SOUL,
                center.x, center.y + 0.5, center.z,
                20, 0.4, 0.6, 0.4, 0.05);
        serverWorld.playSound(
                null, center.x, center.y, center.z,
                SoundEvents.PARTICLE_SOUL_ESCAPE, SoundCategory.PLAYERS,
                1.0F, 1.0F);
    }

    @Nullable
    private LivingEntity getDeadEntity(PlayerEntity player, double range) {
        Vec3d eye = player.getEyePos();
        Vec3d look = player.getRotationVec(1.0F);
        Vec3d end = eye.add(look.multiply(range));
        Box searchBox = new Box(eye, end).expand(1.0);

        List<LivingEntity> candidates = player.getWorld().getEntitiesByClass(
                LivingEntity.class,
                searchBox,
                e -> !e.isAlive() && e != player);

        LivingEntity closest = null;
        double closestDist = range * range;

        for (LivingEntity candidate : candidates) {
            Box entityBox = candidate.getBoundingBox().expand(0.3);
            Optional<Vec3d> hit = entityBox.raycast(eye, end);
            if (hit.isPresent()) {
                double dist = eye.squaredDistanceTo(hit.get());
                if (dist < closestDist) {
                    closestDist = dist;
                    closest = candidate;
                }
            }
        }
        return closest;
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        super.appendTooltip(stack, world, tooltip, context);
        Text moreText = Text.of("主攻击：朝向已经死亡的生物攻击时，移除该生物并让自身获得生命提升与速度提升，并在该位置发射一枚朝向自身的弹幕");
        Text moreText1 = Text.of("次攻击：弹幕接触到死亡的生物时会移除该生物并对周围的其他生物造成一次伤害并使弹幕伤害+1");
        if (ShiftKeyHelper.isShiftDown()) {
            tooltip.add(moreText);
            tooltip.add(moreText1);
        }
    }
}
