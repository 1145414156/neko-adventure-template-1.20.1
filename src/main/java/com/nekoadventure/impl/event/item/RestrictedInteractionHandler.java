package com.nekoadventure.impl.event.item;

import com.nekoadventure.impl.effect.ModStatusEffects;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;

//在迷宫诅咒或Boss战状态下阻止玩家破坏方块与交互方块
public class RestrictedInteractionHandler {
    public static void register() {
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) ->
                !isRestricted(player));
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (world.isClient()) {
                return ActionResult.PASS;
            }
            if (isRestricted(player)) {
                return ActionResult.FAIL;
            }
            return ActionResult.PASS;
        });
    }

    private static boolean isRestricted(PlayerEntity player) {
        return player.hasStatusEffect(ModStatusEffects.MAZE_CURSE)
                || player.hasStatusEffect(ModStatusEffects.BOSS_FIGHT);
    }
}
