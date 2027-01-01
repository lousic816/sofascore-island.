package io.lousic.sofascoreisland

import android.app.Activity
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.ajit.dynamicisland.sdk.IslandModuleService

/** Local one-match editor. Live SofaScore data is not connected in this starter version. */
class MainActivity : Activity() {
    private lateinit var home: EditText
    private lateinit var away: EditText
    private lateinit var score: EditText
    private lateinit var clock: EditText
    private lateinit var status: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val p = getSharedPreferences(PREFS, MODE_PRIVATE)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(26), dp(22), dp(24))
            setBackgroundColor(0xFF0B1220.toInt())
        }
        root.addView(TextView(this).apply {
            text = "FOOTBALL ISLAND"
            textSize = 12f
            letterSpacing = .16f
            setTextColor(0xFF75A9FF.toInt())
        })
        root.addView(TextView(this).apply {
            text = "Choose your match"
            textSize = 27f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, dp(8), 0, dp(4))
        })
        root.addView(TextView(this).apply {
            text = "Enter one match to pin. Automatic SofaScore live syncing is not enabled yet."
            textSize = 14f
            setTextColor(0xFFB8C5D8.toInt())
            setPadding(0, 0, 0, dp(18))
        })

        home = field("Home team", p.getString(HOME, "") ?: "")
        away = field("Away team", p.getString(AWAY, "") ?: "")
        score = field("Score (example: 1 - 0)", p.getString(SCORE, "0 - 0") ?: "0 - 0")
        clock = field("Match clock (example: 67')", p.getString(CLOCK, "Not started") ?: "Not started")
        status = field("Status (LIVE / HALF-TIME / FULL-TIME)", p.getString(STATUS, "Scheduled") ?: "Scheduled")
        listOf(home, away, score, clock, status).forEach { root.addView(it) }

        root.addView(Button(this).apply {
            text = "SAVE & PIN MATCH"
            setOnClickListener {
                val h = home.text.toString().trim()
                val a = away.text.toString().trim()
                if (h.isBlank() || a.isBlank()) {
                    Toast.makeText(this@MainActivity, "Enter both team names first", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                p.edit()
                    .putString(HOME, h)
                    .putString(AWAY, a)
                    .putString(SCORE, score.text.toString().ifBlank { "0 - 0" })
                    .putString(CLOCK, clock.text.toString().ifBlank { "Not started" })
                    .putString(STATUS, status.text.toString().ifBlank { "Scheduled" })
                    .apply()

                (IslandModuleService.current as? SofaScoreIslandModule)?.refreshMatchCard()
                Toast.makeText(this@MainActivity, "Match saved and sent to Dynamic Island.", Toast.LENGTH_LONG).show()
            }
        }.apply { setTextColor(0xFFFFFFFF.toInt()) })

        root.addView(TextView(this).apply {
            text = "You can also tap the Show match shortcut in Dynamic Island to display the saved match again."
            textSize = 12f
            setTextColor(0xFF8293AA.toInt())
            setPadding(0, dp(16), 0, 0)
        })
        setContentView(root)
    }

    private fun field(hintText: String, value: String) = EditText(this).apply {
        hint = hintText
        setText(value)
        textSize = 15f
        setSingleLine(true)
        setTextColor(0xFFFFFFFF.toInt())
        setHintTextColor(0xFF8293AA.toInt())
        setPadding(dp(12), dp(9), dp(12), dp(9))
        backgroundTintList = android.content.res.ColorStateList.valueOf(0xFF397BD8.toInt())
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54)).apply {
            bottomMargin = dp(8)
        }
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    companion object {
        const val PREFS = "football_island_match"
        const val HOME = "home"
        const val AWAY = "away"
        const val SCORE = "score"
        const val CLOCK = "clock"
        const val STATUS = "status"
    }
}
