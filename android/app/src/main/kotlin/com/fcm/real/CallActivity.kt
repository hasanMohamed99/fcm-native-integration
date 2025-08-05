package com.fcm.real

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.Button
import android.widget.TextView
import android.window.OnBackInvokedDispatcher
import androidx.appcompat.app.AppCompatActivity

class CallActivity : AppCompatActivity() {

    private lateinit var answerButton: Button
    private lateinit var declineButton: Button
    private lateinit var callerTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Show over lock screen and turn on screen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
            )
        }

        setContentView(R.layout.activity_call)

        // Get caller name or data
        val caller = intent.getStringExtra("caller") ?: "Unknown Caller"

        callerTextView = findViewById(R.id.callerTextView)
        answerButton = findViewById(R.id.answerButton)
        declineButton = findViewById(R.id.declineButton)
        val declineIntent = Intent(this, CallActionReceiver::class.java).apply {
            action = "ACTION_DECLINE_CALL"
        }
        val answerIntent = Intent(this, CallActionReceiver::class.java).apply {
            action = "ACTION_ANSWER_CALL"
        }
        callerTextView.text = caller
        answerButton.setOnClickListener {
            // Open your MainActivity or Flutter screen here
            val mainIntent = Intent(this, MainActivity::class.java)
            mainIntent.flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            stopService(Intent(this, CallNotificationService::class.java))
            finishAndRemoveTask()
            sendBroadcast(answerIntent)
        }

        declineButton.setOnClickListener {
            stopService(Intent(this, CallNotificationService::class.java))
            finishAndRemoveTask()
            sendBroadcast(declineIntent)
        }
    }

    override fun getOnBackInvokedDispatcher(): OnBackInvokedDispatcher {
        return super.getOnBackInvokedDispatcher()
    }
}