package com.calc.simple

import android.animation.ValueAnimator
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.KeyEvent
import android.view.WindowManager
import android.view.animation.LinearInterpolator
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlin.random.Random

class LockActivity : AppCompatActivity() {

    private lateinit var logo: ImageView
    private lateinit var logoBg: ImageView
    private lateinit var watermark: TextView
    private lateinit var subWatermark: TextView
    private lateinit var warningText: TextView
    private lateinit var statusText: TextView
    private lateinit var pinDots: TextView
    private lateinit var countdown: TextView
    private lateinit var countdownNote: TextView
    private lateinit var strobe: ValueAnimator
    private lateinit var glitch: ValueAnimator

    private var entered = ""
    private val pinLength = 3

    private val taunts = listOf(
        "SALAH TOLOL😹",
        "BEGO BANGET WKWK😹",
        "MINGGIR NOOB😹",
        "PIN AJA SALAH, PAYAH😹",
        "GAUSAH COBA COBA, TOLOL😹"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lock)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
            WindowManager.LayoutParams.FLAG_FULLSCREEN or
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
        }

        hideSystemBars()
        vibrateLong()

        logo = findViewById(R.id.logoCenter)
        logoBg = findViewById(R.id.logoBg)
        watermark = findViewById(R.id.watermarkCenter)
        subWatermark = findViewById(R.id.watermarkSub)
        warningText = findViewById(R.id.warningText)
        statusText = findViewById(R.id.status)
        pinDots = findViewById(R.id.pinDots)
        countdown = findViewById(R.id.countdown)
        countdownNote = findViewById(R.id.countdownNote)

        refreshDots()
        startCountdown()

        strobe = ValueAnimator.ofFloat(0.05f, 1.0f).apply {
            duration = 120
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = LinearInterpolator()
            addUpdateListener { anim ->
                val v = anim.animatedValue as Float
                watermark.alpha = v
                subWatermark.alpha = v * 0.9f
                logo.alpha = 0.35f + v * 0.65f
                logoBg.alpha = 0.08f + v * 0.10f
                watermark.setShadowLayer(32f * v, 0f, 0f, Color.parseColor("#FF0000"))
            }
            start()
        }

        glitch = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 80
            repeatCount = ValueAnimator.INFINITE
            addUpdateListener {
                val dx = Random.nextInt(-4, 5).toFloat()
                val dy = Random.nextInt(-3, 4).toFloat()
                watermark.translationX = dx
                watermark.translationY = dy
                logo.translationX = dx * 0.6f
                logo.translationY = dy * 0.6f
                val shade = if (Random.nextBoolean()) "#FF0000" else "#FF1A1A"
                watermark.setTextColor(Color.parseColor(shade))
            }
            start()
        }

        val keys = mapOf(
            R.id.k1 to "1", R.id.k2 to "2", R.id.k3 to "3",
            R.id.k4 to "4", R.id.k5 to "5", R.id.k6 to "6",
            R.id.k7 to "7", R.id.k8 to "8", R.id.k9 to "9",
            R.id.k0 to "0"
        )
        for ((id, digit) in keys) {
            findViewById<Button>(id).setOnClickListener { press(digit) }
        }

        findViewById<Button>(R.id.kDel).setOnClickListener {
            if (entered.isNotEmpty()) entered = entered.dropLast(1)
            refreshDots()
        }
    }

    private fun startCountdown() {
        var remaining = 600
        val handler = android.os.Handler(android.os.Looper.getMainLooper())
        val runnable = object : Runnable {
            override fun run() {
                val m = remaining / 60
                val s = remaining % 60
                countdown.text = "%02d:%02d".format(m, s)
                if (remaining > 0) {
                    remaining--
                    handler.postDelayed(this, 1000)
                } else {
                    countdownNote.text = "WAKTU HABIS. HP DIKUNCI PERMANEN."
                    remaining = 599
                    handler.postDelayed(this, 1000)
                }
            }
        }
        handler.post(runnable)
    }

    private fun press(digit: String) {
        if (entered.length >= pinLength) return
        entered += digit
        refreshDots()

        if (entered.length == pinLength) {
            if (Codes.check(entered)) {
                strobe.cancel()
                glitch.cancel()
                finishAffinity()
                System.exit(0)
            } else {
                statusText.text = taunts[Random.nextInt(taunts.size)]
                statusText.setTextColor(Color.parseColor("#FF0000"))
                vibrateLong()
                entered = ""
                refreshDots()
            }
        }
    }

    private fun refreshDots() {
        pinDots.text = if (entered.isEmpty()) {
            "• • •"
        } else {
            "•".repeat(entered.length) + " ○".repeat(pinLength - entered.length)
        }
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    private fun vibrateLong() {
        try {
            val vib = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            val pattern = longArrayOf(0, 350, 90, 350, 90, 600)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(pattern, -1)
            }
        } catch (_: Exception) {}
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    override fun onBackPressed() {}

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK ||
            keyCode == KeyEvent.KEYCODE_VOLUME_UP ||
            keyCode == KeyEvent.KEYCODE_VOLUME_DOWN ||
            keyCode == KeyEvent.KEYCODE_HOME) {
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onPause() {
        super.onPause()
        val i = Intent(this, LockActivity::class.java)
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        startActivity(i)
    }

    override fun onUserLeaveHint() {
        val i = Intent(this, LockActivity::class.java)
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        startActivity(i)
    }
}
