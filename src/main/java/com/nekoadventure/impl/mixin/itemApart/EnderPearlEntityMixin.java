package com.nekoadventure.impl.mixin.itemApart;

import com.nekoadventure.api.tool.mazeApart.MazeBlockToolManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//不允许玩家在is_maze维度使用末影珍珠
@Mixin(EnderPearlEntity.class)
public class EnderPearlEntityMixin {
    @Inject(method = "onCollision", at = @At("HEAD"), cancellable = true)
    private void onCollision(HitResult hitResult, CallbackInfo ci) {
        EnderPearlEntity pearl = (EnderPearlEntity)(Object)this;
        Entity owner = pearl.getOwner();
        if (owner instanceof PlayerEntity) {
            if (pearl.getWorld() instanceof ServerWorld serverWorld && MazeBlockToolManager.isMazeDimension(serverWorld)) {
                ci.cancel();
                pearl.discard();
            }
        }
    }
}