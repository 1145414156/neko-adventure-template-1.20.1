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
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class Boomerang extends AbstractNekoAttackItem {
    public Boomerang(Settings settings, double health, double strength, double speed, double attackSpeed, double attackRange, double attackMultiplier, double attackSpeedMultiplier) {
        super(settings, health, strength, speed, attackSpeed, attackRange, attackMultiplier, attackSpeedMultiplier);
    }

    @Override
    public void changeMainAttackType(PlayerEntity player, float yaw) {
        if (isUnFinishedCooldown(player)) {return;}
        double range = 2;
        double damage = 2;
        if (NekoPackageItemToolsManager.isCanUseNekoPackage(player)) {
            NekoPackageItem nekoPackage = (NekoPackageItem) NekoPackageItemToolsManager.getNekoPackage(player).getItem();
            range= nekoPackage.getAttackRange(player);
            damage=nekoPackage.getStrength(player);
        }
        MissileEntity missileEntity = getMissileEntity(player, player, range, damage);
        missileEntity.setYaw(yaw);
        player.getWorld().playSound(null, player.getBlockPos(), SoundEvents.BLOCK_DISPENSER_LAUNCH,
                SoundCategory.PLAYERS, 1.0F, 1.0F);
        player.getWorld().spawnEntity(missileEntity);
        double[] finalData = NekoPackageDataManager.getFinalData(player);
        double attackSpeed = finalData != null ? finalData[3] : 0;
        int cooldown = (int) (100 - (attackSpeed / NekoPackageDataManager.MAX_ATTACK_SPEED) * 100);
        cooldown = Math.max(10, Math.min(100, cooldown));
        player.getItemCooldownManager().set(NekoPackageItemToolsManager.getNekoPackage(player).getItem(), cooldown);
    }

    @Override
    public void changeOffAttackType(PlayerEntity player,AbstractMissileEntity missileEntity,float yaw) {
        if (canExecute(player, missileEntity, 10)){
            double range = 2;
            double damage = 2;
            if (NekoPackageItemToolsManager.isCanUseNekoPackage(player)) {
                NekoPackageItem nekoPackage = (NekoPackageItem) NekoPackageItemToolsManager.getNekoPackage(player).getItem();
                range = nekoPackage.getAttackRange(player);
                damage = nekoPackage.getStrength(player);
            }
            if (missileEntity !=null&& Objects.equals(missileEntity.getRealOwner(), player)) {
                LivingEntity target = AttackTargetSelector.findTargets(
                        player, player.getBoundingBox().expand(range * 4)
                ).stream().min(Comparator.comparingDouble(entity -> entity.distanceTo(missileEntity))).orElse(null);
                    if (target != null) {
                        Vec3d pos = missileEntity.getPos();
                        MissileEntity offMissile = getMissileEntity(player, missileEntity, range, damage);
                        Vec3d direction = target.getEyePos().subtract(pos).normalize();
                        yaw = (float) Math.toDegrees(Math.atan2(-direction.x, direction.z));
                        double pitch = Math.toDegrees(Math.atan2(-direction.y, Math.sqrt(direction.x * direction.x + direction.z * direction.z)));
                        offMissile.setPosition(pos);
                        offMissile.setYaw(yaw);
                        offMissile.setPitch((float) pitch);
                        missileEntity.getWorld().spawnEntity(offMissile);
                    }

            }
        }
    }

    private @NotNull MissileEntity getMissileEntity(PlayerEntity realOwner,Entity owner, double range, double damage) {
        AttackType bulletType = AttackTypes.BOOMERANG;
        MissileEntity missileEntity=new MissileEntity(ModEntities.MISSILE,
                owner.getWorld(),
                owner,
                bulletType,
                true,
                range,
                40,
                damage,
                realOwner);
        missileEntity.setMissileModelType(MissileModelType.BOOMERANG);
        missileEntity.setPos(owner.getX(), owner.getEyeY(), owner.getZ());
        missileEntity.setPitch(owner.getPitch());
        return missileEntity;
    }

    @Override
    public float getCalculateYaw(int t, int maxTime) {
        if (maxTime <= 0) {
            return 0f;
        }
        double ratio = (double) t / maxTime;
        if (ratio < 3.0 / 7.0) {
            return 0f;
        }
        double base = 30.0;
        double k1 = Math.min(Math.max(14.0 * (ratio - 3.0 / 7.0), 0.0), 1.0);
        double k2 = Math.min(Math.max(14.0 * (ratio - 0.5), 0.0), 1.0);
        return (float) (base + 60.0 * k1 + 90.0 * k2);
    }
    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        super.appendTooltip(stack, world, tooltip, context);
        Text moreText=Text.of("主攻击：发射一枚会回旋的可以穿透生物的\"力量\"伤害的弹幕");
        Text moreText1=Text.of("次攻击：发射的弹幕持续向距离最近的目标发射会回旋的\"力量\"伤害的弹幕");
        if (ShiftKeyHelper.isShiftDown()) {
            tooltip.add(moreText);
            tooltip.add(moreText1);
        }
    }
}
