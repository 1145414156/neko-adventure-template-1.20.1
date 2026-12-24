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
import com.nekoadventure.api.entity.missile.attackType.AttackType;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class Joyeuse extends AbstractNekoAttackItem {
    public Joyeuse(Settings settings, double health, double strength, double speed, double attackSpeed, double attackRange, double attackMultiplier, double attackSpeedMultiplier) {
        super(settings, health, strength, speed, attackSpeed, attackRange, attackMultiplier, attackSpeedMultiplier);
    }

    @Override
    public void changeMainAttackType(PlayerEntity player, float yaw) {
        if (isUnFinishedCooldown(player)) {return;}
        double range = 1;
        double damage = 1;
        if (NekoPackageItemToolsManager.isCanUseNekoPackage(player)) {
            NekoPackageItem nekoPackage = (NekoPackageItem) NekoPackageItemToolsManager.getNekoPackage(player).getItem();
            range= nekoPackage.getAttackRange(player);
            damage=nekoPackage.getStrength(player);
        }
        AttackType bulletType = AttackTypes.JOYEUSE;

        Set<Integer> existingFlags = player.getWorld()
                .getEntitiesByClass(
                        MissileEntity.class,
                        player.getBoundingBox().expand(2.0),
                        e -> e.age <= e.getTime() / 2
                                && e.getOwner() != null
                                && e.getOwner().equals(player)
                )
                .stream()
                .map(MissileEntity::getFlag)
                .collect(Collectors.toSet());

        List<Integer> available = new ArrayList<>();
        for (int i = 0; i <= 5; i++) {
            if (!existingFlags.contains(i)) {
                available.add(i);
            }
        }
        int flag = available.isEmpty()
                ? -1
                : available.get(player.getWorld().random.nextInt(available.size()));

        if (flag>-1) {
            MissileEntity missileEntity = getMissileEntity(player, range, damage,bulletType,flag);
            missileEntity.setPos(player.getX(), player.getEyeY(), player.getZ());
            missileEntity.setYaw(yaw);
            missileEntity.setPitch(player.getPitch());
            player.getWorld().spawnEntity(missileEntity);
            double[] finalData = NekoPackageDataManager.getFinalData(player);
            double attackSpeed = finalData != null ? finalData[3] : 0;
            int cooldown = (int) (60 - (attackSpeed / NekoPackageDataManager.MAX_ATTACK_SPEED) * 60);
            cooldown = Math.max(4, Math.min(60, cooldown));
            player.getItemCooldownManager().set(NekoPackageItemToolsManager.getNekoPackage(player).getItem(), cooldown);
        }
    }

    @Override
    public void changeOffAttackType(PlayerEntity player,AbstractMissileEntity missile,float yaw) {
        if (canExecute(player, missile, 10)){
            double range = 1;
            double damage = 1;
            if (NekoPackageItemToolsManager.isCanUseNekoPackage(player)) {
                NekoPackageItem nekoPackage = (NekoPackageItem) NekoPackageItemToolsManager.getNekoPackage(player).getItem();
                range= nekoPackage.getAttackRange(player);
                damage=nekoPackage.getStrength(player);
            }
            if (missile!=null&& Objects.equals(missile.getRealOwner(), player)) {
                AttackType bulletType = AttackTypes.BULLET;
                    MissileEntity missileEntity = getMissileEntity(missile, range, damage,bulletType,player);
                    missileEntity.setPos(player.getX(), player.getEyeY(), player.getZ());
                    missileEntity.setYaw(yaw);
                    missileEntity.setPitch(player.getPitch());
                    player.getWorld().spawnEntity(missileEntity);
            }
        }
    }

    private @NotNull MissileEntity getMissileEntity(Entity owner, double range, double damage, AttackType attackTypes,PlayerEntity realOwner) {
        MissileEntity missileEntity=new MissileEntity(ModEntities.MISSILE,
                owner.getWorld(),
                owner,
                attackTypes,
                true,
                range,
                30,
                damage,
                realOwner);
        missileEntity.setMissileModelType(MissileModelType.JOYEUSE);
        return missileEntity;
    }

    private @NotNull MissileEntity getMissileEntity(Entity owner, double range, double damage, AttackType attackTypes, int flag) {
        MissileEntity missileEntity=new MissileEntity(ModEntities.MISSILE,
                owner.getWorld(),
                owner,
                attackTypes,
                true,
                range,
                120,
                damage,
                flag);
        missileEntity.setMissileModelType(MissileModelType.JOYEUSE);
        return missileEntity;
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        super.appendTooltip(stack, world, tooltip, context);
        Text moreText=Text.of("主攻击：生成一个会跟随玩家移动的弹幕，过一段时间后会自动朝向最近的生物发射，接触会造成\"力量\"伤害的弹幕");
        Text moreText1=Text.of("次攻击：当检测到周围有自身发射的弹幕时，在视野前持续生成不会被实体阻拦的\"力量\"伤害的弹幕");
        if (ShiftKeyHelper.isShiftDown()) {
            tooltip.add(moreText);
            tooltip.add(moreText1);
        }
    }

}
