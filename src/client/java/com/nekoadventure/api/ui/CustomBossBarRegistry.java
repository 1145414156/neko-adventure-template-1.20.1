package com.nekoadventure.api.ui;

import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 自定义 BossBar 血条的注册表。
 * 其他模组可以在客户端初始化时注册自己的血条。
 */
public final class CustomBossBarRegistry {

    private CustomBossBarRegistry() {}

    private static final Map<Identifier, AbstractCustomBossBar> BY_BOSS_ID =
            new ConcurrentHashMap<>();

    /**
     * 注册一个自定义血条。同一个 Boss ID 只能注册一次。
     *
     * @throws IllegalStateException 如果同一个 Boss ID 已被注册
     */
    public static void register(AbstractCustomBossBar bar) {
        Identifier id = bar.getBossEntityTypeId();
        AbstractCustomBossBar existing = BY_BOSS_ID.putIfAbsent(id, bar);
        if (existing != null) {
            throw new IllegalStateException(
                    "CustomBossBar for boss '" + id + "' is already registered");
        }
    }

    @Nullable
    public static AbstractCustomBossBar get(Identifier bossEntityTypeId) {
        return BY_BOSS_ID.get(bossEntityTypeId);
    }

    public static Collection<AbstractCustomBossBar> values() {
        return Collections.unmodifiableCollection(BY_BOSS_ID.values());
    }
}