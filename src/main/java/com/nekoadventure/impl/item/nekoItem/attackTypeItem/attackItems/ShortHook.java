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
import com.nekoadventure.impl.sound.ModSoundEvents;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ShortHook extends AbstractNekoAttackItem {
    public ShortHook(Settings settings, double health, double strength, double speed, double attackSpeed, double attackRange, double attackMultiplier, double attackSpeedMultiplier) {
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
        Vec3d look = player.getRotationVec(1.0F);
        Vec3d horizontalLook = new Vec3d(look.x, 0, look.z).normalize();
        Vec3d startPos = player.getPos();
        List<LivingEntity> targets = getEntitiesOnLine(player, startPos, horizontalLook, attackDistance);
        if (!targets.isEmpty()) {
            for (LivingEntity target : targets) {
                MissileEntity attack=getMissileEntity(player,damage,player);
                Vec3d pullDirection = player.getEyePos().subtract(target.getEyePos()).normalize();
                double pullStrength = 1.0;
                target.setVelocity(pullDirection.multiply(pullStrength));
                target.velocityModified = true;

                attack.setPosition(target.getEyePos().getX(), target.getEyePos().getY(), target.getEyePos().getZ());
                player.getWorld().spawnEntity(attack);
            }
            player.getWorld().playSound(null, player.getBlockPos(), ModSoundEvents.SHORT_HOOK_ATTACK,
                    SoundCategory.PLAYERS, 1.0F, 1.0F);
            double[] finalData = NekoPackageDataManager.getFinalData(player);
            double attackSpeed = finalData != null ? finalData[3] : 0;
            int cooldown = (int) (100 - (attackSpeed / NekoPackageDataManager.MAX_ATTACK_SPEED) * 100);
            cooldown = Math.max(10, Math.min(60, cooldown));
            player.getItemCooldownManager().set(NekoPackageItemToolsManager.getNekoPackage(player).getItem(), cooldown);
        }
    }

    private List<LivingEntity> getEntitiesOnLine(PlayerEntity player,
                                                 Vec3d start,
                                                 Vec3d horizontalDir,
                                                 double maxDistance) {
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
            return entityXZ.distanceTo(closestPoint) <= 0.7;
        }).collect(Collectors.toList());
    }

    @Override
    public void changeOffAttackType(PlayerEntity player, AbstractMissileEntity missileEntity ,float yaw) {
        if (canExecute(player, missileEntity, 5)) {
            World world = player.getWorld();
            double damage;
            if (NekoPackageItemToolsManager.isCanUseNekoPackage(player)) {
                NekoPackageItem nekoPackage = (NekoPackageItem) NekoPackageItemToolsManager.getNekoPackage(player).getItem();
                damage= nekoPackage.getStrength(player);
            } else {
                damage = 1;
            }

            Optional<LivingEntity> farthestTarget = AttackTargetSelector.findTargets(
                    missileEntity, missileEntity.getBoundingBox().expand(4)
            ).stream().max(Comparator.comparingDouble(entity -> entity.squaredDistanceTo(missileEntity)));

            farthestTarget.ifPresent(target -> {
                MissileEntity missile = getMissileEntity(missileEntity, damage,player);
                missile.setPosition(target.getEyePos());
                world.spawnEntity(missile);

                Vec3d pullDirection = missileEntity.getPos().subtract(target.getPos()).normalize();
                double pullStrength = 1.0;
                target.setVelocity(pullDirection.multiply(pullStrength));
                target.velocityModified = true;

                player.getWorld().playSound(null, player.getBlockPos(), ModSoundEvents.LANCE_ATTACK,
                        SoundCategory.PLAYERS, 0.5F, 1.0F);
            });
        }
    }

    private @NotNull MissileEntity getMissileEntity(Entity owner, double damage,PlayerEntity player) {
        AttackType attackTypes = AttackTypes.HOMING;
        MissileEntity missile= new MissileEntity(ModEntities.MISSILE,
                owner.getWorld(),
                owner,
                attackTypes,
                false,
                40,
                3,
                damage,
                player);
        missile.setMissileModelType(MissileModelType.NULL);
        return missile;
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        super.appendTooltip(stack, world, tooltip, context);
        Text moreText=Text.of("主攻击：对面前\"射程\"/2(最多8格)的生物造成一次\"力量\"的伤害并且拉向身前");
        Text moreText1=Text.of("次攻击：弹幕会持续对\"射程\"/2(最多4格)范围中最远的生物造成一次\"力量\"/2的伤害并将该生物拉向身前");
        if (ShiftKeyHelper.isShiftDown()) {
            tooltip.add(moreText);
            tooltip.add(moreText1);
        }
    }
}
