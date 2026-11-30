package com.example.dart_my.service

import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import com.example.dart_my.Util
import com.example.dart_my.helper.NotificationHelper

class EveryService : Service() {
    private lateinit var notificationHelper: NotificationHelper

    override fun onBind(p0: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent != null) {
            val title = intent.getStringExtra("title")!!
            val content = intent.getStringExtra("content")!!

            Log.d("foreground-service", "서비스 시작")
            Util.isActiveService = true

            // MainActivity에서 받은 intent를 통해 서비스 재호출
            val pendingIntent = PendingIntent.getService(
                this,
                1,
                intent,
                // 내용 변경 금지 or 기존 것 갱신
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            // setDeleteIntent: 사용자가 알림을 지웠을 때 실행할 PendingIntent 등록하는 함수
            startForeground(
                9999,
                notificationHelper.createNotification(title, content).setDeleteIntent(pendingIntent)
                    .build()
            )
        }


        return START_NOT_STICKY
    }

    override fun onCreate() {
        super.onCreate()
        notificationHelper = NotificationHelper(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Log.d("foreground-service", "채널 생성")
            notificationHelper.setChannel()
        }
    }

    override fun onDestroy() {
        Log.d("foreground-service", "서비스 종료")
        Util.isActiveService = false
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }
}