package com.nekoadventure.api.entity.missile;

import net.minecraft.entity.player.PlayerEntity;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 弹幕与主模组（impl 层）之间的桥接钩子。
 * API 层不能直接引用 impl 层，主模组专属的弹幕行为（如纸盒道具加成）通过这里注入，
 * 保证弹幕基础逻辑保持 final 不被子类改写的同时，主模组行为与旧版本一致。
 */
public final class MissileHooks {

    @FunctionalInterface
    public interface ServerTickEffect {
        void apply(AbstractMissileEntity missile);
    }

    @FunctionalInterface
    public interface BulletYawProvider {
        /** 返回 null 表示不干预弹幕角度 */
        @Nullable
        Float getBulletYaw(AbstractMissileEntity missile, PlayerEntity realOwner);
    }

    private static final List<ServerTickEffect> SERVER_TICK_EFFECTS = new CopyOnWriteArrayList<>();
    private static volatile BulletYawProvider bulletYawProvider;

    private MissileHooks() {
    }

    public static void registerServerTickEffect(ServerTickEffect effect) {
        if (effect != null) {
            SERVER_TICK_EFFECTS.add(effect);
        }
    }

    public static void setBulletYawProvider(@Nullable BulletYawProvider provider) {
        bulletYawProvider = provider;
    }

    public static void applyServerTickEffects(AbstractMissileEntity missile) {
        for (ServerTickEffect effect : SERVER_TICK_EFFECTS) {
            effect.apply(missile);
        }
    }

    @Nullable
    public static Float getBulletYaw(AbstractMissileEntity missile, PlayerEntity realOwner) {
        BulletYawProvider provider = bulletYawProvider;
        return provider == null ? null : provider.getBulletYaw(missile, realOwner);
    }
}
