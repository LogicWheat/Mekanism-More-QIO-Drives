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
6. 阵列模型贴图 `copper_side.png` / `osmium_side.png`：Mekanism 插入阵列的驱动器模型只采样侧面贴图 `x1–8、y10–12`（宽面 `west/east` 为 `x2–8、y11–12`，顶面 `up` 为 `x2–8、y10`，端面 `north` 为 `x1、y11–12`）。生成脚本以原生 `side.png` 的 y11/y12（宽面）与 y10（顶面）的逐列灰度为相对亮度因子，按行归一化后分别乘以提亮后的铜色/锇色基色（铜上排基色 `#d07958`、下排 `#b0674b`；锇上排基色 `#b2c0d4`、下排 `#9aa6b7`）。这样既把铜色采样面平均亮度由约 95.3 提至约 128.5、锇色由约 119.3 提至约 180.8，又完整保留原先交替的竖向明暗条纹。铜色与化学品（锇色）模型保持该原生明暗条纹方案，不对单列做额外亮度修正；放射物模型保持当前样式。
7. 阵列模型贴图 `radioactive_side.png`：同一采样区绘制专用于 7×2 宽面的放射物机壳。上排 `x2–3` 与 `x7–8` 为按原生 y11 亮度因子着色的亮锇色；中间 `x4–6` **逐像素直接采用普通 QIO 驱动器 `mekanism/.../qio_drive_array/side.png` 同位置 `y11` 的原生色块**（`#696969`、`#585858`、`#656565`），顶面 `x4–6,y10` 也直接采用原生同位置像素，不再使用合成灰色。下排最左 `x2` 被前面的指示灯模型覆盖，`x3–7` 为指示灯正后方连续五像素 `#F4D024` 黄色横线，`x8` 为锇色右边框；顶面锇色 `x2–3,x7–8` 与端面 `x1,y11–12` 使用亮锇色。`copper_*`、`osmium_*`、`radioactive_{offline,empty,partial,full}.json` 继续引用这些贴图；`docs/preview/array_drive_face_comparison.png` 直接裁剪并放大模型真实采样的 7×2 宽面用于核对。

脚本：[scripts/generate_assets.py](../scripts/generate_assets.py)（Pillow；`MEKANISM_ASSETS` 可指向其他 Mekanism 资源目录）。

## 产出（命名空间 `qio_drives`）

| 产出 | 路径 |
|---|---|
| 四级铜质流体贴图 | `assets/qio_drives/textures/item/qio_fluid_drive.png`、`qio_fluid_drive_hyper_dense.png`、`qio_fluid_drive_time_dilating.png`、`qio_fluid_drive_supermassive.png` |
| 四级锇色化学品贴图 | `assets/qio_drives/textures/item/qio_chemical_drive.png`、`qio_chemical_drive_hyper_dense.png`、`qio_chemical_drive_time_dilating.png`、`qio_chemical_drive_supermassive.png` |
| 四级放射物贴图（锇色两侧 + 铅灰中间 + 指示灯后一条黄线） | `assets/qio_drives/textures/item/qio_radioactive_drive.png`、`qio_radioactive_drive_hyper_dense.png`、`qio_radioactive_drive_time_dilating.png`、`qio_radioactive_drive_supermassive.png` |
| 物品模型 | `assets/qio_drives/models/item/` 对应 12 个 JSON |
| 阵列外壳与 LED 模型 | `models/block/qio_drive/copper_{offline,empty,partial,full}.json`、`osmium_{offline,empty,partial,full}.json`、`radioactive_{offline,empty,partial,full}.json` |
| 阵列贴图 | `textures/block/qio_drive_array/copper_side.png`、`osmium_side.png`、`radioactive_side.png` |
| 模组图标 | 根目录 `icon.png`（淡灰色背景；底层偏左上：锇色超质量化学品驱动器；顶层偏右下：铜色超质量流体驱动器，轻微错位叠放） |
| 对比预览 | `docs/preview/copper_drive_icons_comparison.png`、`osmium_drive_icons_comparison.png`、`radioactive_drive_icons_comparison.png`、`radioactive_array_side_comparison.png`、`osmium_array_side_comparison.png`、`qio_drives_icon_preview.png` 等 |

Loader ID、资源/数据包命名空间、语言键、网络 payload 与配方均使用 `qio_drives`；显示名称为 `QIO Drives`。物品注册名、物品贴图、物品模型与配方文件名统一采用“驱动器类型 + 等级后缀”顺序：基础级为 `qio_fluid_drive`、`qio_chemical_drive`、`qio_radioactive_drive`；其余三级为 `qio_fluid_drive_hyper_dense` / `qio_fluid_drive_time_dilating` / `qio_fluid_drive_supermassive`、`qio_chemical_drive_hyper_dense` / `qio_chemical_drive_time_dilating` / `qio_chemical_drive_supermassive`、`qio_radioactive_drive_hyper_dense` / `qio_radioactive_drive_time_dilating` / `qio_radioactive_drive_supermassive`。本次直接重命名物品 ID，不提供旧 ID 到新 ID 的存档或物品迁移。
