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
import com.nekoadventure.api.entity.missile.attackType.AttackTargetSelector;
import com.nekoadventure.api.entity.missile.attackType.AttackType;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class Zenith extends AbstractNekoAttackItem {
    public Zenith(Settings settings, double health, double strength, double speed, double attackSpeed, double attackRange, double attackMultiplier, double attackSpeedMultiplier) {
        super(settings, health, strength, speed, attackSpeed, attackRange, attackMultiplier, attackSpeedMultiplier);
    }

    @Override
    public void changeMainAttackType(PlayerEntity player, float yaw) {
        if (isUnFinishedCooldown(player)) {return;}
        double range = 2;
        double damage = 2;
        if (NekoPackageItemToolsManager.isCanUseNekoPackage(player)) {
            NekoPackageItem nekoPackage = (NekoPackageItem) NekoPackageItemToolsManager.getNekoPackage(player).getItem();
            range=nekoPackage.getAttackRange(player);
            damage=nekoPackage.getStrength(player);
        }
        Vec3d look = getRotationVector(player.getPitch(),yaw);
        Vec3d horizontalLook = new Vec3d(look.x, 0, look.z).normalize();
        List<LivingEntity> entities=getEntitiesOnLine(player,player.getEyePos(),horizontalLook,range);
        if (!entities.isEmpty()){
           double distance=entities.size()>1? entities.get(player.getWorld().random.nextInt(entities.size()-1)).
                   distanceTo(player):entities.get(0).distanceTo(player)-0.1;
           range=Math.min(range,distance<=3?range:distance);
        }
        range=Math.min(15,range)+(!entities.isEmpty()?0.0F:player.getWorld().getRandom().nextInt(10)-4);
        MissileEntity missileEntity = getMissileEntity(player, range, damage,player);
        missileEntity.setYaw(yaw+(!entities.isEmpty()?0.0F:player.getWorld().random.nextInt(40)-19));
        missileEntity.setPitch(player.getPitch());
        player.getWorld().spawnEntity(missileEntity);

        if (NekoPackageItemToolsManager.isCanUseNekoPackage(player)) {
            NekoPackageItem nekoPackage = (NekoPackageItem) NekoPackageItemToolsManager.getNekoPackage(player).getItem();
            if(nekoPackage.isHaveNekoItem(NekoPackageItemToolsManager.getNekoPackage(player), ModItems.EXPOSED_WIRE)){
                specialAttackWithMore(player, range, damage,yaw);
            }
            ArrayList<AbstractNekoItem> attackItems=NekoPackageItem.getNekoItems(NekoPackageItemToolsManager.getNekoPackage(player),true,3);
            if (attackItems.get(attackItems.size()-2).equals(ModItems.ZENITH)) {
                specialAttackWithMore(player, range, damage,yaw);
            }
        }

        double[] finalData = NekoPackageDataManager.getFinalData(player);
        double attackSpeed = finalData != null ? finalData[3] : 0;
        int cooldown = (int) (60 - (attackSpeed / NekoPackageDataManager.MAX_ATTACK_SPEED) * 120);
        cooldown = Math.max(4, Math.min(60, cooldown));
        player.getItemCooldownManager().set(NekoPackageItemToolsManager.getNekoPackage(player).getItem(), cooldown);
    }

    private void specialAttackWithMore(PlayerEntity player, double range, double damage, float yaw) {
        for (int i=-1; i<=1; i+=2) {
            Vec3d look = player.getRotationVec(1.0F);
            Vec3d horizontalLook = new Vec3d(look.x, 0, look.z).normalize();
            List<LivingEntity> entities=getEntitiesOnLine(player,player.getEyePos(),horizontalLook,range);
            if (!entities.isEmpty()){
                double distance=entities.size()>1? entities.get(player.getWorld().random.nextInt(entities.size()-1)).
                        distanceTo(player):entities.get(0).distanceTo(player)-0.5;
                range=Math.min(range,distance);
            }
            range=Math.min(15,range)+(!entities.isEmpty()?0.0F:player.getWorld().getRandom().nextInt(10)-4);
            MissileEntity missileEntity = getMissileEntity(player, range, damage,player);
            missileEntity.setYaw(yaw+(!entities.isEmpty()?0.0F:player.getWorld().random.nextInt(40)-19+20*i)+30*i);
            missileEntity.setPitch(player.getPitch());
            player.getWorld().spawnEntity(missileEntity);
        }
    }

    @Override
    public void changeOffAttackType(PlayerEntity player,AbstractMissileEntity missile ,float yaw) {
        double range = 2;
        double damage = 2;
        if (NekoPackageItemToolsManager.isCanUseNekoPackage(player)) {
            NekoPackageItem nekoPackage = (NekoPackageItem) NekoPackageItemToolsManager.getNekoPackage(player).getItem();
            range=nekoPackage.getAttackRange(player);
            damage=nekoPackage.getStrength(player);
            double attackSpeed=-nekoPackage.getAttackSpeed(player)*5/8+20;
            ArrayList<AbstractNekoItem> attackItems=NekoPackageItem.getNekoItems(NekoPackageItemToolsManager.getNekoPackage(player),true,3);
            if (attackItems.get(attackItems.size()-1).equals(ModItems.MISSILE)) {
                if (missile.age > 62) {
                    if (canExecute(player, missile,(int) attackSpeed)) {
                        specialAttackWithMissile(player, missile, range, damage);
                    }
                }
                return;
            }

            if (attackItems.get(attackItems.size()-1).equals(ModItems.BRIMSTONE)) return;
            if (attackItems.get(attackItems.size()-1).equals(ModItems.ZENITH)) return;
        }
        if (canExecute(player, missile, 10)) {
            if (Objects.equals(missile.getRealOwner(), player)) {
                Vec3d look = missile.getRotationVec(1.0F);
                Vec3d horizontalLook = new Vec3d(look.x, 0, look.z).normalize();
                List<LivingEntity> entities=getEntitiesOnLine(missile,missile.getEyePos(),horizontalLook,range);
                if (!entities.isEmpty()){
                    double distance=entities.size()>1? entities.get(missile.getWorld().random.nextInt(entities.size()-1)).
                            distanceTo(missile):entities.get(0).distanceTo(missile)-0.1;
                    range=Math.min(range,distance);
                }
                range=Math.min(15,range)+(!entities.isEmpty()?0.0F:player.getWorld().getRandom().nextInt(10)-4);
                MissileEntity missileEntity = getMissileEntity(missile, range, damage,player);
                missileEntity.setYaw(missile.getYaw()+(!entities.isEmpty()?0.0F:player.getWorld().random.nextInt(40)-19));
                missileEntity.setPitch(0);
                player.getWorld().spawnEntity(missileEntity);
            }
        }
    }

    private void specialAttackWithMissile(PlayerEntity player, AbstractMissileEntity missile, double range, double damage) {
        for (int i=0;i<4;i++) {
            range=range/2;
            MissileEntity missileEntity = getMissileEntity(missile, range, damage,player);
            float directionYaw=i*90;
            missileEntity.setYaw(directionYaw);
            missileEntity.setPitch(0);
            Vec3d spawnPos = missileEntity.getPos()
                    .add(getRotationVector(0, directionYaw).multiply(1.5))
                    .add(0.0, 1.5, 0.0);
            missileEntity.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
            player.getWorld().spawnEntity(missileEntity);
        }
    }

    private @NotNull MissileEntity getMissileEntity(Entity owner, double range, double damage,Entity realOwner) {
        AttackType bulletType = AttackTypes.ZENITH;
        MissileEntity missileEntity = new MissileEntity(ModEntities.MISSILE,
                owner.getWorld(),
                owner,
                bulletType,
                true,
                range,
                15+owner.getWorld().getRandom().nextInt(10),
                damage,
                owner.getWorld().getRandom().nextInt(21),
                realOwner
        );
        missileEntity.setMissileModelType(MissileModelType.ZENITH);
        missileEntity.setPos(owner.getX(), owner.getEyeY()-0.3, owner.getZ());
        return missileEntity;
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        super.appendTooltip(stack, world, tooltip, context);
        Text moreText=Text.of("主攻击：朝前方发射一枚回形旋转的剑，剑会对接触到的生物造成一次\"力量/2\"伤害");
        Text moreText1=Text.of("次攻击：弹幕会朝面前发射一次主攻击对应的弹幕");
        if (ShiftKeyHelper.isShiftDown()) {
            tooltip.add(moreText);
            tooltip.add(moreText1);
        }
    }

    private List<LivingEntity> getEntitiesOnLine(Entity e,
                                                 Vec3d start,
                                                 Vec3d horizontalDir,
                                                 double maxDistance) {
        Vec3d startXZ = new Vec3d(start.x, 0, start.z);
        Vec3d dir = horizontalDir.normalize();
        Box searchBox = new Box(
                startXZ.x - maxDistance, start.y - 1, startXZ.z - maxDistance,
                startXZ.x + maxDistance, start.y + 2, startXZ.z + maxDistance
        );

        return AttackTargetSelector.findTargets(e, searchBox).stream().filter(entity -> {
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
