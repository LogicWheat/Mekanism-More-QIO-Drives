# 素材与命名空间说明

## 来源与许可

- 上游：Mekanism `v1.21.1-10.7.19.85`（MIT License，Copyright (c) 2017–2025 Aidan C. Brady）。
- 原生物品贴图：`textures/item/qio_drive_base.png`、`qio_drive_hyper_dense.png`、`qio_drive_time_dilating.png`、`qio_drive_supermassive.png`（16×16 RGBA）。
- 原生阵列驱动器侧面：`textures/block/qio_drive_array/side.png`（16×16）；运行时 LED 直接引用 Mekanism 的 `block/qio_drive_array/drive_led.png`。
- 流体线铜色色带取样于原版 Minecraft 1.21.1 `copper_block.png` / `copper_ingot.png`。
- 化学品线**锇色色带取样于 Mekanism `textures/item/ingot_osmium.png`**：蓝灰暗部 `#5d6d75`、`#687e80`、`#a9b2c4`、`#b3c2d5`，青白高光 `#cbe2ee`、`#d9f3fc`、`#ffffff`；最深阴影由锇锭暗色按比例压暗。

## 转换方法

1. 保留原图 16×16 尺寸、alpha 通道与每个像素位置，不重绘、不移动轮廓。
2. 仅重着色低饱和度的中性灰外壳像素；等级 LED、金色触点与青色辨识条逐像素保留。
3. 外壳按亮度在采样色带中插值：流体线使用铜色带（`#6d3421 → … → #fbc3b6`）；化学品线使用锇锭色带（`#3e4e54 → #5d6d75 → #687e80 → #7f949e → #a9b2c4 → #b3c2d5 → #cbe2ee → #d9f3fc → #ffffff`），保留原图全部明暗层次与高光/阴影位置。
4. 阵列侧面同样仅重着色外壳；流体线为 `copper_side.png`，化学品线为 `osmium_side.png`。
5. 放射物物品线以对应等级的原生铅灰 QIO 驱动器（`qio_drive_*.png`）与锇色化学品驱动器为源：按斜线分区保留两侧锇色像素，将中间斜向收窄区域替换为原生铅灰材质；等级指示灯（物品第 6 行的左侧等级 LED）后面接一条 `#F4D024` 黄色线横穿铅灰中央区域，向右延伸至 x12（x4–12 共 9 像素），已删除旧的两道竖黄线。四个等级的最右侧金手指均位于 x11–12、y9–11，其正上方 x11–12、y4–9 的色块像素源统一改为对应等级的原生铅灰 `qio_drive_*.png` 而不是锇色驱动器。四个等级的像素轮廓、等级 LED 与触点均保留。
6. 阵列模型贴图 `copper_side.png` / `osmium_side.png`：Mekanism 插入阵列的驱动器模型只采样侧面贴图 `x1–8、y10–12`（宽面 `west/east` 为 `x2–8、y11–12`，顶面 `up` 为 `x2–8、y10`，端面 `north` 为 `x1、y11–12`）。生成脚本把这一采样区重新绘制为同贴图更亮的机壳色带：上排取重着色后的 y8 高光色、下排取 y7 基色，铜色采样面平均亮度由约 95 提升至约 137，锇色由约 119 提升至约 185，与物品图标材质更一致。
7. 阵列模型贴图 `radioactive_side.png`：同一采样区绘制专用于 7×2 宽面的放射物机壳——左右各两列亮锇色（上排 osmium y8、下排 osmium y7），中间三列下排为原生铅灰 `src y8`、上排为三像素 `#F4D024` 黄线；顶面 `x2–8,y10` 与端面 `x1,y11–12` 也使用亮锇/铅灰配色。`copper_*`、`osmium_*`、`radioactive_{offline,empty,partial,full}.json` 继续引用这些贴图；`docs/preview/array_drive_face_comparison.png` 直接裁剪并放大模型真实采样的 7×2 宽面用于核对。

脚本：[scripts/generate_assets.py](../scripts/generate_assets.py)（Pillow；`MEKANISM_ASSETS` 可指向其他 Mekanism 资源目录）。

## 产出（命名空间 `qio_drives`）

| 产出 | 路径 |
|---|---|
| 四级铜质流体贴图 | `assets/qio_drives/textures/item/qio_fluid_drive.png`、`hyper_dense_qio_fluid_drive.png`、`time_dilating_qio_fluid_drive.png`、`supermassive_qio_fluid_drive.png` |
| 四级锇色化学品贴图 | `assets/qio_drives/textures/item/qio_chemical_drive.png`、`hyper_dense_qio_chemical_drive.png`、`time_dilating_qio_chemical_drive.png`、`supermassive_qio_chemical_drive.png` |
| 四级放射物贴图（锇色两侧 + 铅灰中间 + 指示灯后一条黄线） | `assets/qio_drives/textures/item/qio_radioactive_drive.png`、`hyper_dense_qio_radioactive_drive.png`、`time_dilating_qio_radioactive_drive.png`、`supermassive_qio_radioactive_drive.png` |
| 物品模型 | `assets/qio_drives/models/item/` 对应 12 个 JSON |
| 阵列外壳与 LED 模型 | `models/block/qio_drive/copper_{offline,empty,partial,full}.json`、`osmium_{offline,empty,partial,full}.json`、`radioactive_{offline,empty,partial,full}.json` |
| 阵列贴图 | `textures/block/qio_drive_array/copper_side.png`、`osmium_side.png`、`radioactive_side.png` |
| 模组图标 | 根目录 `icon.png`（淡灰色背景；底层偏左上：锇色超质量化学品驱动器；顶层偏右下：铜色超质量流体驱动器，轻微错位叠放） |
| 对比预览 | `docs/preview/copper_drive_icons_comparison.png`、`osmium_drive_icons_comparison.png`、`radioactive_drive_icons_comparison.png`、`radioactive_array_side_comparison.png`、`osmium_array_side_comparison.png`、`qio_drives_icon_preview.png` 等 |

Loader ID、资源/数据包命名空间、语言键、网络 payload 与配方均使用 `qio_drives`；显示名称为 `QIO Drives`。物品注册名保持语义化：流体线 `qio_fluid_drive` 系列，化学品线 `qio_chemical_drive` 系列，放射物线 `qio_radioactive_drive` 系列。
