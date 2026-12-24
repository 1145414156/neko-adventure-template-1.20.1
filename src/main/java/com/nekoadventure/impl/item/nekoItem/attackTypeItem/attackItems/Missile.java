package com.nekoadventure.impl.item.nekoItem.attackTypeItem.attackItems;

import com.nekoadventure.api.tool.ShiftKeyHelper;
import com.nekoadventure.api.tool.itemApart.NekoPackageItemToolsManager;
import com.nekoadventure.impl.entity.ModEntities;
import com.nekoadventure.impl.entity.missile.MissileEntity;
import com.nekoadventure.impl.item.ModItems;
import com.nekoadventure.api.item.nekoItem.AbstractNekoItem;
import com.nekoadventure.api.item.nekoItem.attacktypeItem.AbstractNekoAttackItem;
import com.nekoadventure.impl.item.other.NekoPackageItem;
import com.nekoadventure.impl.other.itemApart.NekoPackageDataManager;
import com.nekoadventure.impl.other.mobApart.AttackTypes;
import com.nekoadventure.api.entity.missile.AbstractMissileEntity;
import com.nekoadventure.api.entity.missile.MissileModelType;
import com.nekoadventure.api.entity.missile.attackType.AttackType;
import com.nekoadventure.impl.sound.ModSoundEvents;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Missile extends AbstractNekoAttackItem {
    public Missile(Settings settings, double health, double strength, double speed, double attackSpeed, double attackRange, double attackMultiplier, double attackSpeedMultiplier) {
        super(settings, health, strength, speed, attackSpeed, attackRange, attackMultiplier, attackSpeedMultiplier);
    }

    @Override
    public void changeMainAttackType(PlayerEntity player, float yaw) {
        if (isUnFinishedCooldown(player)) {return;}
        double damage=4;
        double attackRange = 3;
        if (NekoPackageItemToolsManager.isCanUseNekoPackage(player)) {
            NekoPackageItem nekoPackage = (NekoPackageItem) NekoPackageItemToolsManager.getNekoPackage(player).getItem();
            damage=nekoPackage.getStrength(player);
            attackRange = nekoPackage.getAttackRange(player);
        }
        MissileEntity missileEntity=getMissileEntity(player,attackRange,damage,player);
        missileEntity.setYaw(yaw);
        missileEntity.setPitch(-90);
        Vec3d look = player.getRotationVec(1.0F);
        Vec3d pos = player.getEyePos().subtract(look.multiply(1.0));
        missileEntity.setPosition(pos.x, player.getEyePos().y, pos.z);
        player.getWorld().playSound(null, player.getBlockPos(), SoundEvents.BLOCK_DISPENSER_LAUNCH,
                SoundCategory.PLAYERS, 1.0F, 1.0F);
        player.getWorld().playSound(null, player.getBlockPos(), ModSoundEvents.MISSILE_SHOOT,
                SoundCategory.PLAYERS, 1.0F, 1.0F);

        player.getWorld().spawnEntity(missileEntity);
        double[] finalData = NekoPackageDataManager.getFinalData(player);
        double attackSpeed = finalData != null ? finalData[3] : 0;
        int cooldown = (int) (240 - (attackSpeed / NekoPackageDataManager.MAX_ATTACK_SPEED) * 240);
        cooldown = Math.max(80, Math.min(240, cooldown));
        player.getItemCooldownManager().set(NekoPackageItemToolsManager.getNekoPackage(player).getItem(), cooldown);
    }

    @Override
    public void changeOffAttackType(PlayerEntity player, AbstractMissileEntity missileEntity, float yaw) {
        if (Objects.equals(missileEntity.getAttackType(), AttackTypes.MISSILE)) {
        return;
        }
        if (NekoPackageItemToolsManager.isCanUseNekoPackage(player)){
            ArrayList<AbstractNekoItem> attackItems=NekoPackageItem.getNekoItems(NekoPackageItemToolsManager.getNekoPackage(player),true,3);
            if (attackItems.get(attackItems.size()-1).equals(ModItems.SINGULARITY)) {
                if (missileEntity.age < missileEntity.getTime())return;
            }
        }

        boolean shouldExplode = missileEntity.entityCheckCollision();
        if (!shouldExplode) {
            return;
        }
        Vec3d pos = missileEntity.getEyePos();
        Entity realOwner = missileEntity.getRealOwner();
        player.getWorld().createExplosion(
                realOwner,
                pos.x, pos.y, pos.z,
                Math.min(4.0F,(float) missileEntity.getDamage()/50),
                World.ExplosionSourceType.NONE
        );
        missileEntity.age = missileEntity.getTime();
    }


    private @NotNull MissileEntity getMissileEntity(Entity owner, double range, double damage,PlayerEntity realOwner) {
        AttackType attackType = AttackTypes.MISSILE;
        MissileEntity missile= new MissileEntity(ModEntities.MISSILE,
                owner.getWorld(),
                owner,
                attackType,
                true,
                range,
                100,
                damage*2,
                realOwner
        );
        missile.setMissileModelType(MissileModelType.MISSILE);
        return  missile;
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        super.appendTooltip(stack, world, tooltip, context);
        Text moreText=Text.of("主攻击：弹幕随机锁定\"射程\"范围的一名生物,经过一段时间后落下并造成\"力量\"*2伤害");
        Text moreText1=Text.of("次攻击：弹幕接触到生物后会产生爆炸并消失(爆炸程度与\"力量\"呈正相关)");
        if (ShiftKeyHelper.isShiftDown()) {
            tooltip.add(moreText);
            tooltip.add(moreText1);
        }
    }
}
