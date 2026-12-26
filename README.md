# UnicodePadX

一个 MIUIX 安卓字符工具：输入 Unicode 码位显示字符、字符转码位、导入字体查看全部字符（按 Unicode 分区）、手绘造字 / 部件拼字（含 zi.tools 组字）等。

- minSdk 24 / targetSdk 36 / compileSdk 37
- Kotlin + Jetpack Compose + MIUIX KMP + material-color-utilities（TonalSpot）

## 构建

```bash
./gradlew assembleMiuixDebug
```

APK 输出：`app/build/outputs/apk/miuix/debug/app-miuix-debug.apk`

## 发布新版本

1. 改 `app/build.gradle` 的 `versionName` / `versionCode`
2. 打 tag 并推送：`git tag v1.44 && git push origin v1.44`
3. GitHub Actions 会自动编译并把 APK 上传到 Releases（`.github/workflows/build.yml`）
