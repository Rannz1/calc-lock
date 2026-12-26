package com.calc.simple

import android.animation.ValueAnimator
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import android.view.animation.LinearInterpolator
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class LockActivity : AppCompatActivity() {

    private lateinit var watermark: TextView
    private lateinit var subWatermark: TextView
    private lateinit var blink: ValueAnimator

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

        watermark = findViewById(R.id.watermarkCenter)
        subWatermark = findViewById(R.id.watermarkSub)

        watermark.text = "LOCKED BY RANNZCRASHED"
        watermark.setTextColor(Color.parseColor("#FF0000"))
        watermark.setShadowLayer(24f, 0f, 0f, Color.parseColor("#FF0000"))

        subWatermark.text = "TEBUS TOLOL KALO MAU DI BUKA"
        subWatermark.setTextColor(Color.parseColor("#FF0000"))
        subWatermark.setShadowLayer(16f, 0f, 0f, Color.parseColor("#FF0000"))

        blink = ValueAnimator.ofFloat(0.15f, 1.0f).apply {
            duration = 300
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = LinearInterpolator()
            addUpdateListener { anim ->
                val v = anim.animatedValue as Float
                watermark.alpha = v
                subWatermark.alpha = v
            }
            start()
        }

        val input = findViewById<EditText>(R.id.codeInput)
        val status = findViewById<TextView>(R.id.status)

        findViewById<Button>(R.id.unlockBtn).setOnClickListener {
            val code = input.text.toString().trim()
            if (Codes.check(code)) {
                blink.cancel()
                finishAffinity()
                System.exit(0)
            } else {
                status.text = "PIN SALAH. TEBUS LAGI."
                status.setTextColor(Color.parseColor("#FF0000"))
                input.setText("")
                try {
                    val vib = getSystemService(VIBRATOR_SERVICE) as android.os.Vibrator
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        vib.vibrate(android.os.VibrationEffect.createOneShot(80, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
                    } else {
                        @Suppress("DEPRECATION")
                        vib.vibrate(80)
                    }
                } catch (_: Exception) {}
            }
        }
    }

    override fun onBackPressed() {
        // blokir back
    }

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
