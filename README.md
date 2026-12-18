# QIO Fluid Drive

为通用机械（Mekanism）1.21.1 的 QIO 量子物品编排系统增加可存储流体的驱动器。源码以 **MIT** 协议开源。

对应上游版本：Mekanism `v1.21.1-10.7.19.85`；构建环境：Minecraft 1.21.1、NeoForge 21.1.219、Java 21。

![铜质 QIO 流体驱动器与本体 QIO 驱动器贴图对比](docs/preview/copper_drive_icons_comparison.png)

> 对比图：上排为 Mekanism 本体四级 QIO 驱动器，下排为对应的铜质 QIO 流体驱动器。

## 内容

### 四级 QIO 流体驱动器

| 物品 | English | 流体总容量（1 物品 = 1 桶） | 可存流体种类 |
|---|---|---:|---:|
| QIO流体驱动器 | QIO Fluid Drive | 16,000,000 mB（16,000 桶） | 128 |
| 超密集QIO流体驱动器 | Hyper-Dense QIO Fluid Drive | 128,000,000 mB（128,000 桶） | 256 |
| 时间膨胀QIO流体驱动器 | Time-Dilating QIO Fluid Drive | 1,048,000,000 mB（1,048,000 桶） | 1,024 |
| 超质量QIO流体驱动器 | Supermassive QIO Fluid Drive | 16,000,000,000,000 mB（16,000,000,000 桶） | 8,192 |

容量和种类数逐级对应 Mekanism 的 `QIODriveTier`（16,000/128、128,000/256、1,048,000/1,024、16,000,000,000/8,192），并将物品数量按 `1 Bucket = 1,000 mB` 换算。与本体 QIO 驱动器一样，容量是全部种类共享的总量限制；流体按“流体本体 + DataComponent 数据”精确区分，数量以 `long` 保存，超过 32 位整数范围也不会截断。

### 无损逐级升级

配方与 Mekanism 本体 QIO 驱动器的原料一一对应，仅将配方中的“上一级 QIO 驱动器”替换为对应的“上一级 QIO 流体驱动器”：

```text
基础：              I C I        超密集：            I P I        时间膨胀：          I P I        超质量：            I P I
                   C B C                            P # P                            P # P                            P # P
                   I C I                            I P I                            I P I                            I P I
```

- 基础：`I` = 铜锭（`c:ingots/copper`）、`C` = 终极控制电路、`B` = 桶。
- 超密集：`P` = QIO流体驱动器、`I` = 钚佩尔（`c:pellets/plutonium`）、`#` = 传送核心。
- 时间膨胀：`P` = 超密集QIO流体驱动器、`I` = 钚佩尔、`#` = 钋佩尔（`c:pellets/polonium`）。
- 超质量：`P` = 时间膨胀QIO流体驱动器、`I` = 钋佩尔、`#` = 反物质佩尔（`c:pellets/antimatter`）。

升级在工作台合成时直接继承被升级驱动器的完整 `FluidDriveContents` 组件（全部流体、数量、组件及种类），因此不会丢液。配方由 `qio-fluid-drive:fluid_drive_upgrade` 序列化器处理，需要在工作台中实际合成；请使用对应等级的上一级满/半满驱动器做原料。

### 铜质图标与 QIO 驱动器阵列模型

- 物品图标由本体四级 QIO 驱动器 16×16 贴图转换而来：保留原有 alpha 轮廓、高光与阴影像素位置，将中性灰外壳像素沿原版铜块/铜锭取样的铜色渐变重新着色；原有各级 LED 颜色和金色触点保持不变。详细调色与来源见 [docs/assets.md](docs/assets.md)。
- 所有流体驱动器实现 Mekanism 的 `IQIODriveItem`，可直接放入 QIO 驱动器阵列的 12 个槽位。阵列网络数据包含一个铜驱动器槽位掩码；客户端 baked model 会跳过该槽位的灰色本体模型，改用铜质外壳模型（绿色/黄色/红色 LED 按流体实际充满度变化），可与物品驱动器混插。

### QIO 仪表板

手持装有流体的容器（水桶、熔岩桶、带流体的 Mekanism 储罐等任何提供 NeoForge 物品流体能力的容器）在仪表板中：

- **左键** QIO 物品格：使用 Mekanism 原生行为，把容器物品本身存入 QIO 物品网络。
- **右键** QIO 物品格：把容器中的流体存入当前网络的 QIO 流体驱动器；空容器留在光标上（堆叠数量 > 1 时其余容器保留，空容器回到背包或掉落），不吞物品、不复制流体。流体不足/无驱动器/已满时由服务端拒绝并在动作栏提示。
- 持流体容器悬停在仪表板 GUI 上时，在光标持物**左侧**出现铜色小提示窗，显示流体名称、容器内数量及左右键说明；随屏幕边缘夹紧。
- 仪表板右侧显示一个 `QIO Fluid Storage` 流体面板，列出当前频率已存流体种类、数量和总容量/总剩余量。流体面板是只读概览，流体出库请使用带流体过滤器的 QIO 输出端口。

支持普通 QIO 仪表板与便携式 QIO 仪表板（共用 `GuiQIOItemViewer` / `QIOItemViewerContainer` 路径）。

### QIO 输入/输出端口与 JEI

QIO 输入端口和输出端口界面右侧新增一个铜色 **QIO 流体过滤器**面板：

- **从 JEI 拖入流体**：把 JEI 配方/书签中的流体拖到面板左上角铜色幽灵槽，松手即添加过滤项（会注册独立的 `qio-fluid-drive:jei_fluid_filter` JEI 插件；不装 JEI 时其余功能正常）。
- **手持含液体的容器**：
  - **左键**铜色幽灵槽：把容器物品本身标记为 Mekanism 原生物品过滤器（在原生过滤器列表显示，使用原有启用/禁用、删除、保存机制）。
  - **右键**流体面板任意位置：把容器中的流体标记为流体过滤项。
  - 持液体容器悬停在端口 GUI 或过滤器面板上时，同样会在持物左侧出现提示窗（提示对应过滤器操作）。
- 已添加的流体过滤项显示为流体色块 + 流体名称，带 `ON/OFF` 启停与 `x` 删除按钮；滚轮可翻阅超过 7 项的列表。
- 流体过滤项保存在方块实体 sustained data 中，随世界保存/重载保留；不使用 Mekanism 的 `FilterManager` 或 `FilterType` 枚举，避免破坏本体物品过滤器。
- **匹配规则（与 Mekanism 原版 QIO 一致，为允许列表模式）**：只要存在任意一个启用的流体过滤项，就只允许匹配的流体（精确匹配流体 + 数据组件）；没有启用的流体过滤项时，沿用原界面的“无过滤器时导入/导出”开关（输入端口默认开、输出端口默认关）。
- **实际传输**：输入/输出端口每 10 tick 执行一次本体物品传输，同时执行独立的流体传输（与是否存在物品库存无关）。每个端口每次操作上限 4,000 mB；输入端先用 `SIMULATE` 检查并能存多少再抽取对应量；输出端先模拟目标可接收量、从 QIO 取出、再注入目标，目标拒收的余量会回滚写回 QIO。相邻流体能力读取方向与本体物品逻辑一致（端口朝向的反方向）。

## 安装

1. 安装 Minecraft 1.21.1 + NeoForge 21.1.219（或兼容的 21.1.x）。
2. 将 [Mekanism 10.7.19.85](https://github.com/mekanism/Mekanism/tree/v1.21.1-10.7.19.85) 与构建出的 `qio-fluid-drive-1.0.0.jar` 放入 `mods/`。
3. 可选：安装 JEI `19.22.1.316`（≥ 19.19.0.219）以使用从 JEI 拖入流体。

发布 JAR 位于 `build/libs/qio-fluid-drive-1.0.0.jar`。它不包含 Mekanism；需要单独安装 Mekanism。

> **关于 modid**：FML 的 `modId` 正则表达式 `^[a-z][a-z0-9_]{1,63}$` 不接受连字符，字面量 `qio-fluid-drive` 会被 NeoForge 在加载时拒绝。因此 `mods.toml` 中加载器 ID 为 `qio_fluid_drive`、作者为 `LogicWheat`，并通过 `namespace="qio-fluid-drive"` 将所有注册命名空间和资源路径保留为要求的 **`qio-fluid-drive`**（例如物品 ID `qio-fluid-drive:qio_fluid_drive`），JAR 名也保持 `qio-fluid-drive`。这是让模组能在未修改的 NeoForge 上加载所需的最小偏差。

## 从源码构建

需要 JDK 21。项目自带 Gradle Wrapper 与 ModDevGradle 2.0.107。

```powershell
$env:JAVA_HOME = '<你的 JDK 21 安装目录>'
.\gradlew.bat clean build
```

常用任务：

```powershell
.\gradlew.bat test                # 纯 JUnit 容量/升级顺序测试
.\gradlew.bat runGameTestServer   # 真实 Mekanism 方块实体集成测试（需先写 run-gametest/eula.txt）
.\gradlew.bat runServer           # 开发专用服务器
.\gradlew.bat runClient           # 开发客户端
```

可选的开发辅助参数（不写入代码默认行为）：`.\gradlew.bat runClient -PquickPlayWorld=<世界目录名>` 直接进入已有开发世界。

GameTest 覆盖：四级容量、驱动拆出/重插保留内容、物品栈组件编解码往返、超 `int` 的 `long` 容量、升级继承内容、真实 QIO 输入端口从 Mekanism 流体罐抽取、真实 QIO 输出端口按流体过滤项输出、禁用/错配过滤项拦截、过滤器 NBT 持久化、四个配方加载。结果摘要见 [docs/verification.md](docs/verification.md)。

## 目录结构

```text
src/main/java/dev/qiofluiddrive/
  QIOFluidDrive.java          模组入口/注册
  storage/                    四级定义、流体键、组件、FluidDriveItem
  registry/                   物品、数据组件、配方序列化器、创造标签
  upgrade/                    继承内容的自定义升级配方及序列化器
  qio/                        QIO频率流体聚合层、驱动句柄、快照、仪表板服务端/流体能力适配
  port/                       流体过滤器模型、端口路由、服务端校验与快照同步
  network/                    所有 NeoForge CustomPacketPayload/注册
  client/                     仪表板/端口面板、左侧提示窗、模型缓存、JEI 插件
  mixin/                      QIO频率生命周期、阵列掩码/模型数据、过滤器 NBT/端口 tick 钩子
  mixin/client/               阵列铜模型追加钩子
  gametest/                   集成测试（仅开发构建，发布 JAR 已排除）
src/main/resources/
  assets/qio-fluid-drive/     贴图、物品模型、铜制阵列模型、中英文语言
  data/qio-fluid-drive/       合成/升级配方、空 GameTest 结构模板
scripts/generate_assets.py    可重复的铜质贴图与模型生成脚本
docs/                         素材说明、预览图、验收摘要
```

## 已知边界与设计说明

- 流体驱动器是物品，不是新方块；它像本体 QIO 驱动器一样放进 QIO 驱动器阵列，由网络频率聚合。物品驱动器和流体驱动器可以混插；网络物品容量只统计本体系驱动器，流体容量只统计流体驱动器。
- 网络流体容量是同一频率下所有流体驱动器的总容量/总种类数。驱动器内容直接写入驱动器的物品组件，因此拆下、换槽、回收、携带跨维度、升级都不会因全局缓存丢失内容；阵列方块实体保存时随槽位物品一起保存。
- 仪表板只提供“容器物品/容器流体存入”和只读流体概览；不提供从仪表板把流体取出到空桶的按钮（未在需求中，避免与原生左右键语义冲突）。请用带过滤器的 QIO 输出端口配合目标容器/流体罐出库。
- 流体过滤器是独立于本体物品过滤器的允许列表；没有实现黑名单模式。原生界面上的“无过滤器导入/导出”切换同样控制流体：过滤项全部关闭时才回退到该开关。
- 所有进入/离开端口和仪表板存入的流体均保留 FluidStack 的组件补丁；匹配也按精确流体 + 组件。极端数据组件流体同样按此处理。
- 仅在开发环境对经典专用服务器加载、GameTest 和开发客户端进入已有测试世界做了运行验证；客户端视觉部分（阵列铜模型在特定显卡/光影下的最终观感、浮窗像素级位置、JEI 实际鼠标拖拽）建议按 [docs/verification.md](docs/verification.md) 的手工清单复核。无头环境无法自动模拟鼠标拖拽。

## 许可与署名

- 本附属模组的代码和新增资源以 **MIT License** 发布，见 [LICENSE](LICENSE)。
- Mekanism 同为 MIT 许可（Copyright (c) 2017–2025 Aidan C. Brady）。本模组的铜质贴图派生自 Mekanism `v1.21.1-10.7.19.85` 的 `textures/item/qio_drive_*.png` 与 `textures/block/qio_drive_array/side.png`，铜色调色板取样本机 Minecraft 1.21.1 原版 `copper_block.png` / `copper_ingot.png`。详细像素来源和改动范围见 [docs/assets.md](docs/assets.md)。
- 本项目与 Mekanism 官方无隶属或背书关系。

## 参考

- [Mekanism v1.21.1-10.7.19.85](https://github.com/mekanism/Mekanism/tree/v1.21.1-10.7.19.85)
