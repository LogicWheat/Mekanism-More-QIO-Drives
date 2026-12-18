# 验证记录

> **modId 说明**：曾按中间要求尝试字面 `modId="qio-fluid-drive"`，实测被 NeoForge 21.1.219 / FancyModLoader 4.0.42 以 `Invalid modId` 拒绝。已按最终要求改回可加载的 `modId="qio_fluid_drive"`，继续保留 `namespace="qio-fluid-drive"`，作者为 `LogicWheat`，版本 `1.0.0`。

环境：Windows，Java 21.0.12.1，Mekanism `10.7.19.85`（mods.toml 版本行 `10.7.19`），NeoForge 21.1.219，JEI 19.22.1.316，Gradle 9.5.1，ModDevGradle 2.0.107。

## 已实际执行的自动验证

| 验证 | 命令/方式 | 结果 |
|---|---|---|
| 清洁编译、JUnit、打包 | `gradlew clean build` | **BUILD SUCCESSFUL**；3 个 JUnit 测试通过（四级容量/类型数、升级顺序、注册名）；发布 JAR 生成于 `build/libs/qio-fluid-drive-1.0.0.jar` |
| 专用服务器加载 | `gradlew runServer`（开发专用服务器） | 最终版本以 `modId="qio_fluid_drive"` 可加载，服务器输出 `Done`；曾尝试的字面 `qio-fluid-drive` 会被加载器以 `Invalid modId` 拒绝 |
| 真实方块实体集成测试 | `gradlew runGameTestServer` | **All 4 required tests passed** |
| 客户端启动/资源/客户端 Mixin | `gradlew runClient -PquickPlayWorld=新的世界`（加载已有开发世界） | 资源包 `mod/qio_fluid_drive` 加载、JEI 启动、进入世界完成；修复后无 `ERROR/Exception/CancellationException` |
| JAR 静态内容检查 | Python `zipfile` + JSON 解析 + Pillow | 最终 JAR 含 `icon.png`、MIT、`modId="qio_fluid_drive"`、`namespace="qio-fluid-drive"`、`authors="LogicWheat"`、`version="1.0.0"`；不含 GameTest 类或开发结构模板；所有 JSON 可解析；5 张模组 PNG 均 16×16 RGBA |

GameTest 用例（`dev/qiofluiddrive/gametest/QIOFluidDriveGameTests`，发布 JAR 已排除）：

1. **`storageLifecycleAndSerialization`**：真实 `TileEntityQIODriveArray` + 真实 `QIOFrequency`；放入基础流体驱动器 → 容量 16,000,000 mB / 128 类；插入水 1,000、岩浆 500；模拟抽取不改变状态；执行抽取水 600；物品栈 NBT 编解码往返保留 900 mB 与流体键；拆出驱动器后网络容量归零而驱动器自身保留 900 mB；重新插入后水 400、岩浆 500、容量 16,000,000 全部恢复。
2. **`longAmountsAndLosslessUpgrade`**：超质量流体驱动器 16,000,000,000,000 mB / 8,192 类；插入水 **5,000,000,000 mB**、岩浆 **3,000,000,000 mB**（均超 32 位 `int`），模拟/执行抽取 **2,500,000,000 mB** 均精确无截断；对含 10,000,000 mB 水 + 5,500,000 mB 岩浆的基础驱动器调用升级配方的 `assemble()`，超密集输出保留 15,500,000 mB、2 类及各自精确数量。
3. **`qioPortFluidRoutingAndFilters`**：真实 `TileEntityQIOImporter`、`TileEntityQIOExporter`、`TileEntityFluidTank`（基础罐 1,000 mB）。输入端将水罐全部抽入 QIO（1,000 mB）；输出端无启用过滤器且原生“无过滤器导出”关闭时不输出；仅启用岩浆过滤器时水仍不输出；启用水过滤器（岩浆项禁用）后水实际注入目标罐 ≥1,000 mB，QIO 中水等量减少、岩浆保持 0；期间调用真实 `writeSustainedData/readSustainedData`，2 个过滤器及 enabled 状态完整恢复。
4. **`recipesAreRegistered`**：通过服务器 `RecipeManager` 确认 `qio-fluid-drive:qio_fluid_drive`、`hyper_dense_qio_fluid_drive`、`time_dilating_qio_fluid_drive`、`supermassive_qio_fluid_drive` 四个配方均加载，均为 `crafting` 类型，升级三配方使用我们的 `fluid_drive_upgrade` 序列化器。

## 已修复的实测缺陷

开发客户端首次手动放置 QIO 驱动器阵列时崩溃，崩溃报告定位为 `CancellationException: The call getModelData is not cancellable`：`TileEntityQIODriveArrayMixin.getModelData` 在 RETURN 修改返回值但缺少 `cancellable = true`。已在 Mixin 中补上取消标记；随后通过 quick-play 重新加载已有测试世界并保持运行，客户端日志无异常、无新崩溃报告。客户端启动还验证了 `ExtensionBakedModelMixin` 注入到客户端模型类不报错。

## 自动验证未覆盖的 UI 手测清单

无头/自动环境无法移动真实鼠标与读回游戏画面，以下项目需要在本机带桌面会话的客户端中目视/手测：

1. 创造物品栏搜索四种名称并确认物品图标为铜色且 LED 保持原等级色（可先查看 `docs/preview/copper_drive_icons_comparison.png`）。
2. 放置 QIO 驱动器阵列 → 分别插入四种流体驱动器与普通 QIO 驱动器混插，旋转朝向后确认铜制外壳模型、LED 颜色和槽位位置正确且不与灰模型重叠。
3. 建造 QIO 网络与仪表板，空手打开面板观察右侧 `QIO Fluid Storage` 列表；手持水桶悬停确认铜色提示窗位于持物左侧且不越出屏幕；左键确认水桶作为物品进入 QIO 原生物品列表；右键确认水装入流体驱动器、空桶回到光标/背包，水不再从 QIO 物品列表扣除。
4. 打开 QIO 输入/输出端口，确认右侧 `QIO Fluid Filters` 面板不与原 GUI 重叠；持水桶左键幽灵槽确认加入原生物品过滤列表，右键面板确认添加水过滤项；从 JEI 拖水/岩浆到幽灵槽确认出现高亮并加入；点击 ON/OFF、x、滚轮翻页；重开界面/重载世界确认持久化；用装满/空罐确认实际抽取/输出方向与过滤匹配。
5. 在中文/英文语言切换下确认文本无缺失键、溢出或截断。

建议在最终发布前按清单完成一次桌面冒烟测试；若某处布局需微调，坐标与绘制常量集中在 `ClientFluidRendering`、`ClientPortFilterUi`。
