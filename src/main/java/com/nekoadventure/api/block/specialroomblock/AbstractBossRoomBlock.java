package com.nekoadventure.api.block.specialroomblock;

import com.nekoadventure.api.tool.NekoAdventureConstants;
import com.nekoadventure.api.tool.mazeapart.MazeBlockToolManager;
import com.nekoadventure.api.tool.mazeapart.MazeDataManager;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public abstract class AbstractBossRoomBlock extends AbstractRoomBlock {
    public static final BooleanProperty CAN_TELEPORT = BooleanProperty.of("can_teleport");

    public AbstractBossRoomBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(CAN_TELEPORT, true));
    }

    /** 奇数层时替换成的下一层传送方块 */
    protected abstract Block getNextLevelBlock();

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(CAN_TELEPORT);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (canTeleport(world.getBlockState(pos))) {
            List<PlayerEntity> allPlayersInRange = getPlayersInRange(world,pos);
            List<? extends PlayerEntity> allPlayers = world.getPlayers().stream()
                    .filter(p -> p.isAlive()
                            && !p.isCreative()
                            && !p.isSpectator())
                    .toList();
            if (allPlayers.size()>allPlayersInRange.size()) {
                for (PlayerEntity playerEntity : world.getPlayers()) {
                    playerEntity.sendMessage(Text.of("请所有玩家到齐后再进入boss战！"),true);
                }
                return ActionResult.FAIL;
            }
            for (PlayerEntity p : allPlayersInRange) {
                if (world instanceof ServerWorld serverWorld) {
                    p.teleport(serverWorld,0,4,4,Set.of(),0,180);
                }
            }
            return ActionResult.SUCCESS;
        }
        else {
            return ActionResult.PASS;
        }
    }

    @Override
    public void placeOn(BlockPos pos, LivingEntity player) {
        World world = player.getWorld();
        if (world instanceof ServerWorld serverWorld && !MazeBlockToolManager.isMazeDimension(serverWorld)) {
            return;
        }
        MazeDataManager mazeDataManager = MazeDataManager.get(world);
        int level = 0;
        if (mazeDataManager != null) {
            level = mazeDataManager.getLevelData();
        }
        if (level%2==0){
            placeBossStructure(new BlockPos(-22,1,-22),world);
        }
        else {
            world.setBlockState(pos, getNextLevelBlock().getDefaultState());
        }
    }

    private void placeBossStructure(BlockPos spawnerPos,World world) {
        if (!(world instanceof ServerWorld serverWorld)) return;
        StructureTemplateManager templateManager = serverWorld.getStructureTemplateManager();
        Optional<StructureTemplate> optional = templateManager.getTemplate(getRandomRoomPath(world));
        optional.ifPresent(structure -> structure.place(
                serverWorld,
                spawnerPos,
                spawnerPos,
                new StructurePlacementData(),
                serverWorld.random,
                2
        ));
    }

    private Identifier getRandomRoomPath(World world){
        List<String> allMobPath=new ArrayList<>();
        if (world != null) {
            MazeDataManager mazeDataManager = MazeDataManager.get(world);
            int level = 1;
            if (mazeDataManager != null) {
                level = mazeDataManager.getLevelData();
            }
            RegistryKey<World> worldKey = world.getRegistryKey();
            String dimensionPath = worldKey.getValue().getPath();
            String path = dimensionPath + "/specific_room" +"/boss_room"+ "/room" + "/level/" + level + "/room"+1;
            if (world instanceof ServerWorld serverWorld) {
                StructureTemplateManager structureManager = serverWorld.getStructureTemplateManager();
                Optional<StructureTemplate> optional = structureManager.getTemplate(new Identifier(NekoAdventureConstants.MOD_ID, path));
                for (int i = 1; optional.isPresent(); i++){
                    if (i==1){
                        continue;
                    }
                    allMobPath.add(path);
                    path=dimensionPath + "/specific_room" +"/boss_room"+ "/room" + "/level/" + level + "/room"+i;
                    optional = structureManager.getTemplate(new Identifier(NekoAdventureConstants.MOD_ID, path));
                }
            }
        }
        String finalPath;
        try {
            finalPath=allMobPath.get(Random.create().nextInt(allMobPath.size()));
        } catch (Exception e) {
            throw new RuntimeException(new RuntimeException("boss_room file is illegal"));
        }
        return new Identifier(NekoAdventureConstants.MOD_ID,finalPath);
    }

    private List<PlayerEntity> getPlayersInRange(World world, BlockPos pos) {
        if (world == null || pos == null) return List.of();
        Box detectionBox = new Box(pos.getX()-5,pos.getY()-5,pos.getZ()-5,pos.getX()+5,pos.getY()+5,pos.getZ()+5);
        return world.getEntitiesByClass(
                PlayerEntity.class,
                detectionBox,
                player -> player.isAlive() && !player.isSpectator()&&!player.isCreative()
        );
    }

    public static void setCanTeleport(World world, BlockPos pos, boolean canTeleport) {
        BlockState state = world.getBlockState(pos);
        if (!(state.getBlock() instanceof AbstractBossRoomBlock) || state.get(CAN_TELEPORT) == canTeleport) {
            return;
        }
        world.setBlockState(pos, state.with(CAN_TELEPORT, canTeleport));
    }

    public static boolean canTeleport(BlockState state) {
        return state.get(CAN_TELEPORT);
    }
}
