package com.nekoadventure.impl.entity;

import com.nekoadventure.api.tool.NekoAdventureConstants;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

public class ModEntityModelLayers {
    //missile
    public static final EntityModelLayer BOOMERANG=
            new EntityModelLayer(new Identifier(NekoAdventureConstants.MOD_ID, "boomerang"), "main");
    public static final EntityModelLayer TORNADO=
            new EntityModelLayer(new Identifier(NekoAdventureConstants.MOD_ID, "tornado"), "main");
    public static final EntityModelLayer MISSILE=
            new EntityModelLayer(new Identifier(NekoAdventureConstants.MOD_ID, "missile"), "main");

    //mob
    public static final EntityModelLayer TWINE_SOUL=
            new EntityModelLayer(new Identifier(NekoAdventureConstants.MOD_ID,"twine_soul"),"main");
    public static final EntityModelLayer TREASURE_HUNTER=
            new EntityModelLayer(new Identifier(NekoAdventureConstants.MOD_ID,"treasure_hunter"),"main");
    public static final EntityModelLayer MUDDY_SPIDER=
            new EntityModelLayer(new Identifier(NekoAdventureConstants.MOD_ID,"muddy_spider"),"main");
    public static final EntityModelLayer STONE_GOLEM=
            new EntityModelLayer(new Identifier(NekoAdventureConstants.MOD_ID,"stone_golem"),"main");
    public static final EntityModelLayer MINDER=
            new EntityModelLayer(new Identifier(NekoAdventureConstants.MOD_ID,"minder"),"main");
    public static final EntityModelLayer SHOOTER=
            new EntityModelLayer( new Identifier(NekoAdventureConstants.MOD_ID,"shooter"),"main");
    public static final EntityModelLayer SCARAB_BEETLE=
            new EntityModelLayer(new Identifier(NekoAdventureConstants.MOD_ID,"scarab_beetle"),"main");
    public static final EntityModelLayer JAR_GREMLIN=
            new EntityModelLayer(new Identifier(NekoAdventureConstants.MOD_ID,"gremlin"),"main");
    public static final EntityModelLayer JAR_GREMLIN_HEAD=
            new EntityModelLayer(new Identifier(NekoAdventureConstants.MOD_ID,"gremlin_head"),"main");
    public static final EntityModelLayer JAR_GREMLIN_BODY=
            new EntityModelLayer(new Identifier(NekoAdventureConstants.MOD_ID,"gremlin_body"),"main");
    public static final EntityModelLayer COBRA=
            new EntityModelLayer(new Identifier(NekoAdventureConstants.MOD_ID,"cobra"),"main");
    public static final EntityModelLayer CHEST_MIMIC=
            new EntityModelLayer(new Identifier(NekoAdventureConstants.MOD_ID,"chest_mimic"),"main");
    public static final EntityModelLayer HUSK_VILLAGER=
            new EntityModelLayer(new Identifier(NekoAdventureConstants.MOD_ID,"husk_villager"),"main");
    public static final EntityModelLayer DUST_HUSK=
            new EntityModelLayer(new Identifier(NekoAdventureConstants.MOD_ID,"dust_husk"),"main");
    public static final EntityModelLayer MISER=
            new EntityModelLayer( new Identifier(NekoAdventureConstants.MOD_ID,"miser"),"main");

    //boss
    public static final EntityModelLayer HUGE_SLIME_INNER =
            new EntityModelLayer(new Identifier(NekoAdventureConstants.MOD_ID, "huge_slime"), "inner");
    public static final EntityModelLayer HUGE_SLIME_OUTER=
            new EntityModelLayer(new Identifier(NekoAdventureConstants.MOD_ID,"huge_slime"),"outer");
    public static final EntityModelLayer PRIEST_SKELETON=
            new EntityModelLayer(new Identifier(NekoAdventureConstants.MOD_ID,"priest_skeleton"),"main");
    public static final EntityModelLayer GRAND_KNIGHT_1=
            new EntityModelLayer(new Identifier(NekoAdventureConstants.MOD_ID,"grand_knight_stage_1"), "main");
    public static final EntityModelLayer GRAND_KNIGHT_2=
            new EntityModelLayer(new Identifier(NekoAdventureConstants.MOD_ID,"grand_knight_stage_2"), "main");
    public static final EntityModelLayer SAND_WORM=
            new EntityModelLayer(new Identifier(NekoAdventureConstants.MOD_ID,"sand_worm"),"main");
    public static final EntityModelLayer SAND_WORM_BODY=
            new EntityModelLayer(new Identifier(NekoAdventureConstants.MOD_ID,"sand_worm_body"),"main");
    public static final EntityModelLayer BARBARIAN_KING=
            new EntityModelLayer(new Identifier(NekoAdventureConstants.MOD_ID,"barbarian_king"),"main");
    public static final EntityModelLayer HORUS_EYE=
            new EntityModelLayer(new Identifier(NekoAdventureConstants.MOD_ID,"horus_eye"),"main");
    public static final EntityModelLayer GREEDY=
            new EntityModelLayer(new Identifier(NekoAdventureConstants.MOD_ID,"greedy"),"main");
}
