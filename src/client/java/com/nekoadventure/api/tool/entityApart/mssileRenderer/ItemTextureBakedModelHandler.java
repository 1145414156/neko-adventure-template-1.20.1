package com.nekoadventure.api.tool.entityApart.mssileRenderer;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.json.ModelOverrideList;
import net.minecraft.client.render.model.json.ModelTransformation;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.texture.SpriteContents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 动态物品贴图模型：按传入路径在方块图集中解析出 Sprite，
 * 复刻 item/generated 的物品外观——正反两张平面 + 依据不透明像素挤出的轮廓侧面（厚度 1 像素）。
 * 供 MissileModelType.ITEM_TEXTURE 通过 ItemRenderer 按物品方式渲染。
 * 该类由AI完成
 */
public class ItemTextureBakedModelHandler implements BakedModel {
    private static final float BACK_Z = 7.5f / 16.0f;
    private static final float FRONT_Z = 8.5f / 16.0f;

    private static final Map<Identifier, ItemTextureBakedModelHandler> CACHE = new HashMap<>();

    private final Sprite sprite;
    private final List<BakedQuad> quads;

    private ItemTextureBakedModelHandler(Sprite sprite) {
        this.sprite = sprite;
        SpriteContents contents = sprite.getContents();
        int width = Math.max(1, contents.getWidth());
        int height = Math.max(1, contents.getHeight());
        float minU = sprite.getMinU();
        float maxU = sprite.getMaxU();
        float minV = sprite.getMinV();
        float maxV = sprite.getMaxV();
        List<BakedQuad> quads = new ArrayList<>();
        quads.add(createQuad(Direction.SOUTH, sprite, new float[][]{
                {0.0f, 1.0f, FRONT_Z, minU, minV},
                {0.0f, 0.0f, FRONT_Z, minU, maxV},
                {1.0f, 0.0f, FRONT_Z, maxU, maxV},
                {1.0f, 1.0f, FRONT_Z, maxU, minV}
        }));
        quads.add(createQuad(Direction.NORTH, sprite, new float[][]{
                {1.0f, 1.0f, BACK_Z, maxU, minV},
                {1.0f, 0.0f, BACK_Z, maxU, maxV},
                {0.0f, 0.0f, BACK_Z, minU, maxV},
                {0.0f, 1.0f, BACK_Z, minU, minV}
        }));
        this.appendOutlineSides(quads, contents, width, height);
        this.quads = List.copyOf(quads);
    }

    public static BakedModel get(Identifier texture) {
        Identifier spriteId = toSpriteId(texture);
        SpriteAtlasTexture atlas = MinecraftClient.getInstance().getBakedModelManager()
                .getAtlas(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE);
        Sprite sprite = atlas.getSprite(spriteId);
        ItemTextureBakedModelHandler cached = CACHE.get(spriteId);
        if (cached != null && cached.sprite == sprite) {
            return cached;
        }
        ItemTextureBakedModelHandler model = new ItemTextureBakedModelHandler(sprite);
        CACHE.put(spriteId, model);
        return model;
    }

    // textures/entity/missile/x.png = entity/missile/x
    private static Identifier toSpriteId(Identifier texture) {
        String path = texture.getPath();
        if (path.startsWith("textures/")) {
            path = path.substring("textures/".length());
        }
        if (path.endsWith(".png")) {
            path = path.substring(0, path.length() - ".png".length());
        }
        return new Identifier(texture.getNamespace(), path);
    }

    private static BakedQuad createQuad(Direction face, Sprite sprite, float[][] corners) {
        int[] vertexData = new int[32];
        for (int i = 0; i < 4; i++) {
            int offset = i * 8;
            vertexData[offset] = Float.floatToRawIntBits(corners[i][0]);
            vertexData[offset + 1] = Float.floatToRawIntBits(corners[i][1]);
            vertexData[offset + 2] = Float.floatToRawIntBits(corners[i][2]);
            vertexData[offset + 3] = -1;
            vertexData[offset + 4] = Float.floatToRawIntBits(corners[i][3]);
            vertexData[offset + 5] = Float.floatToRawIntBits(corners[i][4]);
        }
        return new BakedQuad(vertexData, -1, face, sprite, true);
    }

    private void appendOutlineSides(List<BakedQuad> quads, SpriteContents contents,
                                    int width, int height) {
        float pixelWidth = 1.0f / width;
        float pixelHeight = 1.0f / height;
        for (int py = 0; py < height; py++) {
            float yTop = 1.0f - py * pixelHeight;
            float yBottom = yTop - pixelHeight;
            for (int px = 0; px < width; px++) {
                if (contents.isPixelTransparent(0, px, py)) {
                    continue;
                }
                float xMin = px * pixelWidth;
                float xMax = xMin + pixelWidth;
                float u = this.sprite.getMinU()
                        + (this.sprite.getMaxU() - this.sprite.getMinU()) * (px + 0.5f) / width;
                float v = this.sprite.getMinV()
                        + (this.sprite.getMaxV() - this.sprite.getMinV()) * (py + 0.5f) / height;
                if (isTransparent(contents, width, height, px + 1, py)) {
                    quads.add(createQuad(Direction.EAST, this.sprite, new float[][]{
                            {xMax, yBottom, FRONT_Z, u, v},
                            {xMax, yBottom, BACK_Z, u, v},
                            {xMax, yTop, BACK_Z, u, v},
                            {xMax, yTop, FRONT_Z, u, v}
                    }));
                }
                if (isTransparent(contents, width, height, px - 1, py)) {
                    quads.add(createQuad(Direction.WEST, this.sprite, new float[][]{
                            {xMin, yBottom, BACK_Z, u, v},
                            {xMin, yBottom, FRONT_Z, u, v},
                            {xMin, yTop, FRONT_Z, u, v},
                            {xMin, yTop, BACK_Z, u, v}
                    }));
                }
                if (isTransparent(contents, width, height, px, py - 1)) {
                    quads.add(createQuad(Direction.UP, this.sprite, new float[][]{
                            {xMin, yTop, BACK_Z, u, v},
                            {xMin, yTop, FRONT_Z, u, v},
                            {xMax, yTop, FRONT_Z, u, v},
                            {xMax, yTop, BACK_Z, u, v}
                    }));
                }
                if (isTransparent(contents, width, height, px, py + 1)) {
                    quads.add(createQuad(Direction.DOWN, this.sprite, new float[][]{
                            {xMin, yBottom, BACK_Z, u, v},
                            {xMax, yBottom, BACK_Z, u, v},
                            {xMax, yBottom, FRONT_Z, u, v},
                            {xMin, yBottom, FRONT_Z, u, v}
                    }));
                }
            }
        }
    }

    private static boolean isTransparent(SpriteContents contents, int width, int height, int x, int y) {
        return x < 0 || y < 0 || x >= width || y >= height || contents.isPixelTransparent(0, x, y);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction face, Random random) {
        return state == null && face == null ? this.quads : List.of();
    }

    @Override
    public boolean useAmbientOcclusion() {
        return false;
    }

    @Override
    public boolean hasDepth() {
        return false;
    }

    @Override
    public boolean isSideLit() {
        return false;
    }

    @Override
    public boolean isBuiltin() {
        return false;
    }

    @Override
    public Sprite getParticleSprite() {
        return this.sprite;
    }

    @Override
    public ModelTransformation getTransformation() {
        return ModelTransformation.NONE;
    }

    @Override
    public ModelOverrideList getOverrides() {
        return ModelOverrideList.EMPTY;
    }
}
