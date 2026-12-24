package com.nekoadventure.impl.item.nekoItem.attackTypeItem.attackItems;

import com.nekoadventure.api.tool.ShiftKeyHelper;
import com.nekoadventure.api.tool.itemApart.NekoPackageItemToolsManager;
import com.nekoadventure.impl.entity.ModEntities;
import com.nekoadventure.impl.entity.missile.MissileEntity;
import com.nekoadventure.api.item.nekoItem.attacktypeItem.AbstractNekoAttackItem;
import com.nekoadventure.impl.item.other.NekoPackageItem;
import com.nekoadventure.impl.other.itemApart.NekoPackageDataManager;
import com.nekoadventure.impl.other.mobApart.AttackTypes;
import com.nekoadventure.api.entity.missile.AbstractMissileEntity;
import com.nekoadventure.api.entity.missile.MissileModelType;
import com.nekoadventure.api.entity.missile.attackType.AttackTargetSelector;
import com.nekoadventure.api.entity.missile.attackType.AttackType;
import com.nekoadventure.impl.particle.ModParticleTypes;
import com.nekoadventure.impl.sound.ModSoundEvents;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class Lance extends AbstractNekoAttackItem {
    public Lance(Settings settings, double health, double strength, double speed, double attackSpeed, double attackRange, double attackMultiplier, double attackSpeedMultiplier) {
        super(settings, health, strength, speed, attackSpeed, attackRange, attackMultiplier, attackSpeedMultiplier);
    }

    @Override
    public void changeMainAttackType(PlayerEntity player, float yaw) {
        if (isUnFinishedCooldown(player)) {return;}
        if (player.getWorld().isClient) return;
        double range = 4;
        double damage=1;
        if (NekoPackageItemToolsManager.isCanUseNekoPackage(player)) {
            NekoPackageItem nekoPackage = (NekoPackageItem) NekoPackageItemToolsManager.getNekoPackage(player).getItem();
            range = nekoPackage.getAttackRange(player);
            damage= nekoPackage.getStrength(player);
        }
        double attackDistance = Math.min(range / 2.0, 8.0);
        Vec3d look =getRotationVector(player.getPitch(),yaw);
        Vec3d horizontalLook = new Vec3d(look.x, 0, look.z).normalize();
        Vec3d startPos = player.getEyePos();
        List<LivingEntity> targets = getEntitiesOnLine(player, startPos, horizontalLook, attackDistance);
        if (!targets.isEmpty()) {
            for (LivingEntity target : targets) {
                MissileEntity attack=getMissileEntity(player,damage,player);
                attack.setPosition(target.getX(), target.getY(), target.getZ());
                player.getWorld().spawnEntity(attack);
            }
            player.getWorld().playSound(null, player.getBlockPos(), ModSoundEvents.LANCE_ATTACK,
                    SoundCategory.PLAYERS, 1.0F, 1.0F);
            double[] finalData = NekoPackageDataManager.getFinalData(player);
            double attackSpeed = finalData != null ? finalData[3] : 0;
            int cooldown = (int) (100 - (attackSpeed / NekoPackageDataManager.MAX_ATTACK_SPEED) * 100);
            cooldown = Math.max(10, Math.min(60, cooldown));
            player.getItemCooldownManager().set(NekoPackageItemToolsManager.getNekoPackage(player).getItem(), cooldown);
        }
    }

    private void spawnSweepParticlesAlongLine(World world, Vec3d start,
                                              Vec3d horizontalDir, double maxDistance) {
        if (!(world instanceof ServerWorld serverWorld)) {
            return;
        }
        Vec3d dir = horizontalDir.normalize();
        Vec3d origin = new Vec3d(start.x, start.y, start.z);
        double step = 0.5;
        int count = (int) (maxDistance / step);

        for (int i = 0; i <= count; i++) {
            double t = i * step;
            Vec3d pos = origin.add(dir.multiply(t));
            serverWorld.spawnParticles(
                    ModParticleTypes.LANCE_ATTACK,
                    pos.x, pos.y, pos.z,
                    1,
                    0, 0, 0,
                    0
            );
        }
    }

    private List<LivingEntity> getEntitiesOnLine(PlayerEntity player,
                                                 Vec3d start,
                                                 Vec3d horizontalDir,
                                                 double maxDistance) {
        spawnSweepParticlesAlongLine(player.getWorld(), start, horizontalDir, maxDistance);
        Vec3d startXZ = new Vec3d(start.x, 0, start.z);
        Vec3d dir = horizontalDir.normalize();
        Box searchBox = new Box(
                startXZ.x - maxDistance, start.y - 1, startXZ.z - maxDistance,
                startXZ.x + maxDistance, start.y + 2, startXZ.z + maxDistance
        );

        return AttackTargetSelector.findTargets(player, searchBox).stream().filter(entity -> {
            Vec3d entityPos = entity.getPos();
            Vec3d entityXZ = new Vec3d(entityPos.x, 0, entityPos.z);
            Vec3d relative = entityXZ.subtract(startXZ);
            double projection = relative.dotProduct(dir);
            if (projection < 0 || projection > maxDistance) {
                return false;
            }
            Vec3d closestPoint = startXZ.add(dir.multiply(projection));
            return entityXZ.distanceTo(closestPoint) <= 1.2;
        }).collect(Collectors.toList());
    }

    @Override
    public void changeOffAttackType(PlayerEntity player, AbstractMissileEntity missileEntity,float yaw) {
        if (canExecute(player, missileEntity, 10)) {
            World world = player.getWorld();
            double damage;
            if (NekoPackageItemToolsManager.isCanUseNekoPackage(player)) {
                NekoPackageItem nekoPackage = (NekoPackageItem) NekoPackageItemToolsManager.getNekoPackage(player).getItem();
                damage= nekoPackage.getStrength(player);
            } else {
                damage = 1;
            }
            Optional<LivingEntity> nearestTarget = AttackTargetSelector.findTargets(
                    missileEntity, missileEntity.getBoundingBox().expand(5)
            ).stream().min(Comparator.comparingDouble(entity -> entity.squaredDistanceTo(missileEntity)));

            nearestTarget.ifPresent(target -> {
                MissileEntity missile = getMissileEntity(missileEntity, damage,player);
                missile.setPosition(target.getEyePos());
                world.spawnEntity(missile);
                target.takeKnockback(0.5f,
                        missileEntity.getX() - target.getX(),
                        missileEntity.getZ() - target.getZ());
                player.getWorld().playSound(null, player.getBlockPos(), ModSoundEvents.LANCE_ATTACK,
                        SoundCategory.PLAYERS, 0.5F, 1.0F);
            });
        }
    }

    private @NotNull MissileEntity getMissileEntity(Entity owner, double damage,PlayerEntity realOwner) {
        AttackType brimstoneType = AttackTypes.HOMING;
        MissileEntity missile=new MissileEntity(ModEntities.MISSILE,
                owner.getWorld(),
                owner,
                brimstoneType,
                false,
                40,
                3,
                damage,
                realOwner);
        missile.setMissileModelType(MissileModelType.NULL);
        return missile;
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        super.appendTooltip(stack, world, tooltip, context);
        Text moreText=Text.of("主攻击：玩家朝自身视野方向的\"范围\"距离(最多8格)获取生物并造成一次\"力量\"伤害");
        Text moreText1=Text.of("次攻击：弹幕持续将周围5格范围内的生物造成\"力量\"的伤害并将该目标相对该弹幕位置击退(可触发特效)");
        if (ShiftKeyHelper.isShiftDown()) {
            tooltip.add(moreText);
            tooltip.add(moreText1);
        }
    }
    protected final Vec3d getRotationVector(float pitch, float yaw) {
        float f = pitch * (float) (Math.PI / 180.0);
        float g = -yaw * (float) (Math.PI / 180.0);
        float h = MathHelper.cos(g);
        float i = MathHelper.sin(g);
        float j = MathHelper.cos(f);
        float k = MathHelper.sin(f);
        return new Vec3d(i * j, -k, h * j);
    }
}
