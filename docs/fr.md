[English](../README.md) · Français

# F2 Snips

Appuyez sur F2 pour enregistrer une capture et la copier dans le presse-papiers. Ouvrez la galerie avec Ctrl + Maj + G pour la recadrer ou tracer des flèches.

![F2 Snips](./preview.png)

## Utilisation

Pour cacher les coordonnées ou le chat, activez le mode de masquage avant la capture. Le fichier PNG d’origine est conservé.

## Compilation et tests

En développement. Aucun fichier n’est encore publié. Installez le mod côté client. Avec Fabric, ajoutez la version de Fabric API qui correspond à votre jeu.

Minecraft Java Edition 1.20.1 (Fabric, Forge) · 1.21.1, 1.21.11, 26.1.2, 26.2, 26.3, 26.4, 26.4.1 (Fabric, NeoForge)

[Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) · [Gradle](testing.md)

```sh
./gradlew check
./gradlew -p loaders/fabric -Pmc=1.20.1 build
```

[Signaler un problème](https://github.com/CommonMods/f2-snips/issues) · [MIT](../LICENSE) · [CommonMods](https://github.com/CommonMods)
