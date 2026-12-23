# QuizGate

打开指定电商或外卖应用前，先做一道乘法题。答对后 60 秒内可进入该应用，答错三次回桌面。

## 启用

1. 安装 `app-debug.apk`。
2. 打开系统设置，进入无障碍，找到 QuizGate，开启服务。
3. 打开美团、饿了么、京东、拼多多、淘宝、闲鱼、大众点评等应用，会先弹出题目。

## 修改目标应用

编辑 `app/src/main/java/com/example/quizgate/QuizGateService.java` 中的 `TARGETS` 数组，重新构建。

## 构建

推送代码后，在 GitHub Actions 运行 `Build QuizGate`，下载 `QuizGate-debug` 产物。
