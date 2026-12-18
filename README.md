# QIO Fluid Drive

为通用机械（Mekanism）1.21.1 的 QIO 量子物品编排系统增加可存储流体的驱动器。源码以 **MIT** 协议开源。

对应上游版本：Mekanism `v1.21.1-10.7.19.85`；构建环境：Minecraft 1.21.1、NeoForge 21.1.219、Java 21。

![铜质 QIO 流体驱动器与本体 QIO 驱动器贴图对比](docs/preview/copper_drive_icons_comparison.png)

> 对比图：上排为 Mekanism 本体四级 QIO 驱动器，下排为对应的铜质 QIO 流体驱动器。

## 内容

### 四级 QIO 流体驱动器

| 物品 | English | 流体总容量（1 物品 = 1 桶） | 可存流体种类 |
|---|---|---:|---:|
| QIO 流体驱动器 | QIO Fluid Drive | 16,000,000 mB（16,000 桶） | 128 |
| 超密集 QIO 流体驱动器 | Hyper-Dense QIO Fluid Drive | 128,000,000 mB（128,000 桶） | 256 |
| 时间膨胀 QIO 流体驱动器 | Time-Dilating QIO Fluid Drive | 1,048,000,000 mB（1,048,000 桶） | 1,024 |
| 超质量 QIO 流体驱动器 | Supermassive QIO Fluid Drive | 16,000,000,000,000 mB（16,000,000,000 桶） | 8,192 |

容量和种类数逐级对应 Mekanism 的 `QIODriveTier`（16,000/128、128,000/256、1,048,000/1,024、16,000,000,000/8,192），并将物品数量按 `1 Bucket = 1,000 mB` 换算。与本体 QIO 驱动器一样，容量是全部种类共享的总量限制；流体按“流体本体 + DataComponent 数据”精确区分，数量以 `long` 保存，超过 32 位整数范围也不会截断。

**工具提示与本体 QIO 驱动器一致**：标题沿用本体等级色；下面两行使用 Mekanism 原生 `EnumColor.GRAY` 标签 + `EnumColor.INDIGO` 数值、Mekanism `TextUtils.format` 千分位和相同排版。中文显示为：

```text
流体：2,000/16,000,000 mB
类型：2/128
```

英文为 `Fluid: 2,000 / 16,000,000 mB` 与 `Types: 2 / 128`。数值为“已存/总容量”与“已用种类/种类上限”；按需求在灰色总容量部分后标注 `mB`，斜杠两侧保持原版排版。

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
- **左键已存流体图标**：若光标拿着桶或其他空/可填充容器，从该流体在 QIO 中的存量向容器注入（只抽取所点击的那种流体，保留组件），容器填好后回到光标；堆叠容器逐个处理。纯服务端权威校验与执行。
- **光标为空时左键已存流体图标**：若该流体有对应桶形式、QIO 流体存量 ≥ 1 桶，且 QIO **物品**存储中有空桶（`minecraft:bucket`），自动消耗 1 个空桶与 1,000 mB 该流体，并将装满的桶放到光标（水桶、熔岩桶或模组提供的桶形式）。无对应桶形式、空桶不足或流体不足 1 桶时拒绝并动作栏提示，绝不在失败时扣除任一方。
- 持流体容器悬停在仪表板 GUI 上时，在光标持物**左侧**出现**原生 Minecraft 样式的实心提示框**（不透明黑色背景、标准边框与原生 Tooltip 层级，不再与物品图标、数量或排序下拉文字重叠），显示流体名称、容器内数量及左右键说明；随屏幕边缘夹紧。
- **已存流体直接显示在 QIO 原有的物品格列表末尾**，不再有额外的侧边面板或新窗口。每种已存流体占一个格子：显示该流体真实材质（按流体类型着色）及存量。数量标签与物品计数采用同一基准位置与缩放：≥1 桶时以桶 `B` 显示（如 `2.5B`、`2500B`、`16kB`），不足 1 桶时以 `mB` 显示（如 `500mB`）。悬停显示流体名与所属模组，例如水为 `水` / `Minecraft`；当存量进入缩写区间（≥10,000 B）时，与 Mekanism 物品的“存储数量”一样在提示末尾追加精确桶数（灰标签 + 蓝数值），整桶带千分位、非整桶带小数，如 `存储数量： 12,305B` 或 `存储数量： 12,305.5B`。
- **搜索与排序兼容**：流体条目参与原 QIO 搜索框与排序（名称/数量/模组/注册名）。流体使用本地化名称构造原生查询探针，因此普通名称搜索与「通用拼音搜索（Just Enough Characters / JEC）」对原版 QIO 的 `QueryType.matches` 注入同样作用于流体条目；无匹配时隐藏。排序时物品与流体按同一原生比较器混排。

支持普通 QIO 仪表板与便携式 QIO 仪表板（共用 `GuiQIOItemViewer` / `QIOItemViewerContainer` 路径）。液体的存入、网络聚合、保存重载与输出由服务端权威处理。

### QIO 输入/输出端口、过滤器与 JEI / EMI

QIO 输入端口与输出端口的原生过滤器界面已集成流体过滤器：

- 点击原界面的“新过滤项”（`Create New Filter`）后，创建过滤项对话框的按钮顺序为：**物品 → 流体 → 标签 → 模组ID**。新增的“流体”按钮为原版按钮样式，位于“物品”和“标签”正中间；原版“物品/标签/模组ID”按钮功能保持不变。
- 点击“流体”会关闭选择框并打开与原生**物品过滤项窗口同款**的“新：流体过滤项”编辑窗：185×90 灰色 Mekanism 窗口、标题、深色状态屏、左侧幽灵槽、取消/保存按钮；编辑已有项时为“编辑：流体过滤项”，左按钮变为删除。
- **从 JEI 或 EMI 拖入**：把 JEI 配方/书签或 EMI 配方树中的流体拖到窗口幽灵槽，出现绿色目标高亮，松手即标记为草稿流体。安装 JEI 时使用 `qio_fluid_drive:jei_fluid_filter` 插件；安装 EMI 时使用 `QIOFluidDriveEmiPlugin`（`@EmiEntrypoint`，通用拖放处理器对 `GuiQIOImporter` / `GuiQIOExporter` 生效）。JEI 与 EMI 均为可选依赖。
- **手持含液体的容器**在流体编辑窗内：左键幽灵槽即可直接标记容器中所含的流体为草稿；右键在流体编辑窗中不绑定操作。点击“保存”后写入服务端并关闭；未选择流体就保存会显示红色错误状态。持容器悬停时，左侧原生提示框只显示流体名、含量及“左键：标记流体过滤”，不再显示右键提示。
- 已保存的流体过滤项会像物品过滤器一样出现在端口主过滤列表中（共享同一滚动条与三行展示位）：显示原生行背景、流体真实图标、名称与原生启用/禁用单选按钮。点击行可再次编辑/删除，点击右侧按钮可在启用/禁用间切换；数量超过可见行数时由原版滚动条滚动。
- 流体过滤项持久化在方块实体 sustained data 中，随世界保存/重载保留；不占用、不破坏 Mekanism 的物品/标签/模组ID 过滤器存储。客户端打开端口界面时会立即向服务端请求过滤器快照，并在此后每 20 tick 刷新（退出世界时清理本地缓存），因此重启游戏后服务端已保存的流体过滤项会重新显示在主列表与编辑窗口中。
- **匹配规则（与 Mekanism 原版 QIO 一致，为允许列表模式）**：只要存在任意启用的流体过滤项，就只允许匹配的流体（精确匹配流体 + 数据组件）；没有启用的流体过滤项时，沿用原界面的“无过滤器时导入/导出”开关（输入端口默认开、输出端口默认关）。
- **实际传输与速度升级**：输入/输出端口每 10 tick 执行一次本体物品传输，同时执行独立的流体传输。流体单次操作预算随 **速度升级（Speed Upgrade）** 按指数增长：`1 B × 2^(速度升级数)`，即 0–8 级依次为 **1、2、4、8、16、32、64、128、256 B**（1,000–256,000 mB）/次/10 tick，对应每秒 2–512 桶。输入端先模拟目标能否接收再抽取，输出端先模拟目标可接收量、从 QIO 取出、注入目标，被拒收的余量会回滚写回 QIO。相邻流体能力读取方向与本体物品逻辑一致（端口朝向的反方向）。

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

GameTest 覆盖：四级容量、驱动拆出/重插保留内容、物品栈组件编解码往返、超 `int` 的 `long` 容量、升级继承内容、真实 QIO 输入端口从 Mekanism 流体罐抽取、速度升级流体预算指数缩放（0 级 1,000 mB → 2 级 4,000 mB → 8 级 256,000 mB）、真实 QIO 输出端口按流体过滤项输出、禁用/错配过滤项拦截、过滤器 NBT 持久化、四个配方加载、单选流体抽取器向水桶注入且不抽取错误流体/不超额。结果摘要见 [docs/verification.md](docs/verification.md)。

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
- 仪表板中的流体条目参与名称搜索（含 JEC 拼音）与四种原生排序。左键支持向光标容器注液或（光标为空且 QIO 有空桶时）取出对应满桶；不支持通过其他快捷键整组取出，也不把流体直接放进玩家背包。复杂批量出库仍可用带过滤器的 QIO 输出端口。
- 流体过滤器是独立于本体物品过滤器的允许列表；没有实现黑名单模式。原生界面上的“无过滤器导入/导出”切换同样控制流体：过滤项全部关闭时才回退到该开关。
- 所有进入/离开端口和仪表板存入的流体均保留 FluidStack 的组件补丁；匹配也按精确流体 + 组件。
- 中文物品名称在 `QIO` 与前后文本之间保留空格，与 Mekanism 本体“超密集 QIO 驱动器”等译名格式一致。
- 使用新命名空间 `qio_fluid_drive` 后，旧测试世界中以 `qio-fluid-drive:` 保存的物品 ID 不再对应新注册项（仅开发测试存档受影响）。
- 自动化已验证编译、服务端加载、GameTest、客户端/EMI 插件与全部客户端 Mixin 目标类加载；具体屏幕像素位置、鼠标拖拽与中文工具提示的视觉效果建议按 [docs/verification.md](docs/verification.md) 的手工清单复核。

## 许可与署名

- 本附属模组的代码和新增资源以 **MIT License** 发布，见 [LICENSE](LICENSE)。
- Mekanism 同为 MIT 许可（Copyright (c) 2017–2025 Aidan C. Brady）。本模组的铜质贴图派生自 Mekanism `v1.21.1-10.7.19.85` 的 `textures/item/qio_drive_*.png` 与 `textures/block/qio_drive_array/side.png`，铜色调色板取样本机 Minecraft 1.21.1 原版 `copper_block.png` / `copper_ingot.png`。详见 [docs/assets.md](docs/assets.md)。
- 本项目与 Mekanism、JEI、EMI 官方无隶属或背书关系。

## 参考

- [Mekanism v1.21.1-10.7.19.85](https://github.com/mekanism/Mekanism/tree/v1.21.1-10.7.19.85)
