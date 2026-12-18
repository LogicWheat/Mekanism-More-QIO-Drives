# QIO Drives

面向 Mekanism 1.21.1 的 QIO 流体 / 化学品存储附属，Loader ID `qio_drives`，资源与注册命名空间 `qio_drives`，显示名称 **QIO Drives**，版本 `1.0.0`，MIT。

> **命名空间迁移**：本版本把 Loader ID、物品/方块/配方/数据包命名空间和语言键统一从旧的 `qio_fluid_drive` 改为 `qio_drives`（显示名称改为 `QIO Drives`）。旧的 `qio_fluid_drive:*` 物品、方块、驱动内容和网络配置不会自动映射；新版本请使用 `qio_drives:*` 物品。原流体驱动注册名仍为 `qio_drives:qio_fluid_drive`、`qio_drives:hyper_dense_qio_fluid_drive` 等。

## 环境

- Minecraft 1.21.1、NeoForge 21.1.219、Java 21
- Mekanism 10.7.19.85（必需）
- JEI 19.x / EMI 1.1.x（可选，仅用于把配方查看器中的流体或化学品拖入过滤器编辑窗）

## 驱动器

八种物品都实现 Mekanism 的 `IQIODriveItem`，可直接插入原生 QIO Drive Array 的驱动槽。容量和类型上限与对应原生 QIO 物品驱动一致，但一个“物品容量”换算为 1,000 mB（1 桶）的流体或化学品。

| 等级 | 流体驱动器（铜色外壳） | 化学品驱动器（锇色外壳） | 容量 mB（桶） | 类型上限 |
|---|---|---|---|---:|
| 基础 | `QIO 流体驱动器` | `QIO 化学品驱动器` | 16,000,000（16,000 B） | 128 |
| 超密集 | `超密集 QIO 流体驱动器` | `超密集 QIO 化学品驱动器` | 128,000,000（128,000 B） | 256 |
| 时间膨胀 | `时间膨胀 QIO 流体驱动器` | `时间膨胀 QIO 化学品驱动器` | 1,048,000,000（1,048,000 B） | 1,024 |
| 超质量 | `超质量 QIO 流体驱动器` | `超质量 QIO 化学品驱动器` | 16,000,000,000,000（16,000,000,000 B） | 8,192 |

- 存储量使用精确 `long` mB，超过 `int` 的巨量条目不会溢出或截断；同一化学品的数量合并，超出容量/类型上限的写入被拒绝。
- 驱动器内容采用 **Mekanism 原生 QIO 式 UUID 索引**，保存在物品的紧凑 DataComponent 中：`qio_drives:fluid_drive_index` / `qio_drives:chemical_drive_index` 复用 Mekanism `DriveContents` 的 `UUID → long mB` 格式（持久化每类型 24 字节原始 long[] 三元组；网络 UUID+VarLong）。流体类型/组件或化学品 Holder 只在首次出现时登记到 Mekanism `QIOGlobalItemLookup` 全局类型缓存（以带 `qio_drives:fluid_type_key` / `chemical_type_key` 的合成纸张载体表示），驱动器本体不重复保存冗长类型数据。拆出驱动器、替换方块、升级台配方或重新插入均不会丢内容；升级配方 `qio_drives:fluid_drive_upgrade` / `qio_drives:chemical_drive_upgrade` 会完整复制 UUID 索引组件。旧 1.0.0 直接条目组件 `qio_drives:fluid_contents` / `chemical_contents` 仍可解码用于客户端显示，并在服务端线程首次访问时自动迁移为新 UUID 索引。
- 方块提示为 Mekanism 原生灰标签/蓝数值：`流体：已存/总容量 mB`、`化学品：已存/总容量 mB`、`类型：已用/上限`；末行来源解析为 `QIO Drives`。
- **流体外观**：保留 Mekanism 原驱动的轮廓、高光/阴影、等级 LED 与金色触点，外壳像素按原版铜色带重新着色。
- **化学品外观**：同样的像素保留策略，外壳改按 Mekanism **锇锭**的蓝灰/青白高光色带重新着色；物品、阵列方块模型、侧面与 LED 状态均有独立锇色版本。
- QIO Drive Array 混合存放原生/流体/化学品驱动时，分别按实际流体或化学品存量计算 LED 状态；网络更换频率或拆出时自动回收对应容量与条目。

## QIO 仪表板（GUI）

流体与化学品条目都直接混排在原生 QIO 物品格末尾，并参与原生名称/数量/模组/注册名排序与搜索（含 Just Enough Characters 的通用拼音搜索——通过把本地化名称交给原生 `QueryType.matches` 实现）。

- 数量标签与物品计数使用同一原生锚点/缩放：不足 1,000 mB 显示 `mB`，≥1 桶显示 `B`（整桶如 `2500B`，小数如 `2.5B`，大数缩写如 `12.3kB`）。
- 大额条目（≥10,000 B）悬停时在名称/模组来源后追加原生“存储数量”行，以桶为单位显示精确量：整桶带千分位，非整桶带最多三位小数（例如 `存储数量： 12,305B`、`存储数量： 12,305.5B`）。
- **流体左键**：光标持任意流体容器时，从所点击流体的 QIO 存量向该容器注液，只抽取所点击的流体并保留组件；光标为空且该流体有桶形式、存量 ≥1 桶、QIO 物品存储有空桶时，扣除 1 空桶 + 1,000 mB，把对应满桶放到光标（水桶/熔岩桶/模组桶）。失败时不扣除任何内容。
- **流体右键**：光标持含流体的容器时，把容器中流体倒入 QIO 流体驱动器，空容器保留；容量不足或没有流体驱动器时服务端拒绝。
- **化学品左键**：光标为空或拿着非化学品容器时，点击化学品图标**不执行任何操作**（不会像流体那样凭空给桶）；只有光标持有滴管、化学品储罐或其他带 Mekanism 化学品能力的容器时才从 QIO 盛出所点击的化学品。使用化学品对应真实储罐的 `MANUAL` 权限，滴管不会被内部 250 mB/次限制，基础储罐不会被 1,000 mB/次限制。
- **化学品右键**：光标持含化学品的滴管/储罐时，可将化学品倒入 QIO 化学品驱动器；空容器保留。创造储罐/放射性化学品按 Mekanism 实际可接收量处理，只扣除成功进入容器的部分。
- 手持含流体/化学品的容器悬停仪表板时，在持物左侧显示**原生 Tooltip 风格的不透明提示框**（黑色背景、边框、正确层级，不叠穿物品/数量/排序下拉），分别显示容器内物质、数量与正确手势提示。
- 服务端权威校验打开的原生 QIO 菜单、频率、访问权限与物品/流体/化学品网络状态；仪表板每次打开后每 5 tick 请求增量状态。
- 通过 QIO GUI 存入、盛出流体/化学品或取桶时静默执行，不在物品栏上方显示 action-bar 标题文本；库存、光标物品与状态同步不受影响。

## QIO 输入 / 输出端口

端口在每 10 tick 的原生物品传输之后执行独立流体与化学品传输，读取相邻方块对应朝向的能力。

### 速度升级与吞吐

流体与化学品共用同一份指数级端口预算：

```text
每 10 tick 吞吐预算 = 1 B × 2^(Speed Upgrade 数量)
```

| Speed Upgrade | 每 10 tick | 每秒约合 |
|---:|---:|---:|
| 0 | 1 B（1,000 mB） | 2 B |
| 1 | 2 B | 4 B |
| 2 | 4 B | 8 B |
| 3 | 8 B | 16 B |
| 4 | 16 B | 32 B |
| 5 | 32 B | 64 B |
| 6 | 64 B | 128 B |
| 7 | 128 B | 256 B |
| 8 | 256 B（256,000 mB） | 512 B |

流体/化学品各自拥有独立预算；混合物按网络快照顺序处理，超过预算的部分留到下一次操作。导入先模拟目标可抽取量并模拟 QIO 能否接收，再执行；导出先模拟目标能接收多少，从 QIO 扣除后注入，被拒收的余量回滚到 QIO。化学品导出使用目标真实化学品能力，保留放射性等验证规则。

### 过滤器

- QIO 输入/输出端口主过滤列表兼容原生物品/标签/模组ID 过滤器，并新增流体与化学品过滤器。主列表中三种来源共用原生三行可见位与同一个原生滚动条。
- 点击原版“新过滤项”弹出选择列表：`物品 / 流体 / 化学品 / 标签 / 模组ID`。
- 点击“流体”或“化学品”打开与 Mekanism 物品过滤编辑窗同源的原生风格窗口：185×90 灰色窗口、标题 `新：流体过滤项` / `新：化学品过滤项`、深色状态屏、左侧幽灵槽、取消/删除与保存按钮；编辑已有条目时标题为“编辑：…”。
- 手持含对应物质的容器，**左键幽灵槽**直接设为草稿；右键在过滤编辑窗中不绑定操作。灰色提示框只显示对应左键说明。
- 安装 JEI 或 EMI 时，可把配方查看器里的流体（JEI `FluidStack` / EMI `FluidEmiStack`）或化学品（JEI `ChemicalStack` / EMI `ChemicalEmiStack`）拖到幽灵槽，出现绿色目标高亮，松手设为草稿；按“保存”才写入服务端。
- 未选物质点击保存显示红色错误状态。保存后的条目以原生行背景 + 真实图标/材质 + 名称 + 单选启用按钮显示：点击行编辑/删除，点击右侧单选切换启停，超过三行原生滚轮翻页。
- 过滤逻辑为 inclusion-only，与原生“无过滤器时导入/导出”开关独立：有任意已启用流体过滤则只处理匹配流体，化学品同理；全部禁用/无条目时沿用端口对应开关。
- 过滤器和完整物质数量（`long mB`）同时支持两条 Mekanism 原生保存路径：**世界存档**走方块实体 sustained NBT（`QIOFluidDriveFluidFilters` / `QIODrivesChemicalFilters`）；**中键选取方块/复制端口物品**走 Mekanism `TileEntityMekanism` 的隐式物品组件机制（`collectImplicitComponents` / `applyImplicitComponents`，与原生 `FILTER_AWARE` 同路径），保存在 `qio_drives:fluid_filters` 与 `qio_drives:chemical_filters` 组件中并随物品 NBT/网络同步/放置恢复，原生物品/标签/模组 ID 过滤器及其启用状态不受影响。客户端打开端口界面立即请求快照、每 20 tick 刷新一次并退出世界清理缓存，重启存档后自动重新显示。

## 合成

- 基础流体驱动器：铜锭（`c:ingots/copper`）环绕终极控制电路与 `mekanism:basic_fluid_tank`。
- 基础化学品驱动器：锇锭（`c:ingots/osmium`）环绕终极控制电路与 `mekanism:basic_chemical_tank`。
- 各等级升级沿用对应流体驱动器配方：超密集用传送核心 + 钚 pellet；时间膨胀用钋 pellet + 钚 pellet；超质量用反物质 pellet + 钋 pellet，并把前一等级驱动器放在中间位置；化学品线使用 `qio_drives:chemical_drive_upgrade` 序列化器，保留完整化学品内容。

## 构建与测试

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21.0.12.1'
.\gradlew.bat clean build
.\gradlew.bat runGameTestServer   # 需 run-gametest/eula.txt
.\gradlew.bat runClient           # 开发客户端，需已准备 run 目录
```

产物为 `build/libs/qio-drives-1.0.0.jar`。项目本地 `libs/emi-1.1.22+1.21.1+neoforge.jar` 优先作为可选 EMI 编译依赖，不存在时使用 Modrinth Maven。详见 [docs/verification.md](docs/verification.md) 与 [docs/assets.md](docs/assets.md)。

## 源码结构

```text
src/main/java/dev/qiofluiddrive/
  storage/    流体/化学品驱动器、等级、物品组件数据
  qio/        QIO 频率容量聚合、仪表板服务端动作、网络快照
  port/       输入/输出端口路由与过滤器服务端逻辑
  client/     仪表板条目/图标/提示、原生风格过滤窗口、JEI/EMI 桥
  mixin/      Mekanism QIO、端口、驱动阵列与客户端界面适配
  registry/   物品、数据组件、配方序列化器、创造标签
  gametest/   仅开发构建包含的真实方块实体集成测试
src/main/resources/
  assets/qio_drives/   模型、中文/英文语言、铜/锇贴图
  data/qio_drives/     流体/化学品共 8 个合成与升级配方、GameTest 结构
scripts/generate_assets.py  铜与锇驱动器/阵列贴图与模型生成脚本
```

## 已知边界

- 仪表板中虚拟条目支持左键指定手势与右键存入；不支持 Shift 批量取出、直接把流体/化学品塞入背包或把化学品凭空变为桶。批量出入请用带过滤器的 QIO 端口。
- 普通物品/标签/模组ID 过滤仍由 Mekanism 原生逻辑处理，与流体/化学品过滤相互独立；虚拟条目数量搜索按桶/毫桶单位含义显示，但搜索排序作用于本地化显示名。
- 客户端像素级视觉和真实按键手势在无头环境无法完整替代；请按验证文档手工复核。
