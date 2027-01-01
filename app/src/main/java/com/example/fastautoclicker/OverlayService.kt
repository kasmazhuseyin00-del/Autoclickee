package com.example.fastautoclicker

import android.annotation.SuppressLint
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout

class OverlayService : Service() {

    private lateinit var wm: WindowManager
    private lateinit var controlBar: View
    private lateinit var target1: View
    private lateinit var target2: View

    private val handler = Handler(Looper.getMainLooper())
    private var running = false
    private var multiTouchEnabled = true

    private val intervalMs = 35L

    private val clickLoop = object : Runnable {
        override fun run() {
            if (!running) return
            val p1 = centerOf(target1)
            val points = if (multiTouchEnabled) {
                listOf(p1, centerOf(target2))
            } else {
                listOf(p1)
            }
            ClickerAccessibilityService.instance?.tapPoints(points, durationMs = 10L)
            handler.postDelayed(this, intervalMs)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager

        val barLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#DD1E1E1E"))
            setPadding(16, 12, 16, 12)
        }

        val btnStart = Button(this).apply { text = "START" }
        val btnMode = Button(this).apply { text = "2X: ON" }
        val btnExit = Button(this).apply { text = "EXIT" }

        btnStart.setOnClickListener {
            running = !running
            btnStart.text = if (running) "STOP" else "START"
            if (running) handler.post(clickLoop) else handler.removeCallbacks(clickLoop)
        }

        btnMode.setOnClickListener {
            multiTouchEnabled = !multiTouchEnabled
            target2.visibility = if (multiTouchEnabled) View.VISIBLE else View.GONE
            btnMode.text = if (multiTouchEnabled) "2X: ON" else "1X"
        }

        btnExit.setOnClickListener {
            running = false
            handler.removeCallbacks(clickLoop)
            stopSelf()
        }

        barLayout.addView(btnStart)
        barLayout.addView(btnMode)
        barLayout.addView(btnExit)
        controlBar = barLayout

        target1 = createTargetView(Color.argb(170, 0, 200, 120))
        target2 = createTargetView(Color.argb(170, 0, 140, 255))

        val barParams = baseParams(120, 200)
        val t1Params = baseParams(420, 600)
        val t2Params = baseParams(760, 600)

        makeDraggable(controlBar, barParams)
        makeDraggable(target1, t1Params)
        makeDraggable(target2, t2Params)

        wm.addView(controlBar, barParams)
        wm.addView(target1, t1Params)
        wm.addView(target2, t2Params)
    }

    private fun createTargetView(color: Int): View = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(120, 120)
        setBackgroundColor(color)
    }

    private fun baseParams(x: Int, y: Int) = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
        PixelFormat.TRANSLUCENT
    ).apply {
        gravity = Gravity.TOP or Gravity.START
        this.x = x
        this.y = y
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun makeDraggable(view: View, params: WindowManager.LayoutParams) {
        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f

        view.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    false
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = initialX + (event.rawX - initialTouchX).toInt()
                    params.y = initialY + (event.rawY - initialTouchY).toInt()
                    wm.updateViewLayout(view, params)
                    true
                }
                else -> false
            }
        }
    }

    private fun centerOf(v: View): Pair<Float, Float> {
        val loc = IntArray(2)
        v.getLocationOnScreen(loc)
        return (loc[0] + v.width / 2f) to (loc[1] + v.height / 2f)
    }

    override fun onDestroy() {
        running = false
        handler.removeCallbacks(clickLoop)
        runCatching { wm.removeView(controlBar) }
        runCatching { wm.removeView(target1) }
        runCatching { wm.removeView(target2) }
        super.onDestroy()
    }
}
