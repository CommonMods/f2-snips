<img src="common/src/main/resources/assets/f2_snips/icon.png" width="72" align="right" alt="">

# F2 Snips

Press **F2** to save a Minecraft screenshot and copy it to the clipboard. Open the gallery with **Ctrl + Shift + G** to crop a shot, draw an arrow or cover private details.

[日本語](docs/ja.md) · [Português do Brasil](docs/pt-BR.md) · [Deutsch](docs/de.md) · [Español](docs/es.md) · [Français](docs/fr.md) · [简体中文](docs/zh-CN.md) · [한국어](docs/ko.md) · [Русский](docs/ru.md) · [Tiếng Việt](docs/vi.md)

![Cropping a Minecraft screenshot, adding an arrow and covering the world seed](docs/demo.gif)

[View a still screenshot](docs/preview.png)

## Before you share

- **Auto-copy** puts each new capture on your clipboard.
- **Review first** waits for you to choose **Copy**.
- **Cover first** requires a cover before export. Select this mode **before** taking a sensitive screenshot. Check the covered area after changing resolution or GUI scale.

The original PNG stays in the screenshots folder, including any details you covered in the edited copy. **Save copy** writes another file. No image is uploaded.

The gallery reads up to 500 recent PNG files, with a 36-megapixel limit per image. To change the gallery key, edit `galleryKey` in `config/f2_snips.properties`. Set it to `0` to disable the shortcut. If clipboard access fails, use **Save copy**. On Linux, install `wl-clipboard` for Wayland or `xclip` for X11.

## Installation and development status

| Minecraft Java Edition | Build targets |
| --- | --- |
| 1.20.1 | Fabric, Forge |
| 1.21.1, 1.21.11 | Fabric, NeoForge |
| 26.1.2, 26.2, 26.3 | Fabric, NeoForge |
| 26.4, 26.4.1 | Fabric, NeoForge (beta loader) |

These are development builds. No public release is available yet. A green build confirms compilation and packaging. Check [the test notes](docs/testing.md) before trying a development JAR.

Use an isolated game instance with the matching loader. Place the matching JAR in its `mods` folder. Fabric also requires [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) for the same game version. This client mod does not require a server installation. See [Quilt compatibility notes for 1.20.1](docs/testing.md#tested-combinations).

Run `./gradlew check` for unit tests. To build the 1.20.1 Fabric client, run `./gradlew -p loaders/fabric -Pmc=1.20.1 build` with Gradle running on JDK 25 and a JDK 17 toolchain available. On Windows use `gradlew.bat` in place of `./gradlew`. The JAR appears in `loaders/fabric/build/libs`.

## Feedback and license

[Report a problem](https://github.com/CommonMods/f2-snips/issues) with the game version and steps to reproduce it. [Contributions](https://github.com/CommonMods/.github/blob/main/CONTRIBUTING.md) are welcome.

[MIT](LICENSE) · [CommonMods](https://github.com/CommonMods) · Modpacks may include this mod with its license notice.

*Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.*
