# 可搜索的脚本 API 文档

本站用 JDK 17 的 Javadoc 从源码生成。顶部搜索支持脚本对象、方法、重载及字段。`CustomNpc` 汇总 `e.npc` 的扩展方法，`World` 汇总 `e.npc.getWorld()` 返回对象的扩展方法，`ImmersiveBossAPI` 对应通过 `Java.type(...)` 导入的静态类。

## 本地生成

使用 **JDK 17**，保留仓库中的 `libs/` 依赖。在仓库根目录运行：

```powershell
.\gradlew.bat -PwithoutOptionalMods scriptApiDocs
```

Linux / macOS 用 `bash ./gradlew -PwithoutOptionalMods scriptApiDocs`。在浏览器中打开 `build/docs/script-api/index.html`。首次生成可能需要下载 Forge 和映射依赖；不需要启动 Minecraft。`build/` 是生成产物，不提交。

## 在 GitHub Pages 上线

1. 在仓库的 **Settings → Pages → Build and deployment**，把 **Source** 设为 **GitHub Actions**。
2. 把文档、工作流及要公开的 API 源码推送至 `ce-addon`。相关文件变动会触发 `Script API reference` 工作流。工作流也在默认分支上时，可在 **Actions** 中选择 `ce-addon` 手动运行。
3. 工作流成功后，从部署任务的 `github-pages` 环境打开页面地址。项目站点为 <https://sweda666.github.io/CNPC-ImmersiveBoss/>。

如果仓库为 `github-pages` 环境设置了部署分支限制，请允许 `ce-addon`。分支上的 Java 源码和 `gradle.properties` 决定公开的签名与版本；本地未推送的接口不会出现在站上。

## 维护

- 签名和方法说明来自 `src/main/java/sweda/cnpc_immersiveboss/api/` 下的实际接口和静态类。
- `build.gradle` 中的 `scriptApiViewTypes` 定义脚本对象与扩展接口的对应关系。`generateScriptApiViews` 把它们汇总成 `build/generated/script-api/` 下的文档源码。独立的静态类、事件和回调列在 `scriptApiDocs` 的 `scriptTypes` 中。
- 概览首句来自 `docs/api/overview.html`，Javadoc 自动列出此次生成的全部程序包。包目录下方的扩展阅读来自 `docs/api/further-reading.html`。
