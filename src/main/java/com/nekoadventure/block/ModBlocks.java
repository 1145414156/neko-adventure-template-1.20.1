package com.nekoadventure.block;

import com.nekoadventure.NekoAdventure;
import com.nekoadventure.block.maze.*;
import com.nekoadventure.block.other.*;
import com.nekoadventure.block.specialroomblock.*;
import com.nekoadventure.item.ModItems;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModBlocks {
    //迷宫构造方块
    public static final GateBlock GATE_BLOCK=register(
            "gate_block",new GateBlock(AbstractBlock.Settings.copy(Blocks.BEDROCK))
    );
    public static final MazeBlock MAZE_BLOCK=register(
            "maze_block",new MazeBlock(AbstractBlock.Settings.copy(Blocks.BEDROCK))
    );
    public static final SpawnMobBlock SPAWN_MOB_BLOCK=register(
            "spawn_mob_block",new SpawnMobBlock(AbstractBlock.Settings.copy(Blocks.BEDROCK).nonOpaque())
    );
    public static final MazeStructureBlock MAZE_STRUCTURE_BLOCK=register(
            "maze_structure_block",new MazeStructureBlock(AbstractBlock.Settings.copy(Blocks.BEDROCK))
    );
    public static final TPNextLevelBlock TP_NEXT_LEVEL_BLOCK=register(
            "tp_next_level_block",new TPNextLevelBlock(AbstractBlock.Settings.copy(Blocks.BEDROCK).nonOpaque())
    );
    public static final MazeRoomStageBlock MAZE_ROOM_STAGE_BLOCK=register(
            "maze_room_stage_block",new MazeRoomStageBlock(AbstractBlock.Settings.copy(Blocks.BEDROCK))
    );
    public static final StoredMobBlock STORED_MOB_BLOCK=register(
            "stored_mob_block",new StoredMobBlock(AbstractBlock.Settings.copy(Blocks.BEDROCK))
    );

    //房间方块
    public static final TreasureRoomBlock TREASURE_ROOM_BLOCK=register(
            "treasure_room_block",new TreasureRoomBlock(AbstractBlock.Settings.copy(Blocks.BEDROCK))
    );
    public static final StartRoomBlock START_ROOM_BLOCK=register(
            "start_room_block",new StartRoomBlock(AbstractBlock.Settings.copy(Blocks.BEDROCK))
    );
    public static final ShopRoomBlock SHOP_ROOM_BLOCK=register(
            "shop_room_block",new ShopRoomBlock(AbstractBlock.Settings.copy(Blocks.BEDROCK))
    );
    public static final GambleRoomBlock GAMBLE_ROOM_BLOCK=register(
            "gamble_room_block", new GambleRoomBlock(AbstractBlock.Settings.copy(Blocks.BEDROCK))
    );
    public static final BossRoomBlock BOSS_ROOM_BLOCK=register(
            "boss_room_block",new BossRoomBlock(AbstractBlock.Settings.copy(Blocks.BEDROCK))
    );
    public static final ForgeRoomBlock FORGE_ROOM_BLOCK=register(
            "forge_room_block",new ForgeRoomBlock(AbstractBlock.Settings.copy(Blocks.BEDROCK))
    );
    public static final SoulRoomBlock SOUL_ROOM_BLOCK=register(
            "soul_room_block",new SoulRoomBlock(AbstractBlock.Settings.copy(Blocks.BEDROCK))
    );
    public static final FoodRoomBlock FOOD_ROOM_BLOCK=register(
            "food_room_block",new FoodRoomBlock(AbstractBlock.Settings.copy(Blocks.BEDROCK))
    );
    public static final ConcealRoomBlock CONCEAL_ROOM_BLOCK=register(
            "conceal_room_block",new ConcealRoomBlock(AbstractBlock.Settings.copy(Blocks.BEDROCK))
    );



    //迷宫内功能方块
    public static final ItemBaseBlock ITEM_BASE_BLOCK=register(
            "item_base_block",new ItemBaseBlock(AbstractBlock.Settings.copy(Blocks.BEDROCK).nonOpaque()));
    public static final WishPoolBlock WISH_POOL_BLOCK=register(
            "wish_pool_block",new WishPoolBlock(AbstractBlock.Settings.copy(Blocks.BEDROCK).nonOpaque())
    );
    public static final SlotMachineBlock SLOT_MACHINE_BLOCK=register(
            "slot_machine_block",new SlotMachineBlock(AbstractBlock.Settings.copy(Blocks.BEDROCK).nonOpaque())
    );
    public static final RollItemBlock ROLL_ITEM_BLOCK=register(
            "roll_item_block",new RollItemBlock(AbstractBlock.Settings.copy(Blocks.BEDROCK).nonOpaque())
    );
    public static final ResetFurnaceBlock RESET_FURNACE_BLOCK=register(
            "reset_furnace_block",new ResetFurnaceBlock(AbstractBlock.Settings.copy(Blocks.BEDROCK).nonOpaque())
    );
    public static final RerollFurnaceBlock REROLL_FURNACE_BLOCK=register(
            "reroll_furnace_block",new RerollFurnaceBlock(AbstractBlock.Settings.copy(Blocks.BEDROCK).nonOpaque())
    );

    //纪念碑（右键查看感谢名单）
    public static final MonumentBlock MONUMENT_BLOCK=register(
            "monument_block",new MonumentBlock(AbstractBlock.Settings.copy(Blocks.BEDROCK).nonOpaque())
    );

    //传送至迷宫维度方块
    public static final CommonTPMazeBlock TP_DUNGEON_BLOCK =register(
            "tp_dungeon_block",new CommonTPMazeBlock(AbstractBlock.Settings.copy(Blocks.BEDROCK).nonOpaque(),"dungeon", ModItems.BROKEN_SWORD)
    );
    public static final CommonTPMazeBlock TP_DESERT_BLOCK =register(
            "tp_desert_block",new CommonTPMazeBlock(AbstractBlock.Settings.copy(Blocks.BEDROCK).nonOpaque(),"desert", Items.DIAMOND_BLOCK)
    );

    //装饰性建筑方块
    public static final Block GOLDEN_SANDSTONE = register(
            "golden_sandstone",new Block(AbstractBlock.Settings.copy(Blocks.SANDSTONE))
    );
    public static final Block GOLDEN_CHISELED_SANDSTONE = register(
            "golden_chiseled_sandstone",new Block(AbstractBlock.Settings.copy(Blocks.CHISELED_SANDSTONE))
    );
    public static final StairsBlock GOLDEN_SANDSTONE_STAIRS = register(
            "golden_sandstone_stairs",new StairsBlock(Blocks.SANDSTONE.getDefaultState(),AbstractBlock.Settings.copy(Blocks.SANDSTONE))
    );
    public static final SlabBlock GOLDEN_SANDSTONE_SLAB = register(
            "golden_sandstone_slab",new SlabBlock(AbstractBlock.Settings.copy(Blocks.SANDSTONE))
    );
    public static final WallBlock GOLDEN_SANDSTONE_WALL = register(
            "golden_sandstone_wall",new WallBlock(AbstractBlock.Settings.copy(Blocks.SANDSTONE).solid())
    );


    private static <T extends Block> T register(String path, T block) {
        Registry.register(Registries.BLOCK, Identifier.of(NekoAdventure.MOD_ID, path), block);
        Registry.register(Registries.ITEM, Identifier.of(NekoAdventure.MOD_ID, path), new BlockItem(block, new Item.Settings()));
        return block;
    }
    public static void initialize() {}
}
