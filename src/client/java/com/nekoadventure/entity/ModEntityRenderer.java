package com.nekoadventure.entity;

import com.nekoadventure.entity.boss.HorusEyeEntity;
import com.nekoadventure.entity.entityRender.boss.*;
import com.nekoadventure.entity.entityRender.missile.MissileEntityRenderer;
import com.nekoadventure.entity.entityRender.mob.*;
import com.nekoadventure.entity.model.boss.*;
import com.nekoadventure.entity.model.missile.BoomerangModel;
import com.nekoadventure.entity.model.missile.MissileModel;
import com.nekoadventure.entity.model.missile.TornadoModel;
import com.nekoadventure.entity.model.mob.*;
import com.nekoadventure.item.other.NekoPackageItem;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class ModEntityRenderer {
    public static void register() {
        //missile
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.BOOMERANG, BoomerangModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.MISSILE, MissileModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.TORNADO, TornadoModel::getTexturedModelData);
        EntityRendererRegistry.register(ModEntities.MISSILE, MissileEntityRenderer::new);

        //mob
        EntityRendererRegistry.register(ModEntities.TWINE_SOUL, TwineSoulEntityRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.TWINE_SOUL, TwineSoulEntityModel::getTexturedModelData);

        EntityRendererRegistry.register(ModEntities.TREASURE_HUNTER, TreasureHunterEntityRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.TREASURE_HUNTER, TreasureHunterEntityModel::getTexturedModelData);

        EntityRendererRegistry.register(ModEntities.MUDDY_SPIDER, MuddySpiderEntityRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.MUDDY_SPIDER, MuddySpiderEntityModel::getTexturedModelData);

        EntityRendererRegistry.register(ModEntities.STONE_GOLEM, StoneGolemRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.STONE_GOLEM, StoneGolemEntityModel::getTexturedModelData);

        EntityRendererRegistry.register(ModEntities.MINDER, MinderRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.MINDER, MinderEntityModel::getTexturedModelData);

        EntityRendererRegistry.register(ModEntities.SHOOTER, ShooterRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.SHOOTER, ShooterEntityModel::getTexturedModelData);

        EntityRendererRegistry.register(ModEntities.SCARAB_BEETLE, ScarabBeetleRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.SCARAB_BEETLE, ScarabBeetleEntityModel::getTexturedModelData);

        EntityRendererRegistry.register(ModEntities.JAR_GREMLIN, JarGremlinRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.JAR_GREMLIN, JarGremlinEntityModel::getTexturedModelData);

        EntityRendererRegistry.register(ModEntities.JAR_GREMLIN_HEAD, JarGremlinHeadRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.JAR_GREMLIN_HEAD, JarGremlinHeadEntityModel::getTexturedModelData);

        EntityRendererRegistry.register(ModEntities.JAR_GREMLIN_BODY, JarGremlinBodyRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.JAR_GREMLIN_BODY, JarGremlinBodyEntityModel::getTexturedModelData);

        EntityRendererRegistry.register(ModEntities.COBRA, CobraEntityRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.COBRA, CobraEntityModel::getTexturedModelData);

        EntityRendererRegistry.register(ModEntities.CHEST_MIMIC, ChestMimicEntityRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.CHEST_MIMIC, ChestMimicEntityModel::getTexturedModelData);

        EntityRendererRegistry.register(ModEntities.COIN_MONSTER, CoinMonsterEntityRenderer::new);

        EntityRendererRegistry.register(ModEntities.HUSK_VILLAGER, HuskVillagerEntityRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.HUSK_VILLAGER, HuskVillagerEntityModel::getTexturedModelData);

        EntityRendererRegistry.register(ModEntities.DUST_HUSK, DustHuskEntityRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.DUST_HUSK, DustHuskEntityModel::getTexturedModelData);

       EntityRendererRegistry.register(ModEntities.MISER,MiserEntityModelRenderer::new);
       EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.MISER,MiserEntityModel::getTexturedModelData);

        //boss
        EntityRendererRegistry.register(ModEntities.HUGE_SLIME, HugeSlimeRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.HUGE_SLIME_INNER, HugeSlimeEntityModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.HUGE_SLIME_OUTER, HugeSlimeEntityModel::getTexturedModelData);

        EntityRendererRegistry.register(ModEntities.PRIEST_SKELETON, PriestSkeletonRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.PRIEST_SKELETON, PriestSkeletonEntityModel::getTexturedModelData);

        EntityRendererRegistry.register(ModEntities.GRAND_KNIGHT, GrandKnightRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.GRAND_KNIGHT_1, GrandKnightEntityModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.GRAND_KNIGHT_2, GrandKnightLevelTwoEntityModel::getTexturedModelData);

        EntityRendererRegistry.register(ModEntities.SAND_WORM,SandWormEntityRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.SAND_WORM, SandWormEntityModel::getTexturedModelData);

        EntityRendererRegistry.register(ModEntities.SAND_WORM_BODY, SandWormEntityBodyEntityRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.SAND_WORM_BODY, SandWormBodyEntityModel::getTexturedModelData);

        EntityRendererRegistry.register(ModEntities.BARBARIAN_KING, BarbarianKingEntityRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.BARBARIAN_KING, BarbarianKingEntityModel::getTexturedModelData);

        EntityRendererRegistry.register(ModEntities.HORUS_EYE, HorusEyeEntityRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.HORUS_EYE, HorusEyeEntityModel::getTexturedModelData);

        EntityRendererRegistry.register(ModEntities.GREEDY, GreedyEntityRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.GREEDY, GreedyEntityModel::getTexturedModelData);

    }
}
