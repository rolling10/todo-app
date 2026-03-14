# Todo App - Android Native

一个原生Android待办事项应用，支持MQTT消息推送功能。

## 功能特性

- ✅ 待办事项管理（添加、完成、删除）
- ✅ 事项状态分类（待办、已办、过期）
- ✅ 数据持久化存储（关闭应用后数据不丢失）
- ✅ MQTT消息推送
- ✅ 自动连接MQTT服务器
- ✅ 自定义MQTT设置（服务器地址、端口、Topic、QOS等级、Retain选项）
- ✅ 清空已办/过期事项

## 界面说明

### 选项卡
- **待办**：显示未完成的待办事项，支持添加、完成、删除操作
- **已办**：显示已完成的事项，支持还原、删除、清空操作
- **过期**：显示已过期的事项，支持还原、清空操作

### 底部按钮
- **+**：添加待办事项（仅在待办选项卡显示）
- **🗑️**：清空当前选项卡的事项（仅在已办/过期选项卡显示）
- **发送到MQTT**：发送待办事项到MQTT服务器（仅在待办选项卡且MQTT已连接时可点击）
- **设置**：配置MQTT服务器参数

## MQTT配置

默认配置：
- 服务器地址：broker.emqx.io
- 端口：1883
- Topic：todo/tasks
- QOS等级：1
- Retain：false

可通过设置按钮修改MQTT连接参数。

## 构建说明

### 环境要求
- Android Studio Arctic Fox 或更高版本
- JDK 8 或更高版本
- Android SDK API 21+ (Android 5.0+)

### 编译命令

```bash
cd android-native-fix
./gradlew assembleDebug
```

Windows系统使用：
```bash
cd android-native-fix
gradlew.bat assembleDebug
```

### 安装APK

编译完成后，APK文件位于：
```
app/build/outputs/apk/debug/app-debug.apk
```

可通过adb安装：
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

## 开发说明

### 主要文件结构
```
app/src/main/java/com/todo/mqtt/
└── MainActivity.kt          # 主Activity，包含所有业务逻辑

app/src/main/res/layout/
├── activity_main.xml        # 主界面布局
├── dialog_add_todo.xml      # 添加待办事项对话框
├── dialog_mqtt.xml          # MQTT设置对话框
└── item_todo.xml            # 待办事项列表项布局

app/src/main/res/drawable/
├── gradient_btn_bg.xml      # 渐变按钮背景
└── circle_btn_bg.xml        # 圆形按钮背景
```

### 依赖库
- Eclipse Paho MQTT Client
- AndroidX
- Kotlin Coroutines

## 数据存储

待办事项通过SharedPreferences持久化存储，存储格式为JSON字符串。

## 许可证

本项目仅供学习交流使用。
