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
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class ExposedWire extends AbstractNekoAttackItem {
    final int MAX_CONNECT =8;
    public ExposedWire(Settings settings, double health, double strength, double speed, double attackSpeed, double attackRange, double attackMultiplier, double attackSpeedMultiplier) {
        super(settings, health, strength, speed, attackSpeed, attackRange, attackMultiplier, attackSpeedMultiplier);
    }

    @Override
    public void changeMainAttackType(PlayerEntity player, float yaw) {
        if (isUnFinishedCooldown(player)) {return;}
        World world = player.getWorld();
        double attackRange = 3;
        double strength = 1;
        if (NekoPackageItemToolsManager.isCanUseNekoPackage(player)) {
            NekoPackageItem nekoPackage = (NekoPackageItem) NekoPackageItemToolsManager.getNekoPackage(player).getItem();
            attackRange = nekoPackage.getAttackRange(player);
            strength = nekoPackage.getStrength(player);
        }
        List<LivingEntity> entities = entityChooseHandler(player,
                getEntitiesInRange(player, (int) attackRange), world, MAX_CONNECT);

        if (!entities.isEmpty()) {
            for (LivingEntity entity : entities) {
                Vec3d pos=new Vec3d(entity.getX(),entity.getEyeY(),entity.getZ());
                AttackType attack = AttackTypes.HOMING;
                MissileEntity missile=new MissileEntity(ModEntities.MISSILE,world,player,
                        attack,false,attackRange,5, strength);
                missile.setMissileModelType(MissileModelType.NULL);
                missile.setPosition(pos);
                world.spawnEntity(missile);

            }
            player.getWorld().playSound(null, player.getBlockPos(), ModSoundEvents.ELECTRICITY_RUN_THROUGH,
                    SoundCategory.PLAYERS, 1.0F, 1.0F);
        }
        double[] finalData = NekoPackageDataManager.getFinalData(player);
        double attackSpeed = finalData != null ? finalData[3] : 0;
        int cooldown = (int) (60 - (attackSpeed / NekoPackageDataManager.MAX_ATTACK_SPEED) * 60);
        cooldown = Math.max(4, Math.min(60, cooldown));
        player.getItemCooldownManager().set(NekoPackageItemToolsManager.getNekoPackage(player).getItem(), cooldown);
    }

    @Override
    public void changeOffAttackType(PlayerEntity player,AbstractMissileEntity missileEntity,float yaw) {
        if (canExecute(player, missileEntity, 10)){
            World world = player.getWorld();
            double attackRange = 3;
            if (NekoPackageItemToolsManager.isCanUseNekoPackage(player)) {
                NekoPackageItem nekoPackage = (NekoPackageItem) NekoPackageItemToolsManager.getNekoPackage(player).getItem();
                attackRange = nekoPackage.getAttackRange(player);
            }
            if (missileEntity != null && Objects.equals(missileEntity.getRealOwner(), player)) {
                List<LivingEntity> entities = getEntitiesInRange(missileEntity, attackRange <= 4 ? (int) attackRange : 4);
                List<LivingEntity> livingEntities = entities.stream()
                        .limit(8)
                        .collect(Collectors.toList());
                entityChooseHandler(missileEntity, livingEntities, world, MAX_CONNECT);
                applyDamageHandler(player, entities);
            }
        }
    }

    private List<LivingEntity> getEntitiesInRange(Entity center, int range) {
        return AttackTargetSelector.findTargets(center, center.getBoundingBox().expand(range));
    }


    private void applyDamageHandler(LivingEntity owner, List<LivingEntity> targets) {
        for (LivingEntity livingEntity : targets) {
            DamageSource damageSource=owner.getDamageSources().mobAttack(owner);
            livingEntity.damage(damageSource, (float) getPlayerStrength(owner)/2);
            owner.getWorld().playSound(null, owner.getBlockPos(), ModSoundEvents.ELECTRICITY_RUN_THROUGH,
                    SoundCategory.PLAYERS, 1.0F, 1.0F);
        }
    }

    private double getPlayerStrength(Entity owner) {
        Entity playerEntity = owner;
        if (owner instanceof MissileEntity missile) {
            playerEntity = missile.getOwner();
        }
        if (playerEntity instanceof PlayerEntity player
                && NekoPackageItemToolsManager.isCanUseNekoPackage(player)) {
            return ((NekoPackageItem) NekoPackageItemToolsManager.getNekoPackage(player).getItem()).getStrength(player);
        }
        return 1;
    }


    private List<LivingEntity> entityChooseHandler(Entity owner, List<LivingEntity> livingEntities, World world, int count) {
        if (!livingEntities.isEmpty()) {
            Vec3d pos = owner.getPos();
            livingEntities.sort(Comparator.comparingDouble(e ->
                    e.getPos().squaredDistanceTo(pos)));

            if (livingEntities.size() > count) {
                livingEntities.subList(count, livingEntities.size()).clear();
            }
            List<LivingEntity> chainOrder = new ArrayList<>(livingEntities);
            LivingEntity current = null;
            double nearestDistance = Double.MAX_VALUE;
            for (LivingEntity entity : chainOrder) {
                double distance = entity.getPos().squaredDistanceTo(pos);
                if (distance < nearestDistance) {
                    nearestDistance = distance;
                    current = entity;
                }
            }
            List<LivingEntity> chain = new ArrayList<>();
            chain.add(current);
            chainOrder.remove(current);
            while (!chainOrder.isEmpty()) {
                if (current != null) {
                    Vec3d lastPos = current.getPos();
                    nearestDistance = Double.MAX_VALUE;
                    LivingEntity next = null;
                    for (LivingEntity entity : chainOrder) {
                        double distance = entity.getPos().squaredDistanceTo(lastPos);
                        if (distance < nearestDistance) {
                            nearestDistance = distance;
                            next = entity;
                        }
                    }
                    chain.add(next);
                    chainOrder.remove(next);
                    current = next;
                }
            }
            if (chain.size() > count) {
                chain.subList(count, chain.size()).clear();
            }
            spawnLightingParticle(world, owner, chain.get(0));
            for (int i = 0; i < chain.size() - 1; i++) {
                spawnLightingParticle(world, chain.get(i), chain.get(i + 1));
            }
        return livingEntities;
        }
        return new ArrayList<>();
    }

    private void spawnLightingParticle(World world, Entity from, Entity to) {
        Vec3d start = from.getPos().add(0, from.getHeight() / 2, 0);
        Vec3d end = to.getPos().add(0, to.getHeight() / 2, 0);

        drawLine(world, start, end,
                ParticleTypes.ELECTRIC_SPARK, 15, 0.3, 0.1);
    }

    public static void drawLine(World world, Vec3d start, Vec3d end,
                                ParticleEffect particle, int points,
                                double speed, double offset) {
        Vec3d delta = end.subtract(start);

        for (int i = 0; i <= points; i++) {
            double progress = (double) i / points;

            double x = start.x + delta.x * progress;
            double y = start.y + delta.y * progress;
            double z = start.z + delta.z * progress;

            if (offset > 0) {
                x += (world.random.nextDouble() - 0.5) * offset;
                y += (world.random.nextDouble() - 0.5) * offset;
                z += (world.random.nextDouble() - 0.5) * offset;
            }

            spawnParticle(world, particle, x, y, z, speed);
        }
    }
    private static void spawnParticle(World world, ParticleEffect particle,
                                      double x, double y, double z, double speed) {
        if (world instanceof ServerWorld) {
            ((ServerWorld) world).spawnParticles(particle,
                    x, y, z, 1, 0, 0, 0, speed);
        }
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        super.appendTooltip(stack, world, tooltip, context);
        Text moreText=Text.of("主攻击：对射程范围内至多8名生物造成一次\"力量\"/2伤害");
        Text moreText1=Text.of("次攻击：让距离最远的弹幕对4格范围内至多8名生物造成一次\"力量\"/2伤害");
        if (ShiftKeyHelper.isShiftDown()) {
            tooltip.add(moreText);
            tooltip.add(moreText1);
        }
    }
}

