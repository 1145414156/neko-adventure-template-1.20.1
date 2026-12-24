package com.nekoadventure.impl.item.nekoItem.attackTypeItem.attackItems;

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

    public SpiritSiphon(Settings settings, double health, double strength, double speed,
                        double attackSpeed, double attackRange, double attackMultiplier,
                        double attackSpeedMultiplier) {
        super(settings, health, strength, speed, attackSpeed, attackRange,
                attackMultiplier, attackSpeedMultiplier);
    }

    @Override
    public void changeMainAttackType(PlayerEntity player, float yaw) {
        if (isUnFinishedNekoPackageCooldown(player)) {return;}
        int range=0;
        double damage=0;
        if (NekoPackageItemToolsManager.isCanUseNekoPackage(player)) {
            NekoPackageItem nekoPackage = (NekoPackageItem) NekoPackageItemToolsManager.getNekoPackage(player).getItem();
            damage=nekoPackage.getStrength(player);
            range= (int) nekoPackage.getAttackRange(player);
        }
        LivingEntity target = this.getDeadEntity(player, range);
        if (target == null) {return;}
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
        player.addStatusEffect(new StatusEffectInstance(
                StatusEffects.HEALTH_BOOST, 200, 2, false, true, true));
        MissileEntity missile = new MissileEntity(ModEntities.MISSILE, world, player, AttackTypes.LAZY, false, range, 100, damage, player);
        missile.setPosition(deathPos.x, deathPos.y, deathPos.z);
        world.spawnEntity(missile);
        world.playSound(
                null, player.getBlockPos(),
                SoundEvents.BLOCK_DISPENSER_LAUNCH, SoundCategory.PLAYERS,
                1.0F, 1.0F);
        double[] finalData = NekoPackageDataManager.getFinalData(player);
        double attackSpeed = finalData != null ? finalData[3] : 0;
        int cooldown = (int) (240 - (attackSpeed / NekoPackageDataManager.MAX_ATTACK_SPEED) * 240);
        cooldown = Math.max(80, Math.min(240, cooldown));
        player.getItemCooldownManager().set(NekoPackageItemToolsManager.getNekoPackage(player).getItem(), cooldown);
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
        Text moreText=Text.of("主攻击：朝向已经死亡的生物攻击时，移除该生物并让自身获得生命提升与速度提升，并在该位置发射一枚朝向自身的弹幕");
        Text moreText1=Text.of("次攻击：弹幕会朝面前发射一次主攻击对应的弹幕");
        if (ShiftKeyHelper.isShiftDown()) {
            tooltip.add(moreText);
            tooltip.add(moreText1);
        }
    }
}