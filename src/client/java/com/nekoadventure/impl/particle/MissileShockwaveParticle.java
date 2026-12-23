package com.nekoadventure.impl.particle;

import net.minecraft.client.particle.*;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

//这个粒子由LAOMAO_NG提供
public class MissileShockwaveParticle extends SpriteBillboardParticle {

    public static final float MAX_SIZE = 48.0F;
    public static final int LIFETIME = 60;
    public static final float START_SIZE_RATIO = 0.02F;
    public static final float FADE_START = 0.8F;
    public static final float Y_OFFSET = 0.08F;

    private static final int FULL_BRIGHT = LightmapTextureManager.MAX_LIGHT_COORDINATE;

    protected MissileShockwaveParticle(ClientWorld world, double x, double y, double z, SpriteProvider spriteProvider) {
        super(world, x, y, z);
        this.maxAge = LIFETIME;
        this.gravityStrength = 0.0F;
        this.collidesWithWorld = false;
        this.velocityX = 0.0D;
        this.velocityY = 0.0D;
        this.velocityZ = 0.0D;
        this.setColor(1.0F, 1.0F, 1.0F);
        this.alpha = 1.0F;

        this.setSprite(spriteProvider);
        double half = MAX_SIZE / 2.0D + 1.0D;
        this.setBoundingBox(new Box(
                x - half, y - 1.0D, z - half,
                x + half, y + 1.0D, z + half));
    }

    @Override
    public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public void tick() {
        this.prevPosX = this.x;
        this.prevPosY = this.y;
        this.prevPosZ = this.z;
        if (this.age++ >= this.maxAge) {
            this.markDead();
        }
    }

    @Override
    protected int getBrightness(float tint) {
        return FULL_BRIGHT;
    }

    @Override
    public void buildGeometry(VertexConsumer vertexConsumer, Camera camera, float tickDelta) {
        float progress = MathHelper.clamp((this.age + tickDelta) / (float) this.maxAge, 0.0F, 1.0F);
        float inv = 1.0F - progress;
        float eased = 1.0F - inv * inv * inv;

        float size = MAX_SIZE * MathHelper.lerp(eased, START_SIZE_RATIO, 1.0F);
        float half = size * 0.5F;

        float a = computeFadeAlpha(progress) * this.alpha;
        if (a <= 0.003F) {
            return;
        }
        Vec3d cam = camera.getPos();
        float cx = (float) (MathHelper.lerp(tickDelta, this.prevPosX, this.x) - cam.x);
        float cy = (float) (MathHelper.lerp(tickDelta, this.prevPosY, this.y) - cam.y) + Y_OFFSET;
        float cz = (float) (MathHelper.lerp(tickDelta, this.prevPosZ, this.z) - cam.z);

        float x0 = cx - half, x1 = cx + half;
        float z0 = cz - half, z1 = cz + half;

        float u0 = this.getMinU(), u1 = this.getMaxU();
        float v0 = this.getMinV(), v1 = this.getMaxV();
        int light = this.getBrightness(tickDelta);

        vertex(vertexConsumer, x0, cy, z0, u0, v0, a, light);
        vertex(vertexConsumer, x0, cy, z1, u0, v1, a, light);
        vertex(vertexConsumer, x1, cy, z1, u1, v1, a, light);
        vertex(vertexConsumer, x1, cy, z0, u1, v0, a, light);

        vertex(vertexConsumer, x1, cy, z0, u1, v0, a, light);
        vertex(vertexConsumer, x1, cy, z1, u1, v1, a, light);
        vertex(vertexConsumer, x0, cy, z1, u0, v1, a, light);
        vertex(vertexConsumer, x0, cy, z0, u0, v0, a, light);
    }

    private static float computeFadeAlpha(float progress) {
        if (progress <= FADE_START) {
            return 1.0F;
        }
        float f = MathHelper.clamp((progress - FADE_START) / (1.0F - FADE_START), 0.0F, 1.0F);
        float smooth = f * f * (3.0F - 2.0F * f);
        return 1.0F - smooth;
    }

    private void vertex(VertexConsumer vc, float x, float y, float z, float u, float v, float a, int light) {
        vc.vertex(x, y, z)
                .texture(u, v)
                .color(this.red, this.green, this.blue, a)
                .light(light)
                .next();
    }

    public static class Factory implements ParticleFactory<DefaultParticleType> {
        private final SpriteProvider spriteProvider;

        public Factory(SpriteProvider spriteProvider) {
            this.spriteProvider = spriteProvider;
        }

        @Nullable
        @Override
        public Particle createParticle(DefaultParticleType type, ClientWorld world,
                                       double x, double y, double z,
                                       double velocityX, double velocityY, double velocityZ) {
            return new MissileShockwaveParticle(world, x, y, z, this.spriteProvider);
        }
    }
}

