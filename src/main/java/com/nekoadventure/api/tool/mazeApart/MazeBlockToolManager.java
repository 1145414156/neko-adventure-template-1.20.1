package com.nekoadventure.api.tool.mazeApart;

import com.nekoadventure.api.tool.NekoAdventureConstants;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.resource.ResourceManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

//这个类装载了很多关于迷宫部分的有用的方法
public class MazeBlockToolManager {

    /** 主模组默认的迷宫维度标签：neko-adventure:is_maze（主模组自动生成流程默认监听它） */
    public static final TagKey<DimensionType> DEFAULT_MAZE_TAG = TagKey.of(
            RegistryKeys.DIMENSION_TYPE,
            new Identifier(NekoAdventureConstants.MOD_ID, "is_maze")
    );

    /** 结构路径索引缓存，以服务端 ResourceManager 为 key，资源重载后会自动失效 */
    private static final Map<ResourceManager, Map<String, List<Identifier>>> STRUCTURE_INDEX_CACHE =
            Collections.synchronizedMap(new WeakHashMap<>());

    //获取指定命名空间的迷宫维度标签：<namespace>:is_maze
    public static TagKey<DimensionType> mazeTag(String namespace) {
        return TagKey.of(RegistryKeys.DIMENSION_TYPE, new Identifier(namespace, "is_maze"));
    }

    //判断世界是否为指定标签的迷宫维度
    public static boolean isMazeDimension(ServerWorld world, TagKey<DimensionType> isMazeTag) {
        return world.getDimensionEntry().isIn(isMazeTag);
    }

    //判断世界是否为主模组默认的迷宫维度(neko-adventure:is_maze)
    public static boolean isDefaultMazeDimension(ServerWorld world) {
        return isMazeDimension(world, DEFAULT_MAZE_TAG);
    }

    /**
     * 判断世界是否为迷宫维度(检测tag)
     * 任意命名空间下路径为 is_maze 的维度类型标签都会被视为迷宫维度，
     * 这样附属模组只需要定义自己的 <namespace>:is_maze 标签即可接入迷宫的公共机制
     */
    public static boolean isMazeDimension(ServerWorld world) {
        if (isDefaultMazeDimension(world)) {
            return true;
        }
        return world.getDimensionEntry().streamTags()
                .anyMatch(tag -> "is_maze".equals(tag.id().getPath()));
    }

    /**
     * 命名空间优先级：维度所在命名空间 > 主模组命名空间 > 其他命名空间(按字母序)
     * 跨命名空间查找结构时按此优先级选择读取的结构
     */
    public static Comparator<String> namespacePriority(World world) {
        String dimensionNamespace = world.getRegistryKey().getValue().getNamespace();
        return Comparator
                .comparingInt((String namespace) -> namespace.equals(dimensionNamespace) ? 0
                        : namespace.equals(NekoAdventureConstants.MOD_ID) ? 1 : 2)
                .thenComparing(Comparator.naturalOrder());
    }

    /**
     * 在任意命名空间下查找指定路径的结构，返回按命名空间优先级排序的所有候选
     * @param structurePath 相对于 structures/ 目录的结构路径(不含 .nbt 后缀)
     *                      例如 "dungeon/level/1-2/start_room/start1"
     */
    public static List<Identifier> findStructureIds(ServerWorld world, String structurePath) {
        if (structurePath == null || structurePath.isEmpty()) {
            return List.of();
        }
        List<Identifier> candidates = getStructureIndex(world).get(stripSlashes(structurePath));
        if (candidates == null || candidates.isEmpty()) {
            return List.of();
        }
        List<Identifier> sorted = new ArrayList<>(candidates);
        sorted.sort(Comparator.comparing(Identifier::getNamespace, namespacePriority(world)));
        return sorted;
    }

    /**
     * 在任意命名空间下查找指定路径的结构，返回优先级最高的一个
     * @param structurePath 相对于 structures/ 目录的结构路径(不含 .nbt 后缀)
     * @return 找到的结构 ID，找不到时返回 null
     */
    public static Identifier findStructureId(ServerWorld world, String structurePath) {
        List<Identifier> ids = findStructureIds(world, structurePath);
        return ids.isEmpty() ? null : ids.get(0);
    }

    /**
     * 判断任意命名空间下是否存在指定结构文件夹(文件夹下至少有一个 .nbt 结构文件)
     * @param folderPath 相对于 structures/ 目录的文件夹路径
     */
    public static boolean hasStructureFolder(ServerWorld world, String folderPath) {
        String prefix = stripSlashes(folderPath) + "/";
        for (String path : getStructureIndex(world).keySet()) {
            if (path.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    private static Map<String, List<Identifier>> getStructureIndex(ServerWorld world) {
        ResourceManager resourceManager = world.getServer().getResourceManager();
        Map<String, List<Identifier>> cached = STRUCTURE_INDEX_CACHE.get(resourceManager);
        if (cached != null) {
            return cached;
        }
        Map<String, List<Identifier>> index = new HashMap<>();
        resourceManager.findResources("structures", id -> id.getPath().endsWith(".nbt"))
                .keySet().forEach(id -> {
                    String path = normalizeStructurePath(id.getPath());
                    if (!path.isEmpty()) {
                        //findResources 返回的是资源路径(带 structures/ 前缀与 .nbt 后缀)，
                        //这里还原成结构模板 ID(如 neko-adventure:desert/level/1-2/start_room/start1)，
                        //否则 StructureTemplateManager.getTemplate 会找不到
                        Identifier structureId = new Identifier(id.getNamespace(), path);
                        index.computeIfAbsent(path, key -> new ArrayList<>()).add(structureId);
                    }
                });
        STRUCTURE_INDEX_CACHE.put(resourceManager, index);
        return index;
    }

    //统一资源路径格式：去掉 "structures/" 前缀与 ".nbt" 后缀
    private static String normalizeStructurePath(String resourcePath) {
        String path = resourcePath;
        if (path.startsWith("structures/")) {
            path = path.substring("structures/".length());
        }
        if (path.endsWith(".nbt")) {
            path = path.substring(0, path.length() - ".nbt".length());
        }
        return path;
    }

    private static String stripSlashes(String path) {
        String result = path;
        while (result.startsWith("/")) {
            result = result.substring(1);
        }
        while (result.endsWith("/")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }
}
