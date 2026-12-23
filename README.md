# Mekanism: More QIO Drives

Mekanism 1.21.1 附属模组。Loader ID 与资源命名空间为 `qio_drives`，Java 根包为 `dev.qiodrive`。安装 Mekanism Extras 时额外提供绝对、至尊、寰宇支配、悖论无限四个等级的流体 / 化学品 / 放射物驱动器；未安装时仅保留 Mekanism 原生四等级。

## 环境

- JDK 21
- Gradle Wrapper 9.5.1
- Minecraft 1.21.1
- NeoForge 21.1.219
- Mekanism 10.7.19.85（必需，构建时使用 Modrinth Maven）
- Mekanism Extras 1.4.2+（可选运行时集成；开发测试用 JAR 放在 `libs/mekanism_extras-1.21.1-1.4.2.jar`）
- JEI 19.22.1.316（可选，开发运行时包含）
- EMI 1.1.22+1.21.1+neoforge（可选，开发运行时包含）

## 构建与测试

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21.0.12.1'

.\gradlew.bat clean build        # 编译、JUnit 测试与打包
.\gradlew.bat test               # 仅运行 JUnit 单元测试
.\gradlew.bat runGameTestServer  # 运行 GameTest，需要 run-gametest/eula.txt
.\gradlew.bat runClient          # 启动开发客户端，需要已准备 run 目录
```

- 构建产物：`build/libs/MekMoreQIODrives.jar`
- JUnit：`src/test/java`，9 个测试
- GameTest：`src/main/java/dev/qiodrive/gametest`，12 个真实方块实体测试（包含 Mekanism Extras 可选等级与未安装时的回退路径）；开发构建中包含，发布 JAR 中排除
- 可通过 Gradle 属性覆盖依赖版本，例如 `.\gradlew.bat runGameTestServer "-Pmekanism_version=10.7.20.86"`

## 源码结构

```text
src/main/java/dev/qiodrive/
  QIODrive.java           模组入口（@Mod），注册配置、数据组件、物品、配方条件、配方序列化器与创造标签页
  ModLang.java            工具提示语言键
  config/                 公共配置定义（config/Mekanism/qio-drives.toml）、运行期配置缓存、配方启用条件
  storage/                流体 / 化学品 / 放射物驱动器物品、等级（含可选 Mekanism Extras 四等级）、
                          UUID 索引内容组件、化学品存储策略与 QIO 全局类型缓存载体
  qio/                    QIO 频率扩展（流体 / 化学品 / 放射物容量聚合）、驱动器句柄、
                          仪表板服务端动作、网络快照、阵列模型属性
  port/                   输入 / 输出端口路由、速度升级预算、流体 / 化学品过滤数据与服务端操作
  redstone/               红石适配器流体 / 化学品过滤目标显示与服务端设置
  network/                仪表板存取、端口过滤同步、快照请求与红石适配器过滤 payload
  upgrade/                流体 / 化学品（含放射物）驱动器升级配方与序列化器
  registry/               物品、数据组件、配方条件编解码器、配方序列化器与创造标签页注册
  client/                 仪表板虚拟条目与渲染、原生风格过滤窗口、JEI / EMI 插件与拖放桥、
                          客户端状态同步、输入事件、模型缓存与数量格式化
  mixin/                  Mekanism QIO 频率、驱动阵列、仪表板、端口、红石适配器及客户端界面适配
  gametest/               真实方块实体集成测试（仅开发构建）
src/main/resources/
  qio_drives.mixins.json  公共 Mixin 配置
  qio_drives.client.mixins.json  客户端 Mixin 配置
  assets/qio_drives/      中英文语言、物品模型与贴图（含寰宇支配/悖论无限动态材质）、驱动阵列模型与贴图
  data/qio_drives/        驱动器合成 / 转换 / 升级配方（Extras 配方按 mod_loaded 条件启用）与 GameTest 结构模板
src/test/java/dev/qiodrive/
  client/                 仪表板数量格式化单元测试
  storage/                流体 / 化学品驱动器等级与默认容量单元测试
scripts/generate_assets.py  驱动器物品贴图、阵列贴图、模型与预览图生成脚本（Pillow；可选读取 Mekanism Extras 素材）
```
