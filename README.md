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

**工具提示与本体 QIO 驱动器一致**：标题沿用本体等级色；下面两行使用 Mekanism 原生 `EnumColor.GRAY` 标签 + `EnumColor.INDIGO` 数值、Mekanism `TextUtils.format` 千分位和相同排版。中文显示为：

```text
流体：2,000/16,000,000
类型：2/128
```

英文为 `Fluid: 2,000 / 16,000,000` 与 `Types: 2 / 128`。数值为“已存/总容量”与“已用种类/种类上限”，不再带 `mB` 后缀或额外空格。

### 无损逐级升级

配方与 Mekanism 本体 QIO 驱动器的原料一一对应，仅将配方中的“上一级 QIO 驱动器”替换为对应的“上一级 QIO 流体驱动器”：

- 基础：`I` = 铜锭（`c:ingots/copper`）、`C` = 终极控制电路、`B` = 桶，图案 `ICI / CBC / ICI`。
- 超密集：`P` = QIO流体驱动器、`I` = 钚佩尔（`c:pellets/plutonium`）、`#` = 传送核心，图案 `IPI / P#P / IPI`。
- 时间膨胀：`P` = 超密集QIO流体驱动器、`I` = 钚佩尔、`#` = 钋佩尔（`c:pellets/polonium`），同一图案。
- 超质量：`P` = 时间膨胀QIO流体驱动器、`I` = 钋佩尔、`#` = 反物质佩尔（`c:pellets/antimatter`），同一图案。

升级在工作台合成时直接继承被升级驱动器的完整 `FluidDriveContents` 组件（全部流体、数量、组件及种类），因此不会丢液。升级三配方使用自定义序列化器 `qio_fluid_drive:fluid_drive_upgrade`。

### 铜质图标与 QIO 驱动器阵列模型

- 物品图标由本体四级 QIO 驱动器 16×16 贴图转换而来：保留原有 alpha 轮廓、高光与阴影像素位置，将中性灰外壳像素沿原版铜块/铜锭取样的铜色渐变重新着色；原有各级 LED 颜色和金色触点保持不变。详见 [docs/assets.md](docs/assets.md)。
- 所有流体驱动器实现 Mekanism 的 `IQIODriveItem`，可直接放入 QIO 驱动器阵列的 12 个槽位。阵列网络数据包含一个铜驱动器槽位掩码；客户端 baked model 会跳过该槽位的灰色本体模型，改用铜质外壳模型（绿色/黄色/红色 LED 按流体实际充满度变化），可与物品驱动器混插。

### 命名空间与显示名

`neoforge.mods.toml` 中加载器 ID 为 `qio_fluid_drive`、作者 `LogicWheat`、显示名 `QIO Fluid Drive`。所有注册命名空间与资源路径同样改为 `qio_fluid_drive`（如 `qio_fluid_drive:qio_fluid_drive`），与模组 ID 保持一致。这样高级物品提示或模组来源提示会将命名空间解析为模组显示名 **QIO Fluid Drive**，而不是此前回退生成的 `Qio-fluid-drive`。发布 JAR 文件名仍为 `qio-fluid-drive-1.0.0.jar`。

> FML 的 `modId`/`namespace` 正则仅接受小写字母、数字、下划线与部分受限符号，不接受空格或大写字母；因此注册命名空间不能字面写成 `QIO Fluid Drive`，实际采用合法 ID `qio_fluid_drive` + 显示名 `QIO Fluid Drive`。

### QIO 仪表板

手持装有流体的容器（水桶、熔岩桶、带流体的 Mekanism 储罐等任何提供 NeoForge 物品流体能力的容器）在仪表板中：

- **左键** QIO 物品格：使用 Mekanism 原生行为，把容器物品本身存入 QIO 物品网络。
- **右键** QIO 物品格：把容器中的流体存入当前网络的 QIO 流体驱动器；空容器留在光标上（堆叠数量 > 1 时其余容器保留，空容器回到背包或掉落），不吞物品、不复制流体。无驱动器/已满时由服务端拒绝并在动作栏提示。
- 持流体容器悬停在仪表板 GUI 上时，在光标持物**左侧**出现铜色小提示窗，显示流体名称、容器内数量及左右键说明；随屏幕边缘夹紧。
- **已存流体直接显示在 QIO 原有的物品格列表末尾**，不再有额外的侧边面板或新窗口。每种已存流体占一个格子：显示该流体真实材质（按流体类型着色）及已存 mB 数量；放大数量时使用 Mekanism 相同的紧凑数字格式。悬停显示流体名与所属模组，例如水为 `水` / `Minecraft`。流体格为只读展示（不会从仪表板取出流体）；使用 QIO 输出端口可将流体输出到外部容器。

支持普通 QIO 仪表板与便携式 QIO 仪表板（共用 `GuiQIOItemViewer` / `QIOItemViewerContainer` 路径）。液体的存入、网络聚合、保存重载与输出由服务端权威处理。

### QIO 输入/输出端口、过滤器与 JEI / EMI

QIO 输入端口与输出端口的原生过滤器界面已集成流体过滤器：

- 点击原界面的“新过滤项”（`Create New Filter`）后，创建过滤项对话框的按钮顺序为：**物品 → 流体 → 标签 → 模组ID**。新增的“流体”按钮为原版按钮样式，位于“物品”和“标签”正中间；原版“物品/标签/模组ID”按钮功能保持不变。
- 点击“流体”会关闭选择框并打开一个 Mekanism 风格的**流体过滤器**窗口，在其中完成过滤器的添加、启停和删除。
- **从 JEI 或 EMI 拖入**：把 JEI 配方/书签或 EMI 配方树中的流体拖到窗口左上角的幽灵槽，出现绿色目标高亮，松手即添加流体过滤项。安装 JEI 时使用 `qio_fluid_drive:jei_fluid_filter` 插件；安装 EMI 时使用 `QIOFluidDriveEmiPlugin`（`@EmiEntrypoint`，对真实屏幕类 `GuiQIOImporter` / `GuiQIOExporter` 生效）。JEI 与 EMI 均为可选依赖。
- **手持含液体的容器**在流体窗口内：
  - **左键**幽灵槽：把容器物品本身标记为 Mekanism 原生物品过滤器，并关闭流体窗口；可在原生过滤器列表看到，沿用原生启停/删除/排序。
  - **右键**窗口任意位置：把容器中的流体标记为流体过滤项。
  - 持液体容器悬停在窗口内时，同样会在持物左侧出现铜色提示窗（提示对应过滤器操作）。
- 已添加的流体过滤项显示为流体真实图标 + 流体名称 + `ON/OFF` 启停 + `x` 删除；条目超过 5 项时滚轮翻页。
- 流体过滤项持久化在方块实体 sustained data 中，随世界保存/重载保留；不占用、不破坏 Mekanism 的物品/标签/模组ID 过滤器存储。
- **匹配规则（与 Mekanism 原版 QIO 一致，为允许列表模式）**：只要存在任意启用的流体过滤项，就只允许匹配的流体（精确匹配流体 + 数据组件）；没有启用的流体过滤项时，沿用原界面的“无过滤器时导入/导出”开关（输入端口默认开、输出端口默认关）。
- **实际传输**：输入/输出端口每 10 tick 执行一次本体物品传输，同时执行独立的流体传输。每个端口每次操作上限 4,000 mB；输入端先模拟目标能否接收再抽取，输出端先模拟目标可接收量、从 QIO 取出、注入目标，被拒收的余量会回滚写回 QIO。相邻流体能力读取方向与本体物品逻辑一致（端口朝向的反方向）。

## 安装

1. 安装 Minecraft 1.21.1 + NeoForge 21.1.219（或兼容的 21.1.x）。
2. 将 [Mekanism 10.7.19.85](https://github.com/mekanism/Mekanism/tree/v1.21.1-10.7.19.85) 与构建出的 `qio-fluid-drive-1.0.0.jar` 放入 `mods/`。
3. 可选：安装 JEI `19.22.1.316`（≥ 19.19.0.219）或 EMI `1.1.22+1.21.1`，用于从配方查看器拖入流体；不安装时其余功能正常。

发布 JAR 位于 `build/libs/qio-fluid-drive-1.0.0.jar`。它不包含 Mekanism、JEI 或 EMI；这些依赖需单独安装。

## 从源码构建

需要 JDK 21。项目自带 Gradle Wrapper 与 ModDevGradle 2.0.107。

```powershell
$env:JAVA_HOME = '<你的 JDK 21 安装目录>'
.\gradlew.bat clean build
```

开发依赖从 Modrinth Maven / BlameJared Maven 解析。若 EMI 下载缓慢，可将官方 `emi-1.1.22+1.21.1+neoforge.jar` 放入被 Git 忽略的 `libs/`，构建脚本会优先使用本地副本。

常用任务：

```powershell
.\gradlew.bat test                # 纯 JUnit 容量/升级顺序测试
.\gradlew.bat runGameTestServer   # 真实 Mekanism 方块实体集成测试（需 run-gametest/eula.txt）
.\gradlew.bat runServer           # 开发专用服务器
.\gradlew.bat runClient           # 开发客户端（同时加载 JEI + EMI 以验证兼容）
```

可选的开发辅助参数：`.\gradlew.bat runClient -PquickPlayWorld=<世界目录名>` 直接进入已有开发世界。

GameTest 覆盖：四级容量、驱动拆出/重插保留内容、物品栈组件编解码往返、超 `int` 的 `long` 容量、升级继承内容、真实 QIO 输入端口从 Mekanism 流体罐抽取、真实 QIO 输出端口按流体过滤项输出、禁用/错配过滤项拦截、过滤器 NBT 持久化、四个配方加载。结果摘要见 [docs/verification.md](docs/verification.md)。

## 目录结构

```text
src/main/java/dev/qiofluiddrive/
  QIOFluidDrive.java          模组入口/注册；MOD_ID 与 NAMESPACE 均为 qio_fluid_drive
  ModLang.java                使用 Mekanism ILangEntry 的双色工具提示/按钮语言键
  storage/                    四级定义、流体键、组件、FluidDriveItem（原版风格工具提示）
  registry/                   物品、数据组件、配方序列化器、创造标签
  upgrade/                    继承内容的自定义升级配方及序列化器
  qio/                        QIO频率流体聚合层、驱动句柄、快照、仪表板服务端/流体能力适配
  port/                       流体过滤器模型、端口路由、服务端校验与快照同步
  network/                    所有 NeoForge CustomPacketPayload/注册
  client/                     仪表板流体格工具提示辅助、过滤器模态窗、流体图标、模型缓存、JEI / EMI 插件
  mixin/                      QIO频率生命周期、阵列掩码/模型数据、过滤器 NBT/端口 tick 钩子
  mixin/client/               QIO 列表内联流体格绘制、创建过滤项对话框“流体”按钮、铜模型钩子
  gametest/                   集成测试（仅开发构建，发布 JAR 已排除）
src/main/resources/
  assets/qio_fluid_drive/     贴图、物品模型、铜制阵列模型、中英文语言
  data/qio_fluid_drive/       合成/升级配方、空 GameTest 结构模板
scripts/generate_assets.py    可重复的铜质贴图与模型生成脚本
docs/                         素材说明、预览图、验收摘要
```

## 已知边界与设计说明

- 流体驱动器是物品，不是新方块；它像本体 QIO 驱动器一样放进 QIO 驱动器阵列，由网络频率聚合。物品驱动器和流体驱动器可以混插；网络物品容量只统计本体驱动器，流体容量只统计流体驱动器。
- 网络流体容量是同一频率下所有流体驱动器的总容量/总种类数。驱动器内容直接写入驱动器的物品组件，因此拆下、换槽、回收、携带跨维度、升级都不会因全局缓存丢失内容；阵列方块实体保存时随槽位物品一起保存。
- 仪表板中的流体条目是原生物品格内的只读虚拟条目（显示图标、数量、提示），不支持从仪表板取出流体；请用带过滤器的 QIO 输出端口配合目标容器/流体罐出库。仪表板的模组/标签搜索与排序下拉仍只作用于物品条目，流体条目固定追加在列表末尾。
- 流体过滤器是独立于本体物品过滤器的允许列表；没有实现黑名单模式。原生界面上的“无过滤器导入/导出”切换同样控制流体：过滤项全部关闭时才回退到该开关。
- 所有进入/离开端口和仪表板存入的流体均保留 FluidStack 的组件补丁；匹配也按精确流体 + 组件。
- 使用新命名空间 `qio_fluid_drive` 后，旧测试世界中以 `qio-fluid-drive:` 保存的物品 ID 不再对应新注册项（仅开发测试存档受影响）。
- 自动化已验证编译、服务端加载、GameTest、客户端/EMI 插件与 Mixin 注入加载；具体屏幕像素位置、鼠标拖拽与中文工具提示的视觉效果建议按 [docs/verification.md](docs/verification.md) 的手工清单复核。

## 许可与署名

- 本附属模组的代码和新增资源以 **MIT License** 发布，见 [LICENSE](LICENSE)。
- Mekanism 同为 MIT 许可（Copyright (c) 2017–2025 Aidan C. Brady）。本模组的铜质贴图派生自 Mekanism `v1.21.1-10.7.19.85` 的 `textures/item/qio_drive_*.png` 与 `textures/block/qio_drive_array/side.png`，铜色调色板取样本机 Minecraft 1.21.1 原版 `copper_block.png` / `copper_ingot.png`。详见 [docs/assets.md](docs/assets.md)。
- 本项目与 Mekanism、JEI、EMI 官方无隶属或背书关系。

## 参考

- [Mekanism v1.21.1-10.7.19.85](https://github.com/mekanism/Mekanism/tree/v1.21.1-10.7.19.85)
