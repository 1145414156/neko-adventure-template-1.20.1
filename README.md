# neko-adventure-template-1.20.1
在正式开始阅读前，我想先声明几点

1.这个模组是本人通过一半AI一半自己写一点一点一边学习一边制作出来的，所以说如果说有什么地方让你看的高血压或者是什么的话，我也感到很抱歉啦

2.这个模组的制作仍然处于前期状态，不过大部分的框架已经做好了，如果说有啥小bug的话欢迎反馈

# 那么就开始正式介绍吧
这个模组分为三个部分：道具，迷宫，生物

生物基本上是可以单独分离出来的所以可以不用详细介绍(直接看源代码就可以理解)

其余两个部分：道具的入口在AbstractNekoItem和AbstractSoulItem和NekoPackageItem为入口，大部分类均由该三个类拓展完善

# 附属模组接入（API）
`com.nekoadventure.api` 包为对外公开的 API 层，供其他模组编译依赖或继承扩展；`com.nekoadventure.impl` 为内部实现，不建议附属模组直接引用。

## 1. 发布到 Maven 仓库

本模组已配置 Maven 发布，可用以下任一方式提供依赖：

- 本地发布（同一台机器上的附属模组可直接使用）：

```powershell
.\gradlew publishToMavenLocal
```

- GitHub Packages：在个人 `gradle.properties` 中配置 `gpr.user` / `gpr.key`（GitHub 用户名与 Token：发布需勾选 `write:packages`（Classic Token 同时勾选 `repo`），仅拉取依赖需 `read:packages`），或直接推送 release 由 GitHub Actions 自动发布。

## 2. 在附属模组中声明依赖

在附属模组的 `build.gradle` 中：

```gradle
repositories {
    mavenLocal()
    // 或者使用 GitHub Packages
    // maven {
    //     url = uri("https://maven.pkg.github.com/1145414156/neko-adventure-template-1.20.1")
    //     credentials {
    //         username = project.findProperty("gpr.user") ?: System.getenv("GITHUB_ACTOR")
    //         password = project.findProperty("gpr.key") ?: System.getenv("GITHUB_TOKEN")
    //     }
    // }
}

dependencies {
    // 开发环境同时提供编译与运行时依赖
    modImplementation "com.nekoadventure:neko-adventure:0.1.3"
    // 或者仅在编译期依赖 API，运行时由正式模组提供：
    // modCompileOnly "com.nekoadventure:neko-adventure:0.1.3"
    // modLocalRuntime "com.nekoadventure:neko-adventure:0.1.3"
}
```

在附属模组的 `fabric.mod.json` 中声明运行时依赖：

```json
"depends": {
    "neko-adventure": ">=0.1.3"
}
```

## 3. API 版本

`fabric.mod.json` 的 `custom` 字段暴露了 API 主版本号，与 `NekoAdventureConstants.API_VERSION` 保持一致：

```json
"custom": {
    "neko-adventure:api_version": "1"
}
```

运行时检查 API 版本：

```java
int apiVersion = FabricLoader.getInstance()
        .getModContainer(NekoAdventureConstants.MOD_ID)
        .flatMap(container -> container.getMetadata().getCustomValue("neko-adventure:api_version"))
        .map(value -> Integer.parseInt(value.getAsString()))
        .orElse(0);
```

## 4. 主要扩展点

| 包 | 内容 |
| --- | --- |
| `api.block.maze` | 迷宫方块抽象类：`AbstractMazeBlock`、`AbstractGateBlock`、`AbstractSpawnMobBlock`、`AbstractStoredMobBlock`、`AbstractTPNextLevelBlock` |
| `api.block.specialroomblock` | 特殊房间方块抽象类：`AbstractRoomBlock` 及 Boss / 宝箱 / 商店 / 灵魂 / 锻造 / 食物 / 隐蔽 / 赌博 / 起始房间 |
| `api.block.blockentity.maze` | 迷宫方块实体抽象类：`AbstractMazeBlockEntity`、`AbstractGateBlockEntity`、`AbstractSpawnMobBlockEntity`、`AbstractStoredMobBlockEntity` |
| `api.tool.mazeapart` | 迷宫工具：`MazeBuilder`、`MazeStructureBuilder`、`MazeDataManager`、`MazeBlockToolManager`、`ClearRoomIssueRewardManager` 等 |
| `api.event.maze` | 迷宫事件：`AbstractPlayerFirstEnterMazeHandler`、`MazeRemoveHandler` |
| `api.screenfx` | 屏幕特效：`ScreenEffects`（服务端触发）、`ScreenBlackEffectPacket`，客户端接收位于 `api.screenfx.client` |
| `api.tool` | 通用工具与常量：`NekoAdventureConstants`（`MOD_ID`、`API_VERSION`）、`ShiftKeyHelper`（潜行键检测桥接） |
| `api.entity.missile` | 弹幕实体：`AbstractMissileEntity`（抽象基类，基础逻辑全部 `final`，子类不可改写）、`MissileModelType`（渲染模型类型）、`BulletEffectHandler`（弹幕每 tick 附加效果接口） |
| `api.entity.missile.attackType` | 弹幕攻击逻辑：`AttackType`（抽象运动/命中逻辑）、`AttackTypes`（全局注册表 `register` / `getName` 等）、`AttackTargetSelector`（目标筛选工具） |

### 4.1 自定义弹幕实体

继承 `AbstractMissileEntity` 即可获得完整的弹幕基础逻辑（tick、移动、实体/方块碰撞、伤害结算、寿命、NBT 序列化与数据同步均已 `final` 固定，子类无法改写）：

```java
public class MyMissileEntity extends AbstractMissileEntity {
    // 复用基类的攻击弹幕构造器（无参构造需为 EntityType 工厂保留）
    public MyMissileEntity(EntityType<? extends AbstractMissileEntity> type, World world) {
        super(type, world);
    }

    public MyMissileEntity(EntityType<? extends AbstractMissileEntity> type, World world, Entity owner,
                           AttackType attackType, boolean isTreadable, double range, double time, double damage) {
        super(type, world, owner, attackType, isTreadable, range, time, damage);
        // 渲染模型通过以下重载在生成时设置（贴图 Identifier / 物品 / 方块）
        this.setMissileModelType(new Identifier("mymod", "textures/entity/missile/my_missile.png"));
    }
}
```

- 模型外观：`setMissileModelType`（支持贴图、物品、方块、`MissileModelType` 枚举）与 `setHitboxSize(width, height)`；
- 客户端渲染：主模组的弹幕渲染器按 `MissileModelType` / 贴图渲染，附属模组可参考 `impl` 层 `BrimstoneBeamRenderer` 等自行注册自己的渲染器；
- 自定义攻击逻辑：继承 `AttackType` 实现 `executeMovement(AbstractMissileEntity entity, double range, double speed)`（可用受保护的 `bulletMovement` / `lazyMovement` / `gravityMovement` / `entityCollision` / `blockCollision` / `findTargets` 等辅助方法），按需覆盖 `canPassThroughBlocks()`（方块不碰撞）与 `survivesBlockCollision()`（撞方块不销毁），然后调用 `AttackTypes.register(new Identifier("mymod", "my_attack"), new MyAttackType())` 注册；
- 方块碰撞与实体碰撞行为、伤害数值、寿命由基类统一处理，子类只需选择构造参数与攻击类型即可。

## 5. 迷宫（maze）结构与自定义标签兼容

### 5.1 结构命名空间不固定（跨命名空间读取）

迷宫结构按"维度路径"在所有命名空间下查找，不再限定 `neko-adventure` 命名空间。只要文件布局一致，放在任意命名空间下都可被 `MazeBuilder`、`MazeStructureBuilder`、`AbstractBossRoomBlock` 正常读取：

```
data/<任意命名空间>/structures/<维度路径>/level/1-2/start_room/start1.nbt
data/<任意命名空间>/structures/<维度路径>/specific_room/<房间类型>/<层号对>/<房间文件>.nbt
data/<任意命名空间>/structures/<维度路径>/specific_room/<房间类型>/<房间文件>.nbt
data/<任意命名空间>/worldgen/template_pool/<维度路径>/level/<层号对>/start_room/setting.json
```

多个命名空间同时存在同路径结构时按以下优先级选择：**维度所在命名空间** > `neko-adventure` > 其他命名空间（字母序）。

### 5.2 接入主模组默认生成

把维度加入主模组的 `neko-adventure:is_maze` 维度类型标签，即可走主模组的默认迷宫生成流程；结构读取会自动兼容任意命名空间（包括附属模组自己的命名空间）。

### 5.3 完全自定义迷宫生成系统（自定义 tag）

附属模组只需要创建自己的维度类型标签 `data/<你的命名空间>/tags/dimension_type/is_maze.json` 并把维度加进去（即 `<你的命名空间>:is_maze`）：

- 主模组默认的自动生成处理器（`AbstractPlayerFirstEnterMazeHandler`）默认只监听 `neko-adventure:is_maze`，不会干涉自定义生成；
- 迷宫的公共机制通过 `MazeBlockToolManager.isMazeDimension(world)` 会自动识别任意命名空间的 `is_maze` 标签，包括末影珍珠禁用、僵尸增援禁用、`MazeStructureBlock` / 门 / 房间方块实体、`MazeRemoveHandler` 自动清理等。

可用的 API：

```java
// 任意命名空间的 is_maze 标签（公共机制判断）
MazeBlockToolManager.isMazeDimension(world);
// 指定命名空间的 is_maze 标签
MazeBlockToolManager.mazeTag("mymod"); // TagKey<DimensionType> mymod:is_maze
MazeBlockToolManager.isMazeDimension(world, MazeBlockToolManager.mazeTag("mymod"));
// 仅主模组默认标签
MazeBlockToolManager.isDefaultMazeDimension(world);
// 跨命名空间查找结构（按优先级返回，找不到返回 null）
MazeBlockToolManager.findStructureId(serverWorld, "dungeon/level/1-2/start_room/start1");
```

如果附属模组想复用主模组的生成流程但使用自己的标签，可继承 `AbstractPlayerFirstEnterMazeHandler` 并重写 `getMazeDimensionTag()` 返回 `MazeBlockToolManager.mazeTag("mymod")`；`MazeRemoveHandler.register(tag)` 也可指定要清理的标签。
