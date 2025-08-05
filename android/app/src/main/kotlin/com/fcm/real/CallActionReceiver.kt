package com.fcm.real
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import io.flutter.embedding.engine.FlutterEngineCache
import io.flutter.plugin.common.MethodChannel

class CallActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        val action = intent?.action ?: return
        val flutterEngine = FlutterEngineCache.getInstance().get("main_engine")

        if (flutterEngine != null) {
            val channel = MethodChannel(flutterEngine.dartExecutor.binaryMessenger, MainActivity.METHOD_CHANNEL_NAME)

            when (action) {
                "ACTION_ANSWER_CALL" -> {
                    val launchIntent = Intent(context, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                Intent.FLAG_ACTIVITY_SINGLE_TOP
                    }
                    context?.startActivity(launchIntent)
                    context?.stopService(Intent(context, CallNotificationService::class.java))
                    channel.invokeMethod("answerCall", null)
                }

                "ACTION_DECLINE_CALL" -> {
                    context?.stopService(Intent(context, CallNotificationService::class.java))
                    channel.invokeMethod("declineCall", null)
                }
            }
        } else {
            Log.e("CallActionReceiver", "FlutterEngine not available")
        }
    }
}