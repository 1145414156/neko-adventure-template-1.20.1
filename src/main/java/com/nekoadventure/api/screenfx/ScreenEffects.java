package com.nekoadventure.api.screenfx;

import com.nekoadventure.api.tool.NekoAdventureConstants;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

/**
 * 屏幕特效 API（服务端发送入口）。
 * <p>
 * 提供 5 种客户端屏幕特效的触发方法：
 * <ul>
 *     <li>{@link #shake} / {@link #shakeAll}：屏幕震动</li>
 *     <li>{@link #flash} / {@link #flashAll}：黑闪（屏幕黑白反转）</li>
 *     <li>{@link #sway} / {@link #swayAll}：视角晃动（相机大幅摆动）</li>
 *     <li>{@link #skyImage} / {@link #skyImageAll}：天空贴图替换</li>
 *     <li>{@link #floorShake} / {@link #floorShakeAll}：地面方块弹跳</li>
 * </ul>
 * 客户端接收逻辑由 {@code com.nekoadventure.api.screenfx.client.ScreenEffectsClient#register()} 统一注册，
 * 本模组已在客户端入口自动注册，附属模组直接调用本类方法即可。
 */
public final class ScreenEffects {

    public static final Identifier SCREEN_SHAKE_CHANNEL = new Identifier(NekoAdventureConstants.MOD_ID, "screen_shake");
    public static final Identifier SCREEN_FLASH_CHANNEL = new Identifier(NekoAdventureConstants.MOD_ID, "screen_flash");
    public static final Identifier SCREEN_SWAY_CHANNEL = new Identifier(NekoAdventureConstants.MOD_ID, "screen_sway");
    public static final Identifier SKY_IMAGE_CHANNEL = new Identifier(NekoAdventureConstants.MOD_ID, "sky_image");
    public static final Identifier FLOOR_SHAKE_CHANNEL = new Identifier(NekoAdventureConstants.MOD_ID, "floor_rotate");

    /** 地面弹跳默认最小高度 */
    public static final float DEFAULT_FLOOR_MIN_HEIGHT = 0.8F;
    /** 地面弹跳默认最大高度 */
    public static final float DEFAULT_FLOOR_MAX_HEIGHT = 2.0F;

    private ScreenEffects() {
    }

    // ==================== 屏幕震动 ====================

    /**
     * 给单个玩家发送屏幕震动特效。
     *
     * @param ticks     持续时间（tick）
     * @param intensity 震动强度（随剩余时间线性衰减）
     */
    public static void shake(ServerPlayerEntity player, int ticks, float intensity) {
        if (player == null) {
            return;
        }
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeInt(ticks);
        buf.writeFloat(intensity);
        ServerPlayNetworking.send(player, SCREEN_SHAKE_CHANNEL, buf);
    }

    /** 给世界内所有在线玩家发送屏幕震动特效 */
    public static void shakeAll(ServerWorld world, int ticks, float intensity) {
        if (world == null) {
            return;
        }
        for (ServerPlayerEntity player : world.getPlayers()) {
            shake(player, ticks, intensity);
        }
    }

    // ==================== 黑闪 ====================

    /**
     * 给单个玩家发送黑闪特效（屏幕黑白反转后淡出）。
     *
     * @param ticks 持续时间（tick）
     */
    public static void flash(ServerPlayerEntity player, int ticks) {
        if (player == null) {
            return;
        }
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeInt(ticks);
        ServerPlayNetworking.send(player, SCREEN_FLASH_CHANNEL, buf);
    }

    /** 给世界内所有在线玩家发送黑闪特效 */
    public static void flashAll(ServerWorld world, int ticks) {
        if (world == null) {
            return;
        }
        for (ServerPlayerEntity player : world.getPlayers()) {
            flash(player, ticks);
        }
    }

    // ==================== 视角晃动 ====================

    /**
     * 给单个玩家发送视角晃动特效。
     *
     * @param ticks    总持续时间（tick）
     * @param maxAngle 最大晃动角度（度）
     * @param riseTicks 到达最大角度所需的 tick（之后平滑回落）
     */
    public static void sway(ServerPlayerEntity player, int ticks, float maxAngle, int riseTicks) {
        if (player == null) {
            return;
        }
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeInt(ticks);
        buf.writeFloat(maxAngle);
        buf.writeInt(riseTicks);
        ServerPlayNetworking.send(player, SCREEN_SWAY_CHANNEL, buf);
    }

    /** 给世界内所有在线玩家发送视角晃动特效 */
    public static void swayAll(ServerWorld world, int ticks, float maxAngle, int riseTicks) {
        if (world == null) {
            return;
        }
        for (ServerPlayerEntity player : world.getPlayers()) {
            sway(player, ticks, maxAngle, riseTicks);
        }
    }

    // ==================== 天空贴图替换 ====================

    /**
     * 给单个玩家发送天空贴图替换特效（在原版天空之上叠加指定图片，结束后恢复）。
     *
     * @param ticks        持续时间（tick）
     * @param image        贴图 Identifier，不能为 null
     * @param fadeInTicks  淡入时长（tick），0 表示直接显示
     * @param fadeOutTicks 淡出时长（tick），0 表示结束时直接消失
     */
    public static void skyImage(ServerPlayerEntity player, int ticks, Identifier image,
                                int fadeInTicks, int fadeOutTicks) {
        if (player == null || image == null) {
            return;
        }
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeInt(ticks);
        buf.writeIdentifier(image);
        buf.writeInt(fadeInTicks);
        buf.writeInt(fadeOutTicks);
        ServerPlayNetworking.send(player, SKY_IMAGE_CHANNEL, buf);
    }

    /**
     * 给单个玩家发送天空贴图替换特效（贴图路径形式）。
     * <p>
     * {@code imagePath} 包含 ':' 时按完整 Identifier 解析（如 {@code "minecraft:textures/..."}），
     * 否则自动补上本模组命名空间；解析失败时忽略本次调用。
     */
    public static void skyImage(ServerPlayerEntity player, int ticks, String imagePath,
                                int fadeInTicks, int fadeOutTicks) {
        skyImage(player, ticks, parseImagePath(imagePath), fadeInTicks, fadeOutTicks);
    }

    /** 给世界内所有在线玩家发送天空贴图替换特效 */
    public static void skyImageAll(ServerWorld world, int ticks, Identifier image,
                                   int fadeInTicks, int fadeOutTicks) {
        if (world == null) {
            return;
        }
        for (ServerPlayerEntity player : world.getPlayers()) {
            skyImage(player, ticks, image, fadeInTicks, fadeOutTicks);
        }
    }

    /** 给世界内所有在线玩家发送天空贴图替换特效（贴图路径形式） */
    public static void skyImageAll(ServerWorld world, int ticks, String imagePath,
                                   int fadeInTicks, int fadeOutTicks) {
        skyImageAll(world, ticks, parseImagePath(imagePath), fadeInTicks, fadeOutTicks);
    }

    private static Identifier parseImagePath(String imagePath) {
        if (imagePath == null || imagePath.isEmpty()) {
            return null;
        }
        if (imagePath.indexOf(':') >= 0) {
            return Identifier.tryParse(imagePath);
        }
        return Identifier.tryParse(NekoAdventureConstants.MOD_ID + ":" + imagePath);
    }

    // ==================== 地面方块弹跳 ====================

    /**
     * 给单个玩家发送地面方块弹跳特效（以 center 为圆心的圆形区域）。
     *
     * @param radius    圆形半径
     * @param minHeight 最小弹跳高度
     * @param maxHeight 最大弹跳高度
     */
    public static void floorShake(ServerPlayerEntity player, BlockPos center, double radius,
                                  float minHeight, float maxHeight) {
        floorShake(player, center, 0.0, radius, minHeight, maxHeight);
    }

    /**
     * 给单个玩家发送地面方块弹跳特效（以 center 为圆心的环形区域）。
     *
     * @param innerRadius 内半径（小于等于 0 表示不挖空中心）
     * @param outerRadius 外半径
     * @param minHeight   最小弹跳高度
     * @param maxHeight   最大弹跳高度
     */
    public static void floorShake(ServerPlayerEntity player, BlockPos center,
                                  double innerRadius, double outerRadius,
                                  float minHeight, float maxHeight) {
        if (player == null || center == null) {
            return;
        }
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBlockPos(center);
        buf.writeDouble(innerRadius);
        buf.writeDouble(outerRadius);
        buf.writeFloat(minHeight);
        buf.writeFloat(maxHeight);
        ServerPlayNetworking.send(player, FLOOR_SHAKE_CHANNEL, buf);
    }

    /** 给世界内所有在线玩家发送地面方块弹跳特效（使用默认弹跳高度） */
    public static void floorShakeAll(ServerWorld world, BlockPos center, double radius) {
        floorShakeAll(world, center, 0.0, radius, false, DEFAULT_FLOOR_MIN_HEIGHT, DEFAULT_FLOOR_MAX_HEIGHT);
    }

    /** 给世界内所有在线玩家发送地面方块弹跳特效（圆形区域） */
    public static void floorShakeAll(ServerWorld world, BlockPos center, double radius,
                                     float minHeight, float maxHeight) {
        floorShakeAll(world, center, 0.0, radius, false, minHeight, maxHeight);
    }

    /**
     * 给世界内所有在线玩家发送地面方块弹跳特效（圆形区域）。
     *
     * @param destroyBlocks 是否同时破坏该区域的表面方块
     */
    public static void floorShakeAll(ServerWorld world, BlockPos center, double radius,
                                     boolean destroyBlocks, float minHeight, float maxHeight) {
        floorShakeAll(world, center, 0.0, radius, destroyBlocks, minHeight, maxHeight);
    }

    /** 给世界内所有在线玩家发送地面方块弹跳特效（环形区域） */
    public static void floorShakeAll(ServerWorld world, BlockPos center,
                                     double innerRadius, double outerRadius,
                                     float minHeight, float maxHeight) {
        floorShakeAll(world, center, innerRadius, outerRadius, false, minHeight, maxHeight);
    }

    /**
     * 给世界内所有在线玩家发送地面方块弹跳特效（环形区域）。
     *
     * @param destroyBlocks 是否同时破坏该区域的表面方块（跳过空气与无法破坏的方块）
     */
    public static void floorShakeAll(ServerWorld world, BlockPos center,
                                     double innerRadius, double outerRadius,
                                     boolean destroyBlocks, float minHeight, float maxHeight) {
        if (world == null || center == null) {
            return;
        }
        for (ServerPlayerEntity player : world.getPlayers()) {
            floorShake(player, center, innerRadius, outerRadius, minHeight, maxHeight);
        }
        if (destroyBlocks) {
            destroyFloorBlocks(world, center, innerRadius, outerRadius);
        }
    }

    private static void destroyFloorBlocks(ServerWorld world, BlockPos center,
                                           double innerRadius, double outerRadius) {
        int r = (int) Math.ceil(outerRadius);
        double innerSq = innerRadius * innerRadius;
        double outerSq = outerRadius * outerRadius;

        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double distSq = dx * dx + dz * dz;
                if (distSq > outerSq) {
                    continue;
                }
                if (innerSq > 0 && distSq < innerSq) {
                    continue;
                }
                BlockPos pos = center.add(dx, 0, dz);
                BlockState state = world.getBlockState(pos);
                if (state.isAir() || state.getHardness(world, pos) < 0) {
                    continue;
                }
                world.breakBlock(pos, false);
            }
        }
    }
}
