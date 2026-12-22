# 验证记录

环境：Java 21.0.12.1，Mekanism `10.7.19.85`，NeoForge 21.1.219，JEI 19.22.1.316，EMI `1.1.22+1.21.1+neoforge`，Gradle 9.5.1，ModDevGradle 2.0.107。

## 发布身份

| 项目 | 值 |
|---|---|
| Loader modId | `qio_drives` |
| 资源 / 数据包 / 语言键 / payload 命名空间 | `qio_drives` |
| 显示名称 / 工具提示来源名称 | `QIO Drives` |
| 版本 / 许可 | `1.1.1` / MIT |
| 作者 | LogicWheat |
| 产物 | `build/libs/qio-drives-1.1.1.jar`，264,436 字节、212 个条目 |

旧的 `qio_fluid_drive` Loader ID、资源目录、模型引用、配方 ID、语言键和 mixin 配置引用均已迁移为 `qio_drives`。物品注册 ID 统一为“驱动器类型 + 等级后缀”：基础级保持 `qio_fluid_drive`、`qio_chemical_drive`、`qio_radioactive_drive`；非基础级为 `qio_fluid_drive_hyper_dense` / `_time_dilating` / `_supermassive`、`qio_chemical_drive_hyper_dense` / `_time_dilating` / `_supermassive`、`qio_radioactive_drive_hyper_dense` / `_time_dilating` / `_supermassive`，贴图/模型/配方文件名同步重命名。不再存在任何 `<tier>_qio_<family>_drive` 形式的旧物品 ID 或资源文件；按要求不提供旧物品 ID 到新 ID 的迁移兼容，旧存档中的旧命名空间/旧顺序 ID 物品不会自动映射。

## 自动验证

| 验证 | 方式 | 结果 |
|---|---|---|
| 清洁编译、JUnit、打包 | `gradlew clean build` | **BUILD SUCCESSFUL**；9 个 JUnit 测试通过（`FluidDriveTierTest` 3、`ChemicalDriveTierTest` 3、`FluidQuantityFormatTest` 3） |
| 真实方块实体集成测试 | `gradlew runGameTestServer` | **All 11 required tests passed** |
| 开发客户端与可选模组 | `gradlew runClient`，JEI + EMI 同时加载，临时预热类加载全部目标后删除 | `QIO Drives (qio_drives)` 加载；新 mixin 配置应用无异常；资源包 `mod/qio_drives` 加载；全部 Mixin 目标与新客户端类（过滤窗口、行元素、JEI/EMI 插件类）成功加载；客户端达到 `Sound engine started` |
| 发布 JAR 检查 | `zipfile` + JSON 解析 | 全部 JSON 合法；`clean build` 后核对 JAR 中 12 个物品模型、12 张物品贴图与 15 个配方全部采用新 ID，且不含任何旧顺序 `<tier>_qio_<family>_drive` 条目；`mods.toml` 展开为 `modId="qio_drives"`、`namespace="qio_drives"`、`displayName="QIO Drives"`；不包含 GameTest 类或结构模板 |

## GameTest 用例（11/11）

1. `storageLifecycleAndSerialization`：基础流体驱动器容量 16,000,000 mB / 128 类；插入/模拟/执行抽取；物品栈 DataComponent NBT 往返；拆出/重插保留流体。
2. `longAmountsAndLosslessUpgrade`：超质量流体驱动器 16,000,000,000,000 mB / 8,192 类；50 亿/30 亿 mB `long` 数值；升级配方保留 15,500,000 mB 与 2 类。
3. `qioPortFluidRoutingAndFilters`：真实 QIO 输入端口抽空水罐；速度升级预算 0 级 1,000 mB → 2 级 4,000 mB → 8 级 256,000 mB；真实输出端口按过滤器输出；错误/禁用过滤器拦截；流体过滤器及启停 NBT 持久化。
4. `recipesAreRegistered`：8 个流体/化学品配方全部加载且序列化器为对应基础合成或升级序列化器。
5. `storedFluidFillsHeldContainer`：只向水桶注入所点流体 1 桶、错误流体不抽取、亚桶余量不超额。
6. `chemicalStorageLifecycleAndUpgrade`：基础化学品驱动器 16,000,000 mB / 128 类；氧气/氢气插入、模拟不修改；物品栈 DataComponent 编解码往返；拆出保留；`ChemicalDriveUpgradeRecipe` 升级到超密集保留 5,001,000 mB 与 2 类；重插后容量变为 128,000,000 mB。
7. `qioPortChemicalRoutingAndFilters`：通过 `IChemicalHandler` 实际执行化学品导入/导出核心循环（8 级速度预算 256,000 mB）；错误启用过滤器拦截且不扣库存；正确启用 + 禁用过滤器导出 20,000 mB 氧气；真实 QIO Exporter sustained NBT 往返恢复氧气启用/氢气禁用两个化学品过滤器。
8. `qioPortPickBlockPersistsAllFilters`：按 Mekanism `BlockMekanism#getCloneItemStack` 的真实路径调用 `TileEntityQIOExporter.collectComponents()`，断言原生 `FILTER_AWARE` 水桶物品过滤器、`qio_drives:fluid_filters` 水过滤器和 `qio_drives:chemical_filters`（氧气启用/氢气禁用）都在拾取组件内；把组件应用到拾取的 QIO 输出端口物品、物品 NBT 编解码往返、放置新方块并调用 `applyComponentsFromItemStack`；断言水桶物品过滤器仍存在且**保持启用**，水过滤器和两个化学品过滤器的类型/启停全部恢复。
9. `qioRedstoneAdapterFluidAndChemicalFilters`：真实放置 QIO 红石适配器并设置 QIO 频率，写入 5,000 mB 水与 5,000 mB 氧气；设置合成流体过滤目标与阈值 4,000 后真实红石输出大于 0；断言流体合成目标经 sustained NBT 往返恢复且阈值保留；阈值提高到 6,000 后停止输出；切换为合成化学品目标后 4,000 阈值重新输出，阈值提高后停止；断言 `collectComponents()` 的原生 `ITEM_TARGET` 中包含化学品目标组件。
10. `chemicalDrivesRejectRadioactiveChemicals`：确认核废料被 `ChemicalAttributeValidator.DEFAULT` 拒绝而氧气允许；对 QIO 化学品存储分别模拟/执行插入 1,000 mB 核废料均返回 0，总存量保持 0；构造含核废料与氧气的旧 UUID 索引组件，访问驱动器时自动清除核废料条目并写回仅含氧气的组件；随后普通氧气 1,000 mB 仍可正常写入。`recipesAreRegistered` 另断言流体与化学品基础驱动器的配方均包含末影珍珠。
11. `radioactiveDrivesCapacityPolicyAndUpgrade`：断言四级放射物驱动器容量/类型为 1,000,000 mB/8、8,000,000/16、65,500,000/64、1,000,000,000,000/512（同级化学驱动器的 1/16）；在基础放射物驱动器中拒绝氧气模拟/执行插入，接受 500,000 mB 核废料与 500,000 mB 用尽核废料（共 1,000,000 mB、2 种），满后继续写入返回 0；混合旧组件访问时只保留放射性条目；使用 `ChemicalDriveUpgradeRecipe` 升级到超密集后容量/类型变为 8,000,000 mB/16 且 1,000,000 mB 内容完整保留。`recipesAreRegistered` 另验证全部 15 个配方存在，四个放射物转换配方各含 4 铅块、4 终极控制电路与对应等级化学品驱动器。
`storageLifecycleAndSerialization` 与 `chemicalStorageLifecycleAndUpgrade` 断言新驱动只写 UUID 索引、物品 NBT 往返后索引仍可解析回原始流体/化学品；GameTest 保存的 `mekanism_qio_type_cache.dat` 解压后可看到合成纸张载体及 `qio_drives:fluid_type_key` / `chemical_type_key` 条目。

## 本轮实现与修复要点

- **Loader / namespace 重命名**：Gradle 属性、制品名、根项目名、`neoforge.mods.toml`、资源/数据目录、mixin 配置文件名及引用、所有注册/网络/语言键改为 `qio_drives`；显示名改 `QIO Drives`，1.1.1 制品为 `qio-drives-1.1.1.jar`。旧 `qio_fluid_drive` 物品注册名经专门修复保留，避免流体物品被误重命名。
- **四种化学品驱动器**：`ChemicalDriveItem` + `ChemicalDriveContents`（`Holder<Chemical>` + 精确 `long mB`）+ 四档容量/类型；DataComponent 持久化与网络同步；升级配方；创造标签；方块提示灰/蓝原生配色与 `mB`。
- **QIO 频率整合**：`QIOFrequencyMixin` 同时维护流体/化学品存储；`ChemicalFrequencyStorage` 按驱动器汇总条目，支持模拟/执行插入抽取、精确长整型、拆出回收与重插恢复。
- **锇色材质**：`generate_assets.py` 从 `ingot_osmium.png` 的实采样色带重着色四级外壳，保留 LED、金色触点和阴影；生成 4 个物品模型、4 个阵列 LED/离线模型和 `osmium_side.png`；预览见 `docs/preview/osmium_drive_icons_comparison.png`、`osmium_array_side_comparison.png`。
- **化学品仪表板条目**：同步快照 `ChemicalStatePayload`、`ClientChemicalState`、`ChemicalScrollableSlot`、更名后的 `GuiSlotScrollMixin` 同时绘制真实气体/化学品 tint sprite、B/mB 数量、精确大额“存储数量”、按原生比较器与物品/流体混排；搜索探针用化学品本地化名称，兼容 JEC 拼音插桩。
- **化学品手势**：`QIOItemViewerContainerMixin` 对空光标/非化学品容器左键化学品图标不发送 payload、无动作；仅持滴管/化学品储罐等带化学品能力容器左键时发 `TakeChemicalPayload`。`DashboardChemicalServer` 用 `IChemicalTank` + `AutomationType.MANUAL` 绕过滴管 250 mB / 储罐 1,000 mB 内部限制，只扣除实际接收量；右键释放由 `ClientFluidEvents` 识别化学品容器发 `DepositChemicalPayload`。空光标不会获得任何化学品桶。
- **化学品提示框**：`ClientChemicalRendering` 使用原生 `GuiGraphics.renderTooltip` 不透明背景；仪表板提示显示化学品容器、含量、左键化学品图标盛出、右键倒入 QIO；化学品过滤编辑窗显示专用“左键：标记化学品过滤”提示。
- **端口化学品过滤器与路由**：`ChemicalFilter`/Snapshot/Holder、`ApplyChemicalFilterActionPayload`、`ChemicalFiltersSyncPayload`；`PortFilterServer` 服务端校验增删改启停并同步；`TileEntityQIOFilterHandlerMixin` 持久化 `QIODrivesChemicalFilters`；`GuiQIOFilerSelectMixin` 在物品/标签/模组之间插入流体与化学品按钮；`ChemicalFilterRowElement` 与 `GuiChemicalFilterWindow` 共用原生滚动条/三行；JEI `ChemicalStack` 与 EMI `ChemicalEmiStack` 拖放设置草稿。`ChemicalPortRouting` 导入/导出及过滤器与流体同规则，共享指数速度预算。
- **中键选取/放置过滤器消失修复**：根因是此前只把流体/化学品过滤器写入 `writeSustainedData`（世界存档路径），而 Mekanism `BlockMekanism#getCloneItemStack` 的复制方块走 `collectImplicitComponents` 隐式物品组件，原生过滤器用 `MekanismDataComponents.FILTER_AWARE`，我们的自定义键不在其中。现新增 `TileEntityMekanismComponentsMixin`，在 `collectImplicitComponents` 把两类过滤器分别写入 `qio_drives:fluid_filters` / `qio_drives:chemical_filters` 隐式组件，在 `applyImplicitComponents` 读取并恢复；同时保留原 sustained NBT 路径。GameTest 验证原生物品过滤器启用状态不被修改、三类过滤器完整随方块物品往返。
- **重启后过滤器消失修复保持**：客户端打开端口立即请求快照、每 20 tick 刷新、退出清空；流体+化学品两个快照表一起处理。
- **QIO GUI 出/入流体与化学品静默**：`DashboardFluidServer` 与 `DashboardChemicalServer` 的存入、盛出、取桶及失败分支均不再调用 `displayClientMessage(..., true)`，物品栏上方不再出现 action-bar/title 文本；物品、容器、QIO 存量与状态同步行为不变。
- **驱动器 UUID 索引改造**：重写 `FluidDriveContents` / `ChemicalDriveContents` 为原生 `mekanism.common.attachments.qio.DriveContents` 的 `UUID→long` 格式，直接复用其 `CODEC`（long[] 三元组）与 `STREAM_CODEC`（UUID+VarLong）；通过 `QIOContentTypeLookup` 调用 `QIOGlobalItemLookup.getOrTrackUUID/getTypeByUUID`，以 `minecraft:paper` + `qio_drives:fluid_type_key` / `chemical_type_key` 合成载体保存唯一类型定义。驱动器物品只持有紧凑索引，流体 `DataComponentPatch`/化学品类型不再逐份重复；`FluidDriveHandle`/`ChemicalDriveHandle` 运行时按 UUID 解析，阵列 LED/工具提示从索引的金额与条目数直接计算。早期直接条目组件、legacy 字段/封装与迁移测试均已删除，只保留 UUID 索引格式。
- **新模组图标**：`scripts/generate_assets.py` 的 `generate_mod_icon()` 重画根目录 `icon.png`：淡灰色背景，底层偏左上为锇色“超质量 QIO 化学品驱动器”（相对初版下移 1 个像素格 / 8px），顶层偏右下为铜色“超质量 QIO 流体驱动器”（相对初版上移 1 个像素格 / 8px），带像素投影轻微叠放；预览见 `docs/preview/qio_drives_icon_preview.png`。
- **QIO 红石适配器流体/化学品过滤**：新增 `RedstoneAdapterFilterDisplay` 用携带 `qio_drives:fluid_type_key` / `chemical_type_key` 与自定义名称的合成纸张作为适配器原生物品目标；`RedstoneAdapterServer` + `SetRedstoneAdapterFilterPayload` 校验打开菜单/方块位置后复用原生 `handleStackChange`；`TileEntityQIORedstoneAdapterMixin` 注入原生 `getStored` 返回对应 QIO 流体/化学品存储量（模糊模式汇总流体组件变体）；`GuiQIORedstoneAdapterMixin` 用 MixinExtras `@WrapOperation` 将合成目标的槽位渲染替换为真实流体/化学品图标，并按原生 `renderItem(x, y)` 相同坐标直接绘制在槽位 16×16 内容区（修正此前 `+1,+1` 的偏移）；JEI 与 EMI 处理器对适配器槽位坐标接受流体/化学品拖放并显示绿色目标高亮；`ClientFluidEvents` 的右键按下事件在适配器过滤槽区域（相对坐标 x7–24、y30–47）识别手持含流体容器或含化学品滴管/储罐，发送同一设置过滤 payload、播放原生 BEEP_ON 并取消原生点击；原生物品拖放与左键路径不变。客户端临时预热加载 `GuiQIORedstoneAdapter`、适配器方块实体、JEI/EMI 插件与新 Mixin 目标后达到 `Sound engine started`，无 Mixin/插件错误。
- **过滤拖放音效对齐**：新增 `ClientFilterSounds` 统一播放原生反馈。JEI / EMI 将流体或化学品放入端口过滤编辑窗后调用 `SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.0F, 0.25F)`，与 Mekanism `GuiElement.playClickSound(BUTTON_CLICK_SOUND)` 的音高/音量一致；JEI / EMI 将流体或化学品拖入 QIO 红石适配器过滤槽后调用 `SimpleSoundInstance.forUI(MekanismSounds.BEEP_ON.get(), 1.0F, 1.0F)`，与原生物品拖入红石适配器的彩蛋音效一致；右键适配器过滤槽设置过滤也复用同一 BEEP_ON 方法。
- **化学品驱动器与放射物驱动器分区校验**：`ChemicalStoragePolicy.isAllowed` 普通化学驱动器拒绝带放射性属性的物质并沿用 `ChemicalAttributeValidator.DEFAULT.process`；`isRadioactive` 检测 `Chemical.isRadioactive()`；`isAllowedForDrive(chemical, radioactiveOnly)` 保证普通驱动器只接受非放射性、放射物驱动器只接受放射性。`ChemicalFrequencyStorage.insert` 统一分发给 `ChemicalDriveHandle.add`（模拟/执行前按驱动器类别双重校验）；`ChemicalDriveContents.withoutDisallowed(boolean)` 清除不匹配的旧 UUID 条目，`ChemicalDriveItem` 与 `RadioactiveDriveItem` 在访问时分别写回对应净化后的紧凑组件；QIO 化学端口导入、仪表板存入与直接存储调用全部覆盖。
- **基础驱动器配方调整**：`qio_fluid_drive.json` 中间材料由 `minecraft:bucket` 改为 `minecraft:ender_pearl`；`qio_chemical_drive.json` 中间材料由 `mekanism:basic_chemical_tank` 改为 `minecraft:ender_pearl`；GameTest 断言两个基础配方均包含末影珍珠。
- **QIO 放射物驱动器（四种等级）**：新增 `RadioactiveDriveItem` + `ChemicalDriveAccess` 通用接口，复用同一 `qio_drives:chemical_drive_index` UUID→long 组件与 `QIOGlobalItemLookup` 类型缓存；容量、类型上限为同级化学驱动器除以 16。新增四个物品注册/创造标签项/模型/中英文名称及 `RadioactiveDriveItem` 专属“放射物”提示。新增 4 个 `LCL/CDC/LCL` 转换配方（铅块+终极控制电路+同级化学驱动器）与 3 个沿用 `qio_drives:chemical_drive_upgrade` 的放射物升级配方；`ChemicalDriveUpgradeRecipe` 接受任何 `ChemicalDriveAccess`，复制 UUID 索引。新增锇色两侧/原生铅灰中间材质的四级物品贴图与 `radioactive_side.png` 阵列外壳、`radioactive_*` 状态模型，并在阵列 Mixin/模型缓存/烘焙模型中增加第三套放射物 mask/status。最终材质：物品等级指示灯后接一条 `#F4D024` 黄色线横穿铅灰中央区域并向右至 x12（x4–12 共 9 像素），旧的居中两道竖黄线已删除；**四种等级**最右侧金手指正上方区域（x11–12、y4–9）均改用对应等级原生铅灰 `qio_drive_*.png` 像素而非锇色。阵列内驱动器模型仅采样侧面贴图的 x1–8、y10–12：`copper_side.png` / `osmium_side.png` 按原生 y11/y12（宽面）与 y10（顶面）逐列相对亮度因子重新着色到提亮基色，保留原始交替明暗条纹；铜色采样面平均亮度由 95.3 提升至 128.5、锇色由 119.3 提升至 180.8。`radioactive_side.png` 压缩 7×2 正面：上排按原生条纹因子着色为左右各两列亮锇色，中间三列 x4–6 改为逐像素直接复制原生 `side.png` 同位置 y11 色块（`#696969/#585858/#656565`，顶面 y10 同样取原生同位置），以真实体现普通 QIO 驱动器的铅材质；下排最左 x2 由指示灯覆盖，x3–7 为紧接指示灯后的连续五像素黄色横线，x8 为锇色右边框；顶面/端面同步着色。铜色与化学品（锇色）模型保持恢复后的原生明暗条纹方案，放射物模型保持当前样式（原生铅灰中心像素与下排黄线）。`docs/preview/array_drive_face_comparison.png` 裁剪真实 UV 采样面核对，JSON 模型继续引用上述贴图。客户端加载达到 `Sound engine started`，无缺失模型/Mixin 错误。
- **清理**：临时研究笔记与客户端预热类在发布构建前删除；发布 JAR 已核对不含 GameTest 与临时内容。
- **QIO 仪表板数量显示**：`FluidQuantityFormat` 重写为与普通 QIO 相同的公制前缀缩放（`k/M/G/T/P/E/Z/Y`，配合桶单位 B）：不足 1,000 mB 显示整数 `mB`；1 B 至 999.999 B 用四舍五入保留 1 位小数（如 366,807 mB → `366.8B`）；≥1 kB 后自动应用 `kB/MB/GB/TB/PB...` 并沿用原生 `roundDecimals` 的截断式 1 位小数（2,628,160 B → `2.6MB`；999,996,213.13 B → `999.9MB`；1 EB→1.0EB 同理），不再固定使用造成溢出的 `kB`。`GuiSlotScrollMixin` 的槽位数量文本按 `font.width` 自适应缩放至最多 16 像素宽（原 0.6，超宽时在 0.5 以下继续按比例缩小），避免数字越出格子。`exactMillibuckets` 用千分位精确整数 + `mB`；`GuiSlotScrollMixin` 对任意流体/化学品（含 1 mB 等小数量）悬停时都常驻追加“存储数量”行，例如 366,807 mB → `366,807mB`、999,996,213,130 mB → `999,996,213,130mB`。新增 `FluidQuantityFormatTest` 3 个 JUnit 用例覆盖小数量、公制大单位及精确 mB 输出。
- **物品 ID 与资源命名统一**：`FluidDriveTier` / `ChemicalDriveTier` 的非基础级 `itemName` 改为 `qio_fluid_drive_<tier>` / `qio_chemical_drive_<tier>`；`ModItems.radioactiveItemName` 由化学品 ID 将 `chemical_drive` 替换为 `radioactive_drive`，得到 `qio_radioactive_drive_<tier>`，基础级三者保持不变。同步重命名 9 张非基础物品贴图、9 个物品模型、12 个非基础相关配方文件及 9 张独立预览图；中英文语言键、全部 15 个配方的 `result.id` 与 `key` 引用、GameTest 配方 ID 列表、模组图标生成器与素材文档均更新。项目内小写旧 ID 文本命中 0、旧名资源文件 0；`clean build` 后 JAR 内 12 个模型、12 张贴图、15 个配方均为新命名且无旧条目。配方注册/升级/转换相关 GameTest 11/11 通过，直接使用新 ID 验证了注册、合成、升级与创造标签页关联。
- **配方查看器搜索重复物品修复**：`FluidDriveItem`、`ChemicalDriveItem`、`RadioactiveDriveItem` 不再在 `Item.Properties` 中 `.component(..., EMPTY)` 预写空内容组件，只保留 `stacksTo(1)`；空驱动器由 `getContents` 的 `getOrDefault(..., EMPTY)` 回退，首次实际写入时才设置内容组件。此前每个默认驱动器栈都带一个显式自定义空组件（其 `toString` 为对象身份值），在 TMRV 加载 JEI 插件、KubeJS 按数据组件解析子类型的配方查看器环境中，同一物品在创造标签与搜索标签中的副本会得到不同的子类型 UID，从而在 `qio` 搜索中每个驱动器显示两次；删除默认显式组件后默认栈的 `getComponentsPatch()` 为 `{}`、两处副本的组件子类型字符串一致，可被 JEI/EMI 正常合并。`recipesAreRegistered` 新增回归断言：`qio_drives` 命名空间全部 12 个物品的默认 `ItemStack.getComponentsPatch()` 均为空。开发环境另用真实客户端快速进入世界核对 `EmiStackList` 中 `qio_drives` 条目数为 12（每个物品一次），并核实服务端创造标签 `QIO Drives` 与 `Search Items` 中对应栈均为 12 个且组件 patch 为空。

- **配置文件 `config/Mekanism/qio-drives.toml`**：`QIODrivesConfig` 通过 `ModContainer.registerConfig(COMMON, SPEC, "Mekanism/qio-drives.toml")` 注册，`[drives]` 提供 `enableFluidDrives` / `enableChemicalDrives` / `enableRadioactiveDrives`（默认 `true`）；`[fluid_drives]`、`[chemical_drives]`、`[radioactive_drives]` 各按 `base` / `hyperDense` / `timeDilating` / `supermassive` 提供 `*CapacityMb`（mB，long）与 `*TypeLimit`（int），默认值保持各级原设定（放射物为同级化学品 1/16）。默认 GameTest 启动生成 `run-gametest/config/Mekanism/qio-drives.toml`（113 行，6,389 字节），数值与注释完整；真实开发客户端启动同样生成 `run/config/Mekanism/qio-drives.toml`，Mekanism、JEI、EMI 资源及插件初始化无异常。  
- **配置开关行为验证**：将三组开关全部设为 `false` 后运行 `runGameTestServer`：11/11 测试通过，`recipesAreRegistered` 验证 15 个配方全部被 `qio_drives:family_enabled` 条件隐藏，`ModCreativeTabs.MAIN` 显示 0 个驱动器，12 个物品仍保持注册，已有驱动器的存入/取出/升级测试继续通过。默认开启时 15 个配方全部存在（自定义升级序列化器亦被条件正确包裹），创造标签页显示 12 个驱动器。放射物转换配方同时要求 `radioactive` 与 `chemical` 两族启用，放射物升级配方只要求 `radioactive` 启用。`QIODriveJeiPlugin.onRuntimeAvailable` 调用 `removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, ...)` 隐藏被禁族驱动器；`QIODriveEmiPlugin` 在 `EmiRegistry.removeEmiStacks(...)` 注册对应过滤谓词。默认配置下 JUnit 9/9、GameTest 11/11 通过。
- **容量配置动态生效验证**：临时将 `[fluid_drives]` 的 base/hyper/time/super 容量依次改为 1,000,000 / 20,000,000 / 1,500,000,000 / 8,000,000,000 mB、类型上限改为 3 / 4 / 1500 / 2，将 `[chemical_drives]` 改为 12,000,000 / 50,000,000 / 500,000,000 / 1,000,000,000,000 mB、类型上限 100 / 20 / 64 / 512 后运行 GameTest，11/11 通过；更改容量后的 `FluidDriveTier` / `ChemicalDriveTier` / `FluidDriveItem` / `ChemicalDriveItem` / 存储聚合与升级断言全部按新值生效，随后恢复默认配置。`FluidDriveHandle` / `ChemicalDriveHandle` 移除读取时的 Trim 逻辑，降低配置上限不会删除超出新上限的已有存量，只会在低于新上限前阻止进一步存入；LED 判定改为 `capacity - capacity / 4` 以避免超大容量乘法溢出。

- **Java 包与入口类重命名**：源码根包由 `dev.qiofluiddrive` 改为 `dev.qiodrive`，模组入口 `QIOFluidDrive.java` 改为 `QIODrive.java`；JEI / EMI 插件类相应改为 `QIODriveJeiPlugin` / `QIODriveEmiPlugin`，GameTest 类改为 `QIODriveGameTests`。所有 `package` / `import`、`@EventBusSubscriber`、Mixin 配置中的包名、`build.gradle` 的测试排除路径与 `gradle.properties` 的 `mod_group_id` 同步更新；Loader ID `qio_drives`、资源命名空间、物品注册 ID、配置路径和版本号保持不变。`clean build` 后 JAR 内入口类为 `dev/qiodrive/QIODrive.class`，无旧包名条目，212 个条目；JUnit 9/9、GameTest 11/11 通过；开发客户端加载 `QIO Drives 1.1.1 (qio_drives)` 并达到 `Sound engine started`，EMI 插件正常初始化，无 Mixin/类加载错误。

## 手工复核建议

客户端的像素位置、鼠标拖拽和真实网络容器动作无法由服务端 GameTest 完全替代，建议用 `qio-drives-1.1.1.jar` 实机检查：

1. `/give` 或创造标签取得四种铜色流体驱动器与四种锇色化学品驱动器；确认名称空格、颜色、提示容量 mB/类型、锇色高光与阵列内模型。
2. QIO 仪表板：存水/氧气后确认条目、数量 B/mB、大额精确桶数提示；空手左键化学品图标应完全无动作；拿滴管/储罐左键盛出；右键倒入；流体原有左键取流体/空手取桶仍正常。
3. 输入/输出端口：0/2/8 速度升级观察流体/化学品实际吞吐；新过滤项列表含五个按钮；流体与化学品窗口、手持容器左键幽灵槽、JEI/EMI 拖入、保存、主列表滚动、启停/编辑/删除、重启存档后重新显示。
4. 旧世界迁移：旧 `qio_fluid_drive` 物品不会直接出现在新 ID 下，应使用新物品测试。
