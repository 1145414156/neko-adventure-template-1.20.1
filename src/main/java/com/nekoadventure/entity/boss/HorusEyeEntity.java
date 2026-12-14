package com.nekoadventure.entity.boss;

import com.nekoadventure.NekoAdventure;
import com.nekoadventure.block.ModBlocks;
import com.nekoadventure.effect.ModStatusEffects;
import com.nekoadventure.entity.ModEntities;
import com.nekoadventure.entity.missile.MissileEntity;
import com.nekoadventure.entity.mob.JarGremlinEntity;
import com.nekoadventure.item.ModItems;
import com.nekoadventure.other.itemApart.SpawnRandomSoulItems;
import com.nekoadventure.other.mobApart.AttackTypes;
import com.nekoadventure.other.mobApart.BulletEffectHandler;
import com.nekoadventure.other.mobApart.MissileModelType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.command.argument.EntityAnchorArgumentType;
import net.minecraft.entity.AnimationState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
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
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class HorusEyeEntity extends HostileEntity implements Monster, BulletEffectHandler {

    // 0.弹幕 1.激光 2.召唤 3.石柱 4.神权 5.旋转弹幕 6.压制弹幕 7.圣光
    private static final int[] SKILL_DURATIONS = {80, 240, 20, 60, 100, 120, 120, 90};

    private static final int SKILL_COOLDOWN_MIN = 40;

    private static final int SKILL_COOLDOWN_MAX = 80;
    private static final String[] DIVINE_RULE_MESSAGES = {
            "神之禁令：妄动者，神锚定形",
            "神之禁令：止空者，天雷受罚",
            "神之禁令：直视者，双目成灰"
    };
    private static final int SUMMON_LIMIT = 30;
    private static final String SUMMON_TAG = "horus_eye_summon";
    // 处于 boss 场地时全部攻击基点下移的格数
    private static final double BOSS_ROOM_ATTACK_OFFSET = 4.0D;
    private static final int BOSS_ROOM_SCAN_RADIUS = 32;
    private static final int BOSS_ROOM_SCAN_VERTICAL = 7;
    private static final int BOSS_ROOM_SCAN_MAX_TRIES = 3;
    private static final TrackedData<Integer> ACTIVE_SKILL =
            DataTracker.registerData(HorusEyeEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> SKILL_TICK =
            DataTracker.registerData(HorusEyeEntity.class, TrackedDataHandlerRegistry.INTEGER);

    @Environment(EnvType.CLIENT)
    public final AnimationState BULLET_ANI = new AnimationState();
    @Environment(EnvType.CLIENT)
    public final AnimationState LASER_ANI = new AnimationState();
    @Environment(EnvType.CLIENT)
    public final AnimationState SUMMON_SKILL_ANI = new AnimationState();
    @Environment(EnvType.CLIENT)
    public final AnimationState PILLAR_ANI = new AnimationState();
    @Environment(EnvType.CLIENT)
    public final AnimationState DIVINE_AUTHORITY_ANI = new AnimationState();
    @Environment(EnvType.CLIENT)
    public final AnimationState OTHER_BULLET_ANI = new AnimationState();
    @Environment(EnvType.CLIENT)
    public final AnimationState HOLY_LASER_ANI = new AnimationState();

    // 登场动画 on_summon（3.0s = 60 tick）
    @Environment(EnvType.CLIENT)
    public final AnimationState ON_SUMMON_ANI = new AnimationState();
    private static final int SPAWN_DURATION = 60;
    private static final TrackedData<Integer> SPAWN_STATE =
            DataTracker.registerData(HorusEyeEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private int playedSpawnState = 0;
    private boolean isSpawning = false;
    private int spawnTick = 0;
    private boolean spawnChecked = false;

    private int playedSkill = -1;

    private final ServerBossBar bossBar = new ServerBossBar(this.getDisplayName(), BossBar.Color.YELLOW, BossBar.Style.PROGRESS);
    private int skill = -1;
    private int skillTick = 0;
    private int cooldownTick = 0;
    private Vec3d targetPos;
    private double randomYaw;
    private final Map<UUID, CarriedEntity> carriedEntities = new HashMap<>();
    private final Map<UUID, Vec3d> divineStartPos = new HashMap<>();
    private final Set<UUID> divineJumpPunished = new HashSet<>();
    private final Set<UUID> divineGazePunished = new HashSet<>();
    private final Set<UUID> divinePushed = new HashSet<>();
    private int divineRule = 0;
    private boolean bossRoomChecked = false;
    private boolean inBossRoomArena = false;
    private int bossRoomScanCooldown = 0;
    private int bossRoomScanTries = 0;

    private record CarriedEntity(MissileEntity missile, Vec3d offset) {
    }

    public HorusEyeEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
        this.experiencePoints = 100;
    }

    public static DefaultAttributeContainer.Builder createHorusEyeAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 1000.0D)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.0D)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 10.0D)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 64.0D)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void initGoals() {
        this.targetSelector.add(0, new RevengeGoal(this));
        this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, false));
        this.goalSelector.add(2, new WanderAroundGoal(this, 0.8D));
        this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.add(4, new LookAroundGoal(this));
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(ACTIVE_SKILL, -1);
        this.dataTracker.startTracking(SKILL_TICK, 0);
        this.dataTracker.startTracking(SPAWN_STATE, 0);
    }

    @Override
    public void tick() {
        super.tick();
        this.lockPosition();
        if (this.getWorld().isClient) {
            this.syncClientAnimations();
            return;
        }

        this.updateBossRoomArena();
        this.bossBar.setPercent(this.getHealth() / this.getMaxHealth());

        List<? extends PlayerEntity> players = this.getWorld().getPlayers();
        if (!players.isEmpty()) {
            players.forEach(p -> p.addStatusEffect(
                    new StatusEffectInstance(ModStatusEffects.BOSS_FIGHT, 40, 0, false, false, true)));
        }
        this.applySpawning();
        this.checkSpawnOnSpawn();
        if (this.isSpawning) {
            return;
        }

        this.applySkill();
    }

    @Environment(EnvType.CLIENT)
    private void syncClientAnimations() {
        int spawnState = this.dataTracker.get(SPAWN_STATE);
        if (spawnState != this.playedSpawnState) {
            if (spawnState == 1) {
                this.ON_SUMMON_ANI.start(this.age);
            } else {
                this.ON_SUMMON_ANI.stop();
            }
            this.playedSpawnState = spawnState;
        }

        int activeSkill = this.getActiveSkill();
        if (activeSkill == this.playedSkill) {
            return;
        }
        this.BULLET_ANI.stop();
        this.LASER_ANI.stop();
        this.SUMMON_SKILL_ANI.stop();
        this.PILLAR_ANI.stop();
        this.DIVINE_AUTHORITY_ANI.stop();
        this.OTHER_BULLET_ANI.stop();
        this.HOLY_LASER_ANI.stop();
        // 0.弹幕 1.激光 2.召唤 3.石柱 4.神权 5.旋转弹幕 6.压制弹幕 7.圣光
        switch (activeSkill) {
            case 0 -> this.BULLET_ANI.start(this.age);
            case 1 -> this.LASER_ANI.start(this.age);
            case 2 -> this.SUMMON_SKILL_ANI.start(this.age);
            case 3 -> this.PILLAR_ANI.start(this.age);
            case 4 -> this.DIVINE_AUTHORITY_ANI.start(this.age);
            case 5, 6 -> this.OTHER_BULLET_ANI.start(this.age);
            case 7 -> this.HOLY_LASER_ANI.start(this.age);
        }
        this.playedSkill = activeSkill;
    }

    @Environment(EnvType.CLIENT)
    public int getActiveSkill() {
        return this.dataTracker.get(ACTIVE_SKILL);
    }

    @Override
    public void applyBulletEffect(MissileEntity missile) {
        if (missile.getFlag()-30>=0){
            this.carriedEntities.values().removeIf(data -> data.missile.isRemoved());
            int elapsed = missile.age - 1;
            if (elapsed < 10) {
                this.carriedEntities.values().removeIf(data -> data.missile == missile);
                missile.teleport(missile.getX(),missile.getY()+0.3,missile.getZ());
                missile.setVelocity(Vec3d.ZERO);
                missile.velocityDirty=true;
                missile.velocityModified=true;
                return;
            }
            if (elapsed > 30) {
                this.carriedEntities.values().removeIf(data -> data.missile == missile);
                missile.teleport(missile.getX(),missile.getY()-0.4,missile.getZ());
                missile.setVelocity(Vec3d.ZERO);
                missile.velocityDirty=true;
                missile.velocityModified=true;
                return;
            }
            if (elapsed == 10) {
                missile.setAttackType(new AttackTypes(AttackTypes.AttackType.BULLET));
            } else if (elapsed == 30) {
                missile.setAttackType(new AttackTypes(AttackTypes.AttackType.LAZY));
            }
            Vec3d step = this.getCarryStep(missile);
            Vec3d nextPos = missile.getPos().add(step);
            Set<UUID> contacted = new HashSet<>();
            if (!hasBedrockAround(missile.getWorld(),missile.getPos())) {
                List<Entity> entities=missile.getWorld().getEntitiesByClass(
                        Entity.class,
                        missile.getBoundingBox().expand(0.1),
                        entity -> entity.isAttackable()&&entity.isAlive()&&!entity.equals(this)
                );
                for (Entity entity : entities) {
                    CarriedEntity data = this.carriedEntities.get(entity.getUuid ());
                    if (data == null || data.missile != missile) {
                        data = new CarriedEntity(missile, entity.getPos().subtract(missile.getPos()));
                        this.carriedEntities.put(entity.getUuid(), data);
                    }
                    Vec3d pos = nextPos.add(data.offset);
                    entity.teleport(pos.x, pos.y, pos.z);
                    entity.setVelocity(Vec3d.ZERO);
                    entity.velocityDirty=true;
                    entity.velocityModified=true;
                    contacted.add(entity.getUuid());
                }
            }
            this.carriedEntities.entrySet().removeIf(entry ->
                    entry.getValue().missile == missile && !contacted.contains(entry.getKey()));
        }
    }
    private boolean hasBedrockAround(World world, Vec3d center) {
        BlockPos origin = BlockPos.ofFloored(center);
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                for (int dy = -0; dy <= 0; dy++) {
                    if (world.getBlockState(origin.add(dx, dy, dz)).isOf(Blocks.BEDROCK)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    private Vec3d getCarryStep(MissileEntity missile) {
        Vec3d velocity = missile.getVelocity();
        if (velocity.lengthSquared() > 1.0E-6D) {
            return velocity;
        }
        return Vec3d.fromPolar(missile.getPitch(), missile.getYaw()).multiply(missile.getSpeed());
    }
    private void lockPosition() {
        this.setVelocity(0.0D, this.getVelocity().y, 0.0D);
        this.getNavigation().stop();
        this.velocityDirty = true;
        this.velocityModified = true;
        if (this.inBossRoomArena) {
            // 处于 Boss 场地时固定朝向北，忽略目标
            this.setYaw(-180.0F);
            this.setPitch(0.0F);
            this.setHeadYaw(-180.0F);
            this.setBodyYaw(-180.0F);
        } else if (this.getTarget() != null) {
            this.lookAtEntity(this.getTarget(), 360.0f, 360.0f);
        }
    }

    private void updateBossRoomArena() {
        if (this.bossRoomChecked) {
            return;
        }
        if (this.bossRoomScanCooldown > 0) {
            this.bossRoomScanCooldown--;
            return;
        }
        this.bossRoomScanCooldown = 20;
        this.bossRoomScanTries++;
        this.inBossRoomArena = this.isInBossRoomArena();
        if (this.inBossRoomArena || this.bossRoomScanTries >= BOSS_ROOM_SCAN_MAX_TRIES) {
            this.bossRoomChecked = true;
        }
    }

    private boolean isInBossRoomArena() {
        BlockPos origin = this.getBlockPos();
        World world = this.getWorld();
        for (int dx = -BOSS_ROOM_SCAN_RADIUS; dx <= BOSS_ROOM_SCAN_RADIUS; dx++) {
            for (int dz = -BOSS_ROOM_SCAN_RADIUS; dz <= BOSS_ROOM_SCAN_RADIUS; dz++) {
                if (!world.isChunkLoaded((origin.getX() + dx) >> 4, (origin.getZ() + dz) >> 4)) {
                    continue;
                }
                for (int dy = -BOSS_ROOM_SCAN_VERTICAL; dy <= BOSS_ROOM_SCAN_VERTICAL; dy++) {
                    if (world.getBlockState(origin.add(dx, dy, dz)).isOf(ModBlocks.BOSS_ROOM_BLOCK)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private double getAttackBaseY() {
        return this.inBossRoomArena ? this.getY() - BOSS_ROOM_ATTACK_OFFSET : this.getY();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected boolean canStartRiding(Entity entity) {
        return false;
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
        }
        if (this.spawnTick <= 0) {
            this.finishSpawning();
        }
    }

    private void spawnAnimationTick() {
        int time = SPAWN_DURATION - this.spawnTick;
        this.setVelocity(0.0D, 0.0D, 0.0D);
        this.getNavigation().stop();
        if (time == 20) {
            this.playSound(SoundEvents.ENTITY_EVOKER_CAST_SPELL, 2.0F, 0.8F);
        }
    }

    private void finishSpawning() {
        this.isSpawning = false;
        this.setAiDisabled(false);
        this.dataTracker.set(SPAWN_STATE, 0);
        this.summonJarGremlins(2);
        this.cooldownTick = SKILL_COOLDOWN_MIN;
        this.playSound(SoundEvents.ENTITY_ILLUSIONER_MIRROR_MOVE, 2.0F, 1.0F);
        if (this.getWorld() instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(ParticleTypes.END_ROD,
                    this.getX(), this.getY() + 1.0D, this.getZ(),
                    30, 1.5D, 1.5D, 1.5D, 0.05D);
        }
    }

    private void applySkill() {
        if (this.skill >= 0) {
            this.tickSkill();
            return;
        }
        if (this.cooldownTick > 0) {
            this.cooldownTick--;
            return;
        }
        this.startNextSkill();
    }

    private void startNextSkill() {
        // 0.弹幕 1.激光 2.召唤 3.石柱 4.神权 5.旋转弹幕 6.压制弹幕 7.圣光
         this.skill = this.random.nextInt(SKILL_DURATIONS.length);
         if(this.getTarget()!=null&&this.distanceTo(this.getTarget()) <= 5) {
             if (getRandom().nextBoolean()){
                 skill=0;
             } else if (getRandom().nextBoolean()) {
                 skill=6;
             } else if (getRandom().nextBoolean()) {
                 skill=3;
             }
         }
        this.skillTick = getSkillDuration(this.skill);
        this.dataTracker.set(SKILL_TICK, this.skillTick);
        this.dataTracker.set(ACTIVE_SKILL, this.skill);
        this.randomYaw=0;
        this.targetPos=null;
    }

    private void tickSkill() {
        if (this.skillTick > 0) {
            this.skillTick--;
            this.dataTracker.set(SKILL_TICK, this.skillTick);
        }
        if (this.skillTick <= 0) {
            this.finishSkill();
            return;
        }
        switch (this.skill) {
            case 0 -> this.bulletSkill();
            case 1 -> this.laserSkill();
            case 2 -> this.summonSkill();
            case 3 -> this.pillarSkill();
            case 4 -> this.divineAuthoritySkill();
            case 5 -> this.rotatingBulletSkill();
            case 6 -> this.suppressionBulletSkill();
            case 7 -> this.holyLightSkill();
        }
    }

    private void finishSkill() {
        this.skill = -1;
        this.skillTick = calculateCooldownByDistance();
        this.cooldownTick = SKILL_COOLDOWN_MIN + this.random.nextInt(SKILL_COOLDOWN_MAX - SKILL_COOLDOWN_MIN + 1);
        this.dataTracker.set(SKILL_TICK, 0);
        this.dataTracker.set(ACTIVE_SKILL, -1);
    }

    private int calculateCooldownByDistance() {
        int base = SKILL_COOLDOWN_MIN
                + this.random.nextInt(SKILL_COOLDOWN_MAX - SKILL_COOLDOWN_MIN + 1);

        LivingEntity target = this.getTarget();
        if (target == null) {
            return base;
        }

        double dist = this.distanceTo(target);

        if (dist <= 8) {
            return 20;
        }
        if (dist >= 32) {
            return base;
        }

        double t = (dist - 8) / (32 - 8);
        return (int) Math.round(
                20 + (base - 20) * t);
    }
    private void bulletSkill() {
        int times = -(skillTick - SKILL_DURATIONS[0]);
        if (times <= 0) {
            return;
        }
        if (this.getTarget() == null) {
            return;
        }
        if (times>=20&&times % 10==0) {
            MissileEntity missileEntity=getMissileEntity(this,23,20,getDamageAmount(),
                    0,this,MissileModelType.TEXTURE,new AttackTypes(AttackTypes.AttackType.BULLET));
            missileEntity.setMissileModelType(MissileModelType.ITEM_TEXTURE,new Identifier("minecraft", "textures/item/diamond_sword"));
            missileEntity.setPos(this.getX(), this.getY()+1.0, this.getZ());
            missileEntity.lookAt(EntityAnchorArgumentType.EntityAnchor.EYES,getTarget().getEyePos());
            missileEntity.setTreadable(true);
            getWorld().spawnEntity(missileEntity);
        }
    }
    private void laserSkill() {
        int times = -(skillTick - SKILL_DURATIONS[1]);
        if (times <= 0) {
            return;
        }
        if (!(this.getWorld() instanceof ServerWorld serverWorld)) {
            return;
        }
        if (this.getTarget() == null) {
            return;
        }
        int cycleTick = (times - 1) % 80 + 1;
        if (cycleTick == 1) {
            targetPos = this.getPos();
            randomYaw = this.getRandom().nextFloat() * 360.0F;
            return;
        }
        if (targetPos == null) {
            return;
        }
        double yawRad = Math.toRadians(randomYaw);
        double fx = -Math.sin(yawRad);
        double fz = Math.cos(yawRad);
        double rx = Math.cos(yawRad);
        double rz = Math.sin(yawRad);
        final double LINE_LENGTH = 48.0;
        final int HALF_LINE_COUNT = 10;
        final int LINE_COUNT = HALF_LINE_COUNT * 2 + 1;
        final double LINE_GAP = 2.0;
        final double STEP = 1.0;
        final double half = LINE_LENGTH / 2.0;
        final double baseY = this.getAttackBaseY() + 0.5;
        final int PARTICLE_START = 2;

        if (cycleTick < PARTICLE_START + LINE_COUNT) {
            int lineIndex = cycleTick - PARTICLE_START - HALF_LINE_COUNT;
            double offset = lineIndex * LINE_GAP;
            double baseX = targetPos.x + rx * offset;
            double baseZ = targetPos.z + rz * offset;
            for (double d = -half; d <= half; d += STEP) {
                double x = baseX + fx * d;
                double z = baseZ + fz * d;
                serverWorld.spawnParticles(
                        ParticleTypes.END_ROD,
                        x, baseY, z-(this.inBossRoomArena?23:0),
                        1,
                        0.0, 0.0, 0.0,
                        0.0
                );
            }
            return;
        }
        final int LASER_START = 40;

        if (cycleTick >= LASER_START && cycleTick < LASER_START + LINE_COUNT) {
            int lineIndex = cycleTick - LASER_START - HALF_LINE_COUNT;
            double offset = lineIndex * LINE_GAP;
            double baseX = targetPos.x + rx * offset;
            double baseZ = targetPos.z + rz * offset;

            for (double d = -half; d <= half; d += STEP) {
                double x = baseX + fx * d;
                double z = baseZ + fz * d;

                MissileEntity laser = getMissileEntity(
                        this, 20, 40, this.getDamageAmount() / 2,
                        1, this, MissileModelType.VERTICAL_TEXTURE,
                        new AttackTypes(AttackTypes.AttackType.LAZY)
                );
                laser.setMissileModelType(MissileModelType.VERTICAL_TEXTURE,new Identifier(NekoAdventure.MOD_ID,
                        "entity/missile/horus_eye_laser.png"));

                laser.setPosition(x, baseY, z-(this.inBossRoomArena?23:0));
                laser.setTreadable(true);
                laser.setYaw((float) randomYaw);
                serverWorld.spawnEntity(laser);
            }
        }
    }

    private void summonSkill() {
        int times = -(skillTick - SKILL_DURATIONS[2]);
        if (times <= 0) {
            return;
        }
        if (this.getTarget() == null) {
            return;
        }
        if (times==10){
            int summoned = this.countSummoned();
            if (summoned >= SUMMON_LIMIT) {
                this.switchSkill();
                return;
            }
            int spawnCount = Math.min(3, SUMMON_LIMIT - summoned);
            this.summonJarGremlins(spawnCount);
        }
    }

    private void summonJarGremlins(int count) {
        for (int i = 0; i < count; i++) {
            JarGremlinEntity jarGremlinEntity = new JarGremlinEntity(ModEntities.JAR_GREMLIN, this.getWorld());
            jarGremlinEntity.addCommandTag(SUMMON_TAG);
            jarGremlinEntity.setPosition(this.getPos().x, this.getPos().y + 1.0, this.getPos().z);
            jarGremlinEntity.setVelocity(
                    this.getWorld().random.nextDouble() * 2 - 1,
                    this.getWorld().random.nextDouble(),
                    this.getWorld().random.nextDouble() * 2 - 1);
            jarGremlinEntity.velocityDirty = true;
            jarGremlinEntity.velocityModified = true;
            this.getWorld().spawnEntity(jarGremlinEntity);
        }
    }
    private int countSummoned() {
        return this.getWorld().getEntitiesByClass(JarGremlinEntity.class, this.getBoundingBox().expand(96.0D),
                entity -> entity.getCommandTags().contains(SUMMON_TAG)).size();
    }
    private void switchSkill() {
        this.skill = 0;
        this.skillTick = getSkillDuration(0);
        this.dataTracker.set(SKILL_TICK, this.skillTick);
        this.dataTracker.set(ACTIVE_SKILL, this.skill);
    }
    private void pillarSkill() {
        int times = -(skillTick - SKILL_DURATIONS[3]);
        if (times <= 0) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null) {
            return;
        }
        if (times==20){
            double y = this.getAttackBaseY();
            Vec3d bossPos = new Vec3d(this.getX(), y, this.getZ());
            Vec3d targetPos = new Vec3d(target.getX(), y, target.getZ());
            Vec3d delta = targetPos.subtract(bossPos);
            Vec3d dir = flat(delta);
            Vec3d side = new Vec3d(-dir.z, 0.0D, dir.x);
            double distance = delta.horizontalLength();
            int range;
            if (distance <= 12) {
                range =0;
            }
            else {
                range =1;
            }
            if (range == 0) {
                Vec3d center = bossPos.add(dir.multiply(1.0D));
                this.spawnPillar(center.add(side.multiply(1.5D)), range);
                this.spawnPillar(center.subtract(side.multiply(1.5D)), range);
            } else {
                this.spawnPillar(targetPos.add(side.multiply(18.0D)), range);
                this.spawnPillar(targetPos.subtract(side.multiply(18.0D)), range);
            }
        }
    }
    private void spawnPillar(Vec3d pos, int range) {
        MissileEntity pillar = getMissileEntity(this, 36, 40, this.getDamageAmount(),
                30 + range, this, MissileModelType.NULL, new AttackTypes(AttackTypes.AttackType.LAZY));
        pillar.setMissileModelType(MissileModelType.BLOCK_MODEL, Blocks.CHISELED_SANDSTONE);
        pillar.setHitboxSize(3.0f, 3.0F);
        pillar.setPosition(pos.x, pos.y-2.7, pos.z);
        pillar.setTreadable(true);
        if (range == 0) {
            pillar.setYaw(this.getYaw());
            if (inBossRoomArena){
                pillar.setYaw(-180);
            }
        }else {
            if (getTarget() != null) {
                pillar.lookAt(EntityAnchorArgumentType.EntityAnchor.EYES,getTarget().getPos());
            }
        }
        pillar.setPitch(0);
        this.getWorld().spawnEntity(pillar);
    }
    private static Vec3d flat(Vec3d vec) {
        Vec3d flat = new Vec3d(vec.x, 0.0D, vec.z);
        return flat.lengthSquared() < 1.0E-4D ? new Vec3d(0.0D, 0.0D, 1.0D) : flat.normalize();
    }

    private void divineAuthoritySkill() {
        int times = -(skillTick - SKILL_DURATIONS[4]);
        if (times <= 0) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null) {
            return;
        }
        List<PlayerEntity> players = this.getWorld().getEntitiesByClass(
                PlayerEntity.class,
                this.getBoundingBox().expand(64.0D),
                player -> player.isAlive()&&!player.isCreative()&&!player.isSpectator()
        );
        if (times == 1) {
            this.divineRule = this.random.nextInt(DIVINE_RULE_MESSAGES.length);
        }
        if (times <= 20) {
            String message = DIVINE_RULE_MESSAGES[this.divineRule];
            for (PlayerEntity player : players) {
                player.sendMessage(Text.literal(message), true);
            }
            if (times == 20) {
                this.divineStartPos.clear();
                this.divineJumpPunished.clear();
                this.divineGazePunished.clear();
                this.divinePushed.clear();
                for (PlayerEntity player : players) {
                    this.divineStartPos.put(player.getUuid(), player.getPos());
                }
            }
            return;
        }
        for (PlayerEntity player : players) {
            if (player.squaredDistanceTo(this) < 25.0D) {
                if (this.divinePushed.add(player.getUuid())) {
                    player.takeKnockback(1.5D, this.getX() - player.getX(), this.getZ() - player.getZ());
                    player.sendMessage(Text.literal("凡人莫再临限神诃！"), true);
                    player.damage(this.getDamageSources().mobAttack(this), this.getDamageAmount());
                }
            } else {
                this.divinePushed.remove(player.getUuid());
            }
            Vec3d startPos = this.divineStartPos.get(player.getUuid());
            if (startPos == null) {
                this.divineStartPos.put(player.getUuid(), player.getPos());
                continue;
            }
            switch (this.divineRule) {
                case 0 -> {
                    if (player.getPos().squaredDistanceTo(startPos) > 0.01D) {
                        player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 200, 4));
                        player.sendMessage(Text.literal("神告不从，神罚必行"),true);
                        player.setVelocity(0,-5,0);
                        player.velocityDirty=true;
                        player.velocityModified = true;
                        this.setTarget(player);
                    }
                }
                case 1 -> {
                    if (player.isOnGround()) {
                        this.divineJumpPunished.remove(player.getUuid());
                    } else if (this.divineJumpPunished.add(player.getUuid())) {
                        LightningEntity lightning = EntityType.LIGHTNING_BOLT.create(this.getWorld());
                        if (lightning != null) {
                            lightning.refreshPositionAfterTeleport(player.getPos());
                            this.getWorld().spawnEntity(lightning);
                            player.sendMessage(Text.literal("神告不从，神罚必行"),true);
                            player.damage(this.getDamageSources().mobAttack(this), this.getDamageAmount());
                            this.setTarget(player);
                        }
                    }
                }
                default -> {
                    if (this.isLookingAt(player)) {
                        if (this.divineGazePunished.add(player.getUuid())) {
                            player.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 400, 0));
                            player.sendMessage(Text.literal("神告不从，神罚必行"),true);
                            player.damage(this.getDamageSources().mobAttack(this), this.getDamageAmount());
                            this.setTarget(player);
                        }
                    } else {
                        this.divineGazePunished.remove(player.getUuid());
                    }
                }
            }
        }
    }
    
    private boolean isLookingAt(PlayerEntity player) {
        Vec3d toEntity = this.getEyePos().subtract(player.getEyePos());
        if (toEntity.lengthSquared() < 1.0E-4D) {
            return false;
        }
        double dot = player.getRotationVec(1.0F).dotProduct(toEntity.normalize());
        return dot > Math.cos(Math.toRadians(30.0D));
    }

    private void rotatingBulletSkill() {
        int times = -(skillTick - SKILL_DURATIONS[5]);
        if (times <= 0) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null) {
            return;
        }


        if (inBossRoomArena) {
            float rotation = (float) (75 * Math.cos((1.0 / 24.0) * times * 3.14));
            if (times%2==1) {
                for (int i=-1;i<=1;i++) {
                    this.playSound(SoundEvents.BLOCK_DISPENSER_LAUNCH, 1.0F, 0.5F);
                    MissileEntity missile = getMissileEntity(this, 48, 80, this.getDamageAmount(), 5, this,
                            MissileModelType.JOYEUSE, new AttackTypes(AttackTypes.AttackType.BULLET));
                    missile.setPitch(0);
                    missile.setYaw(180 + rotation+i*20);
                    missile.setPos(this.getX(), this.getAttackBaseY() + 1.0, this.getZ());
                    missile.setTreadable(true);
                    this.getWorld().spawnEntity(missile);
                }
            }
        }
        else {
            this.playSound(SoundEvents.BLOCK_DISPENSER_LAUNCH, 1.0F, 0.5F);
            MissileEntity missile = getMissileEntity(this, 48, 40, this.getDamageAmount(), 5, this,
                    MissileModelType.JOYEUSE, new AttackTypes(AttackTypes.AttackType.BULLET));
            missile.setPitch(0);
            missile.setYaw( (times - 20) * 5);
            missile.setPos(this.getX(), this.getAttackBaseY() + 1.0, this.getZ());
            missile.setTreadable(true);
            this.getWorld().spawnEntity(missile);
        }
    }

    private void suppressionBulletSkill() {
        int times = -(skillTick - SKILL_DURATIONS[6]);
        if (times <= 0) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null) {
            return;
        }

        if (times%10==0) {
            if (inBossRoomArena) {
                MissileEntity missile = getMissileEntity(
                        this, 32, 60, this.getDamageAmount(), 6, this,
                        MissileModelType.JOYEUSE, new AttackTypes(AttackTypes.AttackType.DELAY));
                missile.setPitch(0);
                missile.setPos(this.getX()-12+ (double) times/SKILL_DURATIONS[6] *24, getAttackBaseY()+1, this.getZ()-3);
                missile.setTreadable(true);
                getWorld().spawnEntity(missile);
            }
            else {
                final int count = 9;
                final double radius = 8.0;
                final double baseYaw = this.getYaw();
                final double baseY = this.getAttackBaseY() + 1.0;

                for (int i = 0; i < count; i++) {
                    double angleDeg = baseYaw + i * (360.0 / count);
                    double angleRad = Math.toRadians(angleDeg);
                    double dx = -Math.sin(angleRad);
                    double dz = Math.cos(angleRad);
                    double spawnX = this.getX() + dx * radius;
                    double spawnZ = this.getZ() + dz * radius;
                    MissileEntity missile = getMissileEntity(
                            this, 72, 40, this.getDamageAmount(), 6, this,
                            MissileModelType.JOYEUSE, new AttackTypes(AttackTypes.AttackType.DELAY));
                    missile.setPitch(0);
                    missile.setPos(spawnX, baseY, spawnZ);
                    missile.setTreadable(true);
                    getWorld().spawnEntity(missile);
                }
            }
        }
    }
    private void holyLightSkill() {
        int times = -(skillTick - SKILL_DURATIONS[7]);
        if (times <= 0) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null) {
            return;
        }
        if (!(getWorld() instanceof ServerWorld serverWorld)) {
            return;
        }
        int cycleTick = (times - 1) % 30 + 1;
        if (cycleTick == 1) {
            Vec3d dir = target.getEyePos().subtract(this.getEyePos());
            randomYaw = (float) Math.toDegrees(Math.atan2(-dir.x, dir.z));
            return;
        }
        if (cycleTick == 2) {
            int range = 32;
            double spacing = 1.0;
            double cubeSize = 0.5;
            Vec3d lookDirection = this.getRotation(randomYaw);
            double baseY = this.getAttackBaseY() + 1.0;
            for (int length = 1; length <= range; length++) {
                Vec3d tipPos = this.getPos().add(lookDirection.multiply(length * spacing - cubeSize / 2));
                serverWorld.spawnParticles(
                        ParticleTypes.END_ROD,
                        tipPos.x, baseY, tipPos.z,
                        1,
                        0.0, 0.0, 0.0,
                        0.0
                );
            }
        }
        if (cycleTick == 29){
            int range=32;
            double spacing = 1.0;
            double cubeSize = 0.5;
            for (int length = 1; length <= range; length++) {
                Vec3d mobPos = new Vec3d(this.getX(), this.getAttackBaseY() + 1.0, this.getZ());
                Vec3d lookDirection = this.getRotation(randomYaw);
                MissileEntity missile=getMissileEntity(this,range,skillTick+40,this.getDamageAmount(),7,this,
                        MissileModelType.TEXTURE,new AttackTypes(AttackTypes.AttackType.LAZY));
                missile.setTreadable(true);
                missile.setMissileModelType(MissileModelType.VERTICAL_TEXTURE,
                        new Identifier(NekoAdventure.MOD_ID,"entity/missile/horus_eye_laser.png"));

                Vec3d spawnPos = mobPos.add(lookDirection.multiply(length * spacing - cubeSize / 2));
                missile.setPos(spawnPos.x, this.getAttackBaseY() + 1.0, spawnPos.z);
                missile.setYaw((float) randomYaw);
                missile.setPitch(0);
                this.getWorld().spawnEntity(missile);
            }
        }
    }
    protected Vec3d getRotation(double yaw) {
        float f = (float) -10 * (float) (Math.PI / 180.0);
        float g = (float) (-yaw *(Math.PI / 180.0));
        float h = MathHelper.cos(g);
        float i = MathHelper.sin(g);
        float j = MathHelper.cos(f);
        float k = MathHelper.sin(f);
        return new Vec3d(i * j, -k, h * j);
    }
    public static int getSkillDuration(int skill) {
        if (skill < 0 || skill >= SKILL_DURATIONS.length) {
            return 0;
        }
        return SKILL_DURATIONS[skill];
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

    private MissileEntity getMissileEntity(Entity owner, int range, int time, double strength, int flag, Entity realOwner, MissileModelType missileModelType, AttackTypes attackType) {
        MissileEntity missileEntity=new MissileEntity(ModEntities.MISSILE,this.getWorld(),owner,attackType,false,range,time,strength,flag,realOwner);
        missileEntity.setMissileModelType(missileModelType);
        missileEntity.setYaw(this.getYaw());
        missileEntity.setPitch(0);
        return missileEntity;
    }
    protected float getDamageAmount() {
        return (float) this.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE);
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
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("Skill", this.skill);
        nbt.putInt("SkillTick", this.skillTick);
        nbt.putInt("CooldownTick", this.cooldownTick);
        nbt.putBoolean("SpawnChecked", this.spawnChecked);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.skill = nbt.contains("Skill") ? nbt.getInt("Skill") : -1;
        this.skillTick = nbt.getInt("SkillTick");
        this.cooldownTick = nbt.getInt("CooldownTick");
        this.spawnChecked = nbt.getBoolean("SpawnChecked");
        if (this.spawnChecked) {
            this.setAiDisabled(false);
        }
        if (getSkillDuration(this.skill) <= 0) {
            this.skill = -1;
            this.skillTick = 0;
        }

        if (this.hasCustomName()) {
            this.bossBar.setName(this.getDisplayName());
        }
        if (this.skill >= 0 && this.skillTick > 0) {
            this.dataTracker.set(SKILL_TICK, this.skillTick);
            this.dataTracker.set(ACTIVE_SKILL, this.skill);
        }
    }


}
