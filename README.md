<div align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" alt="Arona 应用图标" width="120" />
  <h1>Arona</h1>
  <p>基于 Android WebView 的轻量级网页快捷访问应用。</p>
</div>

## 下载

`Arona.apk` 可在 GitHub Releases 下载。 [最新版本](https://github.com/saki-ccp/Arona/releases/latest)

## 项目说明

Arona 支持将一个固定网址配置为应用的启动页，通过独立的桌面图标访问。

## 适用场景

适用于校园系统、工作看板和设备管理面板等访问频率较高的网页，可减少从浏览器书签或标签页中查找目标页面的步骤。

## 核心功能

| 功能 | 说明 |
| --- | --- |
| 桌面入口 | 保存启动网址后，可通过应用图标访问网站。 |
| 网址配置 | 在支持应用快捷菜单的桌面上，长按图标即可进入网址配置。 |
| 网页导航 | 内容区域用于显示网页，保留网页内链接，系统返回键优先沿网页历史后退。 |
| 加载反馈 | 显示加载状态，加载失败后可重试或更改网址。 |
| 网页显示 | 按网页原始字号显示，支持双指缩放。 |

## 使用方式

首次启动后输入网址并选择「保存并打开」。更换网址时，长按桌面图标并选择「更改网址」。

## 构建

使用 JDK 17 和 Android SDK 34，然后在项目目录运行下面的 Gradle 任务。

```powershell
.\gradlew.bat :app:assembleRelease :app:lintRelease
```

输出为 `app/build/outputs/apk/release/Arona.apk`。项目的 Release 构建使用本机调试签名，覆盖安装需要和已安装版本使用相同的签名。

## 许可证

源码采用 [MIT 许可证](LICENSE)。应用图标和插画素材保留各自的权利。
