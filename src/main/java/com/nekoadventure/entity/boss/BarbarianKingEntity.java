package com.nekoadventure.entity.boss;


import com.nekoadventure.effect.ModStatusEffects;
import com.nekoadventure.entity.ModEntities;
import com.nekoadventure.entity.missile.MissileEntity;
import com.nekoadventure.item.ModItems;
import com.nekoadventure.network.mob.FloorShakeNetworking;
import com.nekoadventure.network.mob.ScreenFlashNetworking;
import com.nekoadventure.network.mob.ScreenShakeNetworking;
import com.nekoadventure.network.mob.ScreenSwayNetworking;
import com.nekoadventure.other.itemApart.SpawnRandomSoulItems;
import com.nekoadventure.other.mobApart.AttackTypes;
import com.nekoadventure.other.mobApart.BulletEffectHandler;
import com.nekoadventure.other.mobApart.MissileModelType;
import com.nekoadventure.other.mobApart.attackType.AttackType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.HuskEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class BarbarianKingEntity extends HostileEntity implements Monster, BulletEffectHandler {

    @Environment(EnvType.CLIENT)
    public final AnimationState HIT_SKILL_ANI = new AnimationState();

    @Environment(EnvType.CLIENT)
    public final AnimationState SUMMON_SKILL_ANI = new AnimationState();

    @Environment(EnvType.CLIENT)
    public final AnimationState DASH_SKILL_ANI = new AnimationState();

    @Environment(EnvType.CLIENT)
    public final AnimationState JUMP_SKILL_ANI = new AnimationState();

    @Environment(EnvType.CLIENT)
    public final AnimationState SHAKE_SKILL_ANI = new AnimationState();

    @Environment(EnvType.CLIENT)
    public final AnimationState QUAKE_SKILL_ANI = new AnimationState();

    @Environment(EnvType.CLIENT)
    public final AnimationState ATTACK_SKILL_ANI = new AnimationState();
    // 0.打击 1.召唤 2.冲刺 3.跳跃 4.撼动 5.震动 6.肘击
    private static final int[] SKILL_DURATIONS = {55, 70, 120, 70, 80, 120, 20};

    @Environment(EnvType.CLIENT)
    public final AnimationState SPAWN_ANI = new AnimationState();
    private static final int SPAWN_DURATION = 60;
    private static final TrackedData<Integer> SPAWN_STATE =
            DataTracker.registerData(BarbarianKingEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private int playedSpawnState = 0;
    private boolean isSpawning = false;
    private int spawnTick = 0;
    private boolean spawnChecked = false;


    @Environment(EnvType.CLIENT)
    public int attackCount = 0;

    private static final TrackedData<Integer> ACTIVE_SKILL =
            DataTracker.registerData(BarbarianKingEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private int playedSkill = -1;
    private int skillTick = 0;
    private int skillStage = 0;
    private int skill = -999;

    private LivingEntity target;

    private Vec3d dashStartPos;
    private Vec3d direction;
    private Vec3d startPos;
    private boolean isDashing = false;


    private final ServerBossBar bossBar = new ServerBossBar(
            this.getDisplayName(), BossBar.Color.RED, BossBar.Style.PROGRESS);

    public BarbarianKingEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
        this.experiencePoints = 100;
    }

    public static DefaultAttributeContainer.Builder createBarbarianKingAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 450.0D)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3D)
                .add(EntityAttributes.GENERIC_ARMOR, 6.0D)
                .add(EntityAttributes.GENERIC_ARMOR_TOUGHNESS, 4.0D)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 10.0D)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48.0D)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.8D);
    }

    @Override
    protected void initGoals() {
        this.targetSelector.add(0, new RevengeGoal(this));
        this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, 10, false, false,
                livingEntity -> Math.abs(livingEntity.getY() - this.getY()) <= 16.0));
        this.goalSelector.add(1, new SwimGoal(this));
        this.goalSelector.add(2, new CustomMeleeAttackGoal(this, 1.0, false));
        this.goalSelector.add(3, new WanderAroundGoal(this, 0.8D));
    }
    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(ACTIVE_SKILL, -1);
        this.dataTracker.startTracking(SPAWN_STATE, 0);
    }

    @Override
    public EntityGroup getGroup() {
        return EntityGroup.ILLAGER;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();

        if (this.getWorld().isClient) {
            this.syncClientAnimations();
            return;
        }

        this.bossBar.setPercent(this.getHealth() / this.getMaxHealth());
        if (this.isDead()) {
            return;
        }

        List<? extends PlayerEntity> players = this.getWorld().getPlayers();
        if (!players.isEmpty()) {
            players.forEach(p -> p.addStatusEffect(
                    new StatusEffectInstance(ModStatusEffects.BOSS_FIGHT, 40, 0, false, false, true)));
        }

        this.applySpawning();
        this.checkSpawnOnSpawn();

        if (this.isSpawning) {
            this.setVelocity(0, this.getVelocity().y, 0);
            return;
        }

        if (this.skillStage != 0&&skill!=2) {
            this.setVelocity(0,this.getVelocity().y,0);
        }

        this.applySkill();
    }

    @Environment(EnvType.CLIENT)
    private void syncClientAnimations() {
        int spawnState = this.dataTracker.get(SPAWN_STATE);
        if (spawnState != this.playedSpawnState) {
            if (spawnState == 1) {
                SPAWN_ANI.start(this.age);
            } else {
                SPAWN_ANI.stop();
            }
            this.playedSpawnState = spawnState;
        }

        int activeSkill = this.dataTracker.get(ACTIVE_SKILL);
        if (activeSkill != this.playedSkill) {
            HIT_SKILL_ANI.stop();
            SUMMON_SKILL_ANI.stop();
            DASH_SKILL_ANI.stop();
            JUMP_SKILL_ANI.stop();
            SHAKE_SKILL_ANI.stop();
            QUAKE_SKILL_ANI.stop();
            ATTACK_SKILL_ANI.stop();

            if (activeSkill >= 0) {
                switch (activeSkill) {
                    case 0 -> HIT_SKILL_ANI.start(this.age);
                    case 1 -> SUMMON_SKILL_ANI.start(this.age);
                    case 2 -> DASH_SKILL_ANI.start(this.age);
                    case 3 -> JUMP_SKILL_ANI.start(this.age);
                    case 4 -> SHAKE_SKILL_ANI.start(this.age);
                    case 5 -> QUAKE_SKILL_ANI.start(this.age);
                    case 6 -> {
                        ATTACK_SKILL_ANI.start(this.age);
                        this.attackCount++;
                    }
                }
            }
            this.playedSkill = activeSkill;
        }
    }

    private void checkSpawnOnSpawn() {
        if (this.spawnChecked) {
            return;
        }
        this.spawnChecked = true;
        this.startSpawning();
    }

    private void startSpawning() {
        this.isSpawning = true;
        this.spawnTick = SPAWN_DURATION;
        this.setAiDisabled(true);
        this.dataTracker.set(SPAWN_STATE, 1);
    }

    private void applySpawning() {
        if (!this.isSpawning) {
            return;
        }
        if (this.spawnTick > 0) {
            this.spawnTick--;
            this.spawnAnimationTick();
        } else {
            this.isSpawning = false;
            this.setAiDisabled(false);
            this.dataTracker.set(SPAWN_STATE, 0);
        }
    }

    private void spawnAnimationTick() {
        int time = SPAWN_DURATION - this.spawnTick;
        this.setVelocity(0, 0, 0);
        this.getNavigation().stop();
        if (time == 10) {
            this.playSound(SoundEvents.ENTITY_GENERIC_BIG_FALL, 1.5F, 0.8F);
            this.spawnLandingParticles(60);
            this.sendScreenShake(5, 0.4F);
        }
        if (time == 25) {
            this.playSound(SoundEvents.ENTITY_RAVAGER_ROAR, 4.0F, 0.7F);
            this.spawnLandingParticles(30);
            this.sendScreenShake(20, 0.2F);
        }
    }

    private void spawnLandingParticles(int count) {
        if (!(this.getWorld() instanceof ServerWorld serverWorld)) {
            return;
        }
        double radius = Math.max(this.getWidth(), 1.0);
        serverWorld.spawnParticles(
                new BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.SAND.getDefaultState()),
                this.getX(), this.getY() + 0.2, this.getZ(),
                count, radius, 0.2, radius, 0.15);
    }

    private void sendScreenShake(int ticks, float strength) {
        this.sendScreenShake(32.0, ticks, strength);
    }

    private void sendScreenShake(double radius, int ticks, float strength) {
        List<PlayerEntity> playerEntities = this.getWorld().getEntitiesByClass(
                PlayerEntity.class,
                this.getBoundingBox().expand(radius),
                e -> true
        );
        for (PlayerEntity playerEntity : playerEntities) {
            if (playerEntity instanceof ServerPlayerEntity) {
                ScreenShakeNetworking.sendToPlayer((ServerPlayerEntity) playerEntity, ticks, strength);
            }
        }
    }

    @Override
    public void applyBulletEffect(MissileEntity bullet){
        if (bullet.getFlag()==1){
            bullet.setPitch(bullet.getPitch()+ (float) 135 /bullet.getTime());
            if (bullet.getOwner()==this&&(bullet.entityCheckCollision()||bullet.blockCheckCollision())){
                List<PlayerEntity> playerEntities = this.getWorld().getEntitiesByClass(
                        PlayerEntity.class,
                        this.getBoundingBox().expand(32),
                        e -> true
                );
                for (PlayerEntity playerEntity : playerEntities) {
                    if (playerEntity instanceof ServerPlayerEntity) {
                        ScreenSwayNetworking.sendToPlayer((ServerPlayerEntity) playerEntity,40,20,10);
                    }
                }
                for (int i=0;i<8;i++) {
                    MissileEntity offBullet=new MissileEntity(ModEntities.MISSILE,this.getWorld(),bullet,
                            AttackTypes.BULLET,false,10,20,
                            this.getDamageAmount(),1,this);
                    offBullet.setHitboxSize(0.5f,0.5f);
                    offBullet.setMissileModelType(MissileModelType.BLOCK_MODEL,Blocks.SAND);
                    offBullet.setYaw(i*45);
                    offBullet.setPitch(-45);
                    offBullet.setPosition(bullet.getPos().add(0,0.5,0));
                    getWorld().spawnEntity(offBullet);
                }
                bullet.playSound(SoundEvents.BLOCK_STONE_BREAK, 1.0F, 1.0F);
                bullet.remove(RemovalReason.KILLED);
            }
        }
        //技能2
        else if (bullet.getFlag()==2){
            bullet.setPitch(bullet.getPitch()+ (float) 135 /bullet.getTime());
        }
        //技能(4/0)
        else if ((bullet.getFlag()==4||bullet.getFlag()==0)&&bullet.blockCheckCollision()){
            Vec3d incoming = bullet.getRotationVec(1.0F);
            incoming = incoming.normalize();
            Direction side = getCollisionSide(bullet);
            if (side != null) {
                Vec3d normal = new Vec3d(side.getOffsetX(), side.getOffsetY(), side.getOffsetZ());
                double dot = incoming.dotProduct(normal);
                Vec3d reflected = incoming.subtract(normal.multiply(2.0 * dot)).normalize();
                float yaw = (float) Math.toDegrees(Math.atan2(-reflected.x, reflected.z));
                float pitch = (float) -Math.toDegrees(Math.asin(reflected.y));
                bullet.setYaw(yaw);
                bullet.setPitch(pitch);
            }
        }
        //技能5
        else if (bullet.getFlag()==5&&bullet.blockCheckCollision()&&
                bullet.getOwner()==this&&bullet.age>bullet.getTime()/2){
            for (int z=0;z<8;z++){
                MissileEntity missileEntity =getMissileEntity(this, 24, 80, this.getDamageAmount(), 5);
                missileEntity.setOwner(bullet);
                missileEntity.setRealOwner(this);
                missileEntity.setMissileModelType(MissileModelType.BLOCK_MODEL,Blocks.SAND);
                missileEntity.setYaw(z*45);
                missileEntity.setTreadable(true);
                missileEntity.setHitboxSize(0.7F, 0.7F);
                missileEntity.setPosition(bullet.getPos());
                getWorld().spawnEntity(missileEntity);
            }
            bullet.playSound(SoundEvents.BLOCK_STONE_BREAK, 1.0F, 1.0F);
            bullet.remove(RemovalReason.KILLED);
        }
        if (this.getWorld() instanceof ServerWorld serverWorld&&bullet.getMissileModelType()==MissileModelType.BLOCK_MODEL) {
            Random random =this.getRandom();
            int countPerTick = 2;
            for (int i = 0; i < countPerTick; i++) {
                double px = bullet.getX() + random.nextDouble()*bullet.getBoundingBox().getXLength()-random.nextDouble()*bullet.getBoundingBox().getXLength()/2;
                double py = bullet.getY() + random.nextDouble()*bullet.getBoundingBox().getYLength()-random.nextDouble()*bullet.getBoundingBox().getYLength()/2;
                double pz = bullet.getZ() + random.nextDouble()*bullet.getBoundingBox().getZLength()-random.nextDouble()*bullet.getBoundingBox().getZLength()/2;
                serverWorld.spawnParticles(
                        new BlockStateParticleEffect(
                                ParticleTypes.FALLING_DUST,
                                Blocks.SAND.getDefaultState()
                        ),
                        px, py, pz,
                        1,
                        0.0, -0.02, 0.0,
                        0.0
                );
            }
        }
    }

    private void applySkill() {
        if (skillTick > 0) {
            skillTick--;
            if (skillStage != 0) {
                switch (skill) {
                    case 0 -> hitSkill();
                    case 1 -> summonSkill();
                    case 2 -> dashSkill();
                    case 3 -> jumpSkill();
                    case 4 -> shakeSkill();
                    case 5 -> quakeSkill();
                    case 6 -> attackSkill();
                }
            }
        } else if (skillStage == 0) {
            if (this.getTarget() == null) {
                skillTick = this.random.nextInt(40) + 40;
                skillStage = 0;
                return;
            }
            skill = this.random.nextInt(7);
            if (skill==6&&this.getTarget()!=null&&this.getTarget().distanceTo(this)>=3){
                skill = this.random.nextInt(6);

            }
            else if (this.getTarget()!=null&&this.getTarget().distanceTo(this)<3){
                skill=6;
            }

            //0.打击，1.召唤，2.冲刺，3.跳跃，4.撼动，5.震动，6.肘击
            skillTick = SKILL_DURATIONS[skill];
            skillStage++;
            this.dataTracker.set(ACTIVE_SKILL, skill);
        } else {
            skillTick = this.random.nextInt(60) + 80;
            if (skill==6){
                skillTick=20;
            }
            skillStage = 0;
            skill = -999;
            this.dataTracker.set(ACTIVE_SKILL, -1);
        }
    }

    private void hitSkill() {
        int times = -(skillTick - SKILL_DURATIONS[0]);
        if (times <= 0) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null) {
            return;
        }
        this.lookAtEntity(target,360f,360f);
        if (times==30){
            MissileEntity missileEntity=getMissileEntity(this, 32, 20, this.getDamageAmount(), 0);
            missileEntity.setTreadable(true);
            missileEntity.setHitboxSize(1.0F, 1.0F);
            missileEntity.setMissileModelType(MissileModelType.BLOCK_MODEL,Blocks.SANDSTONE);
            missileEntity.setYaw(this.getYaw());
            missileEntity.setPosition(this.getPos().add(0,1.0,0));
            getWorld().spawnEntity(missileEntity);
            damageEntitiesInFront(12,3,3,this.getDamageAmount()*1.5F);
        }
    }

    private void summonSkill() {
        int times = -(skillTick - SKILL_DURATIONS[1]);
        if (times <= 0) {
            return;
        }
        if (this.getTarget() == null) {
            return;
        }
        this.lookAtEntity(this.getTarget(),360f,360f);
        if (times == 36) {
            LivingEntity target = this.getTarget();
            Vec3d spawnPos = new Vec3d(this.getX(), this.getEyePos().y - 0.5, this.getZ());
            if (this.getRandom().nextBoolean()) {
                HuskEntity husk=new HuskEntity(EntityType.HUSK,this.getWorld());
                    husk.setBaby(true);
                    husk.setPosition(spawnPos.x, spawnPos.y, spawnPos.z);
                    ItemStack helmet = new ItemStack(Items.LEATHER_HELMET);
                    ItemStack chestplate = new ItemStack(Items.LEATHER_CHESTPLATE);
                    ItemStack leggings = new ItemStack(Items.LEATHER_LEGGINGS);
                    ItemStack boots = new ItemStack(Items.LEATHER_BOOTS);
                    ItemStack stoneSword = new ItemStack(Items.STONE_SWORD);
                    helmet.addEnchantment(Enchantments.VANISHING_CURSE, 1);
                    chestplate.addEnchantment(Enchantments.VANISHING_CURSE, 1);
                    leggings.addEnchantment(Enchantments.VANISHING_CURSE, 1);
                    boots.addEnchantment(Enchantments.VANISHING_CURSE, 1);
                    stoneSword.addEnchantment(Enchantments.VANISHING_CURSE, 1);
                    husk.equipStack(EquipmentSlot.HEAD, helmet);
                    husk.equipStack(EquipmentSlot.CHEST, chestplate);
                    husk.equipStack(EquipmentSlot.LEGS, leggings);
                    husk.equipStack(EquipmentSlot.FEET, boots);
                    husk.equipStack(EquipmentSlot.MAINHAND, stoneSword);
                    getWorld().spawnEntity(husk);
                if (target != null) {
                    Vec3d targetPos = target.getPos();
                    double dx = (targetPos.x - spawnPos.x)/2;
                    double dz = (targetPos.z - spawnPos.z)/2;
                    double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
                    if (horizontalDistance > 1.0E-4) {
                        Vec3d velocity = getSummonSkillThrowVec3d(horizontalDistance, dx, dz);
                        husk.setVelocity(velocity);
                        husk.velocityDirty = true;
                        husk.velocityModified = true;
                    }
                }
            }
            else {
                double a=target.distanceTo(this)/2;
                double b=spawnPos.y-target.getPos().y;
                double r=Math.sqrt(a*a+b*b);
                //抛出总时长为20tick
                MissileEntity missile=getMissileEntity(this,Math.PI*r*3/4,20,this.getDamageAmount(),1);
                missile.setHitboxSize(1.0f,1.0f);
                missile.setMissileModelType(MissileModelType.BLOCK_MODEL, Blocks.SANDSTONE);
                Vec3d direction = target.getEyePos().subtract(this.getPos()).normalize();
                float summonYaw = (float) Math.toDegrees(Math.atan2(-direction.x, direction.z));
                missile.setTreadable(true);
                missile.setYaw(summonYaw);
                missile.setPitch(-45);
                missile.setPosition(spawnPos.x, spawnPos.y, spawnPos.z);
                getWorld().spawnEntity(missile);
            }

        }
    }

    private @NotNull Vec3d getSummonSkillThrowVec3d(double horizontalDistance, double dx, double dz) {
        double jumpVelocity = (0.4 + horizontalDistance * 0.06) * 2.5;
        return new Vec3d(
                dx / horizontalDistance * jumpVelocity,
                0,
                dz / horizontalDistance * jumpVelocity
        );
    }

    private void dashSkill() {
        int times = -(skillTick - SKILL_DURATIONS[2]);
        if (times <= 0) {
            return;
        }

        if (times < 10) {
            if (this.getTarget() != null) {
                this.lookAtEntity(this.getTarget(),360f,360f);
            }
            if (this.target!=null){
                this.target=null;
            }
            this.setVelocity(0, this.getVelocity().y, 0);
        }
        else if (times == 10) {
            this.dashStartPos = this.getPos();
            LivingEntity target = this.getTarget();
            Vec3d dir;
            if (target != null) {
                dir = target.getEyePos().subtract(this.getEyePos());
            } else {
                dir = this.getRotationVec(1.0F);
            }

            dir = new Vec3d(dir.x, 0, dir.z);
            if (dir.lengthSquared() < 0.001) {
                dir = new Vec3d(0, 0, 1);
            }
            this.direction = dir.normalize();
            this.isDashing = true;

        }

        else if (times <= 80&&this.isDashing) {
            double progress = (times - 10) / 70.0;
            Vec3d newPos = this.dashStartPos.add(this.direction.multiply(32 * progress));
            if (this.getWorld().getBlockCollisions(this,
                            this.getBoundingBox().offset(newPos.subtract(this.getPos())).expand(1.0, 0.0, 1.0))
                    .iterator().hasNext()) {
                this.isDashing = false;
                if (target==null){
                    for (int i=0;i<8;i++) {
                        MissileEntity offBullet=new MissileEntity(ModEntities.MISSILE,this.getWorld(),this,
                                AttackTypes.BULLET,false,10,20,
                                this.getDamageAmount(),2);
                        offBullet.setHitboxSize(0.5f,0.5f);
                        offBullet.setMissileModelType(MissileModelType.BLOCK_MODEL,Blocks.SAND);
                        offBullet.setYaw(i*45);
                        offBullet.setPitch(-45);
                        offBullet.setTreadable(true);
                        offBullet.setPosition(this.getBoundingBox().getCenter());
                        getWorld().spawnEntity(offBullet);
                    }
                    this.sendScreenShake(48.0, 30, 0.4F);
                    skillTick=0;
                }
            }
            else {
                this.setPosition(newPos.x, this.dashStartPos.y, newPos.z);
            }
            this.setVelocity(0,this.getVelocity().y, 0);
            this.velocityDirty = true;
            this.velocityModified = true;
            this.setYaw((float) Math.toDegrees(Math.atan2(-this.direction.x, this.direction.z)));
            this.setPitch(0);
            if (times%20==0){
                this.sendScreenShake(10, 0.4F);
            }

            if (times == 80) {
                this.isDashing = false;
            }
            Vec3d step = this.direction.multiply(32 / 70.0);
            if (this.target == null || this.target.isRemoved() || !this.target.isAlive()) {
                this.target = null;
                List<LivingEntity> caught = this.getWorld().getEntitiesByClass(
                        LivingEntity.class,
                        this.getBoundingBox().stretch(step).expand(0.5),
                        e -> e != this && e.isAlive()
                );
                if (!caught.isEmpty()) {
                    this.target = caught.get(0);
                }
            }
            if (this.target != null) {
                Vec3d carryPos = this.getPos().add(this.direction.multiply(1.2));
                this.target.teleport(carryPos.x, this.getY()-0.5, carryPos.z);
                if (target instanceof ServerPlayerEntity){
                    ScreenShakeNetworking.sendToPlayer((ServerPlayerEntity) target, 40, 0.1F);
                }
                this.target.damage(this.getDamageSources().mobAttack(this),1);
                this.target.setVelocity(step);
                this.target.velocityDirty = true;
                this.target.velocityModified = true;
            }
        }

        else if (times <= 90) {
            if (target != null) {
                double yawRad = Math.toRadians(this.getYaw());
                double tdx = -Math.sin(yawRad) * 2.0;
                double tdz = Math.cos(yawRad) * 2.0;
                target.teleport(this.getX() + tdx, this.getY() + 0.5 + (times - 80) * 0.4, this.getZ() + tdz);
            } else {
                skillTick = 0;
            }
        }

        else if (times == 93) {
            if (target != null) {
                target.addVelocity(this.getVelocity().add(0, -8, 0));
            }
            target = null;
        }
        else {
            this.addVelocity(0,this.getVelocity().y,0);
        }
    }

    private void jumpSkill() {
        int times = -(skillTick - SKILL_DURATIONS[3]);
        if (times <= 0) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null) {
            return;
        }
        this.lookAtEntity(target,360f,360f);
        if(times==1){
            target=null;
        }
        if (times < 10) {
            this.setVelocity(0, this.getVelocity().y, 0);
            return;
        }
        if (times == 10) {
            direction = target.getPos();
            startPos = this.getPos();
            return;
        }
        if (times < 50) {
            if (direction == null || startPos == null) {
                skillTick = 0;
                direction = null;
                startPos = null;
                return;
            }

            double dx = direction.x - startPos.x;
            double dz = direction.z - startPos.z;
            double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
            double dy = direction.y - startPos.y;

            if (horizontalDistance > 48 || Math.abs(dy) > 20 || dy < 0) {
                skillTick = 0;
                direction = null;
                startPos = null;
                return;
            }
            this.getNavigation().stop();
            final double TOTAL_TICKS = 39.0;
            double elapsed = times - 10;
            double progress = Math.min(elapsed / TOTAL_TICKS, 1.0);
            final double jumpHeight = 5.0;
            double arch = jumpHeight * 4.0 * progress * (1.0 - progress);
            double targetX = startPos.x + (direction.x - startPos.x) * progress;
            double targetY = startPos.y + (direction.y - startPos.y) * progress + arch;
            double targetZ = startPos.z + (direction.z - startPos.z) * progress;
            if (this.getWorld().getBlockCollisions(
                    this, this.getBoundingBox().expand(1.0, 0, 1.0)).iterator().hasNext()) {
                this.teleport(this.getX(), targetY, this.getZ());
            } else {
                this.teleport(targetX, targetY, targetZ);
            }
            this.setVelocity(0, 0, 0);
            this.velocityDirty = true;
            this.velocityModified = true;

            double lookDx = direction.x - this.getX();
            double lookDy = direction.y - this.getEyePos().y;
            double lookDz = direction.z - this.getZ();
            double lookDist = Math.sqrt(lookDx * lookDx + lookDy * lookDy + lookDz * lookDz);
            if (lookDist > 1.0E-4) {
                float yaw = (float) Math.toDegrees(Math.atan2(-lookDx, lookDz));
                float pitch = (float) -Math.toDegrees(Math.asin(lookDy / lookDist));
                this.setYaw(yaw);
                this.setPitch(pitch);
                this.setHeadYaw(yaw);
            }
        }
        else if (times == 52) {
            List<PlayerEntity> playerEntities = this.getWorld().getEntitiesByClass(
                    PlayerEntity.class,
                    this.getBoundingBox().expand(32),
                    e -> true
            );
            this.sendScreenShake(40, 0.4F);
            for (PlayerEntity playerEntity : playerEntities) {
                if (playerEntity instanceof ServerPlayerEntity) {
                    ScreenSwayNetworking.sendToPlayer((ServerPlayerEntity) playerEntity,20,5,10);
                }
            }
            MissileEntity quake=getMissileEntity(this,32,18,this.getDamageAmount()*0.6,3);
            quake.setMissileModelType(MissileModelType.NULL);
            quake.setAttackType(AttackTypes.LAZY);
            quake.setPosition(this.getPos().add(0,0,0));
            quake.setTreadable(true);
            quake.setHitboxSize(15.0F,1.0F);
            getWorld().spawnEntity(quake);
            if (this.getWorld() instanceof ServerWorld){
                FloorShakeNetworking.sendToAll((ServerWorld) this.getWorld(),this.getBlockPos(),5);
            }
        }
        else if (times==55){
            if (this.getWorld() instanceof ServerWorld){
                FloorShakeNetworking.sendToAll((ServerWorld) this.getWorld(),this.getBlockPos(),5,8,3,5);
            }
        }
        else if (times==65){
            if (this.getWorld() instanceof ServerWorld){
                FloorShakeNetworking.sendToAll((ServerWorld) this.getWorld(),this.getBlockPos(),8,10,5,7);
            }
        }
        else if (times == 69) {
            direction = null;
            startPos = null;
            this.setVelocity(0, this.getVelocity().y, 0);
        }
    }

    private void shakeSkill() {
        int times = -(skillTick - SKILL_DURATIONS[4]);
        if (times <= 0) {
            return;
        }
        if (this.getTarget() == null) {
            return;
        }
        List<PlayerEntity> playerEntities = this.getWorld().getEntitiesByClass(
                PlayerEntity.class,
                this.getBoundingBox().expand(32),
                e -> true
        );
        this.setVelocity(0, this.getVelocity().y, 0);
        this.lookAtEntity(getTarget(),360f,360f);
        if(times==1){
            target=null;
        }
        if (times == 25) {
            List<MissileEntity> missileEntities=getWorld().getEntitiesByClass(
                    MissileEntity.class,
                    this.getBoundingBox().expand(32),
                    e ->e.getFlag()==4
            );
            if (!missileEntities.isEmpty()) {
                for (MissileEntity missileEntity : missileEntities) {
                    missileEntity.remove(RemovalReason.KILLED);
                }
            }
            for (int i = -2; i <= 2; i++) {
                MissileEntity bullet = getMissileEntity(this, 240, 300, this.getDamageAmount(), 4);
                bullet.setMissileModelType(MissileModelType.BLOCK_MODEL, Blocks.SANDSTONE);
                bullet.setTreadable(true);
                bullet.setHitboxSize(1.0F, 1.0F);
                bullet.setPosition(this.getPos().add(0, 1.0, 0));
                bullet.setYaw(this.getYaw() + i * 30);
                getWorld().spawnEntity(bullet);
            }
            this.sendScreenShake(20, 0.2F);
            for (PlayerEntity playerEntity : playerEntities) {
                if (playerEntity instanceof ServerPlayerEntity) {
                    ScreenSwayNetworking.sendToPlayer((ServerPlayerEntity) playerEntity, 40, 10, 20);
                }
            }
        }
        else if (times == 62) {
            double range = getTarget().distanceTo(this);
            if (range <= 12) {
                this.sendScreenShake(10, 0.2F);
                for (PlayerEntity playerEntity : playerEntities) {
                    if (playerEntity.isOnGround()) {
                        Vec3d pullDirection = this.getEyePos().subtract(playerEntity.getPos()).normalize();
                        double pullStrength = 2.0;
                        if (this.getTarget() != null) {
                            this.getTarget().addVelocity(pullDirection.multiply(pullStrength));
                        }
                        this.getTarget().move(MovementType.SELF, playerEntity.getVelocity());
                        DamageSource damageSource = this.getDamageSources().mobProjectile(this, this);
                        if (this.getTarget() != null) {
                            this.getTarget().damage(damageSource, getDamageAmount());
                        }
                    }
                }
                if (this.getWorld() instanceof ServerWorld serverWorld) {
                    FloorShakeNetworking.sendToAll(serverWorld, this.getBlockPos().down(1), 12, 1.0f, 4.0f);
                }
            }
            else {
                List<MissileEntity> missileEntities = this.getWorld().getEntitiesByClass(
                        MissileEntity.class,
                        this.getBoundingBox().expand(32),
                        e -> e.getOwner()==this&&e.getFlag()==4
                );
                if (!missileEntities.isEmpty()) {
                    for (MissileEntity missileEntity : missileEntities) {
                        for (int z=0;z<8;z++){
                            MissileEntity bullet=getMissileEntity(this, 36, 100, this.getDamageAmount(), 4);
                            bullet.setMissileModelType(MissileModelType.BLOCK_MODEL,Blocks.SAND);
                            bullet.setYaw(z*45);
                            bullet.setTreadable(true);
                            bullet.setHitboxSize(0.7F, 0.7F);
                            bullet.setPosition(missileEntity.getPos());
                            getWorld().spawnEntity(bullet);
                        }
                        missileEntity.remove(RemovalReason.KILLED);
                    }
                }
            }
        }
    }

    private void quakeSkill() {
        int times = -(skillTick - SKILL_DURATIONS[5]);
        if (times <= 0) {
            return;
        }
        if (this.getTarget() == null) {
            return;
        }
        List<PlayerEntity> playerEntities = this.getWorld().getEntitiesByClass(
                PlayerEntity.class,
                this.getBoundingBox().expand(32),
                e -> true
        );
        this.lookAtEntity(this.getTarget(),360f,360f);
        if(times==1){
            target=null;
        }
        if (times==32){
            this.sendScreenShake(40, 0.3F);
            for (PlayerEntity playerEntity : playerEntities) {
                if (playerEntity instanceof ServerPlayerEntity) {
                    ScreenSwayNetworking.sendToPlayer((ServerPlayerEntity) playerEntity,20,5,10);
                }
            }
            MissileEntity quake=getMissileEntity(this,32,18,this.getDamageAmount()*0.6,3);
            quake.setMissileModelType(MissileModelType.NULL);
            quake.setAttackType(AttackTypes.LAZY);
            quake.setPosition(this.getPos().add(0,0,0));
            quake.setTreadable(true);
            quake.setHitboxSize(15.0F,1.0F);
            getWorld().spawnEntity(quake);
            if (this.getWorld() instanceof ServerWorld){
                FloorShakeNetworking.sendToAll((ServerWorld) this.getWorld(),this.getBlockPos(),5);
            }
        }
        if (times<50){
            this.setVelocity(0, this.getVelocity().y, 0);
        }
        if (times-32>=0&&times%15==0){
            target=this.getTarget();
        }
        else if (times-32>=0&&times%15==14){
            if (target==null)return;
            MissileEntity missileEntity=this.getMissileEntity(this, 32, 30, this.getDamageAmount(), 5);
            missileEntity.setPitch(-90);
            missileEntity.setMissileModelType(MissileModelType.BLOCK_MODEL,Blocks.SANDSTONE);
            missileEntity.setAttackType(AttackTypes.BOOMERANG);
            missileEntity.setHitboxSize(1.5F, 1.5F);
            missileEntity.setPosition(target.getPos().add(0,-7,0));
            missileEntity.setTreadable(true);
            getWorld().spawnEntity(missileEntity);
        }
        if (times==SKILL_DURATIONS[5]-1){
            target=null;
        }
    }

    private void attackSkill() {
        int times = -(skillTick - SKILL_DURATIONS[6]);
        if (times <= 0) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null) {
            return;
        }
        this.lookAtEntity(target,360f,360f);
        if (times==10){
            damageEntitiesInFront(4.0,2.0,2.0,this.getDamageAmount());
        }
    }
    private void damageEntitiesInFront(double range, double width, double height, float damage) {
        if (this.getWorld().isClient) return;
        Vec3d eyePos = this.getPos().add(0,1.0,0);
        Vec3d lookVec = this.getRotationVec(1.0F);
        Vec3d horizontalLook = new Vec3d(lookVec.x, 0, lookVec.z).normalize();
        if (horizontalLook.lengthSquared() < 1.0E-6) return;
        Vec3d leftVec = new Vec3d(-horizontalLook.z, 0, horizontalLook.x);
        Box searchBox = this.getBoundingBox().expand(range, height / 2.0, range);
        List<LivingEntity> entities = this.getWorld().getNonSpectatingEntities(LivingEntity.class, searchBox);
        if (this.getWorld() instanceof ServerWorld serverWorld) {
            Random random = this.getRandom();
            int particleCount = 60;
            for (int i = 0; i < particleCount; i++) {
                double t = random.nextDouble() * range;
                double s = (random.nextDouble() - 0.5) * width;
                double h = (random.nextDouble() - 0.5) * height;
                Vec3d pos = eyePos
                        .add(horizontalLook.multiply(t))
                        .add(leftVec.multiply(s))
                        .add(0, h, 0);
                serverWorld.spawnParticles(
                        ParticleTypes.CLOUD,
                        pos.x, pos.y, pos.z,
                        1,
                        0.05, 0.05, 0.05,
                        0.0
                );
            }
        }
        for (LivingEntity target : entities) {
            if (target == this || !target.isAlive()) continue;
            Vec3d toTarget = target.getPos().subtract(eyePos);
            Vec3d horizontalToTarget = new Vec3d(toTarget.x, 0, toTarget.z);
            double horizontalDist = horizontalToTarget.length();
            if (horizontalDist > range || horizontalDist < 0.1) {
                continue;
            }
            double dotProduct = horizontalToTarget.dotProduct(horizontalLook);
            if (dotProduct < 0.1) {
                continue;
            }
            double lateral = Math.abs(horizontalToTarget.dotProduct(leftVec));
            if (lateral > width / 2) {
                continue;
            }
            double dy = target.getY() - this.getY();
            if (Math.abs(dy) > height / 2) {
                continue;
            }
            target.damage(this.getDamageSources().mobAttack(this), damage);
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS,80,0));
            target.takeKnockback(1.5f,this.getX(),this.getZ());
            double horizontalDistSafe = Math.max(horizontalDist, 0.1);
            Vec3d knockDir = new Vec3d(
                    horizontalToTarget.x / horizontalDistSafe,
                    0,
                    horizontalToTarget.z / horizontalDistSafe
            );
            final double horizontalStrength = 10.0;
            final double verticalStrength = 0.9;
            target.setVelocity(
                    knockDir.x * horizontalStrength,
                    verticalStrength,
                    knockDir.z * horizontalStrength
            );
            target.velocityDirty = true;
            target.velocityModified = true;
            if (target instanceof ServerPlayerEntity serverPlayerEntity){
                serverPlayerEntity.playSound(SoundEvents.ENTITY_PLAYER_BIG_FALL, 3.0F, 0.8F);
                serverPlayerEntity.playSound(SoundEvents.ENTITY_WANDERING_TRADER_HURT, 3.0F, 0.5F);
                ScreenFlashNetworking.sendToPlayer(serverPlayerEntity,80);
                ScreenSwayNetworking.sendToPlayer(serverPlayerEntity,60,30,30);
            }
        }
    }
    private @NotNull MissileEntity getMissileEntity(Entity owner, double range, int time,double strength,int flag) {
        AttackType bulletType = AttackTypes.BULLET;
        MissileEntity missile = new MissileEntity(ModEntities.MISSILE,
                owner.getWorld(),
                owner,
                bulletType,
                false,
                range,
                time,
                strength,
                flag);
        missile.setMissileModelType(MissileModelType.TEXTURE);
        return missile;
    }

    protected float getDamageAmount() {
        return (float) this.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE);
    }

    @Override
    protected void dropLoot(DamageSource damageSource, boolean causedByPlayer) {
        SpawnRandomSoulItems spawnRandomSoulItems = new SpawnRandomSoulItems();
        this.dropItem(ModItems.PROP_PROTOTYPE);
        this.dropItem(spawnRandomSoulItems.summonRandomSoulItem(this.getWorld()).getItem());
    }

    @Override
    public void onDeath(DamageSource damageSource) {
        List<? extends PlayerEntity> playerEntities = this.getWorld().getPlayers();
        if (!playerEntities.isEmpty()) {
            for (PlayerEntity player : playerEntities) {
                player.removeStatusEffect(ModStatusEffects.BOSS_FIGHT);
            }
        }
        super.onDeath(damageSource);
    }

    private static class CustomMeleeAttackGoal extends MeleeAttackGoal {
        private static final double MELEE_RANGE = 3.0;

        public CustomMeleeAttackGoal(PathAwareEntity mob, double speed, boolean pauseWhenMobIdle) {
            super(mob, speed, pauseWhenMobIdle);
        }

        @Override
        protected double getSquaredMaxAttackDistance(LivingEntity target) {
            return MELEE_RANGE * MELEE_RANGE;
        }
    }

    private Direction getCollisionSide(Entity bullet) {
        Vec3d vel = bullet.getVelocity();
        if (vel.lengthSquared() < 1.0E-8) {
            return null;
        }
        Vec3d dir = vel.normalize();
        Vec3d center = bullet.getBoundingBox().getCenter();
        Vec3d start = center.subtract(dir.multiply(0.5));
        Vec3d end = center.add(dir.multiply(0.5));
        BlockHitResult hit = bullet.getWorld().raycast(new RaycastContext(
                start, end,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                bullet
        ));
        return hit.getType() == HitResult.Type.BLOCK ? hit.getSide() : null;
    }

    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        this.bossBar.addPlayer(player);
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        this.bossBar.removePlayer(player);
    }

    @Override
    public void setCustomName(@Nullable Text name) {
        super.setCustomName(name);
        this.bossBar.setName(this.getDisplayName());
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_PILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_PILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_PILLAGER_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.ENTITY_RAVAGER_STEP, 0.15F, 1.0F);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("SkillTick", this.skillTick);
        nbt.putInt("SkillStage", this.skillStage);
        nbt.putInt("Skill", this.skill);
        nbt.putBoolean("SpawnChecked", this.spawnChecked);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.skillTick = nbt.getInt("SkillTick");
        this.skillStage = nbt.getInt("SkillStage");
        this.skill = nbt.getInt("Skill");
        this.spawnChecked = nbt.getBoolean("SpawnChecked");
        if (this.spawnChecked) {
            this.setAiDisabled(false);
        }
        if (this.hasCustomName()) {
            this.bossBar.setName(this.getDisplayName());
        }
        if (this.skillStage != 0 && this.skill >= 0 && this.skill <= 6) {
            this.dataTracker.set(ACTIVE_SKILL, this.skill);
        }
    }

    @Override
    protected boolean canStartRiding(Entity entity) {
        return false;
    }
}