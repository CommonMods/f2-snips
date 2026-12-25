[English](../README.md) · 한국어

# F2 Snips

F2를 누르면 스크린샷이 저장되고 클립보드에 복사됩니다. Ctrl + Shift + G로 갤러리를 열어 사진을 자르거나 화살표를 그리세요.

![F2 Snips](./preview.png)

## 사용 방법

좌표나 채팅을 숨기려면 촬영 전에 가리기 모드를 켜세요. 원본 PNG는 그대로 남습니다.

## 빌드 및 테스트

개발 중이며 아직 배포 파일이 없습니다. 클라이언트에 설치하세요. Fabric을 사용한다면 게임 버전에 맞는 Fabric API도 설치하세요.

Minecraft Java Edition 1.20.1 (Fabric, Forge) · 1.21.1, 1.21.11, 26.1.2, 26.2, 26.3, 26.4, 26.4.1 (Fabric, NeoForge)

[Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) · [Gradle](testing.md)

```sh
./gradlew check
./gradlew -p loaders/fabric -Pmc=1.20.1 build
```

[문제 신고](https://github.com/CommonMods/f2-snips/issues) · [MIT](../LICENSE) · [CommonMods](https://github.com/CommonMods)
