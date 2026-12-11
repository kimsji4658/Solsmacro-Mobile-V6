package com.solmacro

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import android.content.Context

class MainActivity : Activity() {

    private var running = false
    private var catches = 0
    private var sells = 0
    private var sellEvery = 20
    private var seconds = 0

    private lateinit var status: TextView
    private lateinit var catchText: TextView
    private lateinit var sellText: TextView
    private lateinit var timerText: TextView

    private val handler = Handler(Looper.getMainLooper())

    private val timer = object : Runnable {
        override fun run() {
            if (running) {
                seconds++
                timerText.text = "진행 시간: ${seconds / 60}분 ${seconds % 60}초"
                handler.postDelayed(this, 1000)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("SolMacro", Context.MODE_PRIVATE)
        catches = prefs.getInt("catches", 0)
        sells = prefs.getInt("sells", 0)
        sellEvery = prefs.getInt("sellEvery", 20)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 24, 24, 24)
            setBackgroundColor(Color.rgb(25, 25, 35))
        }

        fun text(value: String, size: Float): TextView {
            return TextView(this).apply {
                text = value
                textSize = size
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                setPadding(8, 12, 8, 12)
            }
        }

        val title = text("SOL MACRO MOBILE", 25f)
        status = text("상태: STOPPED", 19f)
        catchText = text("", 18f)
        sellText = text("", 18f)
        timerText = text("진행 시간: 0분 0초", 17f)

        val startButton = Button(this).apply {
            text = "START"
            setOnClickListener { startMacro() }
        }

        val stopButton = Button(this).apply {
            text = "STOP"
            setOnClickListener { stopMacro() }
        }

        val catchButton = Button(this).apply {
            text = "낚시 성공 +1"
            setOnClickListener { addCatch() }
        }

        val sellButton = Button(this).apply {
            text = "판매 완료 +1"
            setOnClickListener { addSell() }
        }

        val resetButton = Button(this).apply {
            text = "기록 초기화"
            setOnClickListener { resetData() }
        }

        val settingButton = Button(this).apply {
            text = "판매 주기 설정"
            setOnClickListener { setSellEvery() }
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(catchText)
        layout.addView(sellText)
        layout.addView(timerText)
        layout.addView(startButton)
        layout.addView(stopButton)
        layout.addView(catchButton)
        layout.addView(sellButton)
        layout.addView(settingButton)
        layout.addView(resetButton)

        setContentView(layout)
        updateLabels()
    }

    private fun startMacro() {
        if (running) return

        running = true
        status.text = "상태: RUNNING"
        handler.post(timer)
    }

    private fun stopMacro() {
        running = false
        status.text = "상태: STOPPED"
        handler.removeCallbacks(timer)
        saveData()
    }

    private fun addCatch() {
        catches++

        if (catches % sellEvery == 0) {
            Toast.makeText(
                this,
                "판매할 시간입니다!",
                Toast.LENGTH_LONG
            ).show()
        }

        updateLabels()
        saveData()
    }

    private fun addSell() {
        sells++
        updateLabels()
        saveData()
    }

    private fun resetData() {
        catches = 0
        sells = 0
        seconds = 0
        updateLabels()
        saveData()
    }

    private fun setSellEvery() {
        val input = EditText(this).apply {
            inputType = 2
            hint = "판매 주기 (예: 20)"
            setText(sellEvery.toString())
        }

        AlertDialog.Builder(this)
            .setTitle("판매 주기 설정")
            .setView(input)
            .setPositiveButton("저장") { _, _ ->
                sellEvery = input.text.toString()
                    .toIntOrNull()?.coerceAtLeast(1) ?: 20
                saveData()
            }
            .setNegativeButton("취소", null)
            .show()
    }

    private fun updateLabels() {
        catchText.text = "낚시 횟수: $catches"
        sellText.text = "판매 횟수: $sells"
        timerText.text = "진행 시간: ${seconds / 60}분 ${seconds % 60}초"
    }

    private fun saveData() {
        getSharedPreferences("SolMacro", MODE_PRIVATE)
            .edit()
            .putInt("catches", catches)
            .putInt("sells", sells)
            .putInt("sellEvery", sellEvery)
            .apply()
    }

    override fun onDestroy() {
        handler.removeCallbacks(timer)
        super.onDestroy()
    }
}
