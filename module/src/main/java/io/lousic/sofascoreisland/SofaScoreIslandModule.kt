package io.lousic.sofascoreisland

import com.ajit.dynamicisland.sdk.IslandCard
import com.ajit.dynamicisland.sdk.IslandModuleService
import com.ajit.dynamicisland.sdk.IslandTile
import com.ajit.dynamicisland.sdk.ModuleTool

/** Dynamic Island bridge for the locally selected football match. */
class SofaScoreIslandModule : IslandModuleService() {
    override val tools = listOf(
        // This tool invokes onToolTapped; it does not open the editor.
        ModuleTool("show_match", "Show match", R.drawable.ic_module),
        ModuleTool("edit_match", "Choose match", R.drawable.ic_module, MainActivity::class.java),
    )

    override val mainActivity: Class<*> get() = MainActivity::class.java

    override fun onIslandConnected() {
        refreshMatchCard()
    }

    override fun onToolTapped(toolId: String) {
        if (toolId == "show_match") refreshMatchCard()
    }

    /** Called after saving in the module's own screen, and when the Show match tool is tapped. */
    fun refreshMatchCard() {
        val prefs = getSharedPreferences(MainActivity.PREFS, MODE_PRIVATE)
        val home = prefs.getString(MainActivity.HOME, "Choose a match") ?: "Choose a match"
        val away = prefs.getString(MainActivity.AWAY, "") ?: ""
        val score = prefs.getString(MainActivity.SCORE, "0 - 0") ?: "0 - 0"
        val clock = prefs.getString(MainActivity.CLOCK, "Not started") ?: "Not started"
        val status = prefs.getString(MainActivity.STATUS, "Select a match") ?: "Select a match"
        val matchup = if (away.isBlank()) home else "$home  $score  $away"

        island.postTile(
            IslandTile.Builder(this)
                .title("Football match")
                .text(if (away.isBlank()) "Open the module and choose a match" else "$matchup · $clock")
                .icon(R.drawable.ic_module)
                .activityAction("edit_match", "Choose", MainActivity::class.java)
                .build()
        )

        if (away.isNotBlank()) {
            island.post(
                IslandCard.Builder(this, "football_match")
                    .title(matchup)
                    .text("$status · $clock")
                    .compact(score)
                    .icon(R.drawable.ic_module)
                    .accent(0xFF1769E0.toInt())
                    .tapActivity(MainActivity::class.java)
                    .build()
            )
        }
    }

    override fun onAction(cardId: String, actionId: String, input: String?) = Unit
}
