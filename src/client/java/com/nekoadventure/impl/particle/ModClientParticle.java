package com.nekoadventure.impl.particle;

import net.fabricmc.fabric.api.client.particle.v1.FabricSpriteProvider;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.particle.*;

public class ModClientParticle {
    public static void init() {
        ParticleFactoryRegistry.getInstance().register(
                ModParticleTypes.LANCE_ATTACK,
                SweepAttackParticle.Factory::new
        );
        ParticleFactoryRegistry.getInstance().register(
                ModParticleTypes.BRIMSTONE_ATTACK1,
                FlameParticle.Factory::new
        );
        ParticleFactoryRegistry.getInstance().register(
                ModParticleTypes.BRIMSTONE_ATTACK2,
                FlameParticle.Factory::new
        );
        ParticleFactoryRegistry.getInstance().register(
                ModParticleTypes.GREEDY_COIN,
                (FabricSpriteProvider provider) -> (parameters, world, x, y, z,
                                                     velocityX, velocityY, velocityZ) ->
                        new GreedyCoinParticle(world, x, y, z, provider)
        );
        ParticleFactoryRegistry.getInstance().register(
                ModParticleTypes.MISSILE_SHOCK, MissileShockwaveParticle.Factory::new);

    }
}
