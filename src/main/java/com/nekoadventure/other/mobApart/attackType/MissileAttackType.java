package com.nekoadventure.other.mobApart.attackType;

import com.nekoadventure.entity.missile.MissileEntity;
import com.nekoadventure.network.mob.ScreenFlashNetworking;
import com.nekoadventure.network.mob.ScreenShakeNetworking;
import com.nekoadventure.network.mob.ScreenSwayNetworking;
import com.nekoadventure.other.mobApart.MissileModelType;
import com.nekoadventure.particle.ModParticleTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

import java.util.List;

public class MissileAttackType extends AttackType {

    @Override
    public void executeMovement(MissileEntity entity, double range, double speed) {
        int t = entity.age - 1;
        if (t == 0) {
            LivingEntity markedEntity = findNearestTarget(entity, range);
            if (markedEntity != null) {
                if (markedEntity.distanceTo(entity.getOwner()) >= range / 2) {
                    markedEntity = findRandomTarget(entity, range);
                }
            }
            entity.setMarkedEntity(markedEntity);
        } else if (t <= 40) {
            entity.addVelocity(0, 0.5, 0);
            Entity owner = entity.getOwner();
            entity.setYaw(owner != null ? owner.getYaw() : entity.getYaw());
            entity.setPitch(-90.0F);
            if (entity.getWorld() instanceof ServerWorld) {
                ((ServerWorld) entity.getWorld()).spawnParticles(ParticleTypes.CLOUD,
                        entity.getX(), entity.getY(), entity.getZ(), 1, 0.1, 0, 0, 0.1);
            }
        } else if (t == 50) {
            LivingEntity markedEntity = entity.getMarkedEntity();
            if (markedEntity != null) {
                entity.setPosition(markedEntity.getX(), markedEntity.getY() + 20.0, markedEntity.getZ());
                entity.setVelocity(Vec3d.ZERO);
            } else {
                entity.kill();
            }
        } else if (t <= 60) {
            LivingEntity markedEntity = entity.getMarkedEntity();
            if (markedEntity != null && markedEntity.isAlive()) {
                Vec3d targetPos = new Vec3d(markedEntity.getX(), markedEntity.getY() + 1, markedEntity.getZ());
                Vec3d currentPos = entity.getPos().add(0, -1, 0);
                Vec3d diff = targetPos.subtract(currentPos);
                double dist = diff.length();
                int remainingTicks = 60 - t + 1;
                if (entityCollision(entity) || remainingTicks <= 1) {
                    entity.setPosition(targetPos.x, targetPos.y + 0.5, targetPos.z);
                    entity.setVelocity(Vec3d.ZERO);
                    if (entity.getMissileModelType().equals(MissileModelType.MISSILE)) {
                        entity.setMissileModelType(MissileModelType.NULL);
                        entity.getWorld().playSound(null, entity.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE,
                                SoundCategory.PLAYERS, 1.0f + (float) entity.getDamage() / 50, 1.0F);
                        LivingEntity nearest = findNearestTarget(entity, 1.0);
                        entity.setHitboxSize(5.0f, 0.5f);
                        if (entity.getWorld() instanceof ServerWorld) {
                            if (nearest != null) {
                                ((ServerWorld) entity.getWorld()).spawnParticles(ModParticleTypes.MISSILE_SHOCK,
                                        entity.getX(), nearest.getY(), entity.getZ(), 1, 0.1, 0.1, 0.1, 0.0);
                                entity.teleport(nearest.getX(), nearest.getY() + 0.2, nearest.getZ());
                                entity.setDamage(entity.getDamage() / 2);
                            }
                            ((ServerWorld) entity.getWorld()).spawnParticles(ParticleTypes.EXPLOSION,
                                    entity.getX(), entity.getY(), entity.getZ(), 5 + (int) entity.getDamage(), 2, 2, 2, 0);
                        }
                        if (entity.getDamage() >= 100) {
                            List<PlayerEntity> playerEntities = entity.getWorld().getEntitiesByClass(
                                    PlayerEntity.class,
                                    entity.getBoundingBox().expand(range),
                                    player -> true
                            );
                            if (!playerEntities.isEmpty()) {
                                for (PlayerEntity playerEntity : playerEntities) {
                                    if (playerEntity instanceof ServerPlayerEntity) {
                                        ScreenFlashNetworking.sendToPlayer((ServerPlayerEntity) playerEntity, 7);
                                        ScreenShakeNetworking.sendToPlayer((ServerPlayerEntity) playerEntity, 60, 0.5f);
                                        ScreenSwayNetworking.sendToPlayer((ServerPlayerEntity) playerEntity, 50, 30, 5);
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Vec3d dir = diff.normalize();
                    Vec3d velocity = dir.multiply(dist / remainingTicks);
                    entity.setVelocity(velocity);
                    entity.setYaw((float) Math.toDegrees(Math.atan2(-dir.x, dir.z)));
                    entity.setPitch((float) Math.toDegrees(Math.atan2(-dir.y,
                            Math.sqrt(dir.x * dir.x + dir.z * dir.z))));
                }
            }
        }
    }
}
