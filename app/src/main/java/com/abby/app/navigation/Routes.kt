package com.abby.app.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.abby.app.R
import kotlinx.serialization.Serializable

// ── Root graph ──────────────────────────────────────────────────────────────
@Serializable data object OnboardingGraph
@Serializable data object LoginRoute
@Serializable data object IntroRoute
/** Hosts the floating tab bar and its own nested back stack. */
@Serializable data object MainRoute
@Serializable data object SettingsRoute
@Serializable data object LicencesRoute
/** A full-screen conversation, above the tabs. */
@Serializable data class ConversationRoute(val id: String)

// ── Tabs (nested graph inside MainRoute) ────────────────────────────────────
@Serializable data object HomeTab
@Serializable data object ConversationsTab
@Serializable data object MemoryTab
@Serializable data object ActivityTab

enum class MainTab(
    val route: Any,
    @DrawableRes val icon: Int,
    @StringRes val label: Int,
) {
    Home(HomeTab, R.drawable.ic_home_fill, R.string.nav_home),
    Conversations(ConversationsTab, R.drawable.ic_chat, R.string.nav_conversations),
    Memory(MemoryTab, R.drawable.ic_brain, R.string.nav_memory),
    Activity(ActivityTab, R.drawable.ic_activity, R.string.nav_activity),
}
