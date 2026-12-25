package com.nekoadventure.api.ui;

import net.minecraft.util.Identifier;

/**
 * 自定义 BossBar 血条基类。
 *
 * <p>子类需要：
 * <ol>
 *   <li>构造时传入 Boss 的 EntityType ID 和血条纹理的 Identifier；</li>
 *   <li>按需覆盖 {@code textureWidth}、{@code stripHeight} 等尺寸字段；</li>
 *   <li>通过 {@link CustomBossBarRegistry#register(AbstractCustomBossBar)} 注册。</li>
 * </ol>
 *
 * <p>血条的 X 坐标和渲染高度会根据 {@code barWidth} 自动居中/缩放，
 * 子类只需要改尺寸字段，不需要手动算偏移。
 */
public abstract class AbstractCustomBossBar {

    /** 原版血条宽度，用于居中计算 */
    private static final int VANILLA_BAR_WIDTH = 182;

    private final Identifier bossEntityTypeId;
    private final Identifier texture;
    private final String displayNameKey;

    /** 纹理尺寸（像素），子类可覆盖 */
    protected int textureWidth = 186;
    protected int textureHeight = 48;
    /** 单条纹理高度（每帧高度），子类可覆盖 */
    protected int stripHeight = 24;
    /** 填充条在纹理中的 V 偏移 */
    protected int fillStripV = 0;
    /** 背景条在纹理中的 V 偏移 */
    protected int trackStripV = 24;
    /** 目标渲染宽度（像素），高度自动算 */
    protected int barWidth = 273;
    /** 血条 Y 坐标（相对屏幕顶部） */
    protected int barTopY = 8;

    protected AbstractCustomBossBar(Identifier bossEntityTypeId, Identifier texture) {
        this.bossEntityTypeId = bossEntityTypeId;
        this.texture = texture;
        // 从 EntityType id 推导翻译键：nekoadventure:grand_knight → entity.nekoadventure.grand_knight
        this.displayNameKey = "entity." + bossEntityTypeId.getNamespace()
                + "." + bossEntityTypeId.getPath();
    }

    public Identifier getBossEntityTypeId() {
        return bossEntityTypeId;
    }

    public Identifier getTexture() {
        return texture;
    }

    /** Boss 的显示名翻译键，例如 {@code entity.nekoadventure.grand_knight}。 */
    public String getDisplayNameKey() {
        return displayNameKey;
    }

    /** 计算渲染高度（基于 barWidth / textureWidth）。 */
    public int getBarHeight() {
        return Math.round(stripHeight * ((float) barWidth / textureWidth));
    }

    /** 计算 X 坐标，自动居中。{@code vanillaX} 是原版传入的血条左边缘。 */
    public int getBarX(int vanillaX) {
        return vanillaX - (barWidth - VANILLA_BAR_WIDTH) / 2;
    }

    public int getTextureWidth() {
        return textureWidth;
    }

    public int getTextureHeight() {
        return textureHeight;
    }

    public int getStripHeight() {
        return stripHeight;
    }

    public int getFillStripV() {
        return fillStripV;
    }

    public int getTrackStripV() {
        return trackStripV;
    }

    public int getBarWidth() {
        return barWidth;
    }

    public int getBarTopY() {
        return barTopY;
    }
}