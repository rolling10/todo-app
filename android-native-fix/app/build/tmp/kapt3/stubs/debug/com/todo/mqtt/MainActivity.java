package com.todo.mqtt;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000^\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010!\n\u0002\u0010$\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0010\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\b\u0010&\u001a\u00020\'H\u0002J\u0018\u0010(\u001a\u00020\u00102\u0006\u0010)\u001a\u00020\u00042\u0006\u0010*\u001a\u00020\u0017H\u0002J\b\u0010+\u001a\u00020\'H\u0002J\b\u0010,\u001a\u00020\'H\u0002J\u0012\u0010-\u001a\u00020\'2\b\u0010.\u001a\u0004\u0018\u00010/H\u0014J\b\u00100\u001a\u00020\'H\u0014J\b\u00101\u001a\u00020\'H\u0002J\b\u00102\u001a\u00020\'H\u0002J\b\u00103\u001a\u00020\'H\u0002J\b\u00104\u001a\u00020\'H\u0002J\b\u00105\u001a\u00020\'H\u0002J\b\u00106\u001a\u00020\'H\u0002J\u0010\u00107\u001a\u00020\'2\u0006\u00108\u001a\u00020\u0004H\u0002J0\u00109\u001a\u00020\'2\u0006\u0010)\u001a\u00020\u00042\u0006\u0010*\u001a\u00020\u00172\u0006\u0010:\u001a\u00020\u00042\u0006\u0010;\u001a\u00020\u00172\u0006\u0010<\u001a\u00020\u0010H\u0002J\b\u0010=\u001a\u00020\'H\u0002J\b\u0010>\u001a\u00020\'H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082D\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082D\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082D\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0082D\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0082D\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0082D\u00a2\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0004X\u0082D\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\fX\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u0004X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0014X\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0004X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0017X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\u0017X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u0010X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\u0004X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\u001cX\u0082.\u00a2\u0006\u0002\n\u0000R\u001b\u0010\u001d\u001a\u00020\u00178BX\u0082\u0084\u0002\u00a2\u0006\f\n\u0004\b \u0010!\u001a\u0004\b\u001e\u0010\u001fR \u0010\"\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020%0$0#X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006?"}, d2 = {"Lcom/todo/mqtt/MainActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "KEY_HOST", "", "KEY_PORT", "KEY_QOS", "KEY_RETAINED", "KEY_TODOS", "KEY_TOPIC", "PREFS_NAME", "btnAddTodo", "Landroid/widget/Button;", "btnSendMqtt", "currentTab", "isConnected", "", "listView", "Landroid/widget/ListView;", "mqttClient", "Lorg/eclipse/paho/client/mqttv3/MqttClient;", "mqttHost", "mqttPort", "", "mqttQos", "mqttRetained", "mqttTopic", "tabIndicator", "Landroid/view/View;", "tabWidth", "getTabWidth", "()I", "tabWidth$delegate", "Lkotlin/Lazy;", "todos", "", "", "", "autoConnectMqtt", "", "connectMqtt", "host", "port", "loadSettings", "loadTodos", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onDestroy", "saveSettings", "saveTodos", "sendToMqtt", "showAddTodoDialog", "showClearConfirmDialog", "showMqttSettings", "switchTab", "tab", "testMqttConnection", "topic", "qos", "retained", "updateConnectButtonStatus", "updateListView", "app_debug"})
public final class MainActivity extends androidx.appcompat.app.AppCompatActivity {
    private org.eclipse.paho.client.mqttv3.MqttClient mqttClient;
    @org.jetbrains.annotations.NotNull
    private final java.util.List<java.util.Map<java.lang.String, java.lang.Object>> todos = null;
    private android.widget.ListView listView;
    private android.widget.Button btnSendMqtt;
    private android.widget.Button btnAddTodo;
    @org.jetbrains.annotations.NotNull
    private java.lang.String mqttHost = "";
    private int mqttPort = 1883;
    @org.jetbrains.annotations.NotNull
    private java.lang.String mqttTopic = "todo/tasks";
    private int mqttQos = 1;
    private boolean mqttRetained = false;
    private boolean isConnected = false;
    @org.jetbrains.annotations.NotNull
    private final java.lang.String PREFS_NAME = "TodoAppPrefs";
    @org.jetbrains.annotations.NotNull
    private final java.lang.String KEY_HOST = "host";
    @org.jetbrains.annotations.NotNull
    private final java.lang.String KEY_PORT = "port";
    @org.jetbrains.annotations.NotNull
    private final java.lang.String KEY_TOPIC = "topic";
    @org.jetbrains.annotations.NotNull
    private final java.lang.String KEY_QOS = "qos";
    @org.jetbrains.annotations.NotNull
    private final java.lang.String KEY_RETAINED = "retained";
    @org.jetbrains.annotations.NotNull
    private final java.lang.String KEY_TODOS = "todos";
    @org.jetbrains.annotations.NotNull
    private java.lang.String currentTab = "todo";
    private android.view.View tabIndicator;
    @org.jetbrains.annotations.NotNull
    private final kotlin.Lazy tabWidth$delegate = null;
    
    public MainActivity() {
        super();
    }
    
    private final int getTabWidth() {
        return 0;
    }
    
    @java.lang.Override
    protected void onCreate(@org.jetbrains.annotations.Nullable
    android.os.Bundle savedInstanceState) {
    }
    
    private final void switchTab(java.lang.String tab) {
    }
    
    private final void loadSettings() {
    }
    
    private final void saveSettings() {
    }
    
    private final void updateConnectButtonStatus() {
    }
    
    private final void loadTodos() {
    }
    
    private final void saveTodos() {
    }
    
    private final void autoConnectMqtt() {
    }
    
    private final void showClearConfirmDialog() {
    }
    
    private final void showAddTodoDialog() {
    }
    
    private final void showMqttSettings() {
    }
    
    private final void testMqttConnection(java.lang.String host, int port, java.lang.String topic, int qos, boolean retained) {
    }
    
    private final boolean connectMqtt(java.lang.String host, int port) {
        return false;
    }
    
    private final void sendToMqtt() {
    }
    
    private final void updateListView() {
    }
    
    @java.lang.Override
    protected void onDestroy() {
    }
}