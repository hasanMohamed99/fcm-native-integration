package com.fcm.real

import android.app.NotificationManager
import android.content.Context
import android.os.Bundle
import com.google.firebase.Firebase
import com.google.firebase.messaging.messaging
import io.flutter.embedding.android.FlutterFragmentActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.embedding.engine.FlutterEngineCache
import io.flutter.plugin.common.MethodChannel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext


class MainActivity : FlutterFragmentActivity() {
    companion object {
        const val METHOD_CHANNEL_NAME = "com.firebase.notification.app"
    }

    override fun provideFlutterEngine(context: Context): FlutterEngine? {
        return FlutterEngineCache.getInstance().get("main_engine")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createNotificationChannel()
    }

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        setupMethodChannel(flutterEngine)
    }

    private fun createNotificationChannel() {
        getSystemService(NotificationManager::class.java)
            .createNotificationChannels(
                listOf(
                    NotificationChannels.callChannel,
                    NotificationChannels.chatChannel,
                    NotificationChannels.highImportanceChannel,
                    NotificationChannels.normalImportanceChannel,
                    NotificationChannels.lowImportanceChannel,
                )
            )
    }

    private fun setupMethodChannel(engine: FlutterEngine) {
        MethodChannel(
            engine.dartExecutor.binaryMessenger,
            METHOD_CHANNEL_NAME
        ).setMethodCallHandler { call, result ->
            when (call.method) {
                "getFCMToken" -> {
                    CoroutineScope(Dispatchers.Main).launch {
                        try {
                            result.success(getFCMToken())
                        } catch (e: Exception) {
                            result.error("TOKEN_ERROR", "Failed to get FCM token", e.localizedMessage)
                        }
                    }
                }
                else -> {
                    result.notImplemented()
                }
            }
        }
    }

    private suspend fun getFCMToken(): String {
        return withContext(Dispatchers.IO) {
            Firebase.messaging.getToken().await()
        }
    }
}
