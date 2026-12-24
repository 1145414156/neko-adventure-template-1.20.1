package com.nekoadventure.api.entity.missile.attackType;

import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * 弹幕攻击逻辑（运动方式）注册表。
 * 附属模组自定义弹幕攻击逻辑时：继承 {@link AttackType} 并调用 {@link #register(Identifier, AttackType)} 注册，
 * 注册后的 AttackType 可跨端通过 Identifier 同步（用于 NBT 存档与网络同步）。
 */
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
            Collections.emptyMap());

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
