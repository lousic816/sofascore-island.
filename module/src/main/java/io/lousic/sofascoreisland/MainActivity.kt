package io.lousic.sofascoreisland

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

/**
 * Match selection is initiated in SofaScore itself: share a match to this module.
 * We deliberately do not scrape SofaScore pages or call undocumented endpoints.
 */
class MainActivity : Activity() {
    private lateinit var selectedMatch: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleSharedMatch(intent)
        render()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleSharedMatch(intent)
        render()
    }

    private fun handleSharedMatch(incoming: Intent?) {
        if (incoming?.action != Intent.ACTION_SEND) return
        val shared = incoming.getStringExtra(Intent.EXTRA_TEXT)?.trim().orEmpty()
        if (shared.isBlank()) {
            Toast.makeText(this, "No SofaScore match link was shared.", Toast.LENGTH_LONG).show()
            return
        }
        val url = Regex("https?://\\S+", RegexOption.IGNORE_CASE).find(shared)?.value?.trimEnd('.', ',', ')', ']')
        if (url == null || !url.contains("sofascore.com", ignoreCase = true)) {
            Toast.makeText(this, "Share a match link from SofaScore.", Toast.LENGTH_LONG).show()
            return
        }
        val title = shared.replace(url, "").trim().ifBlank { "SofaScore match" }
        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
            .putString(MATCH_TITLE, title)
            .putString(MATCH_URL, url)
            .apply()
        Toast.makeText(this, "Match selected. Live data and team badges are not connected yet.", Toast.LENGTH_LONG).show()
    }

    private fun render() {
        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        val title = prefs.getString(MATCH_TITLE, null)
        val url = prefs.getString(MATCH_URL, null)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(28), dp(22), dp(24))
            setBackgroundColor(0xFF0B1220.toInt())
        }
        root.addView(TextView(this).apply {
            text = "FOOTBALL ISLAND"
            textSize = 12f
            letterSpacing = .16f
            setTextColor(0xFF75A9FF.toInt())
        })
        root.addView(TextView(this).apply {
            text = "Choose a match"
            textSize = 28f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, dp(8), 0, dp(8))
        })
        root.addView(TextView(this).apply {
            text = "Pick the match inside SofaScore, then use Share → Football Island. No typing team names or scores."
            textSize = 14f
            setTextColor(0xFFB8C5D8.toInt())
            setPadding(0, 0, 0, dp(20))
        })
        root.addView(Button(this).apply {
            text = "OPEN SOFASCORE"
            setOnClickListener {
                val launch = packageManager.getLaunchIntentForPackage("com.sofascore.results")
                if (launch != null) startActivity(launch)
                else startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.sofascore.com/")))
            }
        })
        root.addView(TextView(this).apply {
            text = "HOW TO SELECT"
            textSize = 12f
            letterSpacing = .12f
            setTextColor(0xFF75A9FF.toInt())
            setPadding(0, dp(22), 0, dp(8))
        })
        root.addView(TextView(this).apply {
            text = "1. Open a match in SofaScore.\n2. Tap Share on that match.\n3. Choose Football Island.\n4. The shared match is saved here."
            textSize = 15f
            setLineSpacing(dp(5).toFloat(), 1f)
            setTextColor(0xFFE5ECF7.toInt())
        })
        root.addView(TextView(this).apply {
            text = "SELECTED MATCH"
            textSize = 12f
            letterSpacing = .12f
            setTextColor(0xFF75A9FF.toInt())
            setPadding(0, dp(26), 0, dp(8))
        })
        selectedMatch = TextView(this).apply {
            text = title ?: "No match selected yet"
            textSize = 18f
            setTextColor(0xFFFFFFFF.toInt())
        }
        root.addView(selectedMatch)
        root.addView(TextView(this).apply {
            text = if (url != null) "SofaScore link saved. Live score, match clock and team logos still need an authorised data feed." else "Choose a match in SofaScore and share it here."
            textSize = 13f
            setTextColor(0xFF9EADC2.toInt())
            setPadding(0, dp(8), 0, dp(14))
        })
        if (url != null) {
            root.addView(Button(this).apply {
                text = "OPEN SELECTED MATCH IN SOFASCORE"
                setOnClickListener { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
            })
            root.addView(Button(this).apply {
                text = "CLEAR SELECTION"
                setOnClickListener {
                    prefs.edit().remove(MATCH_TITLE).remove(MATCH_URL).apply()
                    render()
                }
            })
        }
        setContentView(root)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    companion object {
        const val PREFS = "football_island_match"
        const val MATCH_TITLE = "match_title"
        const val MATCH_URL = "match_url"
    }
}
