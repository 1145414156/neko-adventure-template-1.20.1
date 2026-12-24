package com.nekoadventure.api.entity.missile;

import com.nekoadventure.api.entity.missile.attackType.AttackTargetSelector;
import com.nekoadventure.api.entity.missile.attackType.AttackType;
import com.nekoadventure.api.entity.missile.attackType.AttackTypes;
import com.nekoadventure.api.tool.NekoAdventureConstants;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.*;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 弹幕实体抽象基类，供主模组与附属模组自定义弹幕实体时继承。
 * <p>
 * 基础逻辑（生命周期、移动、碰撞、伤害、数据同步、NBT 读写）全部为 final，子类不可修改；
 * 子类可以自定义的部分：
 * <ul>
 *     <li>模型：通过 {@link #setMissileModelType(MissileModelType, Identifier)}、{@link #setMissileModelType(MissileModelType, Block)}
 *     或 {@link #setMissileModelType(MissileModelType)} 设置 {@link MissileModelType} 及贴图/模型/方块；</li>
 *     <li>攻击逻辑：继承 {@link AttackType} 编写自定义运动方式并通过
 *     {@link AttackTypes#register(Identifier, AttackType)} 注册，再通过 {@link #setAttackType(AttackType)} 指定给弹幕。</li>
 * </ul>
 */
public abstract class AbstractMissileEntity extends Entity {
    public static final Identifier DEFAULT_MISSILE_TEXTURE =
            new Identifier(NekoAdventureConstants.MOD_ID, "textures/entity/missile/bullet.png");
    public static final Identifier DEFAULT_LASER_TEXTURE =
            new Identifier(NekoAdventureConstants.MOD_ID, "textures/entity/missile/brimstone0.png");
    private static final TrackedData<Integer> MISSILE_MODEL_TYPE =
            DataTracker.registerData(AbstractMissileEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Optional<UUID>> OWNER_UUID = DataTracker.registerData(AbstractMissileEntity.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);
    private static final TrackedData<Optional<UUID>> REAL_OWNER_UUID =
            DataTracker.registerData(AbstractMissileEntity.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);
    private static final TrackedData<Integer> FLAG =
            DataTracker.registerData(AbstractMissileEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> TIME =
            DataTracker.registerData(AbstractMissileEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Float> RANGE =
            DataTracker.registerData(AbstractMissileEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Integer> ATTACK_TYPE =
            DataTracker.registerData(AbstractMissileEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Float> INITIAL_YAW =
            DataTracker.registerData(AbstractMissileEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> INITIAL_PITCH =
            DataTracker.registerData(AbstractMissileEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> HITBOX_WIDTH =
            DataTracker.registerData(AbstractMissileEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> HITBOX_HEIGHT =
            DataTracker.registerData(AbstractMissileEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final String VISUAL_SEPARATOR = "|";
    private static final TrackedData<String> MISSILE_VISUAL =
            DataTracker.registerData(AbstractMissileEntity.class, TrackedDataHandlerRegistry.STRING);

    private double speed = 0;
    private AttackType attackType;
    private Entity owner;
    private Entity realOwner;
    private boolean isTreadable;
    private Vec3d lastOwnerPos;
    private LivingEntity markedEntity;
    private EntityDimensions hitboxDimensions;
    private double damage;
    private int lastEntityCheckTick = Integer.MIN_VALUE;
    private boolean lastEntityCheckHit;
    private int lastBlockCheckTick = Integer.MIN_VALUE;
    private boolean lastBlockCheckHit;

    // 攻击弹幕构造1
    protected AbstractMissileEntity(EntityType<? extends AbstractMissileEntity> entityType, World world, Entity owner,
                                    AttackType attackType, boolean isTreadable, double range, double time, double damage) {
        this(entityType, world, owner, attackType, isTreadable, range, time, damage, owner);
    }

    protected AbstractMissileEntity(EntityType<? extends AbstractMissileEntity> entityType, World world, Entity owner,
                                    AttackType attackType, boolean isTreadable, double range, double time, double damage,
                                    @Nullable Entity realOwner) {
        super(entityType, world);
        this.setOwner(owner);
        this.setAttackType(attackType);
        this.isTreadable = isTreadable;
        this.setRange(range);
        this.damage = damage;
        this.setTime((int) time);
        this.setNoGravity(true);
        this.noClip = true;
        this.speed = range / time;
        if (realOwner != null) {
            this.setRealOwner(realOwner);
        }
    }

    // 攻击弹幕构造2
    protected AbstractMissileEntity(EntityType<? extends AbstractMissileEntity> entityType, World world, Entity owner,
                                    AttackType attackType, boolean isTreadable, double range, double time, double damage, int flag) {
        this(entityType, world, owner, attackType, isTreadable, range, time, damage, flag, owner);
    }

    protected AbstractMissileEntity(EntityType<? extends AbstractMissileEntity> entityType, World world, Entity owner,
                                    AttackType attackType, boolean isTreadable, double range, double time, double damage, int flag,
                                    @Nullable Entity realOwner) {
        super(entityType, world);
        this.setOwner(owner);
        this.setAttackType(attackType);
        this.isTreadable = isTreadable;
        this.setRange(range);
        this.damage = damage;
        this.setTime((int) time);
        this.setNoGravity(true);
        this.noClip = true;
        this.speed = range / time;
        this.setFlag(flag);
        if (realOwner != null) {
            this.setRealOwner(realOwner);
        }
    }

    protected AbstractMissileEntity(EntityType<? extends AbstractMissileEntity> entityType, World world) {
        super(entityType, world);
        this.noClip = true;
    }

    @Override
    public final void tick() {
        super.tick();
        this.noClip = true;

        if (this.getWorld().isClient) {
            return;
        }
        if (this.age == 1) {
            this.setInitialYaw(this.getYaw());
            this.setInitialPitch(this.getPitch());
        }
        //主模组（impl 层）通过 API 钩子接入的每 tick 附加效果（如纸盒攻击道具）
        MissileHooks.applyServerTickEffects(this);
        Entity owner = this.getRealOwner();
        if (owner instanceof BulletEffectHandler handler) {
            handler.applyBulletEffect(this);
        }

        if (attackType != null) {
            attackType.executeMovement(this, this.getRange(), speed);
            this.move(MovementType.SELF, this.getVelocity());
            this.velocityModified = true;
            this.velocityDirty = true;

        }
        if (this.getRealOwner() == null) {
            this.kill();
            return;
        }
        if (this.age > 2000) {
            this.kill();
        }
        if (entityCheckCollision() && !this.isTreadable) {
            this.kill();
        }
        blockCheckCollision();
        if (this.age >= this.getTime()) {
            this.kill();
        }
    }

    public final boolean entityCheckCollision() {
        if (this.lastEntityCheckTick == this.age) {
            return this.lastEntityCheckHit;
        }
        this.lastEntityCheckTick = this.age;
        this.lastEntityCheckHit = doEntityCheckCollision();
        return this.lastEntityCheckHit;
    }

    private boolean doEntityCheckCollision() {
        Vec3d velocity = this.getVelocity();
        boolean stationary = velocity.lengthSquared() < 1.0E-6;
        Vec3d direction = stationary ? Vec3d.ZERO : velocity.normalize();
        double forwardExpand = stationary ? 0.0 : speed * 0.3;
        double expandX = Math.abs(direction.x) * forwardExpand + 0.1;
        double expandY = Math.abs(direction.y) * forwardExpand + 0.1;
        double expandZ = Math.abs(direction.z) * forwardExpand + 0.1;
        Entity realOwner = getRealOwner();
        DamageSource damageSource = this.getDamageSources().mobProjectile(this, null);
        if (realOwner instanceof LivingEntity livingOwner) {
            damageSource = this.getDamageSources().mobProjectile(this, livingOwner);
        }
        List<LivingEntity> targets;
        if (isTreadable) {
            targets = AttackTargetSelector.findTargets(
                    this, this.getBoundingBox().expand(expandX, expandY, expandZ));
        } else {
            targets = AttackTargetSelector.findHittableTargets(
                    this, this.getBoundingBox().expand(expandX, expandY, expandZ));
        }

        if (targets.isEmpty()) {
            return false;
        }
        boolean contacted = false;
        for (LivingEntity livingEntity : targets) {
            contacted |= livingEntity.isAlive();
            livingEntity.damage(damageSource, (float) damage);
        }
        if (!isTreadable) {
            return true;
        }
        return contacted;
    }

    public final boolean blockCheckCollision() {
        if (this.lastBlockCheckTick == this.age) {
            return this.lastBlockCheckHit;
        }
        this.lastBlockCheckTick = this.age;
        this.lastBlockCheckHit = doBlockCheckCollision();
        return this.lastBlockCheckHit;
    }

    private boolean doBlockCheckCollision() {
        if (this.getWorld().isClient) {
            return false;
        }
        AttackType attackType = this.getAttackType();
        if (attackType != null && attackType.canPassThroughBlocks()) {
            return false;
        }
        if (!this.getWorld().getBlockCollisions(this, this.getBoundingBox().expand(0.1)).iterator().hasNext()) {
            return false;
        }
        if (!isTreadable && (attackType == null || !attackType.survivesBlockCollision())) {
            this.kill();
        }
        return true;
    }

    @Override
    protected final void initDataTracker() {
        this.dataTracker.startTracking(MISSILE_MODEL_TYPE, MissileModelType.TEXTURE.ordinal());
        this.dataTracker.startTracking(OWNER_UUID, Optional.empty());
        this.dataTracker.startTracking(REAL_OWNER_UUID, Optional.empty());
        this.dataTracker.startTracking(FLAG, -1);
        this.dataTracker.startTracking(TIME, 1);
        this.dataTracker.startTracking(RANGE, 0.0f);
        this.dataTracker.startTracking(ATTACK_TYPE, -1);
        this.dataTracker.startTracking(INITIAL_YAW, 0.0f);
        this.dataTracker.startTracking(INITIAL_PITCH, 0.0f);
        this.dataTracker.startTracking(HITBOX_WIDTH, -1.0f);
        this.dataTracker.startTracking(HITBOX_HEIGHT, -1.0f);
        this.dataTracker.startTracking(MISSILE_VISUAL,
                DEFAULT_MISSILE_TEXTURE.toString() + VISUAL_SEPARATOR + "minecraft:air");
    }

    @Override
    public final void setNoGravity(boolean noGravity) {
        super.setNoGravity(true);
    }

    @Override
    protected final void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putInt("time", this.getTime());
        nbt.putInt("age", this.age);
        nbt.putDouble("speed", this.speed);
        nbt.putDouble("range", this.getRange());
        nbt.putInt("flag", this.getFlag());
        nbt.putDouble("damage", this.damage);
        nbt.putFloat("initialYaw", this.getInitialYaw());
        nbt.putFloat("initialPitch", this.getInitialPitch());

        nbt.putBoolean("isTreadable", this.isTreadable);
        nbt.putFloat("hitboxWidth", this.dataTracker.get(HITBOX_WIDTH));
        nbt.putFloat("hitboxHeight", this.dataTracker.get(HITBOX_HEIGHT));

        if (this.getOwner() != null) {
            nbt.putUuid("Owner", this.owner.getUuid());
        }
        if (this.getRealOwner() != null) {
            nbt.putUuid("RealOwner", this.getRealOwner().getUuid());
        }

        Identifier attackTypeName = AttackTypes.getName(this.attackType);
        if (attackTypeName != null) {
            nbt.putString("AttackType", attackTypeName.toString());
        }
        nbt.putString("MissileType", this.getMissileModelType().name());
        nbt.putString("MissileTexture", this.getMissileTexture().toString());
        nbt.putString("MissileBlock", Registries.BLOCK.getId(this.getMissileBlock()).toString());
    }

    @Override
    protected final void readCustomDataFromNbt(NbtCompound nbt) {
        this.setTime(nbt.getInt("time"));
        this.age = nbt.getInt("age");
        this.setFlag(nbt.getInt("flag"));
        this.setInitialYaw(nbt.getFloat("initialYaw"));
        this.setInitialPitch(nbt.getFloat("initialPitch"));

        this.setRange(nbt.getDouble("range"));
        this.damage = nbt.getDouble("damage");
        this.isTreadable = nbt.getBoolean("isTreadable");
        if (nbt.contains("hitboxWidth", NbtCompound.FLOAT_TYPE)) {
            this.setHitboxSize(nbt.getFloat("hitboxWidth"), nbt.getFloat("hitboxHeight"));
        }
        if (nbt.contains("speed", NbtCompound.DOUBLE_TYPE)) {
            this.speed = nbt.getDouble("speed");
        } else if (this.getTime() > 0) {
            this.speed = this.getRange() / this.getTime();
        }
        if (nbt.containsUuid("Owner")) {
            UUID ownerUuid = nbt.getUuid("Owner");
            this.dataTracker.set(OWNER_UUID, Optional.of(ownerUuid));
            if (this.getWorld() instanceof ServerWorld serverWorld) {
                Entity ownerEntity = serverWorld.getEntity(ownerUuid);
                if (ownerEntity != null) {
                    this.owner = ownerEntity;
                }
            }
        }
        if (nbt.containsUuid("RealOwner")) {
            UUID realOwnerUuid = nbt.getUuid("RealOwner");
            this.dataTracker.set(REAL_OWNER_UUID, Optional.of(realOwnerUuid));
            if (this.getWorld() instanceof ServerWorld serverWorld) {
                Entity realOwnerEntity = serverWorld.getEntity(realOwnerUuid);
                if (realOwnerEntity != null) {
                    this.realOwner = realOwnerEntity;
                }
            }
        }
        if (nbt.contains("AttackType", NbtCompound.STRING_TYPE)) {
            Identifier typeId = Identifier.tryParse(nbt.getString("AttackType"));
            AttackType attackType = AttackTypes.getByName(typeId);
            if (attackType != null) {
                this.setAttackType(attackType);
            } else {
                this.remove(RemovalReason.DISCARDED);
            }
        }
        if (nbt.contains("MissileType", NbtCompound.STRING_TYPE)) {
            try {
                this.setMissileModelType(MissileModelType.valueOf(nbt.getString("MissileType")));
            } catch (IllegalArgumentException ignored) {
            }
        }
        if (nbt.contains("MissileTexture", NbtCompound.STRING_TYPE)) {
            String raw = nbt.getString("MissileTexture");
            Identifier texture = raw.indexOf(':') >= 0
                    ? Identifier.tryParse(raw)
                    : Identifier.tryParse(NekoAdventureConstants.MOD_ID + ":textures/" + raw);
            if (texture != null) {
                this.setTrackedTextureString(texture.toString());
            }
        }
        if (nbt.contains("MissileBlock", NbtCompound.STRING_TYPE)) {
            Identifier blockId = Identifier.tryParse(nbt.getString("MissileBlock"));
            if (blockId != null) {
                this.setTrackedBlockString(blockId.toString());
            }
        }
        this.setNoGravity(true);
    }

    @Override
    public final boolean damage(DamageSource source, float amount) {
        return false;
    }

    @Override
    public final boolean isInvulnerable() {
        return true;
    }

    @Override
    public final boolean isInvulnerableTo(DamageSource damageSource) {
        return true;
    }

    @Override
    public final boolean isAttackable() {
        return false;
    }

    @Override
    public final boolean canAvoidTraps() {
        return true;
    }

    @Override
    public final boolean isFireImmune() {
        return true;
    }

    @Override
    public final boolean shouldRender(double distance) {
        return distance < 64.0 * 64.0;
    }

    @Override
    public final boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
        return false;
    }

    public final int getTime() {
        return this.dataTracker.get(TIME);
    }

    public final void setTime(int time) {
        this.dataTracker.set(TIME, time);
    }

    @Nullable
    public final Entity getOwner() {
        if (this.owner != null && !this.owner.isRemoved()) {
            return this.owner;
        }
        Optional<UUID> ownerUuid = this.dataTracker.get(OWNER_UUID);
        if (ownerUuid.isPresent()) {
            Entity resolvedOwner = this.resolveOwnerByUuid(ownerUuid.get());
            if (resolvedOwner != null) {
                this.owner = resolvedOwner;
                return resolvedOwner;
            }
        }
        return null;
    }

    @Nullable
    private Entity resolveOwnerByUuid(UUID ownerUuid) {
        World world = this.getWorld();
        if (world instanceof ServerWorld serverWorld) {
            return serverWorld.getEntity(ownerUuid);
        }
        return world.getEntitiesByClass(Entity.class, this.getBoundingBox().expand(128),
                entity -> entity.getUuid().equals(ownerUuid)).stream().findFirst().orElse(null);
    }

    @Nullable
    public final Entity getRealOwner() {
        if (this.realOwner != null && !this.realOwner.isRemoved()) {
            return this.realOwner;
        }
        Optional<UUID> realOwnerUuid = this.dataTracker.get(REAL_OWNER_UUID);
        if (realOwnerUuid.isPresent()) {
            Entity resolvedRealOwner = this.resolveOwnerByUuid(realOwnerUuid.get());
            if (resolvedRealOwner != null) {
                this.realOwner = resolvedRealOwner;
                return resolvedRealOwner;
            }
        }
        Entity current = this.getOwner();
        int depth = 0;
        while (current instanceof AbstractMissileEntity missileOwner && depth < 16) {
            Entity next = missileOwner.getOwner();
            if (next == null || next == current) break;
            current = next;
            depth++;
        }
        return current;
    }

    public final float getInitialYaw() {
        return this.dataTracker.get(INITIAL_YAW);
    }

    public final void setInitialYaw(float initialYaw) {
        this.dataTracker.set(INITIAL_YAW, initialYaw);
    }

    public final float getInitialPitch() {
        return this.dataTracker.get(INITIAL_PITCH);
    }

    public final void setInitialPitch(float initialPitch) {
        this.dataTracker.set(INITIAL_PITCH, initialPitch);
    }

    public final void setOwner(@Nullable Entity owner) {
        this.owner = owner;
        this.dataTracker.set(OWNER_UUID, owner != null ? Optional.of(owner.getUuid()) : Optional.empty());
        Entity inheritedRealOwner = owner instanceof AbstractMissileEntity missileOwner ? missileOwner.getRealOwner() : owner;
        if (inheritedRealOwner != null) {
            this.setRealOwner(inheritedRealOwner);
        }
    }

    public final void setRealOwner(@Nullable Entity realOwner) {
        this.realOwner = realOwner;
        this.dataTracker.set(REAL_OWNER_UUID, realOwner != null ? Optional.of(realOwner.getUuid()) : Optional.empty());
    }

    public final void setDamage(double damage) {
        this.damage = damage;
    }

    public final double getDamage() {
        return damage;
    }

    public final void resetAge() {
        this.age = 0;
        this.lastEntityCheckTick = Integer.MIN_VALUE;
        this.lastBlockCheckTick = Integer.MIN_VALUE;
    }

    public final double getSpeed() {
        return speed;
    }

    @Nullable
    public final AttackType getAttackType() {
        return AttackTypes.getById(this.dataTracker.get(ATTACK_TYPE));
    }

    public final void setMissileModelType(MissileModelType type) {
        this.setMissileModelType(type, (Identifier) null);
    }

    public final void setMissileModelType(MissileModelType type, @Nullable Identifier path) {
        this.dataTracker.set(MISSILE_MODEL_TYPE, type.ordinal());
        if (type == MissileModelType.TEXTURE) {
            this.setTrackedTextureString(
                    (path == null ? DEFAULT_MISSILE_TEXTURE : path).toString());
        } else if (type == MissileModelType.VERTICAL_TEXTURE) {
            this.setTrackedTextureString(
                    (path == null ? DEFAULT_LASER_TEXTURE : path).toString());
        } else if (type == MissileModelType.ITEM_TEXTURE) {
            this.setTrackedTextureString(
                    (path == null ? DEFAULT_MISSILE_TEXTURE : path).toString());
        } else if (type == MissileModelType.JSON_MODEL) {
            this.setTrackedTextureString(path == null ? "" : normalizeModelPath(path));
        }
    }

    public final void setMissileModelType(MissileModelType type, @Nullable Block block) {
        this.dataTracker.set(MISSILE_MODEL_TYPE, type.ordinal());
        if (type == MissileModelType.BLOCK_MODEL) {
            this.setTrackedBlockString(
                    block == null ? "minecraft:air" : Registries.BLOCK.getId(block).toString());
        }
    }

    public final MissileModelType getMissileModelType() {
        return MissileModelType.values()[this.dataTracker.get(MISSILE_MODEL_TYPE)];
    }

    private String getTrackedTextureString() {
        String visual = this.dataTracker.get(MISSILE_VISUAL);
        int separator = visual.indexOf(VISUAL_SEPARATOR);
        return separator >= 0 ? visual.substring(0, separator) : visual;
    }

    private String getTrackedBlockString() {
        String visual = this.dataTracker.get(MISSILE_VISUAL);
        int separator = visual.indexOf(VISUAL_SEPARATOR);
        return separator >= 0
                ? visual.substring(separator + VISUAL_SEPARATOR.length())
                : "minecraft:air";
    }

    private void setTrackedTextureString(String texture) {
        this.dataTracker.set(MISSILE_VISUAL,
                texture + VISUAL_SEPARATOR + this.getTrackedBlockString());
    }

    private void setTrackedBlockString(String blockId) {
        this.dataTracker.set(MISSILE_VISUAL,
                this.getTrackedTextureString() + VISUAL_SEPARATOR + blockId);
    }

    public final Identifier getMissileTexture() {
        Identifier texture = Identifier.tryParse(this.getTrackedTextureString());
        return texture != null ? texture : DEFAULT_MISSILE_TEXTURE;
    }

    @Nullable
    public final Identifier getMissileModel() {
        String raw = this.getTrackedTextureString();
        Identifier model = raw.isEmpty() ? null : Identifier.tryParse(raw);
        return model != null && !model.getPath().isEmpty() ? model : null;
    }


    //由于本人记性差而且又经常记错，所以特意做了一个方法用来做兼容(输入models/也可以计入)
    private static String normalizeModelPath(Identifier model) {
        String path = model.getPath();
        if (path.startsWith("models/")) {
            path = path.substring("models/".length());
        }
        Identifier normalized = path.isEmpty()
                ? null
                : Identifier.tryParse(model.getNamespace() + ":" + path);
        return normalized != null ? normalized.toString() : model.toString();
    }

    public final Block getMissileBlock() {
        Identifier blockId = Identifier.tryParse(this.getTrackedBlockString());
        return blockId != null ? Registries.BLOCK.get(blockId) : Blocks.AIR;
    }

    public final int getFlag() {
        return this.dataTracker.get(FLAG);
    }

    public final void setFlag(int flag) {
        this.dataTracker.set(FLAG, flag);
    }

    public final double getRange() {
        return this.dataTracker.get(RANGE);
    }

    public final void setRange(double range) {
        this.dataTracker.set(RANGE, (float) range);
    }

    public final void setAttackType(@Nullable AttackType attackType) {
        this.attackType = attackType;
        this.dataTracker.set(ATTACK_TYPE, AttackTypes.getId(attackType));
        this.lastOwnerPos = null;
        this.markedEntity = null;
    }

    @Nullable
    public final Vec3d getLastOwnerPos() {
        return this.lastOwnerPos;
    }

    public final void setLastOwnerPos(@Nullable Vec3d lastOwnerPos) {
        this.lastOwnerPos = lastOwnerPos;
    }

    @Nullable
    public final LivingEntity getMarkedEntity() {
        return this.markedEntity;
    }

    public final void setMarkedEntity(@Nullable LivingEntity markedEntity) {
        this.markedEntity = markedEntity;
    }

    public final void setTreadable(boolean isTreadable) {
        this.isTreadable = isTreadable;
    }

    public final boolean isTreadable() {
        return this.isTreadable;
    }

    public final void setHitboxSize(float width, float height) {
        this.dataTracker.set(HITBOX_WIDTH, width);
        this.dataTracker.set(HITBOX_HEIGHT, height);
        this.applyHitboxFromTracker();
    }

    private void applyHitboxFromTracker() {
        float width = this.dataTracker.get(HITBOX_WIDTH);
        float height = this.dataTracker.get(HITBOX_HEIGHT);
        this.hitboxDimensions = width > 0 && height > 0 ? EntityDimensions.fixed(width, height) : null;
        this.calculateDimensions();
        this.setBoundingBox(this.calculateBoundingBox());
    }

    @Override
    public final void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (HITBOX_WIDTH.equals(data) || HITBOX_HEIGHT.equals(data)) {
            this.applyHitboxFromTracker();
        }
    }

    @Override
    public final EntityDimensions getDimensions(EntityPose pose) {
        return this.hitboxDimensions != null ? this.hitboxDimensions : super.getDimensions(pose);
    }

    @Override
    protected final Box calculateBoundingBox() {
        return this.hitboxDimensions != null
                ? this.hitboxDimensions.getBoxAt(this.getPos())
                : super.calculateBoundingBox();
    }
}
