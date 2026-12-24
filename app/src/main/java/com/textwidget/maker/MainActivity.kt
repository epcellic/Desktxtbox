package com.textwidget.maker

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.textwidget.maker.data.WidgetConfig
import com.textwidget.maker.data.WidgetRepository
import com.textwidget.maker.ui.WidgetMakerScreen
import com.textwidget.maker.ui.theme.TextWidgetMakerTheme
import com.textwidget.maker.widget.WidgetRenderer

class MainActivity : ComponentActivity() {

    private lateinit var repository: WidgetRepository

    private var configs by mutableStateOf<List<WidgetConfig>>(emptyList())
    private var bindingCounts by mutableStateOf<Map<String, Int>>(emptyMap())
    private var editingConfig by mutableStateOf<WidgetConfig?>(null)
    private var configureAppWidgetId by mutableStateOf(AppWidgetManager.INVALID_APPWIDGET_ID)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        repository = WidgetRepository(this)
        refreshState()
        handleIncomingIntent(intent)

        setContent {
            TextWidgetMakerTheme {
                WidgetMakerScreen(
                    configs = configs,
                    bindingCounts = bindingCounts,
                    editingConfig = editingConfig,
                    isConfigureMode = configureAppWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID,
                    onCreateNew = {
                        val nextIndex = configs.size + 1
                        editingConfig = WidgetConfig(name = "文字组件 $nextIndex")
                    },
                    onOpenEditor = { config ->
                        editingConfig = config
                    },
                    onCloseEditor = {
                        editingConfig = null
                    },
                    onSaveConfig = { updated, shouldPin ->
                        val normalized = updated.copy(
                            name = updated.name.trim().ifBlank { "未命名组件" }
                        )
                        repository.saveConfig(normalized)

                        if (configureAppWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                            completeWidgetConfigure(normalized)
                            return@WidgetMakerScreen
                        }

                        WidgetRenderer.updateAllInstancesForConfig(this, normalized.id)
                        refreshState()

                        if (shouldPin) {
                            pinConfigToDesktop(normalized)
                            editingConfig = normalized
                        } else {
                            Toast.makeText(this, "已保存并同步到桌面", Toast.LENGTH_SHORT).show()
                            editingConfig = null
                        }
                    },
                    onDeleteConfig = { target ->
                        repository.deleteConfig(target.id)
                        refreshState()
                        Toast.makeText(this, "已删除「${target.name}」", Toast.LENGTH_SHORT).show()
                    },
                    onPinToDesktop = { target ->
                        pinConfigToDesktop(target)
                    },
                    onImportFont = { uri ->
                        repository.importCustomFont(uri)
                    },
                    onSelectForConfigure = { selected ->
                        completeWidgetConfigure(selected)
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshState()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        refreshState()
        handleIncomingIntent(intent)
    }

    private fun refreshState() {
        configs = repository.getAllConfigs()
        val activeIds = WidgetRenderer.getAllActiveAppWidgetIds(this)
        bindingCounts = repository.getBindingCountMap(activeIds)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        val action = intent.action

        if (action == AppWidgetManager.ACTION_APPWIDGET_CONFIGURE) {
            val appWidgetId = intent.getIntExtra(
                AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID
            )
            if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                configureAppWidgetId = appWidgetId
                setResult(RESULT_CANCELED, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId))

                // If reconfiguring an already-bound widget, jump directly to its editor
                val boundConfigId = repository.getConfigIdForAppWidget(appWidgetId)
                val boundConfig = boundConfigId?.let { repository.getConfig(it) }
                if (boundConfig != null) {
                    editingConfig = boundConfig
                } else if (configs.isEmpty()) {
                    editingConfig = WidgetConfig(name = "文字组件 1")
                }
            }
            return
        }

        if (action == WidgetRenderer.ACTION_EDIT_WIDGET) {
            configureAppWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
            val configId = intent.getStringExtra(WidgetRenderer.EXTRA_CONFIG_ID)
            val appWidgetId = intent.getIntExtra(
                AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID
            )
            val resolvedId = configId ?: if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                repository.getConfigIdForAppWidget(appWidgetId)
            } else null

            val target = resolvedId?.let { repository.getConfig(it) }
            if (target != null) {
                editingConfig = target
            } else if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                // Widget existed on desktop but config was deleted -> let user create & rebind seamlessly
                configureAppWidgetId = appWidgetId
                editingConfig = WidgetConfig(name = "文字组件 ${configs.size + 1}")
            }
        }
    }

    private fun completeWidgetConfigure(config: WidgetConfig) {
        val appWidgetId = configureAppWidgetId
        if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            repository.bindAppWidget(appWidgetId, config.id)
            WidgetRenderer.updateSingleAppWidget(this, appWidgetId)
            val resultIntent = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            setResult(RESULT_OK, resultIntent)
            Toast.makeText(this, "已应用到桌面", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun pinConfigToDesktop(config: WidgetConfig) {
        val requested = WidgetRenderer.requestPinWidgetToHomeScreen(this, config)
        if (requested) {
            Toast.makeText(this, "请在系统弹窗中确认添加到桌面", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "当前桌面不支持自动发送，请在桌面长按添加「Desktxtbox」", Toast.LENGTH_LONG).show()
        }
    }
}
