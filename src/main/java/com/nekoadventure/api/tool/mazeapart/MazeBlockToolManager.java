package com.nekoadventure.api.tool.mazeapart;

import com.nekoadventure.api.tool.NekoAdventureConstants;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.world.dimension.DimensionType;

//这个类装载了很多关于迷宫部分的有用的方法
public class MazeBlockToolManager {

    //判断世界是否为迷宫(检测tag)
    public static boolean isMazeDimension(ServerWorld world) {
        TagKey<DimensionType> isMazeTag = TagKey.of(
                RegistryKeys.DIMENSION_TYPE,
                new Identifier(NekoAdventureConstants.MOD_ID, "is_maze")
        );
        return world.getDimensionEntry().isIn(isMazeTag);
    }
}
