# Arona

Arona 是一个 Android 网页入口。保存一个常用网址后，轻点桌面图标即可打开该网站。

## 安装和使用

在仓库的 Releases 中下载 `Arona.apk`。首次打开时输入网址，点「保存并打开」。在支持应用快捷菜单的桌面上，可以长按 Arona 图标并选择「更改网址」。

网页加载时会显示进度提示，加载失败时可以重试。网页按原始字号显示，支持双指缩放。

## 构建

使用 JDK 17 和 Android SDK 34。在项目目录执行：

```powershell
.\gradlew.bat :app:assembleRelease :app:lintRelease
```

输出为 `app/build/outputs/apk/release/Arona.apk`。项目的 Release 构建使用本机调试签名，覆盖安装需要和已安装版本使用相同的签名。

## 许可证

源码采用 [MIT 许可证](LICENSE)。应用图标和插画素材保留各自的权利。
