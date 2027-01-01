package io.lousic.sofascoreisland

import com.ajit.dynamicisland.sdk.IslandCard
import com.ajit.dynamicisland.sdk.IslandModuleService
import com.ajit.dynamicisland.sdk.IslandTile
import com.ajit.dynamicisland.sdk.ModuleTool

/** Dynamic Island bridge for the match selected by sharing it from SofaScore. */
class SofaScoreIslandModule : IslandModuleService() {
    override val tools = listOf(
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

    fun refreshMatchCard() {
        val prefs = getSharedPreferences(MainActivity.PREFS, MODE_PRIVATE)
        val title = prefs.getString(MainActivity.MATCH_TITLE, null)
        val url = prefs.getString(MainActivity.MATCH_URL, null)
        val selected = title?.takeIf { it.isNotBlank() } ?: "Choose a match in SofaScore"
        val description = if (url.isNullOrBlank()) {
            "Open SofaScore, choose a match and share it to Football Island"
        } else {
            "Selected from SofaScore · live data not connected"
        }

        island.postTile(
            IslandTile.Builder(this)
                .title("Football Island")
                .text(selected)
                .icon(R.drawable.ic_module)
                .activityAction("edit_match", "Choose", MainActivity::class.java)
                .build()
        )

        if (!url.isNullOrBlank()) {
            island.post(
                IslandCard.Builder(this, "football_match")
                    .title(selected)
                    .text(description)
                    .compact("⚽")
                    .icon(R.drawable.ic_module)
                    .accent(0xFF1769E0.toInt())
                    .tapActivity(MainActivity::class.java)
                    .build()
            )
        }
    }

    override fun onAction(cardId: String, actionId: String, input: String?) = Unit
}
