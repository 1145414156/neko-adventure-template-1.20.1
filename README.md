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
| `api.tool` | 常量：`NekoAdventureConstants`（`MOD_ID`、`API_VERSION`） |
