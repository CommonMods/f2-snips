[English](../README.md) · Русский

# F2 Snips

Нажмите F2, чтобы сохранить снимок и скопировать его в буфер обмена. Откройте галерею сочетанием Ctrl + Shift + G, чтобы обрезать изображение или добавить стрелки.

![F2 Snips](./preview.png)

## Как пользоваться

Чтобы скрыть координаты или чат, включите режим маскирования перед съёмкой. Исходный PNG останется на диске.

## Сборка и проверка

В разработке. Файлов для установки пока нет. Установите мод на клиент. Для Fabric также понадобится Fabric API для вашей версии игры.

Minecraft Java Edition 1.20.1 (Fabric, Forge) · 1.21.1, 1.21.11, 26.1.2, 26.2, 26.3, 26.4, 26.4.1 (Fabric, NeoForge)

[Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) · [Gradle](testing.md)

```sh
./gradlew check
./gradlew -p loaders/fabric -Pmc=1.20.1 build
```

[Сообщить об ошибке](https://github.com/CommonMods/f2-snips/issues) · [MIT](../LICENSE) · [CommonMods](https://github.com/CommonMods)
