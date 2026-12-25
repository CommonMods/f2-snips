[English](../README.md) · 日本語

# F2 Snips

F2 で撮影すると、画像を保存し、クリップボードにコピーします。Ctrl + Shift + G でギャラリーを開き、切り抜きや矢印の追加ができます。

![F2 Snips](./preview.png)

## 使い方

座標やチャットを隠すときは、撮影前に塗りつぶしを必須にするモードに切り替えます。元の PNG はそのまま残ります。

## ビルドと動作確認

開発版です。公開用ファイルはまだ配布していません。 クライアント側に導入します。Fabric では対象バージョンの Fabric API も必要です。

Minecraft Java Edition 1.20.1 (Fabric, Forge) · 1.21.1, 1.21.11, 26.1.2, 26.2, 26.3, 26.4, 26.4.1 (Fabric, NeoForge)

[Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) · [Gradle](testing.md)

```sh
./gradlew check
./gradlew -p loaders/fabric -Pmc=1.20.1 build
```

[不具合を報告](https://github.com/CommonMods/f2-snips/issues) · [MIT](../LICENSE) · [CommonMods](https://github.com/CommonMods)
