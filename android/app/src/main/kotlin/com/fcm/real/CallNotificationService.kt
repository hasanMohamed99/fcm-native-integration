package com.fcm.real

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.drawable.BitmapDrawable
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.WindowManager.LayoutParams
import androidx.core.app.NotificationCompat
import androidx.core.app.Person
import androidx.core.graphics.drawable.IconCompat
import coil.Coil
import coil.request.ErrorResult
import coil.request.ImageRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class CallNotificationService : Service() {

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Build and show the call-style notification
        @Suppress("DEPRECATION")
        val map = intent?.getSerializableExtra("data") as Map<*, *>
        val id = (map["id"] as? String)?.toInt()
        CoroutineScope(Dispatchers.Main).launch {
            val notification = createCallNotification(map)
            startForeground(id ?: 1001, notification)
        }
        startContinuousVibration(this)
        startRingtone(this)
        Handler(Looper.getMainLooper()).postDelayed({
            stopSelf()
        }, 30_000)
        return START_NOT_STICKY
    }

    private suspend fun createCallNotification(arguments: Map<*, *>): Notification {
        val title = arguments["title"] as? String
        val text = arguments["text"] as? String
        val imageLink = arguments["image"] as? String
        val sender = arguments["sender"] as String
        val callIntent = Intent(this, CallActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS or
                    Intent.FLAG_ACTIVITY_NO_HISTORY
            putExtra("caller", sender)
        }
        startActivity(callIntent)
        val declineIntent = Intent(this, CallActionReceiver::class.java).apply {
            action = "ACTION_DECLINE_CALL"
        }
        val answerIntent = Intent(this, CallActionReceiver::class.java).apply {
            action = "ACTION_ANSWER_CALL"
        }
        val pendingIntent =
            PendingIntent.getActivity(
                this,
                1,
                callIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        val icon = getPersonIcon(imageLink, this@CallNotificationService)

        val caller = Person.Builder()
            .setIcon(icon)
            .setName(sender)
            .setImportant(true)
            .build()

        val declinePendingIntent = PendingIntent.getBroadcast(
            this,
            2,
            declineIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val answerPendingIntent = PendingIntent.getBroadcast(
            this,
            3,
            answerIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationStyle =
            NotificationCompat.CallStyle.forIncomingCall(
                caller,
                declinePendingIntent,
                answerPendingIntent
            )

        return NotificationCompat.Builder(this, NotificationChannels.callChannel.id)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setFullScreenIntent(pendingIntent, true)
            .setContentIntent(pendingIntent)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(
                notificationStyle
            )
            .setOngoing(true)
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_CALL)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()
    }

    override fun onDestroy() {
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopVibration(this)
        stopRingtone()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun startContinuousVibration(context: Context) {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager =
                context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

        if (vibrator.hasVibrator()) {
            val pattern = longArrayOf(0, 1000, 1000)
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0))
        }
    }

    private fun stopVibration(context: Context) {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager =
                context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        vibrator.cancel()
    }

    private var ringtone: Ringtone? = null
    private val ringtoneHandler = Handler(Looper.getMainLooper())
    private lateinit var ringtoneRunnable: Runnable
    private var isRingtonePlaying = false

    private fun startRingtone(context: Context) {
        val ringtoneUri: Uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        ringtone = RingtoneManager.getRingtone(context, ringtoneUri)

        if (ringtone != null) {
            isRingtonePlaying = true
            ringtoneRunnable = object : Runnable {
                override fun run() {
                    if (isRingtonePlaying) {
                        try {
                            ringtone?.play()
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                        ringtoneHandler.postDelayed(this, 50)
                    }
                }
            }
            ringtoneHandler.post(ringtoneRunnable)
        }
    }

    private fun stopRingtone() {
        isRingtonePlaying = false
        ringtoneHandler.removeCallbacks(ringtoneRunnable)
        try {
            ringtone?.stop()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        ringtone = null
    }
}

private suspend fun getPersonIcon(
    imageUrl: String?,
    context: Context
): IconCompat? = suspendCoroutine { continuation ->
    val request = ImageRequest.Builder(context)
        .data(imageUrl)
        .target { drawable ->
            continuation.resume(
                IconCompat.createWithBitmap((drawable as BitmapDrawable).bitmap)
            )
        }
        .listener(object : ImageRequest.Listener {
            override fun onError(request: ImageRequest, result: ErrorResult) {
                continuation.resume(null)
            }
        })
        .build()
    Coil.imageLoader(context).enqueue(request)
}
