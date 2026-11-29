交流群加1104610818

# Mio 26.2（Dio 2.4.5）



![dio](dio.png)

对 **Mio 客户端** 的可读 Java 重构版（Dio），本仓库是 `open-dio` 代码库迁移到 **Minecraft 26.2** 的成果：所有 Mixin 与受版本影响的源码都按 26.2 重新解析挂载点，**功能集合保持原样**，不做删减或替换。



* 模组 ID：`dio`

* 版本：`2.4.5`

* 目标游戏版本：`26.2`

* 运行环境：仅客户端（`environment: client`）



***

## 一、这是什么

Dio 是一个 Fabric 客户端模组，把原 Mio 客户端的模块体系以可读的 Java 源码重建，并在此基础上维护到新版本。整个工程包含：



| 内容                          | 数量                                                                                          |
| --------------------------- | ------------------------------------------------------------------------------------------- |
| `client/modules` 下的 Java 文件 | 约 350 个（含子目录辅助类）                                                                            |
| `mixin` 下的 Mixin 类          | 211 个                                                                                       |
| 模块分类                        | Combat 91 / Movement 42 / Player 48 / Render 50 / Exploit 35 / Misc 36 / Client 13 / HUD 29 |

它不是 "另一个客户端"，而是同一套模块逻辑在新渲染架构下的移植版本；因此你能在源码里直接看到每个模块的完整实现，而不是只有字节码。



***

## 二、功能概览

按 ClickGui 的分类给出代表性模块（完整列表进游戏后按 `RIGHT SHIFT` 打开即可看到）：



| 分类           | 代表模块                                                                                  | 说明                                 |
| ------------ | ------------------------------------------------------------------------------------- | ---------------------------------- |
| **Combat**   | Aura、AutoCrystal、Criticals、AutoTrap、BedAura、HoleFill、AutoArmor、AutoPot、BowAim、AntiBot | 战斗辅助：攻击目标筛选、水晶 / 床爆发、包围与自救、自动补装与药水 |
| **Movement** | Speed、Flight、ElytraFly、NoFall、Step、LongJump、Velocity、Timer、FastFall                   | 移动与位移：加速、飞行、鞘翅、防摔、跳跃与速度控制          |
| **Player**   | AutoTotem、AutoTool、AutoFarm、ChestStealer、InventorySorter、NameProtect、NoEffects        | 生存自动化：副手图腾、工具切换、农场、容器搬运、背包整理       |
| **Render**   | ESP、NameTags、Tracers、Trails、Chams、HoleESP、Search、Skeleton、Tunnels、Ambience、Shader     | 视觉增强：实体 / 方块透视、名牌、轨迹、发光材质、洞穴与结构提示  |
| **Exploit**  | AntiHunger、PortalGodMode、ChorusControl、NewChunks、PingSpoof、FastLatency                | 网络与机制向：饥饿抑制、传送门、区块探测、延迟伪造          |
| **Misc**     | Announcer、AntiAFK、AntiSpam、ChatFilter、NoPacketKick、Notifier                           | 杂项：自动播报、挂机、聊天过滤、丢包保护               |
| **Client**   | HUD、UI、Fonts、Colors、Notifications、Settings、AntiCheat                                  | 客户端自身：HUD 布局、界面风格、字体与配色、通知         |
| **HUD**      | Watermark、TargetHUD、ArmorHUD、InventoryHUD、Potions、Radar                               | 屏幕小组件，可在 HUD 编辑器里拖拽布局              |

界面风格支持 `Plain / Aero` 两套皮肤，可开启渐变、描边与自定义配色；HUD 布局、键位、模块开关全部持久化到磁盘。



***

## 三、环境要求



| 项目            | 要求                                             |
| ------------- | ---------------------------------------------- |
| Minecraft     | **26.2**（`fabric.mod.json` 中 `minecraft` 硬性依赖） |
| Fabric Loader | 0.20.1 或更高                                     |
| Fabric API    | 0.161.0+26.2                                   |
| Java          | **25**（`java >= 25`，工程 toolchain 为 JDK 25）     |
| 内存            | 建议分配 3 GB 以上；构建端 Gradle 已设 `-Xmx2600m`         |

> 26.2 官方启动器自带的运行时就是 Java 25；如果你用第三方启动器（HMCL、PCL、Prism 等），请手动把该实例的 Java 指向 25 的 JDK，否则会在加载阶段直接失败。



***

## 四、安装



1. 安装 **Fabric Loader 0.20.1+**，创建 26.2 实例。

2. 把 **Fabric API**（0.161.0+26.2）放进 `.minecraft/mods`。

3. 把 `dio-2.4.5.jar` 放进同一个 `mods` 目录。

4. 启动游戏，进入任意世界。

5. 默认按 `RIGHT SHIFT` 打开 ClickGui；键位可在 `dio/modules.json` 里改。

首次启动会在游戏目录生成 `dio/` 配置文件夹，不会覆盖原版存档或其他模组的数据。



***

## 五、构建

前置：**JDK 25**（本工程在 `jdk-25.0.4` 上验证）。



```
# Linux / macOS
./gradlew build

# Windows PowerShell / CMD
.\gradlew.bat build
```

构建时确保 `JAVA_HOME` 指向 JDK 25：



```
$env:JAVA_HOME = "C:\Program Files\Java\jdk-25.0.4"
.\gradlew.bat build
```

产物：



```
build/libs/dio-2.4.5.jar           # 可直接放进 mods
build/libs/dio-2.4.5-sources.jar   # 源码包
```

可选参数：



* `--offline`：依赖已缓存时跳过联网校验，构建更快。

* `runClient`：直接启动开发客户端（会自动带上本工程与可选集成）。

常见构建问题：



* `OutOfMemoryError: G1 virtual space`**&#x20;/&#x20;**`malloc failed` —— 机器物理内存不足（构建 + 客户端同时跑很容易触发）。先关掉正在运行的客户端再构建；必要时把 `gradle.properties` 里 `org.gradle.jvmargs` 的 `-Xmx2600m` 调小。

* **编译找不到&#x20;**`net.minecraft.client.renderer.LevelRenderer` —— 26.2 把 `GameRenderer` / `LevelRenderer` 都移到了 `net.minecraft.client.renderer` 包下，旧版导入路径不再存在。



***

## 六、配置目录

游戏目录下的 `dio/` 保存全部客户端状态：



| 文件 / 目录                                          | 内容                 |
| ------------------------------------------------ | ------------------ |
| `modules.json`                                   | 模块开关、键位、每个模块的设置项   |
| `hud.json`                                       | HUD 组件位置、缩放、可见性    |
| `colors.json`                                    | 全局配色与主题            |
| `presets/`                                       | 模块预设（可命名保存、支持撤销）   |
| `waypoints.json`                                 | 路径点                |
| `macros.json` / `commands.json` / `aliases.json` | 宏、自定义命令与命令别名       |
| `kits.json` / `trades.json` / `stashfinder.json` | kits、村民交易记录、容器扫描结果 |
| `chatfilter.json` / `spammer/` / `killsay/`      | 聊天过滤词、刷屏与击杀语文本     |
| `shaders/` / `textures/` / `sounds/` / `maps/`   | 自定义着色器、贴图、音效与地图缓存  |

改配置建议在游戏关闭时进行，否则退出时会被内存中的状态覆盖。



***

## 七、26.2 迁移说明（详细）

Minecraft 26.2 对渲染管线做了一次结构性重写：`renderLevel` 这种 "一个方法从头画到尾" 的结构消失了，改成 **extract（收集状态）→ FrameGraph（编排 pass）→ execute（提交绘制）** 三段式，GUI 也独立成了 `GuiRenderer` + `GuiRenderState`。dio 原来的挂载点几乎全部失效，下面是逐项对照与实际处理方式。

### 7.1 世界渲染入口



| 旧（1.21.11）                                                                                                                           | 新（26.2）                                                                                                                                   | 处理                                                                    |
| ------------------------------------------------------------------------------------------------------------------------------------ | ----------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------- |
| `LevelRenderer.renderLevel(GraphicsResourceAllocator, DeltaTracker, boolean, Camera, Matrix4f×3, GpuBufferSlice, Vector4f, boolean)` | `LevelRenderer.render(GraphicsResourceAllocator, DeltaTracker, boolean, CameraRenderState, Matrix4fc, GpuBufferSlice, Vector4f, boolean)` | 所有 `renderLevel` 注入改为 `render`，参数换成 `CameraRenderState` / `Matrix4fc` |
| `Camera` 直接传参                                                                                                                        | `CameraRenderState`（含 `pos`、`orientation`、`projectionMatrix`、`viewRotationMatrix`、`cullFrustum`）                                          | 相机位置 / 朝向 / 视锥统一从渲染状态取，不再自己读 `mainCamera()` 推算                        |
| 世界事件在 `renderLevel` 的 `RETURN` 发布                                                                                                    | 在 `render` 的 `RETURN` 发布                                                                                                                  | `BeforeDepthClear` / `Main` / `Overlay` 三阶段事件的位置语义保持不变                |
| 每帧插值刻由 `renderLevel` HEAD 缓存                                                                                                         | 改在 `render` HEAD 用 `deltaTracker.getGameTimeDeltaPartialTick(false)` 刷新                                                                   | 这一条是**名牌 "不跟随移动" 的真正原因**：旧注入点消失后插值刻永远停在旧值，实体坐标被 `Mth.lerp` 卡在上一帧位置    |

### 7.2 实体提交



| 旧                                                        | 新                                                                                                               | 处理                                                                                                   |
| -------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------- |
| `RenderBuffers.bufferSource()` 之前发布 `BeforeBufferSource` | 实体改为提交到 `SubmitNodeStorage`，由 `LevelRenderer.submitFeatures(LevelRenderState, SubmitNodeCollector, boolean)` 收口 | 事件改挂 `submitFeatures` 调用之前，恢复 Chams 剔除覆盖、Trails 采样、AutoClicker 每帧逻辑、NoRender 的渲染阶段标记、Highlight 的批次起手 |
| `LevelRenderer.entityOutlineTarget` 可写                   | 变成 `private final`                                                                                              | `@Shadow` 与 accessor 都加 `@Mutable`，保留原版轮廓缓冲区的替换能力                                                    |

### 7.3 GUI 与 HUD



| 旧                                                    | 新                                                                                                                                            | 处理                                                                                                                            |
| ---------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------- |
| `GameRenderer.render` 中在世界后画 GUI，屏幕在 extract 阶段就能直接画 | `GameRenderer.extract` 先收集，`GameRenderer.render` 开头 `clearColorAndDepthTextures` 清屏，世界画完再 `GuiRenderer.render()`，末尾 `GuiRenderState.reset()` | dio 屏幕改为**后置渲染**：`ClientScreen` 在 extract 阶段只登记状态，等原版 GUI 结束后再由注入点用 `GuiGraphicsExtractor` 真正绘制；HUD 同理走 `ClientHudRenderer`   |
| `Screen.renderMenuBackground`                        | `Screen.extractMenuBackground`                                                                                                               | 菜单背景钩子重命名，避免重复绘制                                                                                                              |
| `Minecraft.setScreen` 触发屏幕切换事件                       | 方法被移除，统一走 `Gui.setScreen`                                                                                                                    | 事件迁到 `GuiScreenMixin`，`ScreenChangeEvent.Before/AfterInit` 语义保持（AutoArmor、ChestStealer、AutoCraft、Blur、Tooltips、Freecam 等仍依赖它） |
| `ChatComponent.render(...)`                          | `ChatComponent.extractRenderState(GuiGraphicsExtractor, Font, int, int, int, DisplayMode, boolean)`                                          | 聊天渲染注入改到 extract 版本，lambda 目标同步改名                                                                                             |
| `ChatComponent.addMessage(Component, ...)` 三参        | 四参（多了 `GuiMessageTag`）                                                                                                                       | 改为 `@Shadow` 私有四参方法后转发                                                                                                        |

### 7.4 绘制与裁剪



* **原来的全屏后处理直接输出白屏**：dio 的自定义 GLSL（`blur_mask.frag` 等，`#version 330 core` + 直接 `uniform`/ 纹理单元上传）在 26.2 的 `RenderPipeline` / `RenderPass` / `BindGroup` 体系下无法工作，`drawFullscreenQuad` 会输出一张不透明白色盖住整帧。现在把 GUI 管线换成合法的 `RenderPipelines.GUI`，并让 `ShaderPipeline` 在 `POST_PROCESS_SUPPORTED = false` 时整体早退，白屏消失。

* **Scissor 校验变严格**：26.2 的 `RenderPass.enableScissor` 要求尺寸必须大于 0，且不能超出 `RenderArea`。`ScissorStack` 改为先与 framebuffer 求交并 clamp，交集为空时直接禁用裁剪并标记 `emptyClip`；`MeshDrawContext.draw` 在空裁剪时丢弃整批 mesh，避免 `Scissor size must be >0` 崩溃。

### 7.5 其它版本点



| 旧                                           | 新                                          | 说明                                                         |
| ------------------------------------------- | ------------------------------------------ | ---------------------------------------------------------- |
| `Minecraft.destroy()`                       | `Minecraft.close()`                        | 退出时保存配置的注入同步改名                                             |
| `Camera.setup(...)`                         | 拆成 `setupPerspective` / `setupOrtho`       | 透视与正交相机分别挂钩                                                |
| `GameRenderer.getFov(...)`                  | `Camera.calculateFov` / `Camera.getFov`    | FOV 相关模块改读相机                                               |
| `Entity.updateFluidHeightAndDoFluidPushing` | `Entity.updateFluidInteraction`            | 液体推动判定改名                                                   |
| `SlimeBlock.bounceUp`                       | 移除，逻辑并入 `fallOn` / `stepOn`                | 弹跳相关注入重新落点                                                 |
| `WeatherEffectRenderer.getPrecipitationAt`  | `WeatherEffectRenderer.extractRenderState` | 降水查询改到状态抽取阶段                                               |
| 物品注册后立刻可用                                   | `BuiltInRegistries.ITEM` 首个 holder 需要组件已绑定 | 自定义物品 / 模板改为延迟幂等初始化，注册集设置未解析时每 tick 重试回填                   |
| 版本门禁 `1.21.11`                              | `26.2`                                     | `ClientInitializer.requireEnvironment()` 同步更新，避免在错误版本上静默加载 |

### 7.6 调试提示

`dio.mixins.json` 里 `injectors.defaultRequire = 0`：注入目标不存在时 **不会报错**，只是静默不生效。这也是 "功能看着在、但某些渲染完全没反应" 这类问题的常见来源。排查顺序建议：



1. 看 `run/logs/latest.log` 有没有 `Mixin apply` 失败或异常栈；

2. 用 `javap -p` 对着 26.2 merged jar 核方法名与描述符（`LevelRenderer`、`GameRenderer`、`GuiRenderer` 最容易变）；

3. 再判断是 "事件没发" 还是 "发了但画错"。



***

## 八、已知限制



1. **自定义后处理停用**：`blur`、`bloom`、`glow`、`gradient`、`sky`、`dof`、chams 后处理等依赖旧 GLSL 通道的效果，当前整体走 `POST_PROCESS_SUPPORTED = false` 早退。这是有意识的降级 —— 与其输出错帧 / 白屏，不如明确关掉。HUD、ClickGui、世界空间覆盖层、名牌等全部正常。

2. **部分原版钩子尚未生效**：天气强制晴天（Ambience）、云层高度与颜色（Skybox）的注入点仍指向 26.2 已不存在的 pass，暂未重写；这些开关目前不产生视觉效果。

3. **HUD 编辑器的 Bloom 开关**：在开启 `Bloom` 时会走一遍已空转的 `captureMask` + `blitToMain(MASK_TARGET)`，可能把黑色遮罩贴到主屏。默认 `Bloom=false`，需要该效果请等后处理重写完成。

4. **名牌缩放逻辑保持原样**：`Scale` 默认 `1.2`，按 `MathUtils.getDistanceScale` 做距离衰减，未随 26.2 改动调整，与升级前行为一致。



***

## 九、可选依赖

以下模组**不随本工程打包**，检测到才会启用对应集成：



| 模组                                                      | 用途                                    |
| ------------------------------------------------------- | ------------------------------------- |
| [Baritone (Meteor)](https://meteorclient.com/)          | 寻路，供 AutoMine / AutoWalk / Path 类模块使用 |
| [ViaFabricPlus](https://modrinth.com/mod/viafabricplus) | 连接低版本服务器                              |
| Sodium                                                  | 区块渲染加速                                |
| Lithium                                                 | 服务端 / 客户端逻辑优化                         |
| EntityCulling                                           | 实体剔除，Chams 会临时接管其剔除开关                 |
| ImmediatelyFast                                         | 立即模式批处理优化                             |
| Xaero's Minimap                                         | 小地图与路径点联动                             |



***

## 十、目录结构



```
open-zio-main/
├── build.gradle                 # Loom 配置、依赖、打包
├── gradle.properties            # 版本号与编译内存参数
├── gradlew / gradlew.bat        # Gradle Wrapper
├── dio.png                      # 仓库图标
├── README.md
└── src/main/
    ├── java/dev/dio/
    │   ├── client/
    │   │   ├── modules/         # 模块实现（combat/movement/player/render/exploit/misc/client/hud）
    │   │   ├── events/          # 事件总线与事件类型（含 WorldRenderEvent 各阶段）
    │   │   ├── render/          # 渲染基础设施（管线、Mesh、ScissorStack、ShaderPipeline）
    │   │   ├── gui/             # ClickGui、HUD 编辑器、客户端屏幕与控件
    │   │   ├── managers/        # 模块管理、轮转、渲染状态、目标管理等
    │   │   ├── commands/        # 游戏内命令
    │   │   ├── config/          # 配置读写、预设、迁移
    │   │   ├── integrations/    # Baritone / ViaFabricPlus / Iris 等桥接
    │   │   ├── settings/        # 设置项类型
    │   │   ├── utils/           # 通用工具（数学、实体、世界、按键…）
    │   │   └── media/ audio/ access/ bootstrap/
    │   └── mixin/               # 211 个 Mixin，按注入目标分包
    └── resources/
        ├── fabric.mod.json
        ├── dio.mixins.json      # Mixin 清单（defaultRequire = 0）
        ├── dio.accesswidener
        └── assets/dio/          # 贴图、字体、音效、着色器
```



***

## 十一、常见问题

**进入世界就崩溃？**

先看 `run/crash-reports/` 最新一份，再看 `run/logs/latest.log` 末尾。26.2 上最常见的两类是：`CameraRenderState` / `Matrix4fc` 签名不匹配（注入点错），以及 `Scissor` 尺寸非法（裁剪区域越界）。

**ClickGui 打开后整屏变白？**

这是旧后处理全屏 quad 覆盖整帧的典型症状，已在 `ClientRenderTypes.GUI → RenderPipelines.GUI` + `POST_PROCESS_SUPPORTED = false` 修复。如果你在自己构建的版本里又出现，先确认这两处是否被改回。

**名牌位置漂移 / 不跟随实体？**

检查 `LevelRenderer.render` HEAD 处的插值刻是否真的在执行（`RenderUtils.setPartialTick`）。26.2 没有 `renderLevel`，任何还挂在旧方法上的注入都会静默失效。

**HUD 图标或原版血条不见了？**

确认没有在 extract 阶段抢先绘制 GUI——26.2 会在 `GameRenderer.render` 开头清屏、在 `GuiRenderer.render` 末尾 `reset()`，提前画的内容都会被抹掉。dio 的 HUD 走的是后置渲染。

**构建时提示内存不足？**

见 "五、构建" 的常见问题，先关闭正在运行的客户端。



***

## 十二、致谢与许可



* 原始客户端与重构：**Cypphi**（`open-dio`）。

* 26.2 移植与维护：本仓库。

* 采用 **MIT** 许可，详见各源文件头部声明。

* 本项目与 Mio、Mojang 均无隶属或背书关系；Minecraft 是 Mojang Studios 的商标。

如果你发现问题，欢迎带 `latest.log` + `crash-report` + 复现步骤提 issue；补丁类 PR 欢迎，新增功能类 PR 不作为本仓库目标。

by-DeepSeekV4.1Flash
