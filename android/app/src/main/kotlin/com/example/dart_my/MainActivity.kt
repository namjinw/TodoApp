package com.example.dart_my

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.example.dart_my.helper.AlarmHelper
import com.example.dart_my.model.TodoModel
import com.example.dart_my.receiver.RefreshReceiver
import com.example.dart_my.service.EveryService
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

class MainActivity : FlutterActivity() {
    private val alarmHelper: AlarmHelper = AlarmHelper(this)


    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)

        // 파일 저장, 알림 예약 등 네이티브 코드 구현
        MethodChannel(
            flutterEngine.dartExecutor.binaryMessenger, "kotlin"
        ).setMethodCallHandler { call, result ->
            when (call.method) {
                "toast" -> {
                    val text = call.argument<String>("text")!!
                    showToast(text)
                    result.success(null)
                }
                "save" -> {
                    val text = call.argument<String>("text")!!
                    result.success(null)
                }
                // 오늘의 할일 Flutter에서 받아야함
                // 제목-할일
                "start-service" -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        if (Util.checkPermission(this, Manifest.permission.POST_NOTIFICATIONS)) {
                            showToast("알림 권한을 허용해주세요.")
                            Util.requestPermission(
                                this,
                                arrayOf(Manifest.permission.POST_NOTIFICATIONS)
                            )
                            result.success(null)
                        }
                    }

                    // 전달 객체 생성
                    val list = call.argument<List<Map<String, Any>>>("todos") ?: emptyList()
                    val todos = list.map { TodoModel.parseTodo(it) }

                    val intent = Intent(this, EveryService::class.java)

                    val title: String =
                        if (todos.isEmpty()) "오늘의 할일은 없어요" else "오늘의 할일 ${todos.size}개"

                    var content = ""
                    for ((index, t) in todos.withIndex()) {
                        if (index > 0) content += "\n"
                        content += "${index + 1}. ${t.content}"
                    }

                    intent.apply {
                        putExtra(
                            "title",
                            title
                        )
                        putExtra("content", content)
                    }

                    ContextCompat.startForegroundService(this, intent)
                    val p = alarmHelper.pending(0, Intent(context, RefreshReceiver::class.java))
                    alarmHelper.tomorrowRefresh(p)

                    result.success(null)
                }

                "stop-service" -> {
                    val intent = Intent(this, EveryService::class.java)
                    stopService(intent)
                    val p = Intent(context, RefreshReceiver::class.java)
                    alarmHelper.cancel(0, p)
                    result.success(null)
                }

                "status-service" -> {
                    result.success(Util.isActiveService)
                }

                "notification" -> {
                    val title = call.argument<String>("text")!!
                    val content = call.argument<String>("text")!!
                    result.success(null)
                }

            }
        }
    }

    fun showToast(text: String) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show()
    }


}
