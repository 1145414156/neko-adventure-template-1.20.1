package com.nekoadventure.impl.particle;

import net.minecraft.client.particle.CherryLeavesParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;

public class GreedyCoinParticle extends CherryLeavesParticle {
    protected GreedyCoinParticle(ClientWorld world, double x, double y, double z,
                                 SpriteProvider spriteProvider) {
        super(world, x, y, z, spriteProvider);
        this.scale *= 3.0f;
    }
}
