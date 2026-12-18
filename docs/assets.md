# 铜质素材说明

## 来源与许可

- 上游：Mekanism `v1.21.1-10.7.19.85`，MIT License，Copyright (c) 2017–2025 Aidan C. Brady。
- 原始物品贴图：`src/main/resources/assets/mekanism/textures/item/qio_drive_base.png`、`qio_drive_hyper_dense.png`、`qio_drive_time_dilating.png`、`qio_drive_supermassive.png`（均为 16×16 RGBA）。
- 原始阵列驱动器侧面贴图：`textures/block/qio_drive_array/side.png`（16×16）；LED 仍直接引用运行时 Mekanism 的 `block/qio_drive_array/drive_led.png`，不在附属模组中重复分发本体 LED 图。
- 铜色调色板取样本机 Minecraft 1.21.1 原版 `copper_block.png`（8 色 `#904931 #9a5038 #a75a40 #b26247 #c26b4c #c87456 #d67b5b #e3826c`）与 `copper_ingot.png`（深影 `#6d3421 #8a4129`、高光 `#e77c56 #fc9982 #fbc3b6` 等）。

## 转换方法与“保留阴影与高光”

1. 保持原图 16×16 尺寸、alpha 通道与每个不透明像素的位置一一对应；未重绘、未移动轮廓。
2. 仅处理不透明、低饱和度（通道最大差 ≤ 阈值）的中性灰外壳像素；原有绿色/红色/青色/紫色等级 LED 与金色触点等有彩色像素**逐像素原样保留**。
3. 对每个外壳灰度像素计算线性感知亮度，按原灰阶范围归一化后，映射到“原版铜”有序色带（深影→中间铜→高光）：
   `#6d3421 → #8a4129 → #9c4e31 → #b26247 → #c87456 → #d67b5b → #e77c56 → #fc9982 → #fbc3b6`。
4. 因为映射只依赖原像素亮度，亮部仍落在铜色带高光端、暗部仍落在深影端，因此原图的高光带、阴影边、中间调层次和像素位置全部保留；色相与饱和度来自原版铜材质。物品贴图归一化范围 51–192；阵列侧面贴图 36–206。
5. 阵列侧面贴图同样只重着色中性灰外壳，原青色发光条带保留。

生成脚本：[scripts/generate_assets.py](../scripts/generate_assets.py)，使用 Pillow，可重复生成全部贴图、物品模型、四个铜制阵列模型和 `icon.png`。

## 产出

| 产出 | 路径 |
|---|---|
| 四级铜质物品贴图 | `src/main/resources/assets/qio_fluid_drive/textures/item/{qio_fluid_drive,hyper_dense_qio_fluid_drive,time_dilating_qio_fluid_drive,supermassive_qio_fluid_drive}.png` |
| 四级物品模型 | `src/main/resources/assets/qio_fluid_drive/models/item/*.json` |
| 铜制阵列驱动器侧面 | `src/main/resources/assets/qio_fluid_drive/textures/block/qio_drive_array/copper_side.png` |
| 铜制阵列驱动器模型 | `models/block/qio_drive/copper_{offline,empty,partial,full}.json`（对应 Mekanism `DriveStatus` 0–4；UV、几何与 LED 灯位对齐本体） |
| 模组图标 | 项目根 `icon.png`（超质量铜质驱动器） |
| 预览对比 | `docs/preview/copper_drive_icons_comparison.png`（上排原生、下排铜质）、`docs/preview/copper_array_side_comparison.png`（左原生、右铜侧）、`docs/preview/copper_*.png` |

## 阵列模型如何生效

- `TileEntityQIODriveArrayMixin` 追踪 12 个槽位中哪些是 `FluidDriveItem`，将 12 字节掩码写入同步更新标签并放到 `ModelData`。
- 原始 `DRIVE_STATUS_PROPERTY` 交给 Mekanism 渲染器前，将流体槽位状态清零，避免灰色本体模型与铜模型重叠；真实流体充满度另存于 `FLUID_DRIVE_STATUS`，用于绿色/黄色/红色 LED 选择。
- `ExtensionBakedModelMixin` 仅在 `DriveArrayBakedModel` 上、拿到非空掩码时，把对应铜模型 quad 按原版槽位位移矩阵 + 方块朝向旋转后追加到渲染列表；物品驱动器走的原路径保持不变。

## 字体/语言

`en_us.json` 与 `zh_cn.json` 提供物品、提示窗、面板、操作反馈全部键。英文名称采用本体等级命名：`QIO Fluid Drive`、`Hyper-Dense QIO Fluid Drive`、`Time-Dilating QIO Fluid Drive`、`Supermassive QIO Fluid Drive`；中文名称按需求给出的四种名称。
