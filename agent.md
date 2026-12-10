# Agent 开发规范

- **构建与验证**：不需要进行本地编译打包 Debug APK 版本（无需执行 `assembleDebug`），只需要验证代码完整不报错即可（例如运行 `.\gradlew.bat compileDebugKotlin` 或静态检查）。
