package com.nekoadventure.impl.entity.boss;

import com.nekoadventure.api.screenfx.ScreenEffects;
import com.nekoadventure.api.tool.NekoAdventureConstants;
import com.nekoadventure.impl.block.ModBlocks;
import com.nekoadventure.impl.effect.ModStatusEffects;
import com.nekoadventure.impl.entity.ModEntities;
import com.nekoadventure.api.entity.missile.AbstractMissileEntity;
import com.nekoadventure.impl.entity.missile.MissileEntity;
import com.nekoadventure.impl.item.ModItems;
import com.nekoadventure.api.item.nekoItem.AbstractNekoItem;
import com.nekoadventure.impl.item.other.NekoPackageItem;
import com.nekoadventure.api.tool.itemApart.SpawnRandomSoulItems;
import com.nekoadventure.impl.other.mobApart.AttackTypes;
import com.nekoadventure.api.entity.missile.BulletEffectHandler;
import com.nekoadventure.api.entity.missile.MissileModelType;
import com.nekoadventure.api.entity.missile.attackType.AttackType;
import com.nekoadventure.impl.particle.ModParticleTypes;
import com.nekoadventure.impl.sound.ModSoundEvents;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.*;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.*;

//为什么这个是greedy而不是greed呢，因为我在建模的时候习惯用形容词了，再改好麻烦的...，反正核心词是一样的啦qwq
//事先提醒一下这个boss的抢夺阶段也叫做Z阶段，所以说看到Z这个字母自动换算吧qwq
public class GreedyEntity extends HostileEntity implements Monster, BulletEffectHandler {
    // 0.破土 1.石化 2.穿刺 3.打击 4.压制 5.下压 6.剑刺 7.剑劈
    // 8.圣光一 9.掠夺 10.待机一 11.待机二 12.待机三
    private static final int[] SKILL_DURATIONS = {
            50, 80, 60, 150, 90, 90, 50, 60, 120, 80,
            60, 50, 30
    };
    //每个阶段保持的tick
    private static final int STAGE_DURATION_TICKS = 1200;
    //贪婪抢夺的斩杀线
    private static final double Z_TRIGGER_HEALTH = 8.0D;
    //贪婪抢完东西之后给玩家回复的血量
    private static final float Z_HEAL_HEALTH = 15.0F;
    //贪婪的物品栏位
    private static final int INVENTORY_SIZE = 27;
    private static final int TOTAL_INVENTORY_SLOTS = PlayerInventory.OFF_HAND_SLOT + 1;
    //贪婪锁定玩家的范围
    private static final double TARGET_RELOCK_RADIUS = 64.0D;
    //贪婪吸引物品掉落物的范围
    private static final double ITEM_ABSORB_RADIUS = 16.0D;
    //贪婪正常tp的最短和最长距离
    private static final double TP_MIN_DIST = 6.0D;
    private static final double TP_MAX_DIST = 12.0D;

    //贪婪近战tp的最短和最长距离
    private static final double SWORD_TP_MIN_DIST = 3.0D;
    private static final double SWORD_TP_MAX_DIST = 6.0D;

    //boss场地(BOSS_ROOM_BLOCK)检测与传送范围
    private static final int BOSS_ROOM_SCAN_RADIUS = 32;
    private static final int BOSS_ROOM_SCAN_VERTICAL = 7;
    private static final int BOSS_ROOM_SCAN_MAX_TRIES = 3;
    //boss场地为方形区域，这里是中心到场地边缘的半边长
    private static final double BOSS_ROOM_TP_RADIUS = 22.0D;

    //寻找安全传送落点的最大尝试次数与向下寻找地面的最大格数
    private static final int TP_SAFE_ATTEMPTS = 48;
    private static final int TP_GROUND_SCAN_DEPTH = 16;

    private static final TrackedData<Integer> GREEDY_STAGE =
            DataTracker.registerData(GreedyEntity.class, TrackedDataHandlerRegistry.INTEGER);

    // 各阶段的技能
    private static final int[] STAGE_1_SKILLS = {0, 1, 2};
    private static final int[] STAGE_2_SKILLS = {0, 1, 2, 4, 3, 5,7};
    private static final int[] STAGE_3_SKILLS = {0, 1, 2, 4, 3, 5, 6, 7};
    private static final int[] STAGE_4_SKILLS = {8};
    //debug
    private static final Set<Integer> SKILL_ANIMATIONS = Set.of(
            0, 1, 2, 3, 4, 5, 6, 7, 8
    );
    @Environment(EnvType.CLIENT)
    public final AnimationState SPAWN_ANI = new AnimationState();
    @Environment(EnvType.CLIENT)
    public final AnimationState BREAK_GROUND_ANI = new AnimationState();
    @Environment(EnvType.CLIENT)
    public final AnimationState PIERCE_ANI = new AnimationState();
    @Environment(EnvType.CLIENT)
    public final AnimationState HIT_ANI = new AnimationState();
    @Environment(EnvType.CLIENT)
    public final AnimationState SUPPRESS_ANI = new AnimationState();
    @Environment(EnvType.CLIENT)
    public final AnimationState PRESS_ANI = new AnimationState();
    @Environment(EnvType.CLIENT)
    public final AnimationState SWORD_STAB_ANI = new AnimationState();
    @Environment(EnvType.CLIENT)
    public final AnimationState SWORD_SHOCK_ANI = new AnimationState();
    @Environment(EnvType.CLIENT)
    public final AnimationState HOLY_1_ANI = new AnimationState();
    @Environment(EnvType.CLIENT)
    public final AnimationState LOOT_ANI = new AnimationState();
    @Environment(EnvType.CLIENT)
    public final AnimationState STATUE_ANI = new AnimationState();
    @Environment(EnvType.CLIENT)
    public final AnimationState IDLE1_ANI = new AnimationState();
    @Environment(EnvType.CLIENT)
    public final AnimationState IDLE2_ANI = new AnimationState();
    @Environment(EnvType.CLIENT)
    public final AnimationState IDLE3_ANI = new AnimationState();
    @Environment(EnvType.CLIENT)
    public final AnimationState DEATH_ANI = new AnimationState();
    private static final TrackedData<Integer> SPAWN_STATE =
            DataTracker.registerData(GreedyEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final int SPAWN_DURATION = 160;
    private int playedSpawnState = 0;
    private boolean isSpawning = false;
    private int spawnTick = 0;
    private boolean spawnChecked = false;
    private static final TrackedData<Integer> ACTIVE_ANIMATION =
            DataTracker.registerData(GreedyEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> DEATH_STATE =
            DataTracker.registerData(GreedyEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private int playedAnimation = -1;
    private int playedDeathState = 0;
    private boolean isDying = false;
    private int dyingTick = 0;
    @Nullable
    private DamageSource deathDamageSource = null;
    @Nullable
    private PlayerEntity deathAttackingPlayer = null;
    private int animationTick = 0;
    private int skillState = 0;
    private int skillStateTick = 0;
    private int skill = -1;
    private boolean pendingStageChange = false;
    private boolean nextIsHolyForStage4 = false;
    private boolean axisInitialized = false;
    @Nullable
    private BlockPos bossRoomBlockPos = null;
    private boolean bossRoomChecked = false;
    private int bossRoomScanCooldown = 0;
    private int bossRoomScanTries = 0;
    private Vec3d targetPos;
    //特别给技能:压制做的两个成员
    @Nullable
    private MissileEntity suppressPillarA = null;
    @Nullable
    private MissileEntity suppressPillarB = null;
    //计算距离用的
    @Nullable
    private Vec3d suppressTrailA = null;
    @Nullable
    private Vec3d suppressTrailB = null;
    //记录已触发过撞方块碎裂特效的雕像弹幕
    private final Set<MissileEntity> statueBlockBreakPlayed =
            Collections.newSetFromMap(new WeakHashMap<>());

    // ==================== LOOT 技能状态(也可以叫z阶段) ====================
    private boolean isLootSkill = false;
    private boolean lootStolen = false;
    private final List<ItemStack> stolenVisualStacks = new ArrayList<>();
    private int lootAttemptCooldown = 0;

    private int stageTimer = STAGE_DURATION_TICKS;
    @Nullable
    private Item lockedItemType = null;

    private final SimpleInventory lootInventory = new SimpleInventory(INVENTORY_SIZE);
    private final long[] slotOrder = new long[INVENTORY_SIZE];
    private long nextLootOrder = 1L;
    private static List<Item> nekoItemTexturePool;

    private final ServerBossBar bossBar = new ServerBossBar(
            this.getDisplayName(), BossBar.Color.YELLOW, BossBar.Style.PROGRESS);

    protected final DustParticleEffect GOLD = new DustParticleEffect(new Vector3f(1.0F, 0.84F, 0.0F), 1.0F);


    public GreedyEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
        this.experiencePoints = 100;
    }

    public static DefaultAttributeContainer.Builder createGreedyAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 1600.0D)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25D)
                .add(EntityAttributes.GENERIC_ARMOR, 10.0D)
                .add(EntityAttributes.GENERIC_ARMOR_TOUGHNESS, 12.0D)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 8.0D)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 64.0D)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void initGoals() {
        this.targetSelector.add(0, new ActiveTargetGoal<>(this, PlayerEntity.class, 10, false, false,
                livingEntity -> Math.abs(livingEntity.getY() - this.getY()) <= 32.0));
        this.goalSelector.add(1, new SwimGoal(this));
        this.goalSelector.add(2, new LookAtEntityGoal(this, PlayerEntity.class, 16.0F));
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(SPAWN_STATE, 0);
        this.dataTracker.startTracking(ACTIVE_ANIMATION, -1);
        this.dataTracker.startTracking(DEATH_STATE, 0);
        this.dataTracker.startTracking(GREEDY_STAGE, 1);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected boolean canStartRiding(Entity entity) {
        return false;
    }

    // ==================== 辅助方法 ==============================================

    private void sendScreenShake(float strength) {
        sendScreenShake(this.getBoundingBox().expand(32.0), strength);
    }
    private void sendScreenShake(Box box, float strength) {
        sendScreenShake(this.getWorld().getEntitiesByClass(PlayerEntity.class, box, p -> true),
                strength);
    }
    private void sendScreenShake(List<PlayerEntity> players, float strength) {
        for (PlayerEntity player : players) {
            if (player instanceof ServerPlayerEntity sp) {
                ScreenEffects.shake(sp, 1, strength);
            }
        }
    }

    public int getGreedyStage() {
        return this.dataTracker.get(GREEDY_STAGE);
    }
    public void setGreedyStage(int stage) {
        int clamped = MathHelper.clamp(stage, 1, 4);
        if (clamped == this.getGreedyStage()) {
            return;
        }
        this.dataTracker.set(GREEDY_STAGE, clamped);
        if (!this.getWorld().isClient) {
            this.onStageChanged(clamped);
        }
    }

    private void resetToStageOne() {
        this.isLootSkill = false;
        this.lootStolen = false;
        this.skill = -1;
        this.skillStateTick = 0;
        this.stolenVisualStacks.clear();
        this.equipStack(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        this.setGreedyStage(1);
        this.stageTimer = STAGE_DURATION_TICKS;
        this.pendingStageChange = false;
        this.nextIsHolyForStage4 = false;
        this.startIdle();
    }

    //算技能持续到哪个时间段了
    private int getSkillElapsed() {
        if (this.skill < 0 || this.skill >= SKILL_DURATIONS.length) {
            return 0;
        }
        return SKILL_DURATIONS[this.skill] - this.skillStateTick;
    }

    private double findGroundY(double x, double baseY, double z) {
        World world = this.getWorld();
        BlockPos.Mutable pos = BlockPos.ofFloored(x, baseY + 4.0, z).mutableCopy();
        for (int i = 0; i < 24; i++) {
            if (!world.getBlockState(pos).isAir()) {
                return pos.getY() + 1.0;
            }
            pos.move(Direction.DOWN);
        }
        return baseY;
    }

    private Identifier getGreedyModel(String modelId) {
        return new Identifier(NekoAdventureConstants.MOD_ID, "models/entity/missile/json_model/greedy/" + modelId);
    }

    private void damageEntitiesInFront(double range, double width, double height, float damage) {
        if (this.getWorld().isClient) return;
        Vec3d eyePos = this.getEyePos();
        Vec3d lookVec = this.getRotationVec(1.0F);
        Vec3d horizontalLook = new Vec3d(lookVec.x, 0, lookVec.z).normalize();
        if (horizontalLook.lengthSquared() < 1.0E-6) return;
        Vec3d leftVec = new Vec3d(-horizontalLook.z, 0, horizontalLook.x);
        if (this.getWorld() instanceof ServerWorld serverWorld) {
            DustParticleEffect gold = new DustParticleEffect(new Vector3f(1.0F, 0.84F, 0.0F), 1.2F);
            int arcPoints = Math.max(16, (int) (range * 8));
            for (int i = 0; i < arcPoints; i++) {
                double t = (double) i / (arcPoints - 1);

                double lateral = (t - 0.5) * width;
                double forward = range * Math.sin(Math.PI * t) * 0.5 + range * 0.5;
                double vertical = height * 0.3 * Math.sin(Math.PI * t);

                Vec3d pos = eyePos
                        .add(horizontalLook.multiply(forward))
                        .add(leftVec.multiply(lateral))
                        .add(0, vertical, 0);

                serverWorld.spawnParticles(gold, pos.x, pos.y, pos.z, 1, 0, 0, 0, 0);
            }
            serverWorld.spawnParticles(gold,
                    eyePos.x, eyePos.y, eyePos.z,
                    20, width * 0.3, height * 0.2, width * 0.3, 0.02);
            serverWorld.playSound(null,
                    eyePos.x, eyePos.y, eyePos.z,
                    SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP,
                    SoundCategory.PLAYERS,
                    1.0F, 1.0F);
        }

        Box searchBox = this.getBoundingBox().expand(range, height / 2.0, range);
        List<LivingEntity> entities = this.getWorld().getNonSpectatingEntities(LivingEntity.class, searchBox);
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
            for (int i = 0; i <= 8; i++) {
                MissileEntity missileEntity = getMissileEntity(this, 32, 20, this.getDamageAmount() / 2,
                        800, this);
                missileEntity.setMissileModelType(MissileModelType.JSON_MODEL, getGreedyModel("greedy_stone"));
                missileEntity.setYaw(i * 45);
                missileEntity.setPitch(this.getPitch());
                missileEntity.setAttackType(AttackTypes.BULLET);
                getWorld().spawnEntity(missileEntity);
            }
        }
    }

    //这个boss的flag为:(前两位代表技能ID，参考上面的技能ID+1)+(技能内部flag)     <四位数>
    //比如说1000就是第九个技能(掠夺)的技能弹幕
    // 0.破土 1.石化 2.穿刺 3.打击 4.压制 5.下压 6.剑刺 7.剑劈
    // 8.圣光一 9.掠夺 10.待机一 11.待机二 12.待机三

    private @NotNull MissileEntity getMissileEntity(Entity owner, double range, int time,
                                                    double strength, int flag, Entity realOwner) {
        AttackType bulletType = AttackTypes.LAZY;
        MissileEntity missile = new MissileEntity(ModEntities.MISSILE,
                owner.getWorld(),
                owner,
                bulletType,
                false,
                range,
                time,
                strength,
                flag,
                realOwner);
        missile.setMissileModelType(MissileModelType.ITEM_TEXTURE, new Identifier(NekoAdventureConstants.MOD_ID, "entity/missile/greedy_bullet"));
        return missile;
    }

    private Identifier randomNekoItemTexture() {
        if (nekoItemTexturePool == null) {
            nekoItemTexturePool = Registries.ITEM.stream()
                    .filter(item -> item instanceof AbstractNekoItem)
                    .toList();
        }
        if (nekoItemTexturePool.isEmpty()) {
            return new Identifier(NekoAdventureConstants.MOD_ID, "textures/entity/missile/greedy_bullet.png");
        }
        Identifier itemId = Registries.ITEM.getId(
                nekoItemTexturePool.get(this.random.nextInt(nekoItemTexturePool.size())));
        return new Identifier(itemId.getNamespace(), "textures/item/" + itemId.getPath() + ".png");
    }

    //====================================================================================


    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) {
            this.bodyYaw = this.getYaw();
            this.syncClientAnimations();
            return;
        }

        if (this.isDying) {
            this.bossBar.setPercent(0.0F);
            this.tickDeathAnimation();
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

        this.updateBossRoomBlock();
        this.updateFacing();

        this.absorbNearbyItems();
        this.checkVoluntaryHandover();

        this.applyAnimation();

        if (this.skillState == 0 || this.skillState == 1) {
            this.setVelocity(0, this.getVelocity().y, 0);
            this.getNavigation().stop();
        }

        this.applySkill();
    }
    //锁定视角
    private void updateFacing() {
        Vec3d facePos;
        if (this.targetPos != null) {
            facePos = this.targetPos;
            this.getLookControl().lookAt(facePos.x, facePos.y, facePos.z, 360.0F, 360.0F);
        } else {
            LivingEntity target = this.getTarget();
            if (target == null || !target.isAlive()) {
                return;
            }
            this.lookAtEntity(target, 360.0F, 360.0F);
            facePos = target.getEyePos();
        }
        double dx = facePos.x - this.getX();
        double dz = facePos.z - this.getZ();
        if (dx * dx + dz * dz < 1.0E-4D) {
            return;
        }
        float targetYaw = (float) (MathHelper.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        float delta = MathHelper.wrapDegrees(targetYaw - this.getYaw());
        float yaw = this.getYaw()
                + MathHelper.clamp(delta, -10.0F, 10.0F);
        this.setYaw(yaw);
        this.bodyYaw = yaw;
    }

    //吸物品
    private void absorbNearbyItems() {
        List<ItemEntity> items = this.getWorld().getEntitiesByClass(
                ItemEntity.class,
                this.getBoundingBox().expand(ITEM_ABSORB_RADIUS),
                e -> e.isAlive()
                        && !e.getStack().isEmpty()
                        && !(e.getStack().getItem() instanceof NekoPackageItem));
        if (items.isEmpty()) {
            return;
        }

        boolean changed = false;
        for (ItemEntity itemEntity : items) {
            if (itemEntity.isRemoved()) {
                continue;
            }
            ItemStack stack = itemEntity.getStack();
            if (stack.isEmpty() || stack.getItem() instanceof NekoPackageItem) {
                continue;
            }

            int before = stack.getCount();
            int inserted = this.insertWithFifo(stack.copy());
            if (inserted <= 0) {
                continue;
            }
            changed = true;

            if (inserted >= before) {
                itemEntity.discard();
            } else {
                stack.decrement(inserted);
                itemEntity.setStack(stack);
            }
        }

        if (changed) {
            this.lootInventory.markDirty();
        }
    }

    //检测玩家背包内是否还有这个物品
    private void checkVoluntaryHandover() {
        if (this.lootStolen) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (!(target instanceof PlayerEntity player) || !player.isAlive()) {
            return;
        }
        if (this.lockedItemType == null) {
            if (countDistinctItemTypes(player) > 0) {
                this.lockItemType();
            }
            return;
        }
        if (hasItemOfType(player, this.lockedItemType)) {
            return;
        }
        //TODO添加对话:抢夺

        if (this.isLootSkill) {
            this.equipStack(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            this.stolenVisualStacks.clear();
            this.isLootSkill = false;
            this.lootStolen = false;
            this.skill = -1;
            this.skillStateTick = 0;
        }
        this.lockedItemType = null;
        this.lockItemType();

        //TODO添加对话:斩杀
        if (this.lockedItemType == null) {
            this.executeTarget(player);
        }
        this.lootAttemptCooldown = 100;
        this.resetToStageOne();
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

        int activeAnimation = this.dataTracker.get(ACTIVE_ANIMATION);
        if (activeAnimation != this.playedAnimation) {
            this.stopAllAnimationStates();
            if (activeAnimation >= 0) {
                this.startAnimationState(activeAnimation);
            }
            this.playedAnimation = activeAnimation;
        }

        int deathState = this.dataTracker.get(DEATH_STATE);
        if (deathState != this.playedDeathState) {
            if (deathState == 1) {
                this.stopAllAnimationStates();
                SPAWN_ANI.stop();
                DEATH_ANI.start(this.age);
            } else {
                DEATH_ANI.stop();
            }
            this.playedDeathState = deathState;
        }
    }

    @Environment(EnvType.CLIENT)
    private void stopAllAnimationStates() {
        BREAK_GROUND_ANI.stop();
        PIERCE_ANI.stop();
        HIT_ANI.stop();
        SUPPRESS_ANI.stop();
        PRESS_ANI.stop();
        SWORD_STAB_ANI.stop();
        SWORD_SHOCK_ANI.stop();
        HOLY_1_ANI.stop();
        LOOT_ANI.stop();
        STATUE_ANI.stop();
        IDLE1_ANI.stop();
        IDLE2_ANI.stop();
        IDLE3_ANI.stop();
    }

    @Environment(EnvType.CLIENT)
    private void startAnimationState(int animationId) {
        switch (animationId) {
            case 0 -> BREAK_GROUND_ANI.start(this.age);
            case 1 -> STATUE_ANI.start(this.age);
            case 2 -> PIERCE_ANI.start(this.age);
            case 3 -> HIT_ANI.start(this.age);
            case 4 -> SUPPRESS_ANI.start(this.age);
            case 5 -> PRESS_ANI.start(this.age);
            case 6 -> SWORD_STAB_ANI.start(this.age);
            case 7 -> SWORD_SHOCK_ANI.start(this.age);
            case 8 -> HOLY_1_ANI.start(this.age);
            case 9 -> LOOT_ANI.start(this.age);
            case 10 -> IDLE1_ANI.start(this.age);
            case 11 -> IDLE2_ANI.start(this.age);
            case 12 -> IDLE3_ANI.start(this.age);
        }
    }

    private void playAnimation(int animationId) {
        if (this.getWorld().isClient || animationId < 0 || animationId >= SKILL_DURATIONS.length) {
            return;
        }
        this.animationTick = SKILL_DURATIONS[animationId];
        this.dataTracker.set(ACTIVE_ANIMATION, animationId);
    }

    public void playSkillAnimation(int animationId) {
        if (!SKILL_ANIMATIONS.contains(animationId)) {
            return;
        }
        this.playAnimation(animationId);
    }

    private void applyAnimation() {
        if (this.animationTick <= 0) {
            return;
        }
        this.animationTick--;
        if (this.animationTick == 0) {
            this.dataTracker.set(ACTIVE_ANIMATION, -1);
        }
    }
    protected void onStageChanged(int newStage) {
        BossBar.Color color = switch (newStage) {
            case 1 -> BossBar.Color.YELLOW;
            case 2 -> BossBar.Color.GREEN;
            case 3 -> BossBar.Color.RED;
            default -> BossBar.Color.PURPLE;
        };
        this.bossBar.setColor(color);

        if (newStage >= 4) {
            this.nextIsHolyForStage4 = false;
        }
    }
    private void applySkill() {
        if (this.shouldEnterLootSkill()) {
            this.startLootSkill();
            return;
        }

        this.initSkillAxisIfNeeded();
        this.tickStageTimer();

        if (this.skillStateTick > 0) {
            this.skillStateTick--;
            if (this.skillState == 1) {
                this.tickCurrentSkill();
            }
        }

        if (this.skillStateTick <= 0) {
            this.onStateFinished();
        }
    }

    private void initSkillAxisIfNeeded() {
        if (this.axisInitialized) {
            return;
        }
        this.axisInitialized = true;
        if (this.getGreedyStage() >= 4) {
            this.startSkill();
        } else {
            this.startIdle();
        }
    }

    private void tickStageTimer() {
        if (this.stageTimer > 0) {
            this.stageTimer--;
            if (this.stageTimer == 0) {
                if (this.skillState == 0) {
                    this.advanceStage();
                    this.stageTimer = STAGE_DURATION_TICKS;
                } else {
                    this.pendingStageChange = true;
                }
            }
        }
    }

    private void advanceStage() {
        int current = this.getGreedyStage();
        int next;
        if (current >= 4) {
            next = 2;
        } else if (current < 1) {
            next = 1;
        } else {
            next = current + 1;
        }
        this.setGreedyStage(next);
        this.stageTimer = STAGE_DURATION_TICKS;
    }

    private void onStateFinished() {
        this.targetPos = null;

        if (this.isLootSkill) {
            this.finishLootSkill();
            return;
        }

        if (this.pendingStageChange) {
            this.pendingStageChange = false;
            this.advanceStage();
            this.stageTimer = STAGE_DURATION_TICKS;
        }

        if (this.skillState == 0) {
            this.startSkill();
        } else {
            int stage = this.getGreedyStage();
            if (stage >= 4) {
                this.startSkill();
            } else {
                this.startIdle();
            }
        }
    }

    private void startIdle() {
        int stage = this.getGreedyStage();
        if (stage >= 4) {
            this.startSkill();
            return;
        }

        this.teleportNearTarget(-1);

        int animId;
        if (stage <= 1) {
            animId = 10;
        } else if (stage == 2) {
            animId = 11;
        } else {
            animId = 12;
        }

        this.skill = -1;
        this.skillState = 0;
        this.skillStateTick = SKILL_DURATIONS[animId];
        this.playAnimation(animId);
    }

    //技能抽取切换
    private void startSkill() {
        if (this.getTarget() == null) {
            this.skill = -1;
            this.skillState = 0;
            this.skillStateTick = 20;
            this.dataTracker.set(ACTIVE_ANIMATION, -1);
            return;
        }

        int stage = this.getGreedyStage();
        int chosen;
        if (stage >= 4) {
            if (this.nextIsHolyForStage4) {
                chosen = STAGE_4_SKILLS[this.random.nextInt(STAGE_4_SKILLS.length)];
            } else {
                chosen = STAGE_3_SKILLS[this.random.nextInt(STAGE_3_SKILLS.length)];
            }
            this.nextIsHolyForStage4 = !this.nextIsHolyForStage4;
        } else {
            chosen = pickRandomSkillForStage(stage);
        }

        // 0.破土 1.石化 2.穿刺 3.打击 4.压制 5.下压 6.剑刺 7.剑劈
        // 8.圣光一 9.掠夺 10.待机一 11.待机二 12.待机三

        this.skill = chosen;
        this.teleportNearTarget(this.skill);
        this.resetSuppressSkill();

        this.skillState = 1;
        this.skillStateTick = SKILL_DURATIONS[chosen];
        this.playSkillAnimation(chosen);
    }

    private int pickRandomSkillForStage(int stage) {
        int[] pool = switch (stage) {
            case 2 -> STAGE_2_SKILLS;
            case 3 -> STAGE_3_SKILLS;
            default -> STAGE_1_SKILLS;
        };
        return pool[this.random.nextInt(pool.length)];
    }

    private void tickCurrentSkill() {
        if (this.skill < 0 || this.skill >= SKILL_DURATIONS.length) {
            return;
        }
        switch (this.skill) {
            case 0 -> this.breakGroundSkill();
            case 1 -> this.statueSkill();
            case 2 -> this.pierceSkill();
            case 3 -> this.hitSkill();
            case 4 -> this.suppressSkill();
            case 5 -> this.pressSkill();
            case 6 -> this.swordStabSkill();
            case 7 -> this.swordShockSkill();
            case 8 -> this.holy1Skill();
            case 9 -> this.lootSkill();
        }
    }


    // ==================== LOOT 技能(z阶段) ====================

    private boolean shouldEnterLootSkill() {
        if (this.isLootSkill) {
            return false;
        }
        if (this.lootAttemptCooldown > 0) {
            this.lootAttemptCooldown--;
            return false;
        }
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        return target.getHealth() < Z_TRIGGER_HEALTH;
    }

    private void startLootSkill() {
        LivingEntity target = this.getTarget();
        if (target == null) {
            this.lootAttemptCooldown = 40;
            return;
        }

        this.relockTarget();
        this.teleportNearTarget(9);

        this.targetPos = null;

        if (this.lockedItemType == null) {
            this.lockItemType();
        }

        this.stolenVisualStacks.clear();
        this.equipStack(EquipmentSlot.MAINHAND, ItemStack.EMPTY);

        this.skill = 9;
        this.skillState = 1;
        this.skillStateTick = SKILL_DURATIONS[9];
        this.isLootSkill = true;
        this.lootStolen = false;
        this.pendingStageChange = false;

        this.setVelocity(0, this.getVelocity().y, 0);
        this.getNavigation().stop();

        this.playAnimation(9);
        //TODO对话：开始抢夺
    }

    private void lootSkill() {
        if (!this.isLootSkill) {
            return;
        }
        int elapsed = this.getSkillElapsed();
        if (elapsed <= 0) {
            return;
        }

        if (elapsed < 20) {
            LivingEntity target = this.getTarget();
            if (target instanceof PlayerEntity player && player.isAlive()) {
                player.teleport(player.getX(), player.getY() + 0.2D, player.getZ());
                player.setVelocity(Vec3d.ZERO);
                player.velocityDirty = true;
                player.velocityModified = true;
            }
            return;
        }
        if (elapsed == 20 && !this.lootStolen) {
            this.lootStolen = true;
            LivingEntity target = this.getTarget();
            if (!(target instanceof PlayerEntity player) || !player.isAlive()) {
                this.resetToStageOne();
                return;
            }

            if (player.getHealth() < Z_HEAL_HEALTH) {
                player.setHealth(Z_HEAL_HEALTH);
            }
            if (this.lockedItemType == null || !hasItemOfType(player, this.lockedItemType)) {
                this.executeTarget(player);
                this.lootAttemptCooldown = 60;
                this.resetToStageOne();
                return;
            }
            this.stealItems();
            player.setVelocity(0, -10, 0);
            player.velocityModified = true;
            player.velocityDirty = true;

            NekoAdventureConstants.LOGGER.info(
                    "GreedyEntity 窃取执行：种类={}",
                    Registries.ITEM.getId(this.lockedItemType));
            return;
        }

        //TODO：修副手显示bug
        if (elapsed >= 40 && elapsed <= SKILL_DURATIONS[9]) {
            if (!this.stolenVisualStacks.isEmpty()) {
                ItemStack display = this.stolenVisualStacks.get(0).copy();
                display.setCount(1);
                this.equipStack(EquipmentSlot.MAINHAND, display);
            }
        }
    }

    private void finishLootSkill() {
        this.equipStack(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        for (ItemStack stack : this.stolenVisualStacks) {
            if (!stack.isEmpty()) {
                this.insertWithFifo(stack.copy());
            }
        }
        this.stolenVisualStacks.clear();
        this.lootInventory.markDirty();

        this.isLootSkill = false;
        this.lootStolen = false;
        this.skill = -1;
        this.skillStateTick = 0;

        LivingEntity target = this.getTarget();
        if (target instanceof PlayerEntity player && player.isAlive()) {
            if (player.getHealth() < Z_HEAL_HEALTH) {
                player.setHealth(Z_HEAL_HEALTH);
            }
            this.lockedItemType = null;
            this.lockItemType();
            if (this.lockedItemType == null) {
                //TODO：斩杀
                this.executeTarget(player);
                this.lootAttemptCooldown = 60;
                this.resetToStageOne();
                return;
            }
        }
        this.resetToStageOne();
    }

    private static boolean hasItemOfType(PlayerEntity player, Item type) {
        PlayerInventory inv = player.getInventory();
        for (int i = 0; i < TOTAL_INVENTORY_SLOTS; i++) {
            ItemStack stack = inv.getStack(i);
            if (!stack.isEmpty() && stack.getItem() == type) {
                return true;
            }
        }
        return false;
    }

    // 目标重锁
    private void relockTarget() {
        LivingEntity current = this.getTarget();
        if (current instanceof PlayerEntity p
                && p.isAlive() && !p.isCreative() && !p.isSpectator()) {
            return;
        }

        List<PlayerEntity> candidates = this.getWorld().getEntitiesByClass(
                PlayerEntity.class,
                this.getBoundingBox().expand(TARGET_RELOCK_RADIUS),
                p -> p.isAlive() && !p.isCreative() && !p.isSpectator());
        if (candidates.isEmpty()) {
            return;
        }

        PlayerEntity best = null;
        int bestTypeCount = -1;
        double bestDistSq = Double.MAX_VALUE;

        for (PlayerEntity player : candidates) {
            int typeCount = countDistinctItemTypes(player);
            if (typeCount == 0) {
                continue;
            }
            double distSq = this.squaredDistanceTo(player);
            if (typeCount > bestTypeCount
                    || (typeCount == bestTypeCount && distSq < bestDistSq)) {
                bestTypeCount = typeCount;
                bestDistSq = distSq;
                best = player;
            }
        }

        if (best != null) {
            this.setTarget(best);
        }
    }
    private static int countDistinctItemTypes(PlayerEntity player) {
        PlayerInventory inv = player.getInventory();
        Set<Item> distinct = new HashSet<>();
        for (int i = 0; i < TOTAL_INVENTORY_SLOTS; i++) {
            ItemStack stack = inv.getStack(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.getItem() instanceof NekoPackageItem) {
                continue;
            }
            distinct.add(stack.getItem());
        }
        return distinct.size();
    }

    private void lockItemType() {
        this.lockedItemType = null;
        LivingEntity target = this.getTarget();
        if (!(target instanceof PlayerEntity player)) {
            return;
        }
        PlayerInventory inv = player.getInventory();
        Set<Item> distinct = new LinkedHashSet<>();
        for (int i = 0; i < TOTAL_INVENTORY_SLOTS; i++) {
            ItemStack stack = inv.getStack(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.getItem() instanceof NekoPackageItem) {
                continue;
            }
            distinct.add(stack.getItem());
        }
        if (distinct.isEmpty()) {
            return;
        }
        List<Item> list = new ArrayList<>(distinct);
        this.lockedItemType = list.get(this.random.nextInt(list.size()));
    }

    private void stealItems() {
        LivingEntity target = this.getTarget();
        if (!(target instanceof PlayerEntity player)) {
            return;
        }

        if (player.getHealth() < Z_HEAL_HEALTH) {
            player.setHealth(Z_HEAL_HEALTH);
        }

        if (this.lockedItemType == null) {
            this.executeTarget(player);
            return;
        }
        if (this.lockedItemType instanceof NekoPackageItem) {
            this.lockedItemType = null;
            this.executeTarget(player);
            return;
        }

        PlayerInventory inv = player.getInventory();
        int moved = 0;
        for (int i = 0; i < TOTAL_INVENTORY_SLOTS; i++) {
            ItemStack stack = inv.getStack(i);
            if (stack.isEmpty() || stack.getItem() != this.lockedItemType) {
                continue;
            }
            if (stack.getItem() instanceof NekoPackageItem) {
                continue;
            }
            this.stolenVisualStacks.add(stack.copy());
            moved += stack.getCount();
            clearInventorySlot(player, i);
        }

        if (moved == 0) {
            this.executeTarget(player);
            return;
        }
        //TODO对话：窃取成功
    }
    private static void clearInventorySlot(PlayerEntity player, int slot) {
        EquipmentSlot equipmentSlot = getEquipmentSlotByInventoryIndex(slot);
        if (equipmentSlot != null) {
            player.equipStack(equipmentSlot, ItemStack.EMPTY);
            return;
        }
        player.getInventory().setStack(slot, ItemStack.EMPTY);
    }

    @Nullable
    private static EquipmentSlot getEquipmentSlotByInventoryIndex(int slot) {
        if (slot == PlayerInventory.OFF_HAND_SLOT) {
            return EquipmentSlot.OFFHAND;
        }
        int armorIndex = slot - PlayerInventory.MAIN_SIZE;
        if (armorIndex >= 0 && armorIndex < 4) {
            return EquipmentSlot.fromTypeIndex(EquipmentSlot.Type.ARMOR, armorIndex);
        }
        return null;
    }

    private int insertWithFifo(ItemStack input) {
        if (input.isEmpty()) {
            return 0;
        }
        int remaining = input.getCount();
        int maxCount = Math.min(input.getMaxCount(), 64);

        for (int slot = 0; slot < INVENTORY_SIZE && remaining > 0; slot++) {
            ItemStack existing = this.lootInventory.getStack(slot);
            if (existing.isEmpty() || !ItemStack.areItemsEqual(existing, input)) {
                continue;
            }
            int space = maxCount - existing.getCount();
            if (space <= 0) {
                continue;
            }
            int add = Math.min(space, remaining);
            existing.increment(add);
            remaining -= add;
        }

        while (remaining > 0) {
            int emptySlot = this.findEmptySlot();
            if (emptySlot >= 0) {
                ItemStack placed = input.copy();
                placed.setCount(Math.min(maxCount, remaining));
                this.lootInventory.setStack(emptySlot, placed);
                this.slotOrder[emptySlot] = this.nextLootOrder++;
                remaining -= placed.getCount();
                continue;
            }

            int oldestSlot = this.findOldestSlot();
            if (oldestSlot < 0) {
                break;
            }
            ItemStack removed = this.lootInventory.getStack(oldestSlot);
            NekoAdventureConstants.LOGGER.info(
                    "GreedyEntity 背包已满，FIFO 删除最早槽位 {}：{} x{}",
                    oldestSlot,
                    removed.isEmpty() ? "empty" : Registries.ITEM.getId(removed.getItem()),
                    removed.getCount());
            this.lootInventory.setStack(oldestSlot, ItemStack.EMPTY);
            this.slotOrder[oldestSlot] = 0L;

            ItemStack placed = input.copy();
            placed.setCount(Math.min(maxCount, remaining));
            this.lootInventory.setStack(oldestSlot, placed);
            this.slotOrder[oldestSlot] = this.nextLootOrder++;
            remaining -= placed.getCount();
        }

        return input.getCount() - remaining;
    }

    private void executeTarget(LivingEntity target) {
        if (target == null || !target.isAlive()) {
            return;
        }
        NekoAdventureConstants.LOGGER.info(
                "GreedyEntity 斩杀 {}：没有可抢夺的物品",
                target.getName().getString());

        DamageSource source = this.getDamageSources().mobAttack(this);
        target.damage(source, Float.MAX_VALUE);
        if (target.isAlive()) {
            target.kill();
        }
    }

    private int findEmptySlot() {
        for (int slot = 0; slot < INVENTORY_SIZE; slot++) {
            if (this.lootInventory.getStack(slot).isEmpty()) {
                return slot;
            }
        }
        return -1;
    }

    private int findOldestSlot() {
        int oldest = -1;
        long oldestOrder = Long.MAX_VALUE;
        for (int slot = 0; slot < INVENTORY_SIZE; slot++) {
            if (this.lootInventory.getStack(slot).isEmpty()) {
                continue;
            }
            long order = this.slotOrder[slot];
            if (order > 0 && order < oldestOrder) {
                oldestOrder = order;
                oldest = slot;
            }
        }
        return oldest;
    }

    //放技能的tp
    private void teleportNearTarget(int skillId) {
        LivingEntity target = this.getTarget();
        if (target == null) {
            return;
        }
        double minDist;
        double maxDist;
        if (skillId == 6 || skillId == 7) {
            minDist = SWORD_TP_MIN_DIST;
            maxDist = SWORD_TP_MAX_DIST;
        } else {
            minDist = TP_MIN_DIST;
            maxDist = TP_MAX_DIST;
        }
        Vec3d destination = this.findSafeTeleportDestination(target, minDist, maxDist);
        if (destination == null) {
            return;
        }
        double tx = destination.x;
        double ty = destination.y;
        double tz = destination.z;
        Vec3d start = new Vec3d(this.getX(), this.getY() + 1.0, this.getZ());
        Vec3d end = new Vec3d(tx, ty + 1.0, tz);
        if (this.getWorld() instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(
                    ModParticleTypes.GREEDY_COIN,
                    start.x, start.y, start.z,
                    40,
                    0.4, 0.5, 0.4,
                    0.02
            );
            this.spawnPathParticles(serverWorld, start, end);
            serverWorld.spawnParticles(
                    ModParticleTypes.GREEDY_COIN,
                    end.x, end.y, end.z,
                    40,
                    0.4, 0.5, 0.4,
                    0.02
            );
        }
        MissileEntity statue = getMissileEntity(this, 30, 120, this.getDamageAmount() / 2, 1000, this);
        statue.setMissileModelType(MissileModelType.JSON_MODEL,
                this.getGreedyModel("greedy_summon_statue" + getRandom().nextInt(3)));
        statue.setTreadable(true);
        statue.setAttackType(AttackTypes.DELAY);
        statue.setHitboxSize(0.6f, 1.99f);
        statue.setPosition(start.x, this.getY() + 0.2, start.z);
        statue.setYaw(this.getYaw());
        statue.setPitch(0);
        getWorld().spawnEntity(statue);
        this.playSound(SoundEvents.ENTITY_ENDERMAN_TELEPORT, 1.0F, 1.0F);
        this.teleport(tx, ty, tz);
        this.playSound(SoundEvents.ENTITY_ENDERMAN_TELEPORT, 1.0F, 1.0F);
        this.setVelocity(0, 0, 0);
        this.getNavigation().stop();
    }

    private void updateBossRoomBlock() {
        if (this.bossRoomChecked) {
            return;
        }
        if (this.bossRoomScanCooldown > 0) {
            this.bossRoomScanCooldown--;
            return;
        }
        this.bossRoomScanCooldown = 20;
        this.bossRoomScanTries++;
        this.bossRoomBlockPos = this.findBossRoomBlock();
        if (this.bossRoomBlockPos != null || this.bossRoomScanTries >= BOSS_ROOM_SCAN_MAX_TRIES) {
            this.bossRoomChecked = true;
        }
    }

    @Nullable
    private BlockPos findBossRoomBlock() {
        BlockPos origin = this.getBlockPos();
        World world = this.getWorld();
        for (int dx = -BOSS_ROOM_SCAN_RADIUS; dx <= BOSS_ROOM_SCAN_RADIUS; dx++) {
            for (int dz = -BOSS_ROOM_SCAN_RADIUS; dz <= BOSS_ROOM_SCAN_RADIUS; dz++) {
                if (!world.isChunkLoaded((origin.getX() + dx) >> 4, (origin.getZ() + dz) >> 4)) {
                    continue;
                }
                for (int dy = -BOSS_ROOM_SCAN_VERTICAL; dy <= BOSS_ROOM_SCAN_VERTICAL; dy++) {
                    BlockPos pos = origin.add(dx, dy, dz);
                    if (world.getBlockState(pos).isOf(ModBlocks.BOSS_ROOM_BLOCK)) {
                        return pos;
                    }
                }
            }
        }
        return null;
    }
    @Nullable
    private Vec3d findSafeTeleportDestination(LivingEntity target, double minDist, double maxDist) {
        //目标在boss场地范围内时优先在场地内寻找落点，避免boss被传送到场地外
        boolean restrictToRoom = this.bossRoomBlockPos != null
                && this.isWithinBossRoomTeleportRadius(target.getX(), target.getZ());
        if (restrictToRoom) {
            Vec3d inRoom = this.searchSafeTeleportPos(target, minDist, maxDist, true);
            if (inRoom != null) {
                return inRoom;
            }
        }
        //目标被传送出场地或场地内找不到落点时，不限制范围直接跟随玩家
        Vec3d free = this.searchSafeTeleportPos(target, minDist, maxDist, false);
        if (free != null) {
            return free;
        }
        //安全落点全部失败时回退到旧逻辑，保证boss能跟随玩家传送
        double angle = this.random.nextDouble() * Math.PI * 2.0;
        double dist = minDist + this.random.nextDouble() * (maxDist - minDist);
        double tx = target.getX() + Math.cos(angle) * dist;
        double tz = target.getZ() + Math.sin(angle) * dist;
        double ty = this.findGroundY(tx, target.getY(), tz);
        return new Vec3d(tx, ty, tz);
    }

    @Nullable
    private Vec3d searchSafeTeleportPos(LivingEntity target, double minDist, double maxDist, boolean restrictToRoom) {
        for (int attempt = 0; attempt < TP_SAFE_ATTEMPTS; attempt++) {
            double angle = this.random.nextDouble() * Math.PI * 2.0;
            double dist = minDist + this.random.nextDouble() * (maxDist - minDist);
            double tx = target.getX() + Math.cos(angle) * dist;
            double tz = target.getZ() + Math.sin(angle) * dist;
            if (restrictToRoom && !this.isWithinBossRoomTeleportRadius(tx, tz)) {
                continue;
            }
            Vec3d safePos = this.findSafeTeleportPos(tx, target.getY(), tz);
            if (safePos != null) {
                return safePos;
            }
        }
        return null;
    }

    private boolean isWithinBossRoomTeleportRadius(double x, double z) {
        if (this.bossRoomBlockPos == null) {
            return true;
        }
        double dx = Math.abs(x - (this.bossRoomBlockPos.getX() + 0.5D));
        double dz = Math.abs(z - (this.bossRoomBlockPos.getZ() + 0.5D));
        return dx <= BOSS_ROOM_TP_RADIUS && dz <= BOSS_ROOM_TP_RADIUS;
    }

    //只检测方块碰撞，不把弹幕/雕像等实体当成阻挡，否则场上实体一多就永远找不到落点
    private boolean hasBlockCollision(Box box) {
        for (VoxelShape shape : this.getWorld().getBlockCollisions(null, box)) {
            if (!shape.isEmpty()) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    private Vec3d findSafeTeleportPos(double x, double baseY, double z) {
        World world = this.getWorld();
        double halfWidth = this.getWidth() / 2.0D;
        double height = this.getHeight();
        int minChunkX = MathHelper.floor(x - halfWidth) >> 4;
        int maxChunkX = MathHelper.floor(x + halfWidth) >> 4;
        int minChunkZ = MathHelper.floor(z - halfWidth) >> 4;
        int maxChunkZ = MathHelper.floor(z + halfWidth) >> 4;
        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (!world.isChunkLoaded(cx, cz)) {
                    return null;
                }
            }
        }
        int blockX = MathHelper.floor(x);
        int blockZ = MathHelper.floor(z);
        int startY = MathHelper.floor(baseY) + 2;
        int bottomY = world.getBottomY();
        for (int i = 0; i < TP_GROUND_SCAN_DEPTH; i++) {
            int y = startY - i;
            int floorY = y - 1;
            if (floorY < bottomY) {
                break;
            }
            BlockPos floorPos = new BlockPos(blockX, floorY, blockZ);
            if (!world.getBlockState(floorPos).isSolidBlock(world, floorPos)) {
                continue;
            }
            Box box = new Box(
                    x - halfWidth, y, z - halfWidth,
                    x + halfWidth, y + height, z + halfWidth
            );
            if (this.hasBlockCollision(box)) {
                continue;
            }
            return new Vec3d(x, y, z);
        }
        return null;
    }

    private void spawnPathParticles(ServerWorld world, Vec3d start, Vec3d end) {
        double distance = start.distanceTo(end);
        if (distance < 0.5) {
            return;
        }
        int samples = Math.max(4, (int) (distance / 0.5));

        for (int i = 1; i < samples; i++) {
            double t = (double) i / samples;
            double px = MathHelper.lerp(t, start.x, end.x);
            double py = MathHelper.lerp(t, start.y, end.y);
            double pz = MathHelper.lerp(t, start.z, end.z);
            world.spawnParticles(
                    GOLD,
                    px, py, pz,
                    10,
                    0.2, 0.2, 0.2,
                    0.01
            );
        }
    }




    private void breakGroundSkill() {
        int elapsed = this.getSkillElapsed();
        if (elapsed <= 0) {
            return;
        }

        if (elapsed == 10) {
            if (this.getTarget() != null) {
                targetPos = this.getTarget().getPos();
            }
            this.playSound(SoundEvents.BLOCK_STONE_BREAK, 32.0f, 1.0f);
            this.sendScreenShake(0.4f);
            return;
        }
        if (elapsed > 10 && elapsed <= 40 && this.targetPos != null) {
            Vec3d origin = this.getPos();
            Vec3d dir = this.targetPos.subtract(origin);
            double distance = dir.length();
            if (distance <= 0.5) {
                return;
            }
            Vec3d dirN = dir.normalize();

            int step = elapsed - 10;
            Vec3d spawnPos = origin.add(dirN.multiply(step));
            double groundY = this.findGroundY(spawnPos.x, spawnPos.y, spawnPos.z);

            boolean isLast = elapsed == 40;
            Identifier modelPath = isLast
                    ? this.getGreedyModel("greedy_stalagmite_end")
                    : this.getGreedyModel("greedy_stalagmite" + getRandom().nextInt(3));

            MissileEntity missile = getMissileEntity(this, 32, 20, this.getDamageAmount(),
                    100, this);
            missile.setPosition(spawnPos.x, groundY + 0.2, spawnPos.z);
            missile.setHitboxSize(!isLast ? 1.5f : 3.0f, !isLast ? (float) (0.5 + step * 0.05) : 3.0f);
            missile.setYaw(this.getYaw());
            missile.setTreadable(true);
            missile.setMissileModelType(MissileModelType.JSON_MODEL, modelPath);
            missile.setAttackType(AttackTypes.LAZY);
            getWorld().spawnEntity(missile);

            if (missile.getWorld() instanceof ServerWorld serverWorld) {
                serverWorld.spawnParticles(
                        GOLD,
                        spawnPos.x, groundY + 0.2, spawnPos.z,
                        30,
                        0.5, 0.5, 0.5,
                        0.02
                );
                serverWorld.spawnParticles(
                        ModParticleTypes.GREEDY_COIN,
                        spawnPos.x, groundY + 0.2, spawnPos.z,
                        3,
                        0.5, 0.5, 0.5,
                        0.02
                );
                serverWorld.playSound(
                        null,
                        spawnPos.x, groundY + 0.2, spawnPos.z,
                        SoundEvents.BLOCK_STONE_BREAK,
                        SoundCategory.BLOCKS,
                        16.0F,
                        0.8F + this.random.nextFloat() * 0.4F
                );
            }

            this.sendScreenShake(0.1f);
        }
    }

    private void statueSkill() {
        int elapsed = this.getSkillElapsed();
        if (elapsed <= 0) {
            return;
        }

        if (elapsed > 10 && elapsed % (2 * this.getGreedyStage()) == 1) {
            List<PlayerEntity> players = this.getWorld().getEntitiesByClass(
                    PlayerEntity.class,
                    this.getBoundingBox().expand(32.0),
                    p -> p.isAlive()
                            && !p.isCreative()
                            && !p.isSpectator()
                            && this.squaredDistanceTo(p) <= 32.0 * 32.0
            );
            if (players.isEmpty()) {
                return;
            }
            PlayerEntity chosen = players.get(this.random.nextInt(players.size()));
            MissileEntity statue = getMissileEntity(this, 32, 80, this.getDamageAmount(), 200, this);
            statue.setTreadable(true);
            statue.setAttackType(AttackTypes.LAZY);
            statue.setMissileModelType(MissileModelType.JSON_MODEL,
                    this.getGreedyModel("greedy_summon_statue" + getRandom().nextInt(3)));
            statue.setHitboxSize((float) (1.5 * this.getGreedyStage()), (float) (3.0 * this.getGreedyStage()));
            statue.setPosition(chosen.getPos().add(0, 7, 0));
            this.getWorld().spawnEntity(statue);
            this.getWorld().playSound(
                    null,
                    chosen.getX(), chosen.getY() + 7, chosen.getZ(),
                    SoundEvents.BLOCK_STONE_BREAK,
                    SoundCategory.BLOCKS,
                    16.0F,
                    0.8F + this.random.nextFloat() * 0.4F
            );
        }
    }

    private void pierceSkill() {
        int elapsed = this.getSkillElapsed();
        if (elapsed <= 0) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null) {
            return;
        }
        if (elapsed == 10) {
            targetPos = target.getPos();
            return;
        }
        if (elapsed == 19) {
            MissileEntity missileEntity = getMissileEntity(this, 48, 300,
                    this.getDamageAmount(), 300, this);
            missileEntity.setTreadable(true);
            missileEntity.setMissileModelType(MissileModelType.JSON_MODEL,
                    this.getGreedyModel("greedy_spine"));
            missileEntity.setYaw(getRandom().nextFloat() * 360);
            missileEntity.setPitch(getRandom().nextFloat() * 20 - 10);
            Vec3d basePos;
            if (this.targetPos != null) {
                basePos = this.targetPos;
            } else if (this.getTarget() != null) {
                basePos = this.getTarget().getPos();
            } else {
                return;
            }
            double groundY = this.findGroundY(basePos.x, basePos.y, basePos.z);
            missileEntity.setPosition(basePos.x, groundY - 3, basePos.z);
            missileEntity.setHitboxSize(1.0f, 6.0f);
            getWorld().spawnEntity(missileEntity);
            this.playSound(SoundEvents.BLOCK_STONE_PLACE, 8.0f, 1.0f);
            return;
        }
        if (elapsed >= 30 && elapsed < 34 && this.targetPos != null) {
            Vec3d origin = this.targetPos;
            Vec3d dir = target.getPos().subtract(origin);
            double distance = dir.length();
            if (distance <= 0.5) {
                return;
            }
            Vec3d dirN = dir.normalize();
            Vec3d horizontalDir = new Vec3d(dirN.x, 0, dirN.z);
            if (horizontalDir.lengthSquared() < 1.0E-4) {
                horizontalDir = new Vec3d(0, 0, 1);
            } else {
                horizontalDir = horizontalDir.normalize();
            }

            int stage = MathHelper.clamp(this.getGreedyStage(), 1, 4);
            double[] angles = switch (stage) {
                case 2 -> new double[]{0, 180};
                case 3 -> new double[]{0, 120, 240};
                case 4 -> new double[]{0, 90, 180, 270};
                default -> new double[]{0};
            };
            int step = elapsed - 30 + 1;

            for (double angleDeg : angles) {
                double angleRad = Math.toRadians(angleDeg);
                double cos = Math.cos(angleRad);
                double sin = Math.sin(angleRad);
                Vec3d offsetDir = new Vec3d(
                        horizontalDir.x * cos - horizontalDir.z * sin,
                        0,
                        horizontalDir.x * sin + horizontalDir.z * cos
                );
                Vec3d spawnPos = origin.add(offsetDir.multiply(step));
                double groundY = this.findGroundY(spawnPos.x, spawnPos.y, spawnPos.z);
                float yaw = (float) Math.toDegrees(Math.atan2(-offsetDir.x, offsetDir.z));
                float pitch = 0.0f;

                MissileEntity bullet = getMissileEntity(this, 32, 300, this.getDamageAmount(),
                        300, this);
                bullet.setPosition(spawnPos.x, groundY + 0.1, spawnPos.z);
                bullet.setYaw(yaw);
                bullet.setPitch(pitch);
                bullet.setHitboxSize(0.6f, 1.0f);
                bullet.setTreadable(true);
                bullet.setMissileModelType(MissileModelType.JSON_MODEL,
                        this.getGreedyModel("greedy_stalagmite" + getRandom().nextInt(3)));
                bullet.setAttackType(AttackTypes.LAZY);
                getWorld().spawnEntity(bullet);

                if (bullet.getWorld() instanceof ServerWorld serverWorld) {
                    serverWorld.spawnParticles(
                            GOLD,
                            spawnPos.x, spawnPos.y + 0.8, spawnPos.z,
                            15,
                            0.3, 0.3, 0.3,
                            0.02
                    );
                    serverWorld.spawnParticles(
                            ModParticleTypes.GREEDY_COIN,
                            spawnPos.x, spawnPos.y + 0.8, spawnPos.z,
                            2,
                            0.3, 0.3, 0.3,
                            0.02
                    );
                    serverWorld.playSound(
                            null,
                            spawnPos.x, spawnPos.y, spawnPos.z,
                            SoundEvents.BLOCK_AMETHYST_BLOCK_BREAK,
                            SoundCategory.BLOCKS,
                            8.0F,
                            1.0F + this.random.nextFloat() * 0.4F
                    );
                }
            }
        }
    }

    private void hitSkill() {
        int elapsed = this.getSkillElapsed();
        if (elapsed <= 0) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null) {
            return;
        }
        if (elapsed <= 10) {
            int stage = MathHelper.clamp(this.getGreedyStage(), 1, 4);
            Vec3d look = this.getRotationVec(1.0F);
            Vec3d lookH = new Vec3d(look.x, 0, look.z);
            if (lookH.lengthSquared() < 1.0E-4) {
                lookH = new Vec3d(0, 0, 1);
            } else {
                lookH = lookH.normalize();
            }
            Vec3d left = new Vec3d(-lookH.z, 0, lookH.x);
            Vec3d right = new Vec3d(lookH.z, 0, -lookH.x);
            Vec3d origin = this.getPos();
            for (int i = 0; i < stage; i++) {
                double offset = 1.0 + i * 1.0;
                Vec3d sideDir = this.random.nextBoolean() ? left : right;
                spawnHitBullet(origin.add(sideDir.multiply(offset)), target);
            }
        }
    }

    private void spawnHitBullet(Vec3d spawnPos, LivingEntity target) {
        double groundY = this.findGroundY(spawnPos.x, spawnPos.y, spawnPos.z);
        Vec3d spawnEye = new Vec3d(spawnPos.x, groundY + 1.0, spawnPos.z);
        Vec3d dir = target.getEyePos().subtract(spawnEye).normalize();
        float yaw = (float) Math.toDegrees(Math.atan2(-dir.x, dir.z));
        float pitch = (float) -Math.toDegrees(Math.asin(dir.y));

        MissileEntity bullet = getMissileEntity(this, 64, 50 + getRandom().nextInt(140), this.getDamageAmount(),
                400, this);
        bullet.setPosition(spawnPos.x, groundY + 0.5 + getRandom().nextFloat() * 2.0, spawnPos.z);
        bullet.setYaw(yaw);
        bullet.setPitch(pitch);
        bullet.setTreadable(true);
        bullet.setMissileModelType(MissileModelType.ITEM_TEXTURE, randomNekoItemTexture());
        bullet.setAttackType(AttackTypes.DELAY);
        getWorld().spawnEntity(bullet);

        if (bullet.getWorld() instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(
                    GOLD,
                    spawnPos.x, groundY + 0.5, spawnPos.z,
                    15,
                    0.3, 0.3, 0.3,
                    0.02
            );
            serverWorld.spawnParticles(
                    ModParticleTypes.GREEDY_COIN,
                    spawnPos.x, groundY + 0.5, spawnPos.z,
                    2,
                    0.3, 0.3, 0.3,
                    0.02
            );
            serverWorld.playSound(
                    null,
                    spawnPos.x, groundY + 0.5, spawnPos.z,
                    SoundEvents.BLOCK_STONE_BREAK,
                    SoundCategory.BLOCKS,
                    8.0F,
                    1.0F + this.random.nextFloat() * 0.4F
            );
        }
    }

    private void pressSkill() {
        int elapsed = this.getSkillElapsed();
        if (elapsed <= 0) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null) {
            return;
        }
        Vec3d bossPos = this.getPos();
        Vec3d focusPos = bossPos.add(0, 10, 0);
        if (elapsed <= 15) {
            final int PER_TICK = 3;
            int flyTime = Math.max(1, 15 - elapsed);
            for (int i = 0; i < PER_TICK; i++) {
                double angle = this.random.nextDouble() * Math.PI * 2.0;
                double dist = 4.0 + this.random.nextDouble() * 4.0;
                double sx = bossPos.x + Math.cos(angle) * dist;
                double sz = bossPos.z + Math.sin(angle) * dist;
                double groundY = this.findGroundY(sx, bossPos.y, sz);
                Vec3d spawnPos = new Vec3d(sx, groundY + 1.0, sz);

                Vec3d toFocus = focusPos.subtract(spawnPos);
                double distance = toFocus.length();
                if (distance <= 0.5) {
                    continue;
                }
                Vec3d dir = toFocus.normalize();
                float yaw = (float) Math.toDegrees(Math.atan2(-dir.x, dir.z));
                float pitch = (float) -Math.toDegrees(Math.asin(dir.y));

                MissileEntity bullet = getMissileEntity(this, distance, flyTime,
                        this.getDamageAmount() / 4, 401, this);
                bullet.setPosition(spawnPos);
                bullet.setYaw(yaw);
                bullet.setPitch(pitch);
                bullet.setHitboxSize(1.0f, 1.0f);
                bullet.setTreadable(true);
                bullet.setMissileModelType(MissileModelType.JSON_MODEL,
                        this.getGreedyModel("greedy_stone"));
                bullet.setAttackType(AttackTypes.BULLET);
                getWorld().spawnEntity(bullet);
                getWorld().playSound(
                        null,
                        spawnPos.x, spawnPos.y, spawnPos.z,
                        SoundEvents.BLOCK_STONE_PLACE,
                        SoundCategory.BLOCKS,
                        6.0F,
                        0.9F + this.random.nextFloat() * 0.3F
                );
            }
            float bigSize = switch (elapsed) {
                case 5 -> 3.0f;
                case 10 -> 6.0f;
                case 13 -> 10.0f;
                default -> 1.0f;
            };
            MissileEntity big = getMissileEntity(this, 32, elapsed == 13 ? 63 : 5,
                    this.getDamageAmount(), 400, this);
            big.setPosition(focusPos);
            big.setHitboxSize(bigSize, bigSize);
            big.setTreadable(true);
            big.setMissileModelType(MissileModelType.JSON_MODEL,
                    this.getGreedyModel("greedy_stone"));
            big.setAttackType(AttackTypes.LAZY);
            getWorld().spawnEntity(big);

            if (this.getWorld() instanceof ServerWorld serverWorld) {
                serverWorld.spawnParticles(
                        GOLD,
                        focusPos.x, focusPos.y, focusPos.z,
                        (int) (bigSize * 15),
                        bigSize * 0.3, bigSize * 0.3, bigSize * 0.3,
                        0.05
                );
                serverWorld.playSound(
                        null,
                        focusPos.x, focusPos.y, focusPos.z,
                        SoundEvents.BLOCK_STONE_BREAK,
                        SoundCategory.BLOCKS,
                        16.0F,
                        0.6F + this.random.nextFloat() * 0.2F
                );
            }
        }
        if (elapsed == 75) {
            Vec3d spawnPos = this.getPos().add(0, 10, 0);
            Vec3d toTarget = target.getEyePos().subtract(spawnPos);
            double distance = toTarget.length();
            if (distance <= 0.5) {
                return;
            }
            Vec3d dir = toTarget.normalize();
            float yaw = (float) Math.toDegrees(Math.atan2(-dir.x, dir.z));
            float pitch = (float) -Math.toDegrees(Math.asin(dir.y));

            MissileEntity missile = getMissileEntity(this, 64, 100, this.getDamageAmount() * 2,
                    601, this);
            missile.setPosition(spawnPos);
            missile.setYaw(yaw);
            missile.setPitch(pitch);
            missile.setHitboxSize(12.0f, 12.0f);
            missile.setTreadable(true);
            missile.setAttackType(AttackTypes.BULLET);
            missile.setMissileModelType(MissileModelType.JSON_MODEL,
                    this.getGreedyModel("greedy_stone"));
            getWorld().spawnEntity(missile);
        }
    }

    private void suppressSkill() {
        int elapsed = this.getSkillElapsed();
        if (elapsed <= 0) {
            return;
        }
        if (elapsed == 26) {
            LivingEntity target = this.getTarget();
            Vec3d center = target != null ? target.getPos() : this.getPos();
            double angle = this.random.nextDouble() * Math.PI * 2.0;
            double dist = 1.0 + Math.sqrt(this.random.nextDouble()) * 9.0;
            Vec3d point = center.add(Math.cos(angle) * dist, 0.0, Math.sin(angle) * dist);
            MissileEntity pillar = this.createSuppressPillar(point);
            this.suppressPillarA = pillar;
            this.spawnSuppressBurst(pillar.getPos(), 40, 6, 10.0f);
            return;
        }
        if (elapsed == 44) {
            double angle = this.random.nextDouble() * Math.PI * 2.0;
            double dist = 1.0 + Math.sqrt(this.random.nextDouble()) * 9.0;
            Vec3d point = this.getPos().add(Math.cos(angle) * dist, 0.0, Math.sin(angle) * dist);
            MissileEntity pillar = this.createSuppressPillar(point);
            this.suppressPillarB = pillar;
            this.spawnSuppressBurst(pillar.getPos(), 40, 6, 10.0f);
            return;
        }
        if (elapsed == 58) {
            this.finishSuppressSkill();
        }
    }

    private MissileEntity createSuppressPillar(Vec3d pos) {
        double groundY = this.findGroundY(pos.x, pos.y, pos.z);
        MissileEntity pillar = getMissileEntity(this, 32, 200, this.getDamageAmount(), 300, this);
        pillar.setPosition(pos.x, groundY + 0.1, pos.z);
        pillar.setYaw(this.random.nextFloat() * 360.0f);
        pillar.setPitch(0.0f);
        pillar.setHitboxSize(1.0f, 1.0f);
        pillar.setTreadable(true);
        pillar.setMissileModelType(MissileModelType.JSON_MODEL,
                this.getGreedyModel("greedy_stalagmite" + getRandom().nextInt(3)));
        pillar.setAttackType(AttackTypes.LAZY);
        this.getWorld().spawnEntity(pillar);
        return pillar;
    }
    private void spawnSuppressBurst(Vec3d pos, int goldCount, int coinCount, float volume) {
        if (this.getWorld() instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(GOLD, pos.x, pos.y + 0.8, pos.z,
                    goldCount, 0.4, 0.6, 0.4, 0.05);
            serverWorld.spawnParticles(ModParticleTypes.GREEDY_COIN, pos.x, pos.y + 0.8, pos.z,
                    coinCount, 0.4, 0.6, 0.4, 0.05);
            serverWorld.playSound(null, pos.x, pos.y, pos.z, SoundEvents.BLOCK_AMETHYST_BLOCK_BREAK,
                    SoundCategory.BLOCKS, volume, 0.8F + this.random.nextFloat() * 0.4F);
        }
    }

    private void finishSuppressSkill() {
        MissileEntity pillarA = this.suppressPillarA;
        MissileEntity pillarB = this.suppressPillarB;
        this.suppressPillarA = null;
        this.suppressPillarB = null;
        if (pillarA == null || pillarB == null || pillarA.isRemoved() || pillarB.isRemoved()) {
            return;
        }
        Vec3d pointA = pillarA.getPos();
        Vec3d pointB = pillarB.getPos();
        if (pointA.distanceTo(pointB) > 24.0) {
            this.launchSuppressPillar(pillarA, 600);
            this.launchSuppressPillar(pillarB, 601);
        } else {
            this.buildSuppressBorder(pointA, pointB);
        }
    }

    private void buildSuppressBorder(Vec3d pointA, Vec3d pointB) {
        double minX = Math.min(pointA.x, pointB.x);
        double maxX = Math.max(pointA.x, pointB.x);
        double minZ = Math.min(pointA.z, pointB.z);
        double maxZ = Math.max(pointA.z, pointB.z);
        Set<BlockPos> placed = new HashSet<>();
        placed.add(BlockPos.ofFloored(pointA.x, pointA.y, pointA.z));
        placed.add(BlockPos.ofFloored(pointB.x, pointB.y, pointB.z));
        List<Vec3d> borderPoints = new ArrayList<>();
        for (double x = minX; x <= maxX + 1.0E-4; x += 1.0) {
            borderPoints.add(new Vec3d(x, pointA.y, minZ));
            borderPoints.add(new Vec3d(x, pointA.y, maxZ));
        }
        for (double z = minZ; z <= maxZ + 1.0E-4; z += 1.0) {
            borderPoints.add(new Vec3d(minX, pointA.y, z));
            borderPoints.add(new Vec3d(maxX, pointA.y, z));
        }
        for (Vec3d point : borderPoints) {
            if (!placed.add(BlockPos.ofFloored(point.x, point.y, point.z))) {
                continue;
            }
            MissileEntity pillar = this.createSuppressPillar(point);
            this.spawnSuppressBurst(pillar.getPos(), 10, 1, 4.0f);
        }
        Vec3d center = pointA.add(pointB).multiply(0.5);
        if (this.getWorld() instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(GOLD, center.x, center.y + 0.8, center.z,
                    60, 1.0, 0.6, 1.0, 0.06);
            serverWorld.playSound(null, center.x, center.y, center.z, SoundEvents.BLOCK_STONE_BREAK,
                    SoundCategory.BLOCKS, 16.0f, 0.7f);
        }
    }

    private void launchSuppressPillar(MissileEntity pillar, int flag) {
        Vec3d start = pillar.getPos();
        pillar.remove(RemovalReason.KILLED);
        LivingEntity target = this.getTarget();
        Vec3d aimPos = target != null ? target.getEyePos() : this.getEyePos();
        Vec3d direction = aimPos.subtract(start);
        double distance = direction.length();
        if (distance <= 0.5) {
            return;
        }
        direction = direction.normalize();
        float yaw = (float) Math.toDegrees(Math.atan2(-direction.x, direction.z));
        float pitch = (float) -Math.toDegrees(Math.asin(direction.y));

        MissileEntity launched = getMissileEntity(this, distance + 6.0, 10,
                this.getDamageAmount(), flag, this);
        launched.setPosition(start);
        launched.setYaw(yaw);
        launched.setPitch(pitch);
        launched.setHitboxSize(1.0f, 1.0f);
        launched.setMissileModelType(MissileModelType.JSON_MODEL,
                this.getGreedyModel("greedy_stalagmite" + getRandom().nextInt(3)));
        launched.setAttackType(AttackTypes.BULLET);
        this.getWorld().spawnEntity(launched);
        if (flag == 600) {
            this.suppressTrailA = start;
        } else {
            this.suppressTrailB = start;
        }
        this.spawnSuppressBurst(start, 50, 8, 12.0f);
    }

    private void resetSuppressSkill() {
        this.suppressPillarA = null;
        this.suppressPillarB = null;
        this.suppressTrailA = null;
        this.suppressTrailB = null;
    }

    private void swordStabSkill() {
        int elapsed = this.getSkillElapsed();
        if (elapsed <= 0) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null) {
            return;
        }

        if (elapsed >= 10 && elapsed <= 13) {
            double yawRad = Math.toRadians(this.getYaw());
            Vec3d forward = new Vec3d(
                    -Math.sin(yawRad),
                    0.0,
                    Math.cos(yawRad)
            ).normalize();
            Vec3d right = forward.crossProduct(new Vec3d(0.0, 1.0, 0.0)).normalize();
            Vec3d handPos = this.getPos()
                    .add(0.0, this.getHeight() * 0.5, 0.0)
                    .add(right.multiply(this.getWidth() * 0.5 + 0.15));
            for (int i = 0; i < 4; i++) {
                double offset = (elapsed - 10) * 1.0 + i * 0.25;

                Vec3d base = handPos.add(forward.multiply(offset));
                Identifier modelPath = this.getGreedyModel(
                        "greedy_spine"
                );

                MissileEntity missile = getMissileEntity(
                        this, 32, 20, this.getDamageAmount(), 700, this
                );

                missile.setPosition(base.x, this.getEyeY(), base.z);
                missile.setHitboxSize(0.5f, 0.5f);
                missile.setYaw(this.getYaw());
                missile.setPitch(-90);
                missile.setTreadable(true);
                missile.setMissileModelType(MissileModelType.JSON_MODEL, modelPath);
                missile.setAttackType(AttackTypes.LAZY);

                this.getWorld().spawnEntity(missile);

                if (missile.getWorld() instanceof ServerWorld serverWorld) {
                    serverWorld.spawnParticles(
                            GOLD,
                            base.x, this.getEyeY(), base.z,
                            8,
                            0.2, 0.2, 0.2,
                            0.01
                    );

                    serverWorld.spawnParticles(
                            ModParticleTypes.GREEDY_COIN,
                            base.x, this.getEyeY(), base.z,
                            1,
                            0.2, 0.2, 0.2,
                            0.01
                    );
                }
            }
            if (this.getWorld() instanceof ServerWorld serverWorld) {
                Vec3d soundPos = handPos.add(forward.multiply((elapsed - 10) * 1.0 + 0.5));
                serverWorld.playSound(
                        null,
                        soundPos.x, soundPos.y, soundPos.z,
                        SoundEvents.BLOCK_AMETHYST_BLOCK_BREAK,
                        SoundCategory.BLOCKS,
                        8.0F,
                        0.8F + this.random.nextFloat() * 0.4F
                );
                this.sendScreenShake(0.05f);
            }
            return;
        }
        if (elapsed >= 24 && elapsed <= 30) {
            applySwordAttackVelocity();
            MissileEntity missileEntity = getMissileEntity(this, 20, 300,
                    this.getDamageAmount() / 3, 700, this);
            missileEntity.setYaw(getRandom().nextInt(360));
            missileEntity.setHitboxSize(0.5f, 5.0f);
            missileEntity.setMissileModelType(MissileModelType.JSON_MODEL, getGreedyModel("greedy_spine"));
            missileEntity.setTreadable(true);
            missileEntity.setPosition(this.getPos().add(0, -1.5, 0));
            getWorld().spawnEntity(missileEntity);
            getWorld().playSound(
                    null,
                    this.getX(),this.getY(),this.getZ(),
                    SoundEvents.BLOCK_AMETHYST_BLOCK_BREAK,
                    SoundCategory.BLOCKS,
                    8.0F,
                    0.8F + this.random.nextFloat() * 0.4F
            );
        }
    }

    private void swordShockSkill() {
        int elapsed = this.getSkillElapsed();
        if (elapsed <= 0) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null) {
            return;
        }
        if (elapsed == 14) {
            this.damageEntitiesInFront(6.0f * getGreedyStage() / 2, 4.0f * getGreedyStage() / 2, 2.0f * getGreedyStage() / 2, this.getDamageAmount() / 2);
            this.applySwordAttackVelocity();
            return;
        }
        if (elapsed == 30) {
            this.damageEntitiesInFront(6.0f * getGreedyStage() / 2, 4.0f * getGreedyStage() / 2, 2.0f * getGreedyStage() / 2, this.getDamageAmount() / 2);
            this.applySwordAttackVelocity();
        }
    }

    private void applySwordAttackVelocity() {
        Vec3d look = this.getRotationVec(1.0F);
        Vec3d horizontal = new Vec3d(look.x, 0, look.z);
        if (horizontal.lengthSquared() > 1.0E-6) {
            horizontal = horizontal.normalize().multiply(2.0f);
        } else {
            horizontal = Vec3d.ZERO;
        }
        this.setVelocity(horizontal.x, this.getVelocity().y, horizontal.z);
        this.velocityDirty = true;
        this.velocityModified = true;
    }

    //原本有三个大招的但是感觉太堆料了所以说删了两个(这就是为啥他叫holy1的原因)
    private void holy1Skill() {
        int elapsed = this.getSkillElapsed();
        if (elapsed <= 0) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null) {
            return;
        }
        if (elapsed <= 10) {
            this.teleport(this.getX(), this.getY() + 1, this.getZ());
            this.setVelocity(Vec3d.ZERO);
            this.velocityDirty = true;
            this.velocityModified = true;
        }
        if (elapsed > 10 && elapsed < 110) {
            this.teleport(this.getX(), this.getY(), this.getZ());
            this.setVelocity(Vec3d.ZERO);
            this.velocityDirty = true;
            this.velocityModified = true;
        }
        if (elapsed >= 110) {
            this.teleport(this.getX(), this.getY() - 1, this.getZ());
            this.setVelocity(Vec3d.ZERO);
            this.velocityDirty = true;
            this.velocityModified = true;
        }
        if (elapsed > 10) {
            if ((elapsed % 3 == 0) && (elapsed > 25 && elapsed <= 60)) {
                int ring = (elapsed - 27) / 3;
                double minRadius = 2.0;
                double maxRadius = 18.0;
                double radius = minRadius + ring * (maxRadius - minRadius) / 11.0;

                for (int i = 0; i < 10; i++) {
                    double angleRad = Math.toRadians(i * 36);
                    double ox = Math.sin(angleRad) * radius;
                    double oz = Math.cos(angleRad) * radius;
                    double px = this.getX() + ox;
                    double pz = this.getZ() + oz;
                    double groundY = this.findGroundY(px, this.getY(), pz);

                    MissileEntity missileEntity = getMissileEntity(this, 24, 20,
                            this.getDamageAmount() / 2, 900, this);
                    missileEntity.setMissileModelType(MissileModelType.JSON_MODEL,
                            getGreedyModel("greedy_spine"));
                    missileEntity.setPosition(px, groundY - 7.0, pz);
                    missileEntity.setYaw(i * 36);
                    missileEntity.setPitch(random.nextFloat() * 10 - 5);
                    missileEntity.setHitboxSize(1.0f, 7.0f);
                    missileEntity.setTreadable(true);
                    missileEntity.setAttackType(AttackTypes.LAZY);
                    getWorld().spawnEntity(missileEntity);
                    if (getWorld() instanceof ServerWorld serverWorld) {
                        serverWorld.spawnParticles(GOLD, px, groundY + 0.5, pz, 5, 0.3, 0.3, 0.3, 0.02);
                        sendScreenShake(0.2f);
                    }
                }

                if (getWorld() instanceof ServerWorld serverWorld) {
                    serverWorld.playSound(null, this.getX(), this.getY(), this.getZ(),
                            SoundEvents.BLOCK_AMETHYST_BLOCK_BREAK, SoundCategory.BLOCKS,
                            16.0F, 0.8F + random.nextFloat() * 0.4F);
                }
            }
            if (elapsed >= 60 && elapsed <= 100) {
                if ((elapsed - 60) % 3 == 0) {
                    double originY = this.getY() - 9.0;
                    for (int i = 0; i < 8; i++) {
                        float shotYaw = i * 45.0f + elapsed % 2 * 12.5f;
                        double yawRad = Math.toRadians(shotYaw);
                        double dx = -Math.sin(yawRad);
                        double dz = Math.cos(yawRad);
                        double spawnDist = 1.5;
                        double px = this.getX() + dx * spawnDist;
                        double pz = this.getZ() + dz * spawnDist;

                        MissileEntity missileEntity = getMissileEntity(
                                this, 24, 60,
                                this.getDamageAmount() / 2, 901, this
                        );
                        missileEntity.setAttackType(
                                AttackTypes.ELLIPSE
                        );
                        missileEntity.setPosition(px, originY, pz);
                        missileEntity.setYaw(shotYaw);
                        missileEntity.setPitch(0.0f);
                        missileEntity.setVelocity(dx * 0.5, 0.0, dz * 0.5);

                        getWorld().spawnEntity(missileEntity);
                    }

                    if (getWorld() instanceof ServerWorld serverWorld) {
                        serverWorld.playSound(
                                null,
                                this.getX(), originY, this.getZ(),
                                SoundEvents.BLOCK_DISPENSER_LAUNCH,
                                SoundCategory.BLOCKS,
                                12.0F,
                                0.8F + random.nextFloat() * 0.4F
                        );
                        for (int i = 0; i < 8; i++) {
                            double angleRad = Math.toRadians(i * 45);
                            double px = this.getX() + Math.sin(angleRad) * 1.5;
                            double pz = this.getZ() + Math.cos(angleRad) * 1.5;
                            serverWorld.spawnParticles(
                                    GOLD,
                                    px, originY, pz,
                                    3,
                                    0.1, 0.1, 0.1,
                                    0.01
                            );
                        }
                    }
                }
            }
        }
    }

    @Override
    public void applyBulletEffect(AbstractMissileEntity rawMissile) {
        if (!(rawMissile instanceof MissileEntity missile)) {
            return;
        }
        if (Objects.equals(missile.getOwner(), this) && isSummonStatueFlag(missile.getFlag())) {
            if (missile.blockCheckCollision()) {
                if (this.statueBlockBreakPlayed.add(missile)) {
                    this.playSummonStatueBlockBreakEffect(missile);
                }
            }
            else {
                if (missile.getVelocity().length()>=0.01&&missile.getVelocity().getY()<=0.01&&missile.age%5==0){
                    missile.playSound(ModSoundEvents.STONE_FRICATIVE,1.0f,1.0f);
                }
                this.statueBlockBreakPlayed.remove(missile);
            }
        }

        if (missile.getFlag() == 100 && Objects.equals(missile.getOwner(), this)) {
            if (missile.age >= missile.getTime() / 2) {
                missile.setPosition(missile.getPos().add(0, -0.2, 0));
            }
        }

        if (missile.getFlag() == 200 && Objects.equals(missile.getOwner(), this)) {
            if (missile.age == 20) {
                missile.setAttackType(AttackTypes.GRAVITY);
            }
            if (missile.blockCheckCollision()) {
                if (missile.getWorld() instanceof ServerWorld serverWorld) {
                    serverWorld.spawnParticles(
                            GOLD,
                            missile.getX(), missile.getEyeY(), missile.getZ(),
                            100,
                            1.0, 1.0, 1.0,
                            0.5
                    );
                }
                for (int i = 0; i < 8; i++) {
                    MissileEntity offBullet = new MissileEntity(ModEntities.MISSILE, this.getWorld(), this,
                            AttackTypes.BULLET, false, 10, 20,
                            this.getDamageAmount(), 201, this);
                    offBullet.setHitboxSize(0.5f, 0.5f);
                    offBullet.setMissileModelType(MissileModelType.BLOCK_MODEL, Blocks.GOLD_BLOCK);
                    offBullet.setYaw(i * 45);
                    offBullet.setPitch(-45);
                    offBullet.setPosition(missile.getPos().add(0, 0.5, 0));
                    getWorld().spawnEntity(offBullet);
                }
                missile.remove(RemovalReason.KILLED);
            }
            if (missile.entityCheckCollision()) {
                List<PlayerEntity> players = this.getWorld().getEntitiesByClass(
                        PlayerEntity.class,
                        this.getBoundingBox().expand(1.0),
                        player -> true
                );
                for (PlayerEntity player : players) {
                    if (player instanceof ServerPlayerEntity serverPlayer) {
                        ScreenEffects.sway(serverPlayer, 1, 15, 0);
                    }
                }
            }
        }

        if (missile.getFlag() == 201 && Objects.equals(missile.getOwner(), this)) {
            missile.setPitch(missile.getPitch() + (float) 135 / missile.getTime());
        }

        if (missile.getFlag() == 300 && Objects.equals(missile.getOwner(), this)) {
            if (missile.age >= missile.getTime() - 20) {
                missile.setPosition(missile.getPos().add(0, -0.2, 0));
            }
        }

        if (missile.getFlag() == 400 && Objects.equals(missile.getOwner(), this)) {
            if (missile.age == missile.getTime()/2) {
                missile.playSound(SoundEvents.BLOCK_DISPENSER_LAUNCH,1.0f,1.0f);
            }
        }

        if ((missile.getFlag() == 600 || missile.getFlag() == 601)
                && Objects.equals(missile.getOwner(), this)) {
            Vec3d trailReference = missile.getFlag() == 600 ? this.suppressTrailA : this.suppressTrailB;
            if (trailReference == null || trailReference.squaredDistanceTo(missile.getPos()) >= 1.0) {
                MissileEntity trail = this.createSuppressPillar(missile.getPos());
                this.spawnSuppressBurst(trail.getPos(), 6, 1, 3.0f);
                if (missile.getFlag() == 600) {
                    this.suppressTrailA = missile.getPos();
                } else {
                    this.suppressTrailB = missile.getPos();
                }
            }
            if (this.getWorld() instanceof ServerWorld serverWorld) {
                serverWorld.spawnParticles(GOLD, missile.getX(), missile.getY(), missile.getZ(),
                        4, 0.1, 0.1, 0.1, 0.02);
            }
        }

        if (missile.getFlag() == 601 && Objects.equals(missile.getOwner(), this)) {
            List<PlayerEntity> players = this.getWorld().getEntitiesByClass(
                    PlayerEntity.class,
                    missile.getBoundingBox().expand(32.0),
                    player -> true
            );
            this.sendScreenShake(players, 0.2f);
            if (missile.blockCheckCollision()) {
                for (PlayerEntity player : players) {
                    if (player instanceof ServerPlayerEntity serverPlayer) {
                        ScreenEffects.shake(serverPlayer, 20, 0.3f);
                        ScreenEffects.sway(serverPlayer, 60, 10, 20);
                    }
                }
                int count = 16;
                int radius = 8;
                Vec3d center = missile.getPos();
                for (int i = 0; i < count; i++) {
                    double angle = this.random.nextDouble() * Math.PI * 2.0;
                    double dist = 2.0 + Math.sqrt(this.random.nextDouble()) * Math.max(0.0, radius - 2.0);
                    double sx = center.x + Math.cos(angle) * dist;
                    double sz = center.z + Math.sin(angle) * dist;
                    double groundY = this.findGroundY(sx, center.y, sz);

                    MissileEntity bullet = getMissileEntity(this, 32, 300, this.getDamageAmount(), 300, this);
                    bullet.setPosition(sx, groundY, sz);
                    bullet.setYaw(this.random.nextFloat() * 360.0f);
                    bullet.setPitch(0.0f);
                    bullet.setHitboxSize(0.6f, 1.0f);
                    bullet.setTreadable(true);
                    bullet.setMissileModelType(MissileModelType.JSON_MODEL,
                            this.getGreedyModel("greedy_stalagmite" + getRandom().nextInt(3)));
                    bullet.setAttackType(AttackTypes.LAZY);
                    this.getWorld().spawnEntity(bullet);

                    if (this.getWorld() instanceof ServerWorld serverWorld) {
                        serverWorld.spawnParticles(
                                GOLD,
                                sx, groundY + 0.8, sz,
                                15,
                                0.3, 0.3, 0.3,
                                0.02
                        );
                        serverWorld.playSound(
                                null,
                                sx, groundY, sz,
                                SoundEvents.BLOCK_AMETHYST_BLOCK_BREAK,
                                SoundCategory.BLOCKS,
                                8.0F,
                                1.0F + this.random.nextFloat() * 0.4F
                        );
                    }
                }
                missile.remove(RemovalReason.KILLED);
            }
        }

        if (missile.getFlag() == 700 && Objects.equals(missile.getOwner(), this)) {
            if (missile.age >= missile.getTime() - 10) {
                missile.setPosition(missile.getPos().add(0, -0.2, 0));
            }
        }

        if (missile.getFlag() == 900 && Objects.equals(missile.getOwner(), this)) {
            if (missile.age <= 5) {
                missile.setPosition(missile.getPos().add(0, 0.7, 0));
            } else if (missile.age >= missile.getTime() - 5) {
                missile.setPosition(missile.getPos().add(0, -0.7, 0));
            }
        }

        if (missile.getFlag() == 1000 && Objects.equals(missile.getOwner(), this)) {
            missile.setPitch(0);
            if (missile.age >= missile.getTime() - 1 || missile.blockCheckCollision()) {
                for (int i = 0; i <= 8; i++) {
                    MissileEntity missileEntity = getMissileEntity(missile, 42, 100,
                            this.getDamageAmount() / 2, 1000, this);
                    missileEntity.setPosition(missile.getEyePos());
                    missileEntity.setYaw(45 * i);
                    missileEntity.setAttackType(AttackTypes.BULLET);
                    getWorld().spawnEntity(missileEntity);
                }
                if (missile.getWorld() instanceof ServerWorld serverWorld) {
                    serverWorld.spawnParticles(
                            GOLD,
                            missile.getX(), missile.getEyeY(), missile.getZ(),
                            50,
                            0.2, 0.4, 0.2,
                            0.5
                    );
                }
                missile.remove(RemovalReason.KILLED);
            }
        }

        if (missile.getFlag() == 1300 && Objects.equals(missile.getOwner(), this)) {
            if (missile.blockCheckCollision()&&missile.getAttackType()== AttackTypes.GRAVITY) {
                if (this.getWorld() instanceof ServerWorld serverWorld) {
                    serverWorld.spawnParticles(GOLD,
                            this.getX(), this.getY() + 1.0, this.getZ(),
                            80, 0.8, 0.8, 0.8, 0.25);
                    serverWorld.spawnParticles(ModParticleTypes.GREEDY_COIN,
                            this.getX(), this.getY() + 1.0, this.getZ(),
                            16, 0.6, 0.6, 0.6, 0.05);
                    serverWorld.spawnParticles(ModParticleTypes.MISSILE_SHOCK,
                            this.getX(),this.getY()+0.1
                            ,this.getZ(),
                            1,0.1,0.1,0.1,0);
                }
                this.sendScreenShake(0.8F);
                missile.setVelocity(Vec3d.ZERO);
                missile.velocityDirty=true;
                missile.velocityModified = true;
                missile.setAttackType(AttackTypes.LAZY);
            }
        }
    }

    private static boolean isSummonStatueFlag(int flag) {
        return flag == 200 || flag == 1000 || flag == 1300;
    }

    private void playSummonStatueBlockBreakEffect(MissileEntity missile) {
        if (!(missile.getWorld() instanceof ServerWorld serverWorld)) {
            return;
        }
        BlockPos hitPos = this.findMissileCollidingBlockPos(missile);
        if (hitPos == null) {
            return;
        }
        BlockState state = serverWorld.getBlockState(hitPos);
        if (state.isAir()) {
            return;
        }
        float volume = MathHelper.clamp(16.0F * missile.getWidth(), 16.0F, 32.0F);
        float pitch = MathHelper.clamp(1.2F - missile.getHeight() * 0.1F, 0.6F, 1.1F);
        serverWorld.playSound(null,
                hitPos.getX() + 0.5, hitPos.getY() + 0.5, hitPos.getZ() + 0.5,
                state.getSoundGroup().getBreakSound(),
                SoundCategory.BLOCKS,
                volume, pitch);
        int count = MathHelper.clamp((int) (missile.getWidth() * missile.getHeight() * 12.0F), 20, 80);
        serverWorld.spawnParticles(
                new BlockStateParticleEffect(ParticleTypes.BLOCK, state),
                hitPos.getX() + 0.5, hitPos.getY() + 0.5, hitPos.getZ() + 0.5,
                count, 0.5, 0.5, 0.5, 0.15);
    }

    @Nullable
    private BlockPos findMissileCollidingBlockPos(MissileEntity missile) {
        World world = missile.getWorld();
        Box box = missile.getBoundingBox().expand(0.1);
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        for (int x = MathHelper.floor(box.minX); x <= MathHelper.floor(box.maxX); x++) {
            for (int y = MathHelper.floor(box.minY); y <= MathHelper.floor(box.maxY); y++) {
                for (int z = MathHelper.floor(box.minZ); z <= MathHelper.floor(box.maxZ); z++) {
                    mutable.set(x, y, z);
                    BlockState state = world.getBlockState(mutable);
                    if (state.isAir()) {
                        continue;
                    }
                    VoxelShape shape = state.getCollisionShape(world, mutable);
                    if (!shape.isEmpty()
                            && shape.getBoundingBox().offset(x, y, z).intersects(box)) {
                        return mutable.toImmutable();
                    }
                }
            }
        }
        return null;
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
            this.setVelocity(0, 0, 0);
            this.getNavigation().stop();
        } else {
            this.isSpawning = false;
            this.setAiDisabled(false);
            this.dataTracker.set(SPAWN_STATE, 0);
        }
    }

    protected float getDamageAmount() {
        return (float) this.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE);
    }

    @Override
    protected void dropLoot(DamageSource damageSource, boolean causedByPlayer) {
        SpawnRandomSoulItems spawnRandomSoulItems = new SpawnRandomSoulItems();
        this.dropItem(ModItems.PROP_PROTOTYPE);
        this.dropItem(spawnRandomSoulItems.summonRandomSoulItem(this.getWorld()).getItem());
        this.dropStoredLoot();
    }

    private void dropStoredLoot() {
        for (int slot = 0; slot < this.lootInventory.size(); slot++) {
            ItemStack stack = this.lootInventory.getStack(slot);
            if (stack.isEmpty()) {
                continue;
            }
            ItemStack drop = stack.copy();
            this.lootInventory.setStack(slot, ItemStack.EMPTY);
            this.slotOrder[slot] = 0L;
            this.dropStack(drop);
        }
        this.lootInventory.markDirty();
        this.nextLootOrder = 1L;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (this.isDying) {
            return false;
        }
        return super.damage(source, amount);
    }

    @Override
    public void handleStatus(byte status) {
        if (status == EntityStatuses.PLAY_DEATH_SOUND_OR_ADD_PROJECTILE_HIT_PARTICLES) {
            return;
        }
        super.handleStatus(status);
    }

    @Override
    public void checkDespawn() {
        if (this.isDying) {
            return;
        }
        super.checkDespawn();
    }

    @Override
    public void onDeath(DamageSource damageSource) {
        if (this.getWorld().isClient) {
            super.onDeath(damageSource);
            return;
        }
        if (this.isDying) {
            return;
        }
        this.beginDeathAnimation(damageSource);
    }
    private void beginDeathAnimation(DamageSource damageSource) {
        this.isDying = true;
        this.dyingTick = 0;
        this.deathDamageSource = damageSource;
        this.deathAttackingPlayer = this.attackingPlayer;
        this.setHealth(1.0F);
        this.setNoGravity(true);
        this.setAiDisabled(true);
        this.setTarget(null);
        this.setVelocity(0.0, 0.0, 0.0);
        this.velocityDirty = true;
        this.getNavigation().stop();
        this.skillState = 0;
        this.skillStateTick = 0;
        this.skill = -1;
        this.isLootSkill = false;
        this.lootStolen = false;
        this.targetPos = null;
        this.isSpawning = false;
        this.spawnTick = 0;
        this.animationTick = 0;
        this.dataTracker.set(ACTIVE_ANIMATION, -1);
        this.dataTracker.set(SPAWN_STATE, 0);
        this.dataTracker.set(DEATH_STATE, 1);
        this.bossBar.setPercent(0.0F);
    }

    private void tickDeathAnimation() {
        int tick = this.dyingTick;
        List<? extends PlayerEntity> players = this.getWorld().getPlayers();
        if (!players.isEmpty()) {
            players.forEach(p -> p.addStatusEffect(
                    new StatusEffectInstance(ModStatusEffects.BOSS_FIGHT, 40, 0, false, false, true)));
        }
        this.setVelocity(0.0, 0.0, 0.0);
        this.getNavigation().stop();
        if (tick == 0) {
            this.playSound(SoundEvents.BLOCK_AMETHYST_BLOCK_BREAK, 32.0F, 1.0F);
            this.sendScreenShake(0.4F);
        }
        if (tick >= 2 && tick <= 58
                && (tick - 2) % 4 == 0) {
            this.spawnDeathStalagmite(
                    (tick - 2) / 4);
        }
        if (tick == 88) {
            this.spawnDeathStatue();
        }
        if (tick >= 159) {
            this.finishDeath();
            return;
        }
        this.dyingTick++;
    }

    private void spawnDeathStalagmite(int step) {
        float progress = step / (float) (12 - 1);
        double angle = step * 2.399963229728653 + this.random.nextDouble() * 0.6;
        double radius = 0.16 + this.random.nextDouble() * 0.32;
        double x = this.getX() + Math.cos(angle) * radius;
        double z = this.getZ() + Math.sin(angle) * radius;
        double y = this.getY() + progress * 1.2 + (this.random.nextDouble() - 0.5) * 0.12;

        MissileEntity missile = getMissileEntity(this, 32, 159, 0.1D,
                1301, this);
        missile.setTreadable(true);
        missile.setAttackType(AttackTypes.LAZY);
        missile.setMissileModelType(MissileModelType.JSON_MODEL,
                this.getGreedyModel("greedy_stone"));
        float width = 0.4F + this.random.nextFloat() * 0.3F;
        float height = 0.4F + progress * 0.25F + this.random.nextFloat() * 0.15F;
        missile.setHitboxSize(width, height);
        missile.setYaw(this.random.nextFloat() * 360.0F);
        missile.setPitch(0.0F);
        missile.setPosition(x, y, z);
        this.getWorld().spawnEntity(missile);

        if (this.getWorld() instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(GOLD, x, y + height * 0.5, z,
                    20, 0.3, 0.4, 0.3, 0.02);
            serverWorld.spawnParticles(ModParticleTypes.GREEDY_COIN, x, y + height * 0.5, z,
                    2, 0.3, 0.4, 0.3, 0.02);
            serverWorld.playSound(null, x, y, z, SoundEvents.BLOCK_AMETHYST_BLOCK_BREAK,
                    SoundCategory.BLOCKS, 12.0F, 0.8F + this.random.nextFloat() * 0.4F);
        }
        this.sendScreenShake(0.1F);
    }

    private void spawnDeathStatue() {
        MissileEntity statue = getMissileEntity(this, 32, 72, 0.1D,
                1300, this);
        statue.setAttackType(AttackTypes.GRAVITY);
        statue.setMissileModelType(MissileModelType.JSON_MODEL,
                this.getGreedyModel("greedy_summon_statue" + getRandom().nextInt(3)));
        statue.setHitboxSize(2.6F, 5.2F);
        statue.setYaw(0.0F);
        statue.setPitch(0.0F);
        statue.setPosition(this.getX(), this.getY() + 7.0D, this.getZ());
        statue.setTreadable(true);
        this.getWorld().spawnEntity(statue);
        this.getWorld().playSound(null,
                this.getX(), this.getY() + 14.0D, this.getZ(),
                SoundEvents.BLOCK_STONE_BREAK, SoundCategory.BLOCKS,
                16.0F, 0.8F + this.random.nextFloat() * 0.4F);
    }

    private void finishDeath() {
        DamageSource source = this.deathDamageSource != null
                ? this.deathDamageSource
                : this.getDamageSources().generic();
        this.playerHitTimer = 100;
        if (this.deathAttackingPlayer != null) {
            this.attackingPlayer = this.deathAttackingPlayer;
        }
        List<? extends PlayerEntity> playerEntities = this.getWorld().getPlayers();
        for (PlayerEntity player : playerEntities) {
            player.removeStatusEffect(ModStatusEffects.BOSS_FIGHT);
        }
        this.bossBar.clearPlayers();
        super.onDeath(source);
        this.getWorld().sendEntityStatus(this, EntityStatuses.ADD_DEATH_PARTICLES);
        this.remove(RemovalReason.KILLED);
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
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_PLAYER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_EVOKER_DEATH;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putBoolean("SpawnChecked", this.spawnChecked);
        nbt.putInt("GreedyStage", this.getGreedyStage());
        nbt.putInt("StageTimer", this.stageTimer);
        nbt.putInt("SkillState", this.skillState);
        nbt.putInt("SkillStateTick", this.skillStateTick);
        nbt.putInt("Skill", this.skill);
        nbt.putBoolean("PendingStageChange", this.pendingStageChange);
        nbt.putBoolean("NextIsHolyForStage4", this.nextIsHolyForStage4);
        nbt.putBoolean("AxisInitialized", this.axisInitialized);
        nbt.putBoolean("IsLootSkill", this.isLootSkill);
        nbt.putBoolean("LootStolen", this.lootStolen);
        nbt.putInt("LootAttemptCooldown", this.lootAttemptCooldown);
        nbt.putBoolean("Dying", this.isDying);
        if (this.isDying) {
            nbt.putInt("DyingTick", this.dyingTick);
            if (this.deathAttackingPlayer != null) {
                nbt.putUuid("DeathAttacker", this.deathAttackingPlayer.getUuid());
            }
        }

        if (this.lockedItemType != null) {
            nbt.putString("LockedItemType",
                    Registries.ITEM.getId(this.lockedItemType).toString());
        }

        NbtList visualList = new NbtList();
        for (ItemStack stack : this.stolenVisualStacks) {
            if (!stack.isEmpty()) {
                visualList.add(stack.writeNbt(new NbtCompound()));
            }
        }
        nbt.put("StolenVisualStacks", visualList);

        NbtList invList = new NbtList();
        for (int i = 0; i < this.lootInventory.size(); i++) {
            ItemStack stack = this.lootInventory.getStack(i);
            if (!stack.isEmpty()) {
                NbtCompound tag = new NbtCompound();
                tag.putByte("Slot", (byte) i);
                tag.putLong("Order", this.slotOrder[i]);
                stack.writeNbt(tag);
                invList.add(tag);
            }
        }
        nbt.put("LootInventory", invList);
        nbt.putLong("NextLootOrder", this.nextLootOrder);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.spawnChecked = nbt.getBoolean("SpawnChecked");
        if (this.spawnChecked) {
            this.setAiDisabled(false);
        }

        this.isDying = nbt.getBoolean("Dying");
        if (this.isDying) {
            this.dyingTick = MathHelper.clamp(nbt.getInt("DyingTick"), 0, 159);
            this.setHealth(Math.max(1.0F, this.getHealth()));
            this.setNoGravity(true);
            this.setAiDisabled(true);
            this.animationTick = 0;
            this.dataTracker.set(ACTIVE_ANIMATION, -1);
            this.dataTracker.set(SPAWN_STATE, 0);
            this.dataTracker.set(DEATH_STATE, 1);
            this.deathAttackingPlayer = null;
            if (nbt.containsUuid("DeathAttacker")
                    && this.getWorld() instanceof ServerWorld serverWorld) {
                Entity attacker = serverWorld.getEntity(nbt.getUuid("DeathAttacker"));
                if (attacker instanceof PlayerEntity player) {
                    this.deathAttackingPlayer = player;
                }
            }
            this.deathDamageSource = this.deathAttackingPlayer != null
                    ? this.getDamageSources().playerAttack(this.deathAttackingPlayer)
                    : this.getDamageSources().generic();
        } else {
            this.dataTracker.set(DEATH_STATE, 0);
        }

        this.setGreedyStage(nbt.contains("GreedyStage", NbtCompound.INT_TYPE)
                ? nbt.getInt("GreedyStage") : 1);
        this.stageTimer = nbt.contains("StageTimer", NbtCompound.INT_TYPE)
                ? nbt.getInt("StageTimer") : STAGE_DURATION_TICKS;
        this.skillState = nbt.getInt("SkillState");
        this.skillStateTick = nbt.getInt("SkillStateTick");
        this.skill = nbt.getInt("Skill");
        this.pendingStageChange = nbt.getBoolean("PendingStageChange");
        this.nextIsHolyForStage4 = nbt.getBoolean("NextIsHolyForStage4");
        this.axisInitialized = nbt.getBoolean("AxisInitialized");
        this.isLootSkill = nbt.getBoolean("IsLootSkill");
        this.lootStolen = nbt.getBoolean("LootStolen");
        this.lootAttemptCooldown = nbt.getInt("LootAttemptCooldown");
        if (this.isLootSkill && this.skill != 9) {
            this.isLootSkill = false;
            this.lootStolen = false;
        }

        if (this.skill < -1 || this.skill >= SKILL_DURATIONS.length) {
            this.skill = -1;
        }
        if (this.skillState != 0 && this.skillState != 1) {
            this.skillState = 0;
        }
        if (!this.isDying && this.skillStateTick > 0) {
            if (this.skillState == 1 && this.skill >= 0) {
                this.playAnimation(this.skill);
            } else if (this.skillState == 0) {
                int stage = this.getGreedyStage();
                int idleAnim = stage >= 4
                        ? 12
                        : (stage == 1 ? 10 : (stage == 2 ? 11 : 12));
                this.playAnimation(idleAnim);
            }
        }

        if (nbt.contains("LockedItemType", NbtCompound.STRING_TYPE)) {
            Identifier id = Identifier.tryParse(nbt.getString("LockedItemType"));
            if (id != null) {
                Item item = Registries.ITEM.get(id);
                this.lockedItemType = item == Items.AIR ? null : item;
            }
        }

        this.stolenVisualStacks.clear();
        if (nbt.contains("StolenVisualStacks", NbtCompound.LIST_TYPE)) {
            NbtList visualList = nbt.getList("StolenVisualStacks", NbtCompound.COMPOUND_TYPE);
            for (int i = 0; i < visualList.size(); i++) {
                ItemStack stack = ItemStack.fromNbt(visualList.getCompound(i));
                if (!stack.isEmpty()) {
                    this.stolenVisualStacks.add(stack);
                }
            }
        }

        java.util.Arrays.fill(this.slotOrder, 0L);
        this.nextLootOrder = nbt.contains("NextLootOrder", NbtCompound.LONG_TYPE)
                ? nbt.getLong("NextLootOrder") : 1L;

        NbtList invList = nbt.getList("LootInventory", NbtCompound.COMPOUND_TYPE);
        long maxOrder = 0L;
        for (int i = 0; i < invList.size(); i++) {
            NbtCompound tag = invList.getCompound(i);
            int slot = tag.getByte("Slot") & 0xFF;
            if (slot < this.lootInventory.size()) {
                this.lootInventory.setStack(slot, ItemStack.fromNbt(tag));
                long order = tag.contains("Order", NbtCompound.LONG_TYPE)
                        ? tag.getLong("Order") : 0L;
                this.slotOrder[slot] = order;
                maxOrder = Math.max(maxOrder, order);
            }
        }
        if (this.nextLootOrder <= maxOrder) {
            this.nextLootOrder = maxOrder + 1L;
        }
        for (int slot = 0; slot < INVENTORY_SIZE; slot++) {
            if (!this.lootInventory.getStack(slot).isEmpty() && this.slotOrder[slot] == 0L) {
                this.slotOrder[slot] = this.nextLootOrder++;
            }
        }

        if (this.hasCustomName()) {
            this.bossBar.setName(this.getDisplayName());
        }
    }
}