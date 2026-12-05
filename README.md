# Arona

Arona 可以把一个常用网站变成 Android 桌面上的独立入口。设置一次，就能像打开普通应用一样打开这个网站。

## 适合什么时候用

如果你每天都会打开同一个网址，比如查课表、看工作看板，或管理家里的设备，可以把它交给 Arona。需要看一眼时，点一下桌面图标就能进去，省去在浏览器里找书签或切换标签页的步骤。

浏览时，内容区留给网站本身。网页按钮和链接照常使用，系统返回键会优先沿网页历史后退。

## 安装和使用

1. 下载并安装 `Arona.apk`。 [下载页面](https://github.com/saki-ccp/Arona/releases/latest)
2. 首次打开时输入网址，点「保存并打开」。
3. 以后轻点 Arona 图标打开网站。想换网址时，可在支持应用快捷菜单的桌面上长按图标，选择「更改网址」。

网页加载时会显示进度提示，加载失败时可以重试。网页按原始字号显示，支持双指缩放。

## 构建

使用 JDK 17 和 Android SDK 34，然后在项目目录运行下面的 Gradle 任务。

```powershell
.\gradlew.bat :app:assembleRelease :app:lintRelease
```

输出为 `app/build/outputs/apk/release/Arona.apk`。项目的 Release 构建使用本机调试签名，覆盖安装需要和已安装版本使用相同的签名。

## 许可证

源码采用 [MIT 许可证](LICENSE)。应用图标和插画素材保留各自的权利。
