package com.example.dart_my.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.example.dart_my.MainActivity
import com.example.dart_my.helper.AlarmHelper
import com.example.dart_my.service.EveryService

class RefreshReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, p1: Intent?) {
        val helper = AlarmHelper(context)
        val p = helper.pending(0, Intent(context, RefreshReceiver::class.java))
        helper.tomorrowRefresh(p)

        val prefs = context.getSharedPreferences("FlutterSharedPreferences", Context.MODE_PRIVATE)
        val todos = prefs.getString("flutter.todos", null) ?: emptyList<Any>()


        val intent = Intent(context, EveryService::class.java)
        context.stopService(intent)
        ContextCompat.startForegroundService(context, intent)
    }
}