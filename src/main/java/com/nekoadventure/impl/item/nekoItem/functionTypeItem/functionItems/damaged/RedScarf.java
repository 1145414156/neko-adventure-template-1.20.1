package com.nekoadventure.impl.item.nekoItem.functionTypeItem.functionItems.damaged;

import com.nekoadventure.api.tool.itemApart.NekoPackageItemToolsManager;
import com.nekoadventure.impl.entity.ModEntities;
import com.nekoadventure.impl.entity.missile.MissileEntity;
import com.nekoadventure.api.item.nekoItem.functionItem.AbstractNekoFunctionItem;
import com.nekoadventure.impl.item.other.NekoPackageItem;
import com.nekoadventure.impl.other.itemApart.NekoPackageDataManager;
import com.nekoadventure.impl.other.mobApart.AttackTypes;
import com.nekoadventure.api.entity.missile.MissileModelType;
import com.nekoadventure.api.entity.missile.attackType.AttackType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.List;

public class RedScarf extends AbstractNekoFunctionItem {
    private static final int DEATH_RECORD_TICKS = 100;

    public RedScarf(Settings settings) {
        super(settings);
        text= Text.of("当附近有生物死亡时，在其位置召唤一个弹幕，锁定最近的生物;同时当玩家受到伤害时，对造成伤害者造成一次\"力量\"/2的伤害");
    }

    @Override
    public boolean applyDamagedFunction(PlayerEntity player) {
        double damage = 2;
        if (NekoPackageItemToolsManager.isCanUseNekoPackage(player)) {
            NekoPackageItem nekoPackage = (NekoPackageItem) NekoPackageItemToolsManager.getNekoPackage(player).getItem();
            damage=nekoPackage.getStrength(player)/2;
        }
        LivingEntity attacker=player.getAttacker();
        if (attacker != null) {
            player.getWorld().playSound(null, player.getBlockPos(), SoundEvents.ENCHANT_THORNS_HIT, SoundCategory.PLAYERS, 1.0F, 1.0F);
            attacker.damage(player.getDamageSources().magic(), (float) damage);
        }
        return false;
    }

    @Override
    public void applyTickFunction(PlayerEntity player) {
        World world=player.getWorld();
        double range = 2;
        double damage = 2;
        if (NekoPackageItemToolsManager.isCanUseNekoPackage(player)) {
            NekoPackageItem nekoPackage = (NekoPackageItem) NekoPackageItemToolsManager.getNekoPackage(player).getItem();
            range= nekoPackage.getAttackRange(player);
            damage=nekoPackage.getStrength(player);
        }
        if (world.isClient){return;}
        List<LivingEntity> entities = world.getEntitiesByClass(
                LivingEntity.class,
                player.getBoundingBox().expand(range),
                LivingEntity::isDead
        );
        if (!entities.isEmpty()) {
            for (LivingEntity entity : entities) {
                if (NekoPackageDataManager.markEntityProcessed(player, entity.getUuid(), DEATH_RECORD_TICKS)) {
                    continue;
                }
                MissileEntity missile=getMissileEntity(player,range,damage);
                LivingEntity target=getNearestEntity(entity,range);
                if (target!=null) {
                    Vec3d direction = target.getEyePos().subtract(entity.getEyePos()).normalize();
                    double yaw = Math.toDegrees(Math.atan2(-direction.x, direction.z));
                    double pitch = Math.toDegrees(Math.atan2(-direction.y, Math.sqrt(direction.x * direction.x + direction.z * direction.z)));
                    missile.setYaw((float) yaw);
                    missile.setPitch((float) pitch);
                    missile.setPos(entity.getX(), entity.getEyeY(), entity.getZ());
                    world.spawnEntity(missile);
                }
            }
        }
    }
    private @NotNull MissileEntity getMissileEntity(PlayerEntity player, double range, double damage) {
        AttackType bulletType = AttackTypes.BULLET;
        MissileEntity missile= new MissileEntity(ModEntities.MISSILE,
                player.getWorld(),
                player,
                bulletType,
                false,
                range,
                60,
                damage);
        missile.setMissileModelType(MissileModelType.TEXTURE);
        return missile;
    }

    private LivingEntity getNearestEntity(LivingEntity entity, double range) {
        return entity.getWorld().getEntitiesByClass(
                LivingEntity.class,
                entity.getBoundingBox().expand(range+3),
                z -> z.isAlive()&&z instanceof LivingEntity && !(z instanceof ArmorStandEntity)&& !(z instanceof PlayerEntity)
        ).stream().min(Comparator.comparingDouble(entity::squaredDistanceTo)).orElse(null);
    }
}
