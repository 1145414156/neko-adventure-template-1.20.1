package com.nekoadventure.impl.item.nekoItem.attackTypeItem.attackItems;

import com.nekoadventure.api.entity.missile.AbstractMissileEntity;
import com.nekoadventure.api.tool.ShiftKeyHelper;
import com.nekoadventure.api.tool.itemApart.NekoPackageItemToolsManager;
import com.nekoadventure.impl.entity.missile.MissileEntity;
import com.nekoadventure.api.item.nekoItem.attacktypeItem.AbstractNekoAttackItem;
import com.nekoadventure.impl.item.other.NekoPackageItem;
import com.nekoadventure.impl.other.itemApart.NekoPackageDataManager;
import com.nekoadventure.impl.other.mobApart.AttackTypes;
import com.nekoadventure.impl.sound.ModSoundEvents;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class Parry extends AbstractNekoAttackItem {
    public Parry(Settings settings, double health, double strength, double speed, double attackSpeed, double attackRange, double attackMultiplier, double attackSpeedMultiplier) {
        super(settings, health, strength, speed, attackSpeed, attackRange, attackMultiplier, attackSpeedMultiplier);
    }

    @Override
    public void changeMainAttackType(PlayerEntity player, float yaw) {
        if (isUnFinishedCooldown(player)) {return;}
        if (player.getWorld().isClient) return;
        double damage = 1;
        double range = 1;
        if (NekoPackageItemToolsManager.isCanUseNekoPackage(player)) {
            NekoPackageItem nekoPackage = (NekoPackageItem) NekoPackageItemToolsManager.getNekoPackage(player).getItem();
            damage = nekoPackage.getStrength(player);
            range = nekoPackage.getAttackRange(player);
        }
        player.addStatusEffect(new StatusEffectInstance(new StatusEffectInstance(StatusEffects.RESISTANCE, 3, 20, true, true)));
        Box playerBox = player.getBoundingBox().expand(0.2);
        List<MissileEntity> contactedMissiles = player.getWorld().getEntitiesByClass(
                MissileEntity.class,
                playerBox.expand(0.3 + range * 0.1),
                missile -> !(missile.getRealOwner() instanceof PlayerEntity)
        );
        if (!contactedMissiles.isEmpty()) {
            for (MissileEntity missile : contactedMissiles) {
                missile.setOwner(player);
                missile.setRealOwner(player);
                missile.setDamage(Math.max(missile.getDamage(), damage));
                missile.setVelocity(missile.getVelocity().x * -1, missile.getVelocity().y * -1, missile.getVelocity().z * -1);
                missile.move(MovementType.SELF, missile.getVelocity());
                missile.setYaw(missile.getYaw() + 180);
                missile.setPitch(missile.getPitch() * -1);
                missile.resetAge();
            }
            player.getWorld().playSound(null, player.getBlockPos(), ModSoundEvents.PARRY_ATTACK,
                    SoundCategory.PLAYERS, 1.0F, 0.9F);
        }
        double[] finalData = NekoPackageDataManager.getFinalData(player);
        double attackSpeed = finalData != null ? finalData[3] : 0;
        int cooldown = (int) (100 - (attackSpeed / NekoPackageDataManager.MAX_ATTACK_SPEED) * 100);
        cooldown = Math.max(10, Math.min(100, cooldown));
        player.getItemCooldownManager().set(NekoPackageItemToolsManager.getNekoPackage(player).getItem(), cooldown);
    }

    @Override
    public void changeOffAttackType(PlayerEntity player, AbstractMissileEntity missile, float yaw) {
        if (player.getWorld().isClient) return;
        if (!canExecute(player, missile, 5)) {
        double damage = 1;
            if (NekoPackageItemToolsManager.isCanUseNekoPackage(player)) {
                NekoPackageItem nekoPackage = (NekoPackageItem) NekoPackageItemToolsManager.getNekoPackage(player).getItem();
                damage = nekoPackage.getStrength(player);
            }
        boolean isParried = false;
            List<MissileEntity> contactedMissiles = player.getWorld().getEntitiesByClass(
                    MissileEntity.class,
                    missile.getBoundingBox().expand(0.2),
                    missileEntity -> !(missile.getOwner() instanceof PlayerEntity)
                    &&missile.getAttackType()== AttackTypes.BULLET
            );
            for (MissileEntity missileEntity : contactedMissiles) {
                missileEntity.setOwner(missile);
                missile.setRealOwner(player);
                missileEntity.setDamage(Math.max(missileEntity.getDamage(), damage));
                missileEntity.setVelocity(missileEntity.getVelocity().x * -1, missileEntity.getVelocity().y * -1, missileEntity.getVelocity().z * -1);
                missileEntity.move(MovementType.SELF, missileEntity.getVelocity());
                missileEntity.setYaw(missileEntity.getYaw() + 180);
                missileEntity.setPitch(missileEntity.getPitch() * -1);
                missileEntity.resetAge();
                isParried = true;
            }
        if (isParried) {
            player.getWorld().playSound(null, player.getBlockPos(), ModSoundEvents.PARRY_ATTACK,
                    SoundCategory.PLAYERS, 1.0F, 0.9F);
        }
        };
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        super.appendTooltip(stack, world, tooltip, context);
        Text moreText=Text.of("主攻击：进入短暂无敌，如果接触到了弹幕则将该弹幕转换为自身发射的弹幕(伤害取自身与该弹幕原发射者间的最大值)");
        Text moreText1=Text.of("次攻击：如果子弹接触到了弹幕则将该弹幕转换为自身发射的弹幕(伤害取自身与该弹幕原发射者间的最大值)");

        if (ShiftKeyHelper.isShiftDown()) {
            tooltip.add(moreText);
            tooltip.add(moreText1);
        }
    }
}
