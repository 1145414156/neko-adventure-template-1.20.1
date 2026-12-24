package com.nekoadventure.impl.other.mobApart;

import com.nekoadventure.api.entity.missile.attackType.AttackType;
import com.nekoadventure.api.tool.NekoAdventureConstants;
import com.nekoadventure.impl.other.mobApart.attackType.*;
import net.minecraft.util.Identifier;

/**
 * 主模组内置弹幕攻击逻辑常量。
 * 注册表本身位于 API 层 {@link com.nekoadventure.api.entity.missile.attackType.AttackTypes}，
 * 本类只负责把内置 AttackType 实例注册进去并暴露成常量。
 */
public final class AttackTypes {

    private static Identifier id(String path) {
        return new Identifier(NekoAdventureConstants.MOD_ID, path);
    }

    private static AttackType registerBuiltin(Identifier name, AttackType attackType) {
        return com.nekoadventure.api.entity.missile.attackType.AttackTypes.register(name, attackType);
    }

    public static final AttackType BULLET = registerBuiltin(id("bullet"), new BulletAttackType());
    public static final AttackType BRIMSTONE = registerBuiltin(id("brimstone"), new BrimstoneAttackType());
    public static final AttackType LAZY = registerBuiltin(id("lazy"), new LazyAttackType());
    public static final AttackType JOYEUSE = registerBuiltin(id("joyeuse"), new JoyeuseAttackType());
    public static final AttackType DELAY = registerBuiltin(id("delay"), new DelayAttackType());
    public static final AttackType BOOMERANG = registerBuiltin(id("boomerang"), new BoomerangAttackType());
    public static final AttackType HOMING = registerBuiltin(id("homing"), new HomingAttackType());
    public static final AttackType ELLIPSE = registerBuiltin(id("ellipse"), new EllipseAttackType());
    public static final AttackType ZENITH = registerBuiltin(id("zenith"), new ZenithAttackType());
    public static final AttackType MISSILE = registerBuiltin(id("missile"), new MissileAttackType());
    public static final AttackType SINGULARITY = registerBuiltin(id("singularity"), new SingularityAttackType());
    public static final AttackType SINGULARITY_HOLD = registerBuiltin(id("singularity_hold"), new SingularityHoldAttackType());
    public static final AttackType GRAVITY = registerBuiltin(id("gravity"), new GravityAttackType());
    public static final AttackType PARABOLA = registerBuiltin(id("parabola"), new ParabolaAttackType());

    private AttackTypes() {
    }

    /** 显式触发本类初始化，确保内置攻击类型已注册进 API 注册表 */
    public static void ensureBuiltinRegistered() {
    }
}
