package com.nekoadventure.event.itemApart;

import com.nekoadventure.item.nekoItem.AbstractNekoItem;
import com.nekoadventure.item.nekoItem.attackTypeItem.AbstractNekoSpecificItem;
import com.nekoadventure.item.other.NekoPackageItem;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;

//这个类是用来让生物大一统触发受伤特效的(力大砖飞了)
public class NekoPackageAttackEffectHandler {
    //特效道具本身也会调用受伤方法，所以做了一个防止递归的成员
    private static boolean isApplyingAttackEffect = false;

    public static void register() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            applyAttackEffect(entity, source);
            return true;
        });
    }

    private static void applyAttackEffect(LivingEntity target, DamageSource source) {
        if (isApplyingAttackEffect) {return;}
        if (!(source.getAttacker() instanceof PlayerEntity player)) {return;}
        if (!target.isAttackable()) {return;}
        if (target.timeUntilRegen > 10) {return;}
        ItemStack offHandStack = player.getOffHandStack();
        if (!(offHandStack.getItem() instanceof NekoPackageItem)) {return;}
        if (NekoPackageItem.getIsFinished(offHandStack) == 2) {return;}
        ArrayList<AbstractNekoItem> specificItems = NekoPackageItem.getNekoItems(offHandStack, false, 1);
        if (specificItems.isEmpty()) {return;}
        isApplyingAttackEffect = true;
        try {
            for (int i = specificItems.size(); i >= 1; i--) {
                if (specificItems.get(i - 1) instanceof AbstractNekoSpecificItem specificItem) {
                    specificItem.applySpecificItem(player, target);
                }
            }
        } finally {
            isApplyingAttackEffect = false;
        }
    }
}
