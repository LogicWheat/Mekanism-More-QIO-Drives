# 验证记录

环境：Windows，Java 21.0.12.1，Mekanism `10.7.19.85`（mods.toml 版本行 `10.7.19`），NeoForge 21.1.219，JEI 19.22.1.316，EMI `1.1.22+1.21.1+neoforge`，Gradle 9.5.1，ModDevGradle 2.0.107。

最终元数据：`modId="qio_fluid_drive"`、`namespace="qio_fluid_drive"`、`authors="LogicWheat"`、`version="1.0.0"`、MIT。

## 自动验证

| 验证 | 命令/方式 | 结果 |
|---|---|---|
| 清洁编译、JUnit、打包 | `gradlew clean build` | 通过；3 个 JUnit 测试通过（四级容量/类型数、升级顺序、注册名）；发布 JAR 为 126,842 字节，位于 `build/libs/qio-fluid-drive-1.0.0.jar` |
| 真实方块实体集成测试 | `gradlew test runGameTestServer` | **All 4 required tests passed** |
| 开发客户端 + JEI + EMI 实际启动 | `gradlew runClient -PquickPlayWorld=新的世界` | 同时加载 JEI 与 EMI；`mod/qio_fluid_drive` 资源包加载；EMI 日志显示 `Initializing plugin from qio_fluid_drive`、`Reloaded plugin from qio_fluid_drive`；无本模组 Mixin 注入错误或崩溃 |
| 客户端 Mixin 目标预热 | 临时类加载 `GuiSlotScroll`、`QIOItemViewerContainer`、`GuiQIOFilerSelect`、`GuiQIOImporter`、`GuiQIOExporter`（验证后已删除临时类） | 所有目标类成功加载、Mixin 应用成功，客户端进入标题界面 |
| 发布 JAR 静态检查 | Python `zipfile` + JSON 解析 | 115 个条目；包含 `qio_fluid_drive` 命名空间的贴图、模型、中英文语言与 `qio_fluid_drive` 配方；包含 JEI 与 EMI 插件类、`GuiFluidFilterWindow`；不含 GameTest 类或开发结构模板 |

GameTest 用例（`dev/qiofluiddrive/gametest/QIOFluidDriveGameTests`，发布 JAR 已排除）：

1. **`storageLifecycleAndSerialization`**：真实 `TileEntityQIODriveArray` + 真实 `QIOFrequency`；基础流体驱动器容量 16,000,000 mB / 128 类；插水 1,000、岩浆 500；模拟抽取不改变状态；物品栈 NBT 编解码往返保留 900 mB；拆出后网络容量归零而驱动器自身保留 900 mB；重新插入后全部恢复。
2. **`longAmountsAndLosslessUpgrade`**：超质量驱动器容量 16,000,000,000,000 mB / 8,192 类；水 **5,000,000,000 mB** 与岩浆 **3,000,000,000 mB** 的 `long` 插入/抽取精确无截断；升级配方的 `assemble()` 对含 10,000,000 mB 水 + 5,500,000 mB 岩浆的基础驱动器输出超密集驱动器，并保留 15,500,000 mB、2 类及各自精确数量。
3. **`qioPortFluidRoutingAndFilters`**：真实 QIO 输入/输出端口 + 基础流体罐（1,000 mB）。输入端抽空水罐入 QIO；输出端无过滤器且原生开关关闭时不输出；错配岩浆过滤器不导出水；启用水过滤器（岩浆禁用）后水注入目标罐 ≥1,000 mB、QIO 水等量减少；期间通过真实 sustained data 验证 2 个过滤器及 enabled 状态持久化。
4. **`recipesAreRegistered`**：服务器 `RecipeManager` 中四个 `qio_fluid_drive` 配方均存在且类型为 crafting，三个升级配方使用 `qio_fluid_drive:fluid_drive_upgrade` 序列化器。

## 本轮已修复的集成问题

- 初版创建过滤项对话框的 Mixin 在 `super()` 前访问实例，被 Mixin 拒绝（`@ModifyVariable handler before super() invocation must be static`）。改为在具体 `GuiQIOFilerSelect` 构造函数的 `super(..., 3)` 常量上使用静态 `@ModifyConstant` 后，客户端成功加载。
- 命名空间整体迁移后，旧开发世界里已保存的 `qio-fluid-drive:` 物品会提示未知注册项，这是预期的不兼容；新建/重新获取的物品使用 `qio_fluid_drive:`。

## 手工目测清单

自动化环境无法代替真实鼠标拖拽与像素级目检，发布后请在客户端确认：

1. 四级驱动器工具提示两行为原生灰标签 + 蓝数值、斜杠两侧无多余空格、无 `mB` 后缀；最后一行模组来源显示为 **QIO Fluid Drive**。
2. 向 QIO 存入水/岩浆后，**原生物品格内**出现对应流体材质与数量，没有额外侧栏；悬停水条目显示 水 / Minecraft 样式提示；右键水桶仍存入流体，左键仍存入水桶物品。
3. QIO 输入/输出端口“新过滤项”对话框中，四个按钮顺序为 物品 / 流体 / 标签 / 模组ID，且大小、间距、窗口高度正常。
4. 点击流体打开过滤窗口；从 JEI 与 EMI 分别拖流体到左上槽均出现高亮并可添加；左键/右键流体容器、ON/OFF、删除、滚动、重开界面持久化均正常。
