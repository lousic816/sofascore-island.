package io.lousic.sofascoreisland

import com.ajit.dynamicisland.sdk.IslandCard
import com.ajit.dynamicisland.sdk.IslandModuleService
import com.ajit.dynamicisland.sdk.IslandTile
import com.ajit.dynamicisland.sdk.ModuleTool

/** Dynamic Island bridge. The selected match is read from this module's private preferences. */
class SofaScoreIslandModule : IslandModuleService() {
    override val tools = listOf(
        ModuleTool("show_match", "Show match", R.drawable.ic_module, MainActivity::class.java),
        ModuleTool("edit_match", "Choose match", R.drawable.ic_module, MainActivity::class.java),
    )

    override val mainActivity: Class<*> get() = MainActivity::class.java

    override fun onIslandConnected() {
        val prefs = getSharedPreferences(MainActivity.PREFS, MODE_PRIVATE)
        val home = prefs.getString(MainActivity.HOME, "Home") ?: "Home"
        val away = prefs.getString(MainActivity.AWAY, "Away") ?: "Away"
        val score = prefs.getString(MainActivity.SCORE, "0 - 0") ?: "0 - 0"
        val clock = prefs.getString(MainActivity.CLOCK, "Not started") ?: "Not started"
        val status = prefs.getString(MainActivity.STATUS, "Select a match") ?: "Select a match"
        island.postTile(
            IslandTile.Builder(this)
                .title("Football match")
                .text("$home $score $away · $clock")
                .icon(R.drawable.ic_module)
                .activityAction("open", "Choose", MainActivity::class.java)
                .build()
        )
        postMatchCard(home, away, score, clock, status)
    }

    override fun onToolTapped(toolId: String) {
        if (toolId != "show_match" && toolId != "edit_match") return
        val prefs = getSharedPreferences(MainActivity.PREFS, MODE_PRIVATE)
        val home = prefs.getString(MainActivity.HOME, "Home") ?: "Home"
        val away = prefs.getString(MainActivity.AWAY, "Away") ?: "Away"
        val score = prefs.getString(MainActivity.SCORE, "0 - 0") ?: "0 - 0"
        val clock = prefs.getString(MainActivity.CLOCK, "Not started") ?: "Not started"
        val status = prefs.getString(MainActivity.STATUS, "Select a match") ?: "Select a match"
        postMatchCard(home, away, score, clock, status)
    }

    private fun postMatchCard(home: String, away: String, score: String, clock: String, status: String) {
        island.post(
            IslandCard.Builder(this, "football_match")
                .title("$home  $score  $away")
                .text("$status · $clock")
                .compact(score)
                .icon(R.drawable.ic_module)
                .accent(0xFF1769E0.toInt())
                .tapActivity(MainActivity::class.java)
                .build()
        )
    }

    override fun onAction(cardId: String, actionId: String, input: String?) = Unit
}
