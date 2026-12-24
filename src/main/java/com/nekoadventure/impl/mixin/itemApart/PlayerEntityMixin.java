package com.nekoadventure.impl.mixin.itemApart;

import com.nekoadventure.api.tool.mazeApart.PlayerBlackScreenState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin extends LivingEntity {
    protected PlayerEntityMixin(EntityType<? extends LivingEntity> entityType, World world) {
		super(entityType, world);
	}

    //这个是让玩家黑屏(前往下一层)的时候无法移动的方法
    @Inject(method = "getMovementSpeed", at = @At("RETURN"), cancellable = true)
    private void onGetMovementSpeed(CallbackInfoReturnable<Float> cir) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (PlayerBlackScreenState.isBlackScreen(player.getUuid())) {
            cir.setReturnValue(0.0f);
        }
    }
    //这个是让玩家黑屏的时候无法跳跃
    @Inject(method = "jump", at = @At("HEAD"), cancellable = true)
    private void onJump(CallbackInfo ci) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (PlayerBlackScreenState.isBlackScreen(player.getUuid())) {
            ci.cancel();
        }
    }
}