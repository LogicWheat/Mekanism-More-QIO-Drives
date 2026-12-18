# 铜质素材与命名空间说明

## 来源与许可

- 上游：Mekanism `v1.21.1-10.7.19.85`，MIT License，Copyright (c) 2017–2025 Aidan C. Brady。
- 原始物品贴图：`textures/item/qio_drive_base.png`、`qio_drive_hyper_dense.png`、`qio_drive_time_dilating.png`、`qio_drive_supermassive.png`（16×16 RGBA）。
- 原始阵列驱动器侧面：`textures/block/qio_drive_array/side.png`（16×16）；LED 运行时直接引用 Mekanism 的 `block/qio_drive_array/drive_led.png`。
- 铜色带取样本机 Minecraft 1.21.1 原版 `copper_block.png` 与 `copper_ingot.png`。

## 转换方法

1. 保留原图 16×16 尺寸、alpha 通道和每个不透明像素位置，没有重绘或移动轮廓。
2. 仅重着色低饱和度的中性灰外壳；原有彩色等级 LED 与金色触点逐像素保留。
3. 外壳灰度按亮度映射到原版铜色带：`#6d3421 → #8a4129 → #9c4e31 → #b26247 → #c87456 → #d67b5b → #e77c56 → #fc9982 → #fbc3b6`。亮部落高光端、暗部落深影端，因此原图明暗层次与高光/阴影位置完整保留。
4. 阵列侧面贴图同样仅重着色中性灰外壳，保留青色辨识条。

生成脚本：[scripts/generate_assets.py](../scripts/generate_assets.py)（Pillow；通过 `MEKANISM_ASSETS` 可指向任意 Mekanism 资源目录）。

## 产出（命名空间 `qio_fluid_drive`）

| 产出 | 路径 |
|---|---|
| 四级铜质物品贴图 | `src/main/resources/assets/qio_fluid_drive/textures/item/*.png` |
| 四级物品模型 | `src/main/resources/assets/qio_fluid_drive/models/item/*.json` |
| 铜制阵列侧面 | `src/main/resources/assets/qio_fluid_drive/textures/block/qio_drive_array/copper_side.png` |
| 铜制阵列模型 | `models/block/qio_drive/copper_{offline,empty,partial,full}.json`，对应 `DriveStatus` 的 LED 灯位 |
| 模组图标 | 根目录 `icon.png`（超质量铜质驱动器） |
| 对比预览 | `docs/preview/copper_drive_icons_comparison.png`、`copper_array_side_comparison.png`、`copper_*.png` |

物品、方块模型、语言、配方和网络负载全部使用合法命名空间 `qio_fluid_drive`，与模组 ID 一致；显示名称为 `QIO Fluid Drive`，因此高级物品提示中的模组来源解析为 `QIO Fluid Drive`，不再回退显示 `Qio-fluid-drive`。JAR 文件名保持 `qio-fluid-drive-1.0.0.jar`。
