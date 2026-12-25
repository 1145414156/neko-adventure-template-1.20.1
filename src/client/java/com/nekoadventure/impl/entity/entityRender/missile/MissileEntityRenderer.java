package com.nekoadventure.impl.entity.entityRender.missile;


import com.nekoadventure.api.entity.missile.AbstractMissileEntity;
import com.nekoadventure.api.tool.NekoAdventureConstants;
import com.nekoadventure.api.tool.entityApart.mssileRenderer.BrimstoneBeamRendererHandler;
import com.nekoadventure.api.tool.entityApart.mssileRenderer.BrimstoneBeamTextureRenderHandler;
import com.nekoadventure.api.tool.entityApart.mssileRenderer.ItemTextureBakedModelHandler;
import com.nekoadventure.impl.entity.ModEntityModelLayers;
import com.nekoadventure.impl.entity.missile.MissileEntity;
import com.nekoadventure.impl.entity.model.missile.BoomerangModel;
import com.nekoadventure.impl.entity.model.missile.MissileModel;
import com.nekoadventure.impl.entity.model.missile.TornadoModel;
import com.nekoadventure.impl.item.ModItems;
import com.nekoadventure.api.entity.missile.MissileModelType;
import com.nekoadventure.impl.particle.ModParticleTypes;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedModelManager;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;


public class MissileEntityRenderer extends EntityRenderer<MissileEntity> {

    private static final Identifier TEXTURE_DEFAULT = MissileEntity.DEFAULT_MISSILE_TEXTURE;
    private static final Identifier TEXTURE_BRIMSTONE =
            new Identifier(NekoAdventureConstants.MOD_ID, "textures/entity/missile/brimstone.png");
    private static final Identifier TEXTURE_JOYEUSE =
            new Identifier(NekoAdventureConstants.MOD_ID, "textures/entity/missile/joyeuse.png");
    private static final Identifier TEXTURE_BOOMERANG=
            new Identifier(NekoAdventureConstants.MOD_ID, "textures/entity/missile/boomerang.png");
    private static final Identifier TEXTURE_TORNADO=
            new Identifier(NekoAdventureConstants.MOD_ID, "textures/entity/missile/tornado.png");
    private static final Identifier TEXTURE_MISSILE=
            new Identifier(NekoAdventureConstants.MOD_ID, "textures/entity/missile/missile.png");

    private static final ItemStack COMMON_STACK = new ItemStack(ModItems.NEKO_FOOD_CAN);
    private static final ItemStack JOYEUSE_STACK = new ItemStack(ModItems.JOYEUSE);

    private static final Vector3f ITEM_BLADE_AXIS = new Vector3f(0.70710678f, 0.70710678f, 0.0f);

    private static final Map<BakedModel, float[]> MODEL_BOUNDS = new WeakHashMap<>();
    private static final Set<Identifier> MISSING_MODEL_WARNED = new HashSet<>();

    private final BoomerangModel modelBoomerang;
    private final MissileModel modelMissile;
    private final TornadoModel  modelTornado;

    public MissileEntityRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
        this.modelBoomerang=new BoomerangModel(ctx.getPart(ModEntityModelLayers.BOOMERANG));
        this.modelMissile = new MissileModel(ctx.getPart(ModEntityModelLayers.MISSILE));
        this.modelTornado=new TornadoModel(ctx.getPart(ModEntityModelLayers.TORNADO));
    }

    @Override
    public void render(MissileEntity entity, float yaw, float tickDelta,
                       MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);

        float red =1.0f;
        float green = 1.0f;
        float blue = 1.0f;

        if (entity.getMissileModelType() == MissileModelType.BRIMSTONE ||
                entity.getMissileModelType() == MissileModelType.LARGE_BRIMSTONE ||
                entity.getMissileModelType() == MissileModelType.VERTICAL_TEXTURE) {
            boolean laser = entity.getMissileModelType()==MissileModelType.VERTICAL_TEXTURE;
            if (entity.getFlag()<=0){
                if (!laser && entity.getWorld() instanceof ClientWorld clientWorld) {
                    double x = MathHelper.lerp(tickDelta, entity.prevX, entity.getX());
                    double y = MathHelper.lerp(tickDelta, entity.prevY, entity.getY());
                    double z = MathHelper.lerp(tickDelta, entity.prevZ, entity.getZ());
                    DustParticleEffect ash = new DustParticleEffect(
                            new Vector3f(1.0f, 0, 0), 0.75f);
                    clientWorld.addParticle(ash,
                                    x , y , z ,
                                    0.0, 0.0, 0.0);

                }
            }
            else {
                Matrix3f baseNormal = new Matrix3f(matrices.peek().getNormalMatrix());
                int duration=entity.age;
                int time=entity.getTime();
                float progress = (float) duration / Math.max(1, time);
                float eased = (float) Math.pow(progress,10);
                Vec3d look = entity.getRotationVec(tickDelta);
                float uMid = 0.999f;
                float halfWidth = entity.getMissileModelType() == MissileModelType.LARGE_BRIMSTONE
                        ? 1.2f
                        : 0.6f;
                float inner = halfWidth * (1.0f - eased);
                Identifier texture = laser
                        ? resolveTexture(entity)
                        : BrimstoneBeamTextureRenderHandler.resolve(entity, entity.age % 5 / 2);

                VertexConsumer consumer = vertexConsumers.getBuffer(
                        RenderLayer.getEntityTranslucentEmissive(texture));
                AbstractMissileEntity next = BrimstoneBeamRendererHandler.findNext(entity);
                BrimstoneBeamRendererHandler.render(entity, next, look, tickDelta, inner, baseNormal, matrices,
                        consumer, uMid, this.dispatcher.camera.getPos());
               if (!laser && entity.getWorld() instanceof ClientWorld clientWorld
                        && (entity.getFlag() > 2 || entity.getFlag() < 1)
                        ) {
                   double px = MathHelper.lerp(tickDelta, entity.prevX, entity.getX()) - look.x;
                   double py = MathHelper.lerp(tickDelta, entity.prevY, entity.getY()) - look.y;
                   double pz = MathHelper.lerp(tickDelta, entity.prevZ, entity.getZ()) - look.z;
                   double speed = 1.0;
                   double spread = 0.3;

                   double vx = look.x * speed + (clientWorld.random.nextDouble() - 0.5) * spread;
                   double vy = look.y * speed + (clientWorld.random.nextDouble() - 0.5) * spread;
                   double vz = look.z * speed + (clientWorld.random.nextDouble() - 0.5) * spread;
                   if (clientWorld.random.nextDouble() > 0.99) {
                       switch (clientWorld.random.nextInt(3)) {
                           case 0 -> clientWorld.addParticle(ModParticleTypes.BRIMSTONE_ATTACK1, px, py, pz, vx, vy, vz);
                           case 1 -> clientWorld.addParticle(ModParticleTypes.BRIMSTONE_ATTACK2, px, py, pz, vx, vy, vz);
                           default -> clientWorld.addParticle(
                                   new DustParticleEffect(new Vector3f(1.0f, 0.0f, 0.0f), 1.0f),
                                   px, py, pz, vx, vy, vz);
                       }
                   }
                }
            }
        }

        else if (entity.getMissileModelType() == MissileModelType.JOYEUSE) {
            BakedModel model = MinecraftClient.getInstance().getItemRenderer()
                    .getModel(JOYEUSE_STACK, entity.getWorld(), null, entity.getId());
            if (model != null) {
                matrices.push();
                this.applyItemBladeOrientation(entity, tickDelta, matrices);
                float size = 1.5f;
                matrices.scale(size, size, size);
                MinecraftClient.getInstance().getItemRenderer().renderItem(
                        JOYEUSE_STACK,
                        ModelTransformationMode.NONE,
                        false,
                        matrices,
                        vertexConsumers,
                        LightmapTextureManager.MAX_LIGHT_COORDINATE,
                        OverlayTexture.DEFAULT_UV,
                        model
                );
                matrices.pop();
            }
        }

        else if (entity.getMissileModelType() == MissileModelType.ITEM_TEXTURE) {
            BakedModel model = ItemTextureBakedModelHandler.get(resolveTexture(entity));
            matrices.push();
            this.applyItemBladeOrientation(entity, tickDelta, matrices);
            float size = 0.75f;
            matrices.scale(size, size, size);
            MinecraftClient.getInstance().getItemRenderer().renderItem(
                    COMMON_STACK,
                    ModelTransformationMode.NONE,
                    false,
                    matrices,
                    vertexConsumers,
                    LightmapTextureManager.MAX_LIGHT_COORDINATE,
                    OverlayTexture.DEFAULT_UV,
                    model
            );
            matrices.pop();
        }

        else if (entity.getMissileModelType() == MissileModelType.JSON_MODEL) {
            Identifier modelId = entity.getMissileModel();
            if (modelId != null) {
                BakedModel model = this.resolveJsonModel(modelId);
                matrices.push();
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0f - entity.getYaw(tickDelta)));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-entity.getPitch(tickDelta)));
                float[] bounds = modelBounds(model);
                if (bounds != null) {
                    float scaleX = axisScale(entity.getWidth(), bounds[3] - bounds[0]);
                    float scaleY = axisScale(entity.getHeight(), bounds[4] - bounds[1]);
                    float scaleZ = axisScale(entity.getWidth(), bounds[5] - bounds[2]);
                    matrices.translate(
                            scaleX * (0.5f - (bounds[0] + bounds[3]) / 2.0f),
                            entity.getHeight() / 2.0f + scaleY * (0.5f - (bounds[1] + bounds[4]) / 2.0f),
                            scaleZ * (0.5f - (bounds[2] + bounds[5]) / 2.0f));
                    matrices.scale(scaleX, scaleY, scaleZ);
                }
                MinecraftClient.getInstance().getItemRenderer().renderItem(
                        COMMON_STACK,
                        ModelTransformationMode.NONE,
                        false,
                        matrices,
                        vertexConsumers,
                        LightmapTextureManager.MAX_LIGHT_COORDINATE,
                        OverlayTexture.DEFAULT_UV,
                        model
                );
                matrices.pop();
            }
        }

        else if (entity.getMissileModelType() == MissileModelType.BOOMERANG) {
            matrices.push();
            this.modelBoomerang.setAngles(entity, 0, 0, entity.age, yaw, entity.getPitch());
            var vertexConsumer = vertexConsumers.getBuffer(
                    modelBoomerang.getLayer(TEXTURE_BOOMERANG));
            float rotation = (entity.age + tickDelta) * 20.0f;
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(rotation));
            modelBoomerang.render(matrices, vertexConsumer, light,
                    OverlayTexture.DEFAULT_UV, red, green, blue, 1.0f);
            matrices.pop();
        }
        else if (entity.getMissileModelType() == MissileModelType.TORNADO) {
            matrices.push();
            this.modelTornado.setAngles(entity, 0, 0, entity.age, yaw, entity.getPitch());
            var vertexConsumer = vertexConsumers.getBuffer(
                    modelTornado.getLayer(TEXTURE_BOOMERANG));
            float rotation = (entity.age + tickDelta) * 40.0f;
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(rotation));
            modelTornado.render(matrices, vertexConsumer, light,
                    OverlayTexture.DEFAULT_UV, red, green, blue, 1.0f);
            matrices.pop();
        }

        else if (entity.getMissileModelType()==MissileModelType.TEXTURE){
            matrices.push();
            matrices.multiply(this.dispatcher.getRotation());
            matrices.translate(0, 0.1, 0);
            float size = 0.4f;
            float half = size / 2.0f;
            Identifier texture = resolveTexture(entity);
            boolean customTexture = !TEXTURE_DEFAULT.equals(texture);
            float colorRed = 1.0f;
            float colorGreen = customTexture ? 1.0f : green;
            float colorBlue = customTexture ? 1.0f : blue;
            VertexConsumer vertexConsumer = vertexConsumers.getBuffer(
                    RenderLayer.getEntityCutoutNoCull(texture));
            Matrix4f mat = matrices.peek().getPositionMatrix();
            vertexConsumer.vertex(mat, -half, -half, 0)
                    .color(colorRed, colorGreen, colorBlue, 1.0f)
                    .texture(0.0f, 1.0f)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(light)
                    .normal(0.0f, 0.0f, 1.0f)
                    .next();
            vertexConsumer.vertex(mat, half, -half, 0)
                    .color(colorRed, colorGreen, colorBlue, 1.0f)
                    .texture(1.0f, 1.0f)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(light)
                    .normal(0.0f, 0.0f, 1.0f)
                    .next();
            vertexConsumer.vertex(mat, half, half, 0)
                    .color(colorRed, colorGreen, colorBlue, 1.0f)
                    .texture(1.0f, 0.0f)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(light)
                    .normal(0.0f, 0.0f, 1.0f)
                    .next();
            vertexConsumer.vertex(mat, -half, half, 0)
                    .color(colorRed, colorGreen, colorBlue, 1.0f)
                    .texture(0.0f, 0.0f)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(light)
                    .normal(0.0f, 0.0f, 1.0f)
                    .next();
            matrices.pop();
        }
        else if (entity.getMissileModelType() == MissileModelType.BLOCK_MODEL) {
            BlockState state = entity.getMissileBlock().getDefaultState();
            if (!state.isAir()) {
                float width = entity.getWidth();
                float height = entity.getHeight();
                matrices.push();
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yaw));
                matrices.translate(-width / 2.0f, 0.0f, -width / 2.0f);
                matrices.scale(width, height, width);
                MinecraftClient.getInstance().getBlockRenderManager().renderBlockAsEntity(
                        state, matrices, vertexConsumers, light, OverlayTexture.DEFAULT_UV);
                matrices.pop();
            }
        }
        else if (entity.getMissileModelType() == MissileModelType.ZENITH) {
            boolean isLeft = entity.getFlag() < 11;

            ZenithSlashRendererHandler.render(entity, matrices, vertexConsumers, tickDelta);
            Identifier modelId = new Identifier(NekoAdventureConstants.MOD_ID,
                    "item/zenith_sword_" + MathHelper.clamp(entity.getFlag(), 0, 20));
            BakedModel model = MinecraftClient.getInstance().getBakedModelManager()
                    .getModel(modelId);
            if (model != null) {
                float size = 1.5f;
                matrices.push();
                if (isLeft) {
                    matrices.scale( size, size, size);
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-entity.getYaw()));
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(entity.getPitch() + 90f));
                    matrices.multiply(RotationAxis.NEGATIVE_Z.rotationDegrees(30f));
                }
                else {
                    matrices.scale( size, size, -1*size);
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(entity.getYaw()));
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-entity.getPitch() - 90f));
                    matrices.multiply(RotationAxis.NEGATIVE_Z.rotationDegrees(210f));
                }
                MinecraftClient.getInstance().getItemRenderer().renderItem(
                        COMMON_STACK, ModelTransformationMode.NONE, false, matrices, vertexConsumers,
                        LightmapTextureManager.MAX_LIGHT_COORDINATE, OverlayTexture.DEFAULT_UV, model);
                matrices.pop();
            }
        }
        else if (entity.getMissileModelType() == MissileModelType.MISSILE) {
            float bodyPitch = MathHelper.lerp(tickDelta, entity.prevPitch, entity.getPitch());
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90.0f + bodyPitch));
            var vertexConsumer = vertexConsumers.getBuffer(
                    modelMissile.getLayer(TEXTURE_MISSILE));
            modelMissile.render(matrices, vertexConsumer, light,
                    OverlayTexture.DEFAULT_UV, red, green, blue, 1.0f);
            matrices.pop();
        }
    }
    private BakedModel resolveJsonModel(Identifier modelId) {
        BakedModelManager modelManager = MinecraftClient.getInstance().getBakedModelManager();
        BakedModel model = modelManager.getModel(modelId);
        if (model == null && modelId.getPath().startsWith("item/")) {
            model = modelManager.getModel(new ModelIdentifier(
                    new Identifier(modelId.getNamespace(),
                            modelId.getPath().substring("item/".length())), "inventory"));
        }
        if (model == null) {
            if (MISSING_MODEL_WARNED.add(modelId)) {
                NekoAdventureConstants.LOGGER.warn("JSON_MODEL 找不到模型 {}，请确认 assets/{}/models/{}.json 存在",
                        modelId, modelId.getNamespace(), modelId.getPath());
            }
            return modelManager.getMissingModel();
        }
        return model;
    }

    private static float[] modelBounds(BakedModel model) {
        float[] cached = MODEL_BOUNDS.get(model);
        if (cached != null) {
            return cached.length == 6 ? cached : null;
        }
        float[] bounds = {
                Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE,
                -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE
        };
        Random random = Random.create(42L);
        for (Direction direction : Direction.values()) {
            accumulateBounds(model.getQuads(null, direction, random), bounds);
        }
        accumulateBounds(model.getQuads(null, null, random), bounds);
        if (bounds[0] > bounds[3]) {
            MODEL_BOUNDS.put(model, new float[0]);
            return null;
        }
        MODEL_BOUNDS.put(model, bounds);
        return bounds;
    }

    private static void accumulateBounds(List<BakedQuad> quads, float[] bounds) {
        for (BakedQuad quad : quads) {
            int[] data = quad.getVertexData();
            int stride = data.length / 4;
            for (int i = 0; i < 4; i++) {
                int offset = i * stride;
                float x = Float.intBitsToFloat(data[offset]);
                float y = Float.intBitsToFloat(data[offset + 1]);
                float z = Float.intBitsToFloat(data[offset + 2]);
                bounds[0] = Math.min(bounds[0], x);
                bounds[1] = Math.min(bounds[1], y);
                bounds[2] = Math.min(bounds[2], z);
                bounds[3] = Math.max(bounds[3], x);
                bounds[4] = Math.max(bounds[4], y);
                bounds[5] = Math.max(bounds[5], z);
            }
        }
    }

    // 逐轴缩放：目标尺寸 / 模型该轴尺寸；接近零的薄片轴保持原大小
    private static float axisScale(float target, float size) {
        return size > 1.0E-4f ? target / size : 1.0f;
    }

    private void applyItemBladeOrientation(MissileEntity entity, float tickDelta, MatrixStack matrices) {
        Vec3d look = entity.getRotationVec(tickDelta);
        Vec3d toCamera = this.dispatcher.camera.getPos().subtract(entity.getLerpedPos(tickDelta));
        Vec3d faceDir = toCamera.subtract(look.multiply(toCamera.dotProduct(look)));
        if (faceDir.lengthSquared() < 1.0E-4) {
            faceDir = new Vec3d(0.0, 1.0, 0.0).crossProduct(look);
        }
        faceDir = faceDir.normalize();

        Vector3f lookVec = new Vector3f((float) look.x, (float) look.y, (float) look.z);
        Quaternionf orientation = new Quaternionf().rotationTo(ITEM_BLADE_AXIS, lookVec);
        Vector3f normal = new Vector3f(0.0f, 0.0f, 1.0f).rotate(orientation);
        Vector3f faceVec = new Vector3f((float) faceDir.x, (float) faceDir.y, (float) faceDir.z);
        Vector3f cross = normal.cross(faceVec, new Vector3f());
        float roll = (float) Math.atan2(cross.dot(lookVec), normal.dot(faceVec));
        orientation.premul(new Quaternionf().setAngleAxis(roll, lookVec.x, lookVec.y, lookVec.z));

        matrices.multiply(orientation);
    }

    @Override
    public Identifier getTexture(MissileEntity entity) {
        return switch (entity.getMissileModelType()) {
            case BRIMSTONE -> TEXTURE_BRIMSTONE;
            case VERTICAL_TEXTURE, TEXTURE, ITEM_TEXTURE -> resolveTexture(entity);
            case JOYEUSE -> TEXTURE_JOYEUSE;
            case BOOMERANG -> TEXTURE_BOOMERANG;
            case MISSILE-> TEXTURE_MISSILE;
            case TORNADO ->  TEXTURE_TORNADO;
            default -> null;
        };
    }

    private static Identifier resolveTexture(MissileEntity entity) {
        Identifier texture = entity.getMissileTexture();
        if (!texture.getPath().startsWith("textures/")) {
            return new Identifier(texture.getNamespace(), "textures/" + texture.getPath());
        }
        return texture;
    }
}
