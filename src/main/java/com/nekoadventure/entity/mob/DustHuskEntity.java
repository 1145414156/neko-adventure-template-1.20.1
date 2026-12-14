package com.nekoadventure.entity.mob;

import com.nekoadventure.entity.ModEntities;
import com.nekoadventure.entity.missile.MissileEntity;
import com.nekoadventure.other.mobApart.AttackTypes;
import com.nekoadventure.other.mobApart.MissileModelType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.AnimationState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
public class DustHuskEntity extends HostileEntity implements Monster {

    @Environment(EnvType.CLIENT)
    public final AnimationState attackAnimationState = new AnimationState();

    private static final TrackedData<Boolean> ATTACKING =
            DataTracker.registerData(DustHuskEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private static final int ATTACK_ANIM_DURATION = 20;

    private static final int SHOOT_INTERVAL = 80;

    private int shootCooldown = 0;
    private int attackAnimTicks = 0;

    public DustHuskEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
    }

    public static DefaultAttributeContainer.Builder createDustHuskAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0D)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 3.0D)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.23D)
                .add(EntityAttributes.GENERIC_ARMOR, 2.0D)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 35.0D);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new ShootMissileGoal());
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.add(3, new WanderAroundFarGoal(this, 1.0D));
        this.goalSelector.add(4, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.add(5, new LookAroundGoal(this));

        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(ATTACKING, false);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.shootCooldown > 0) {
            this.shootCooldown--;
        }

        if (this.getWorld().isClient) {
            if (this.dataTracker.get(ATTACKING)) {
                if (!attackAnimationState.isRunning()) {
                    attackAnimationState.start(this.age);
                }
            } else if (attackAnimationState.isRunning()) {
                attackAnimationState.stop();
            }
        } else {
            if (this.dataTracker.get(ATTACKING)) {
                this.attackAnimTicks++;
                if (this.attackAnimTicks > ATTACK_ANIM_DURATION) {
                    this.dataTracker.set(ATTACKING, false);
                    this.attackAnimTicks = 0;
                }
            }
        }
    }

    private void shootMissile(LivingEntity target) {
        if (this.getWorld().isClient) {
            return;
        }
        Vec3d pos = this.getEyePos();
        Vec3d direction = target.getEyePos().subtract(pos).normalize();
        this.playSound(SoundEvents.BLOCK_DISPENSER_LAUNCH, 1.0F, 1.0F);
        getMissileEntity((ServerWorld) this.getWorld(), pos, direction);
    }

    private void getMissileEntity(ServerWorld world, Vec3d pos, Vec3d direction) {
        MissileEntity missile = new MissileEntity(
                ModEntities.MISSILE,
                world,
                this,
                new AttackTypes(AttackTypes.AttackType.SINGULARITY),
                false,
                16.0,
                60,
                5.0);

        double yaw = Math.toDegrees(Math.atan2(-direction.x, direction.z));
        double pitch = Math.toDegrees(Math.atan2(
                -direction.y,
                Math.sqrt(direction.x * direction.x + direction.z * direction.z)));

        missile.setMissileModelType(MissileModelType.TORNADO);
        missile.setPosition(pos);
        missile.setYaw((float) yaw);
        missile.setPitch((float) pitch);
        world.spawnEntity(missile);
    }

    private class ShootMissileGoal extends Goal {
        private LivingEntity target;
        private int cooldown = 0;

        private static final double MIN_SHOOT_DISTANCE = 4.0;

        public ShootMissileGoal() {
        }

        @Override
        public boolean canStart() {
            LivingEntity livingEntity = DustHuskEntity.this.getTarget();
            if (livingEntity == null || !livingEntity.isAlive()) return false;
            if (!DustHuskEntity.this.canSee(livingEntity)) return false;
            if (shootCooldown > 0) return false;

            double distSq = DustHuskEntity.this.squaredDistanceTo(livingEntity);
            double followRange = DustHuskEntity.this.getAttributeValue(EntityAttributes.GENERIC_FOLLOW_RANGE);
            if (distSq > followRange * followRange) return false;
            if (distSq < MIN_SHOOT_DISTANCE * MIN_SHOOT_DISTANCE) return false;

            this.target = livingEntity;
            return true;
        }

        @Override
        public boolean shouldContinue() {
            if (this.target instanceof PlayerEntity player) {
                if (player.isCreative() || player.isSpectator()) return false;
            }
            if (this.target == null || !this.target.isAlive() || DustHuskEntity.this.isDead()) {
                return false;
            }
            double distSq = DustHuskEntity.this.squaredDistanceTo(this.target);
            if (distSq < MIN_SHOOT_DISTANCE * MIN_SHOOT_DISTANCE) {
                return false;
            }
            return DustHuskEntity.this.canSee(this.target);
        }

        @Override
        public void start() {
            this.cooldown = 0;
        }

        @Override
        public void tick() {
            if (this.target == null) return;
            DustHuskEntity.this.getLookControl().lookAt(this.target, 30.0F, 30.0F);

            if (this.cooldown > 0) {
                this.cooldown--;
                return;
            }

            if (DustHuskEntity.this.shootCooldown <= 0) {
                DustHuskEntity.this.shootMissile(this.target);
                DustHuskEntity.this.dataTracker.set(ATTACKING, true);
                DustHuskEntity.this.attackAnimTicks = 0;

                this.cooldown = SHOOT_INTERVAL;
                DustHuskEntity.this.shootCooldown = SHOOT_INTERVAL;
            }
        }

        @Override
        public void stop() {
            this.target = null;
            this.cooldown = 0;
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_ZOMBIE_VILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_ZOMBIE_VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_ZOMBIE_VILLAGER_DEATH;
    }
}
