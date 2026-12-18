# 验证记录

环境：Java 21.0.12.1，Mekanism `10.7.19.85`，NeoForge 21.1.219，JEI 19.22.1.316，EMI `1.1.22+1.21.1+neoforge`，Gradle 9.5.1，ModDevGradle 2.0.107。

元数据：`modId="qio_fluid_drive"`、`namespace="qio_fluid_drive"`、`authors="LogicWheat"`、`version="1.0.0"`、MIT。

## 自动验证

| 验证 | 方式 | 结果 |
|---|---|---|
| 清洁编译、JUnit、打包 | `gradlew clean build` | **BUILD SUCCESSFUL**；3 个 JUnit 测试通过；发布 JAR 位于 `build/libs/qio-fluid-drive-1.0.0.jar` |
| 真实方块实体集成测试 | `gradlew runGameTestServer` | **All 5 required tests passed** |
| 开发客户端 + JEI + EMI | `gradlew runClient`（同时加载 JEI/EMI，临时类加载预热所有 Mixin 目标后删除临时类） | 所有目标类 `GuiSlotScroll`、`GuiScrollBar`、`QIOItemViewerContainer`、`GuiQIOFilerSelect`、`GuiQIOImporter`、`GuiQIOExporter`、`GuiQIODashboard`、`GuiPortableQIODashboard` 成功加载，Mixin 应用无异常；EMI 日志确认初始化本模组插件；资源包 `mod/qio_fluid_drive` 加载 |
| 发布 JAR 检查 | `zipfile` + JSON 解析 | 包含 `qio_fluid_drive` 命名空间资源、JEI/EMI 插件、`FluidQuantityFormat`、`SingleStoredFluidHandler`、`TakeFluidPayload`、`FluidFilterRowElement`；不含 GameTest 类或结构模板；JSON 全部合法 |

GameTest 用例：

1. `storageLifecycleAndSerialization`：基础驱动器容量 16,000,000 mB / 128 类；水/岩浆插入、模拟/执行抽取、物品栈 NBT 往返、拆出后网络容量归零而驱动器保留内容、重插恢复。
2. `longAmountsAndLosslessUpgrade`：超质量驱动器 16,000,000,000,000 mB / 8,192 类；50 亿与 30 亿 mB 的长整型插入/抽取；基础驱动器升级超密集后保留 15,500,000 mB、2 类及各自准确数量。
3. `qioPortFluidRoutingAndFilters`：真实 QIO 输入端口抽空来源水罐；端口流体预算按 `1 B × 2^速度升级数` 指数缩放，实测 0 级 1,000 mB、2 级 4,000 mB、8 级 256,000 mB；输出端在无过滤器/错配岩浆过滤器时不输出水；启用水过滤器后实际输出，QIO 减量一致；2 个过滤器及启停状态的 sustained NBT 往返。
4. `recipesAreRegistered`：四个 `qio_fluid_drive` 配方加载且序列化器正确。
5. `storedFluidFillsHeldContainer`：`SingleStoredFluidHandler` 不抽取错误流体；向原版空桶注入恰好 1 桶水并消耗 1,000 mB；亚桶余量只按实际存量抽取。覆盖“左键流体图标向手持容器注液”的核心流体逻辑。

## 本轮修复与实现要点

- **原生样式流体过滤界面**：上一版自绘管理窗口在 `GuiWindow.renderForeground` 中误用了绝对屏幕坐标，导致内容绘制到窗口外并出现空白大灰窗。重写为直接复用 Mekanism 原生 `GuiWindow + GuiInnerScreen + GuiSlot + TranslationButton + RadioButton` 的编辑窗，布局为“新/编辑：流体过滤项”、深色状态屏、左侧幽灵槽、删除/取消与保存按钮，和物品过滤窗口一致。
- **流体过滤条目进入原生列表**：保存后的流体过滤器与物品/标签/模组ID 过滤器共用三行展示位与同一原生滚动条；行背景/启用按钮复用原生素材与组件，支持点击编辑、删除、启停。
- **手持容器直接标记流体**：编辑窗内左键幽灵槽或右键窗口即可把容器内流体设为草稿；JEI/EMI 松手即设为草稿；按保存才写入服务端。
- **QIO 列表流体交互**：流体格左键发送 `TakeFluidPayload`；服务端在容器存在时调用 `FluidUtil.tryFillContainer` 注入所点流体；光标为空时检查 QIO 内是否有空桶、该流体是否至少 1 桶及是否有对应桶形式，成功后原子扣除 1 个空桶 + 1,000 mB 并给出满桶。
- **计数位置与单位**：按 Mekanism `renderSlotText` 的相同锚点（右对齐 16px 区域、底边同样 `yAdd` 缩放补偿）绘制；桶值 ≥1B 显示 `B`（如 `2.5B`），不足 1B 显示 `mB`（如 `500mB`）。
- **搜索与拼音**：流体条目参与 `updateSearch` 等价的名称过滤，并与物品一起使用当前原生排序比较器。过滤时构造以流体本地化名为 `CUSTOM_NAME` 的 ItemStack 调用原生 `ISearchQuery.test`，因此通用拼音搜索（JEC）对 `QueryType.matches` 的插桩会同样匹配流体名称。
- **驱动器提示**：`Fluid: stored/capacity mB`、`Types: used/max`，保持 Mekanism 原生灰标签/蓝数值。
- **左侧提示框**：改用 Minecraft 原生 `GuiGraphics.renderTooltip` 绘制不透明黑色提示框，不再与 QIO 格内物品、数量或原生排序提示互相透叠。
- **过滤窗口提示修正**：流体过滤窗口只绑定左键幽灵槽标记流体，右键不执行操作；左侧提示框仅保留“左键：标记流体过滤”，不再显示右键提示。
- **大额流体精确提示**：当存量达到缩写区间（≥10,000 B）时，流体提示末尾追加原生灰标签/蓝数值的“存储数量”行，精确桶数带千分位；非整桶以最多三位小数显示（如 `12,305.5B`）。
- **中文名称间距**：四种驱动器的 `zh_cn.json` 名称统一为 `QIO 流体驱动器`、`超密集 QIO 流体驱动器`、`时间膨胀 QIO 流体驱动器`、`超质量 QIO 流体驱动器`，与 Mekanism 原版中文译名空格风格一致。
- **速度升级流体吞吐**：QIO 端口流体单次操作预算直接读取 Mekanism 端口的 Speed Upgrade 数量并按 `1 B × 2^等级` 指数缩放：0–8 级为 1、2、4、8、16、32、64、128、256 B 每 10 tick（1,000–256,000 mB）；GameTest 验证 0 级 1,000 mB、2 级 4,000 mB、8 级 256,000 mB。
- **重启后流体过滤项消失修复**：服务端 NBT 持久化正常（GameTest 已验证）；根因是重做原生化界面时移除了客户端请求过滤快照的入口，新客户端连接后 `ClientPortFilters` 缓存为空且从不向服务端请求，行元素因此不显示。现在 `GuiQIOFilterHandler` 初始化时立即请求快照，客户端 tick 在端口界面打开期间每 20 tick 刷新，退出世界时清空缓存；服务端仍然权威校验并回发 `FluidFiltersSyncPayload`。

## 手工复核建议

客户端像素级/鼠标交互在无头环境无法完整模拟，建议用最新 JAR 检查：

1. QIO Instrument：新过滤项 → 流体 → 窗口是否与物品过滤窗一致；拖 JEI/EMI 流体或手持水桶点击槽位后保存；主列表出现流体行，启停/编辑/删除/滚动正常。
2. 仪表板：流体计数是否靠右下、带 `B/mB`；拿空桶左键水图标得到水桶；空手且 QIO 有空桶时左键水/熔岩得到对应满桶；持容器时提示框是否为不透底的 Minecraft 风格。
3. 驱动器提示：容量后是否显示 `mB`，来源是否为 `QIO Fluid Drive`。
4. 搜索：输入中文/拼音（与 JEC 同装时）、名称片段、无匹配文本，确认流体随物品过滤并按当前排序规则混排。
