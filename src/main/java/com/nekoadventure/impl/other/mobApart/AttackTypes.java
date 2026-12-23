package com.nekoadventure.impl.other.mobApart;

import com.nekoadventure.api.tool.NekoAdventureConstants;
import com.nekoadventure.impl.other.mobApart.attackType.*;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public final class AttackTypes {

    private record Snapshot(
            List<AttackType> values,
            Map<Identifier, AttackType> byName,
            Map<AttackType, Identifier> names,
            Map<AttackType, Integer> ids) {
        private Snapshot(List<AttackType> values,
                         Map<Identifier, AttackType> byName,
                         Map<AttackType, Identifier> names,
                         Map<AttackType, Integer> ids) {
            this.values = Collections.unmodifiableList(values);
            this.byName = Collections.unmodifiableMap(byName);
            this.names = Collections.unmodifiableMap(names);
            this.ids = Collections.unmodifiableMap(ids);
        }
    }

    private static volatile Snapshot snapshot = new Snapshot(
            Collections.emptyList(),
            Collections.emptyMap(),
            Collections.emptyMap(),
            Collections.emptyMap());private static Identifier id(String path) {
        return new Identifier(NekoAdventureConstants.MOD_ID, path);
    }

    public static final AttackType BULLET = register(id("bullet"), new BulletAttackType());
    public static final AttackType BRIMSTONE = register(id("brimstone"), new BrimstoneAttackType());
    public static final AttackType LAZY = register(id("lazy"), new LazyAttackType());
    public static final AttackType JOYEUSE = register(id("joyeuse"), new JoyeuseAttackType());
    public static final AttackType DELAY = register(id("delay"), new DelayAttackType());
    public static final AttackType BOOMERANG = register(id("boomerang"), new BoomerangAttackType());
    public static final AttackType HOMING = register(id("homing"), new HomingAttackType());
    public static final AttackType ELLIPSE = register(id("ellipse"), new EllipseAttackType());
    public static final AttackType ZENITH = register(id("zenith"), new ZenithAttackType());
    public static final AttackType MISSILE = register(id("missile"), new MissileAttackType());
    public static final AttackType SINGULARITY = register(id("singularity"), new SingularityAttackType());
    public static final AttackType SINGULARITY_HOLD = register(id("singularity_hold"), new SingularityHoldAttackType());
    public static final AttackType GRAVITY = register(id("gravity"), new GravityAttackType());
    public static final AttackType PARABOLA = register(id("parabola"), new ParabolaAttackType());

    private AttackTypes() {
    }

    // ==================== 注册 ====================
    public static synchronized AttackType register(Identifier name, AttackType attackType) {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(attackType, "attackType");

        Snapshot current = snapshot;
        AttackType existingByName = current.byName.get(name);
        if (existingByName == attackType) {
            return existingByName;
        }
        if (existingByName != null) {
            throw new IllegalStateException("AttackType '" + name + "' is already registered");
        }
        Identifier existingName = current.names.get(attackType);
        if (existingName != null) {
            throw new IllegalStateException("AttackType is already registered as '" + existingName + "'");
        }

        int id = current.values.size();

        List<AttackType> values = new ArrayList<>(current.values);
        values.add(attackType);

        Map<Identifier, AttackType> byName = new HashMap<>(current.byName);
        byName.put(name, attackType);

        Map<AttackType, Identifier> names = new IdentityHashMap<>(current.names);
        names.put(attackType, name);

        Map<AttackType, Integer> ids = new IdentityHashMap<>(current.ids);
        ids.put(attackType, id);

        snapshot = new Snapshot(values, byName, names, ids);
        return attackType;
    }

    public static int getId(@Nullable AttackType attackType) {
        if (attackType == null) {
            return -1;
        }
        Integer id = snapshot.ids.get(attackType);
        return id == null ? -1 : id;
    }

    @Nullable
    public static AttackType getById(int id) {
        Snapshot current = snapshot;
        return id >= 0 && id < current.values.size() ? current.values.get(id) : null;
    }

    @Nullable
    public static AttackType getByName(@Nullable Identifier name) {
        return name == null ? null : snapshot.byName.get(name);
    }

    @Nullable
    public static Identifier getName(@Nullable AttackType attackType) {
        if (attackType == null) {
            return null;
        }
        return snapshot.names.get(attackType);
    }

    public static List<AttackType> values() {
        return snapshot.values;
    }
}