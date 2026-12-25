[English](../README.md) · 简体中文

# F2 Snips

按 F2 保存截图并复制到剪贴板。按 Ctrl + Shift + G 打开图库，裁剪图片或添加箭头。

![F2 Snips](./preview.png)

## 使用方法

要隐藏坐标或聊天内容，请在截图前开启遮挡模式。原始 PNG 文件会保留在本地。

## 构建与测试

开发中，暂未发布安装包。 在客户端安装。使用 Fabric 时，还需安装与游戏版本匹配的 Fabric API。

Minecraft Java Edition 1.20.1 (Fabric, Forge) · 1.21.1, 1.21.11, 26.1.2, 26.2, 26.3, 26.4, 26.4.1 (Fabric, NeoForge)

[Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) · [Gradle](testing.md)

```sh
./gradlew check
./gradlew -p loaders/fabric -Pmc=1.20.1 build
```

[报告问题](https://github.com/CommonMods/f2-snips/issues) · [MIT](../LICENSE) · [CommonMods](https://github.com/CommonMods)
