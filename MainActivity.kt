package com.todo.mqtt

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import org.eclipse.paho.client.mqttv3.*
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var mqttClient: MqttClient
    private val todos = mutableListOf<Map<String, Any>>()
    private lateinit var listView: ListView
    private lateinit var btnSendMqtt: Button
    private lateinit var btnAddTodo: Button

    private var mqttHost = ""
    private var mqttPort = 1883
    private var mqttTopic = "todo/tasks"
    private var mqttQos = 1
    private var mqttRetained = false
    private var isConnected = false

    // SharedPreferences for saving settings
    private val PREFS_NAME = "TodoAppPrefs"
    private val KEY_HOST = "host"
    private val KEY_PORT = "port"
    private val KEY_TOPIC = "topic"
    private val KEY_QOS = "qos"
    private val KEY_RETAINED = "retained"
    private val KEY_TODOS = "todos"

    private var currentTab = "todo" // todo, done, expired
    private lateinit var tabIndicator: View
    private val tabWidth: Int by lazy { resources.displayMetrics.widthPixels / 3 }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        listView = findViewById(R.id.listView)
        tabIndicator = findViewById(R.id.tabIndicator)
        btnSendMqtt = findViewById(R.id.btnSendMqtt)
        btnAddTodo = findViewById(R.id.btnAddTodo)

        // 更新选项卡指示器宽度
        val params = tabIndicator.layoutParams
        params.width = tabWidth
        tabIndicator.layoutParams = params

        // 初始化按钮状态：发送按钮默认灰色不可点击
        updateConnectButtonStatus()

        // 加载保存的设置和待办事项
        loadSettings()
        loadTodos()

        // 延迟自动连接MQTT服务器，避免阻塞界面启动
        btnSendMqtt.postDelayed({
            autoConnectMqtt()
        }, 500)

        // 添加待办/清空按钮
        btnAddTodo.setOnClickListener {
            if (currentTab == "todo") {
                showAddTodoDialog()
            } else {
                showClearConfirmDialog()
            }
        }
        btnAddTodo.text = "+" // 初始化为添加图标

        // MQTT 设置按钮
        findViewById<Button>(R.id.btnMqttSettings).setOnClickListener {
            showMqttSettings()
        }

        // 发送到 MQTT 按钮
        findViewById<Button>(R.id.btnSendMqtt).setOnClickListener {
            sendToMqtt()
        }

        // 选项卡点击
        findViewById<Button>(R.id.tabTodo).setOnClickListener { switchTab("todo") }
        findViewById<Button>(R.id.tabDone).setOnClickListener { switchTab("done") }
        findViewById<Button>(R.id.tabExpired).setOnClickListener { switchTab("expired") }

        updateListView()
    }

    private fun switchTab(tab: String) {
        currentTab = tab

        // 更新选项卡文字颜色
        val tabTodo = findViewById<Button>(R.id.tabTodo)
        val tabDone = findViewById<Button>(R.id.tabDone)
        val tabExpired = findViewById<Button>(R.id.tabExpired)

        val activeColor = 0xFF667eea.toInt()
        val inactiveColor = 0xFF666666.toInt()

        tabTodo.setTextColor(if (tab == "todo") activeColor else inactiveColor)
        tabTodo.setTypeface(null, if (tab == "todo") android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL)

        tabDone.setTextColor(if (tab == "done") activeColor else inactiveColor)
        tabDone.setTypeface(null, if (tab == "done") android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL)

        tabExpired.setTextColor(if (tab == "expired") activeColor else inactiveColor)
        tabExpired.setTypeface(null, if (tab == "expired") android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL)

        // 移动指示器
        tabIndicator.translationX = when(tab) {
            "todo" -> 0f
            "done" -> tabWidth.toFloat()
            "expired" -> (tabWidth * 2).toFloat()
            else -> 0f
        }

        // 更新底部按钮
        btnAddTodo.text = if (tab == "todo") "+" else "🗑️"

        // 更新发送按钮状态
        updateConnectButtonStatus()

        updateListView()
    }

    private fun loadSettings() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        mqttHost = prefs.getString(KEY_HOST, "broker.emqx.io") ?: "broker.emqx.io"
        mqttPort = prefs.getInt(KEY_PORT, 1883)
        mqttTopic = prefs.getString(KEY_TOPIC, "todo/tasks") ?: "todo/tasks"
        mqttQos = prefs.getInt(KEY_QOS, 1)
        mqttRetained = prefs.getBoolean(KEY_RETAINED, false)
    }

    private fun saveSettings() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        editor.putString(KEY_HOST, mqttHost)
        editor.putInt(KEY_PORT, mqttPort)
        editor.putString(KEY_TOPIC, mqttTopic)
        editor.putInt(KEY_QOS, mqttQos)
        editor.putBoolean(KEY_RETAINED, mqttRetained)
        editor.apply()
    }

    private fun updateConnectButtonStatus() {
        if (::btnSendMqtt.isInitialized) {
            // 只有在待办选项卡时才允许发送，其他选项卡永远灰色不可点击
            if (currentTab == "todo" && isConnected) {
                btnSendMqtt.isEnabled = true
                btnSendMqtt.background = ContextCompat.getDrawable(this, R.drawable.gradient_btn_bg)
                btnSendMqtt.alpha = 1f
            } else {
                btnSendMqtt.isEnabled = false
                btnSendMqtt.setBackgroundColor(Color.parseColor("#CCCCCC"))
                btnSendMqtt.alpha = 0.6f
            }
        }
    }

    private fun loadTodos() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val todosJson = prefs.getString(KEY_TODOS, null)

        if (todosJson != null) {
            try {
                val jsonArray = JSONArray(todosJson)
                for (i in 0 until jsonArray.length()) {
                    val item = jsonArray.getJSONObject(i)
                    val todo = mutableMapOf<String, Any>()

                    todo["id"] = item.getLong("id")
                    todo["text"] = item.getString("text")
                    todo["dueDate"] = item.getLong("dueDate")
                    todo["status"] = item.getString("status")

                    if (item.has("deleted")) {
                        todo["deleted"] = item.getBoolean("deleted")
                    }

                    todos.add(todo)
                }
            } catch (e: Exception) {
                // 如果解析失败，使用空列表
            }
        }
    }

    private fun saveTodos() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()

        val jsonArray = JSONArray()
        for (todo in todos) {
            val item = org.json.JSONObject()
            item.put("id", todo["id"])
            item.put("text", todo["text"])
            item.put("dueDate", todo["dueDate"])
            item.put("status", todo["status"])

            if (todo.containsKey("deleted")) {
                item.put("deleted", todo["deleted"])
            }

            jsonArray.put(item)
        }

        editor.putString(KEY_TODOS, jsonArray.toString())
        editor.apply()
    }

    private fun autoConnectMqtt() {
        lifecycleScope.launch {
            try {
                val brokerUrl = "tcp://$mqttHost:$mqttPort"
                val clientId = "android_client_${System.currentTimeMillis()}"

                mqttClient = MqttClient(brokerUrl, clientId, MemoryPersistence())

                val options = MqttConnectOptions().apply {
                    isCleanSession = true
                    connectionTimeout = 10
                    keepAliveInterval = 60
                }

                mqttClient.connect(options)
                isConnected = true

                runOnUiThread {
                    updateConnectButtonStatus()
                }

            } catch (e: Exception) {
                isConnected = false
                runOnUiThread {
                    updateConnectButtonStatus()
                }
            }
        }
    }

    private fun showClearConfirmDialog() {
        val tabName = when(currentTab) {
            "done" -> "已办"
            "expired" -> "过期"
            else -> ""
        }

        android.app.AlertDialog.Builder(this)
            .setTitle("清空$tabName")
            .setMessage("确定要清空${tabName}吗？")
            .setPositiveButton("确定") { _, _ ->
                val statusToRemove = currentTab
                todos.removeAll { it["status"] == statusToRemove }
                saveTodos()
                updateListView()
                Toast.makeText(this, "已清空${tabName}", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun showAddTodoDialog() {
        val dialog = android.app.AlertDialog.Builder(this)
            .setTitle("添加待办事项")
            .setView(R.layout.dialog_add_todo)
            .setPositiveButton("保存", null)
            .setNegativeButton("取消", null)
            .create()

        dialog.show()

        val inputText = dialog.findViewById<EditText>(R.id.editTodoText)
        val btnPickDate = dialog.findViewById<Button>(R.id.btnPickDate)
        val btnSave = dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE)

        val calendar = Calendar.getInstance()
        // 默认设置为当天23:59:59
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        var selectedTime = calendar.timeInMillis

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        btnPickDate?.text = "截止日期: ${sdf.format(Date(selectedTime))}"

        btnPickDate?.setOnClickListener {
            // 只选择日期
            val dateListener = DatePickerDialog.OnDateSetListener { _, year, month, day ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, day)
                calendar.set(Calendar.HOUR_OF_DAY, 23)
                calendar.set(Calendar.MINUTE, 59)
                calendar.set(Calendar.SECOND, 59)
                selectedTime = calendar.timeInMillis
                btnPickDate?.text = "截止日期: ${sdf.format(Date(selectedTime))}"
            }
            DatePickerDialog(this, dateListener, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        btnSave.setOnClickListener {
            val text = inputText?.text.toString().trim() ?: ""

            if (text.isEmpty()) {
                Toast.makeText(this, "请输入待办事项", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                todos.add(mapOf(
                    "id" to System.currentTimeMillis(),
                    "text" to text,
                    "dueDate" to selectedTime,
                    "status" to "todo"
                ))
                saveTodos()
                updateListView()
                Toast.makeText(this@MainActivity, "添加成功", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }
    }

    private fun showMqttSettings() {
        val dialog = android.app.AlertDialog.Builder(this)
            .setTitle("MQTT 设置")
            .setView(R.layout.dialog_mqtt)
            .setPositiveButton("保存", null)
            .setNegativeButton("取消", null)
            .setNeutralButton("测试连接", null)
            .create()

        dialog.show()

        val inputHost = dialog.findViewById<EditText>(R.id.editHost)
        val inputPort = dialog.findViewById<EditText>(R.id.editPort)
        val inputTopic = dialog.findViewById<EditText>(R.id.editTopic)
        val spinnerQos = dialog.findViewById<Spinner>(R.id.spinnerQos)
        val checkRetained = dialog.findViewById<CheckBox>(R.id.checkRetained)

        // 设置QOS选项
        val qosOptions = arrayOf("0 - 最多一次", "1 - 至少一次", "2 - 只有一次")
        val qosAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, qosOptions)
        qosAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerQos?.adapter = qosAdapter
        spinnerQos?.setSelection(mqttQos)

        // 加载保存的设置
        inputHost?.setText(mqttHost)
        inputPort?.setText(mqttPort.toString())
        inputTopic?.setText(mqttTopic)
        checkRetained?.isChecked = mqttRetained

        dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE)?.setOnClickListener {
            val host = inputHost?.text.toString().trim() ?: ""
            val port = (inputPort?.text.toString().toIntOrNull() ?: 1883)
            val topic = inputTopic?.text.toString().trim() ?: "todo/tasks"
            val qos = spinnerQos?.selectedItemPosition ?: 1
            val retained = checkRetained?.isChecked ?: false

            if (host.isEmpty()) {
                Toast.makeText(this, "请输入主机地址", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 保存设置
            mqttHost = host
            mqttPort = port
            mqttTopic = topic
            mqttQos = qos
            mqttRetained = retained
            saveSettings()

            Toast.makeText(this, "设置已保存", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        dialog.getButton(android.app.AlertDialog.BUTTON_NEUTRAL)?.setOnClickListener {
            val host = inputHost?.text.toString().trim() ?: ""
            val port = (inputPort?.text.toString().toIntOrNull() ?: 1883)
            val topic = inputTopic?.text.toString().trim() ?: "todo/tasks"
            val qos = spinnerQos?.selectedItemPosition ?: 1
            val retained = checkRetained?.isChecked ?: false

            if (host.isEmpty()) {
                Toast.makeText(this, "请输入主机地址", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            testMqttConnection(host, port, topic, qos, retained)
        }
    }

    private fun testMqttConnection(host: String, port: Int, topic: String, qos: Int, retained: Boolean) {
        lifecycleScope.launch {
            try {
                val brokerUrl = "tcp://$host:$port"
                val clientId = "android_test_${System.currentTimeMillis()}"

                mqttClient = MqttClient(brokerUrl, clientId, MemoryPersistence())

                val options = MqttConnectOptions().apply {
                    isCleanSession = true
                    connectionTimeout = 10
                    keepAliveInterval = 60
                }

                mqttClient.connect(options)

                // 保存连接参数
                mqttHost = host
                mqttPort = port
                mqttTopic = topic
                mqttQos = qos
                mqttRetained = retained
                isConnected = true

                runOnUiThread {
                    Toast.makeText(this@MainActivity, "连接成功！", Toast.LENGTH_SHORT).show()
                    updateConnectButtonStatus()
                }

            } catch (e: Exception) {
                isConnected = false
                runOnUiThread {
                    Toast.makeText(this@MainActivity, "连接失败: ${e.message}", Toast.LENGTH_SHORT).show()
                    updateConnectButtonStatus()
                }
            }
        }
    }

    private fun connectMqtt(host: String, port: Int): Boolean {
        return try {
            val brokerUrl = "tcp://$host:$port"
            val clientId = "android_client_${System.currentTimeMillis()}"

            mqttClient = MqttClient(brokerUrl, clientId, MemoryPersistence())

            val options = MqttConnectOptions().apply {
                isCleanSession = true
                connectionTimeout = 10
                keepAliveInterval = 60
            }

            mqttClient.connect(options)
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun sendToMqtt() {
        if (!isConnected || !mqttClient.isConnected) {
            Toast.makeText(this, "请先测试连接成功", Toast.LENGTH_SHORT).show()
            return
        }

        // 只发送待办选项卡的事项（自动检查过期状态）
        val now = System.currentTimeMillis()
        var hasExpired = false
        todos.forEach { todo ->
            val dueDate = todo["dueDate"] as Long
            val status = todo["status"] as String
            if (status == "todo" && dueDate < now) {
                (todo as MutableMap)["status"] = "expired"
                hasExpired = true
            }
        }

        if (hasExpired) {
            saveTodos()
        }

        val todoToSend = todos.filter { it["status"] == "todo" }
        if (todoToSend.isEmpty()) {
            Toast.makeText(this, "没有待办事项可发送", Toast.LENGTH_SHORT).show()
            return
        }

        // 改为纯文本格式，每行一个事项
        val sdf = SimpleDateFormat("MM-dd", Locale.getDefault())
        val text = todoToSend.map {
            "${it["text"]} ${sdf.format(Date(it["dueDate"] as Long))}"
        }.joinToString("\n")

        try {
            val message = MqttMessage(text.toByteArray())
            message.qos = mqttQos
            message.setRetained(mqttRetained)
            mqttClient.publish(mqttTopic, message)
            Toast.makeText(this, "成功发送 ${todoToSend.size} 条待办事项", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "发送失败: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateListView() {
        val now = System.currentTimeMillis()

        // 根据当前选项卡筛选并更新状态
        val filteredItems = when(currentTab) {
            "todo" -> {
                // 自动检查过期的待办事项
                var hasExpired = false
                todos.forEach { todo ->
                    val dueDate = todo["dueDate"] as Long
                    val status = todo["status"] as String
                    if (status == "todo" && dueDate < now) {
                        (todo as MutableMap)["status"] = "expired"
                        hasExpired = true
                    }
                }
                if (hasExpired) {
                    saveTodos()
                }
                todos.filter { it["status"] == "todo" }
            }
            "done" -> todos.filter { it["status"] == "done" }
            "expired" -> todos.filter { it["status"] == "expired" }
            else -> emptyList()
        }

        val adapter = object : BaseAdapter() {
            override fun getCount(): Int = filteredItems.size
            override fun getItem(position: Int): Any = filteredItems[position]
            override fun getItemId(position: Int): Long = position.toLong()
            override fun getView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup?): android.view.View {
                val view = convertView ?: layoutInflater.inflate(R.layout.item_todo, parent, false)
                val todo = filteredItems[position] as Map<String, Any>

                view.findViewById<TextView>(R.id.tvTodoText).text = todo["text"] as String
                view.findViewById<TextView>(R.id.tvDueDate).text =
                    SimpleDateFormat("MM-dd", Locale.getDefault()).format(Date(todo["dueDate"] as Long))

                val btnDone = view.findViewById<Button>(R.id.btnDone)
                val btnDelete = view.findViewById<Button>(R.id.btnDelete)
                val tvTodoText = view.findViewById<TextView>(R.id.tvTodoText)
                val tvDueDate = view.findViewById<TextView>(R.id.tvDueDate)

                // 根据选项卡显示不同按钮
                when (currentTab) {
                    "todo" -> {
                        // 待办：显示完成(√)和删除按钮
                        btnDone.visibility = View.VISIBLE
                        btnDone.text = "✓"
                        btnDone.setBackgroundColor(0xFF2ED573.toInt())

                        // 取消划线效果
                        tvTodoText.paintFlags = tvTodoText.paintFlags and android.graphics.Paint.STRIKE_THRU_TEXT_FLAG.inv()
                        tvTodoText.alpha = 1f
                        tvDueDate.alpha = 1f

                        btnDone.setOnClickListener {
                            (todo as MutableMap)["status"] = "done"
                            saveTodos()
                            updateListView()
                        }

                        btnDelete.setOnClickListener {
                            // 删除后添加删除标记，显示划线
                            (todo as MutableMap)["deleted"] = true
                            saveTodos()
                            tvTodoText.paintFlags = tvTodoText.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
                            tvTodoText.alpha = 0.5f
                            tvDueDate.alpha = 0.5f
                            btnDelete.visibility = View.GONE
                        }
                    }
                    "done" -> {
                        // 已办：显示还原(↩)和删除按钮
                        btnDone.visibility = View.VISIBLE
                        btnDone.text = "↩"
                        btnDone.setBackgroundColor(0xFFFFA502.toInt())

                        // 恢复按钮：移至待办
                        btnDone.setOnClickListener {
                            (todo as MutableMap)["status"] = "todo"
                            saveTodos()
                            updateListView()
                        }

                        // 删除按钮：移除事项
                        btnDelete.setOnClickListener {
                            todos.remove(todo)
                            saveTodos()
                            updateListView()
                        }
                    }
                    "expired" -> {
                        // 过期：只显示还原按钮
                        btnDone.visibility = View.VISIBLE
                        btnDone.text = "↩"
                        btnDone.setBackgroundColor(0xFFFFA502.toInt())

                        btnDone.setOnClickListener {
                            (todo as MutableMap)["status"] = "todo"
                            saveTodos()
                            updateListView()
                        }

                        btnDelete.visibility = View.GONE
                    }
                }

                return view
            }
        }
        listView.adapter = adapter
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            if (::mqttClient.isInitialized && mqttClient.isConnected) {
                mqttClient.disconnect()
            }
        } catch (e: Exception) {}
    }
}
