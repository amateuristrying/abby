package com.abby.app.feature.conversation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.abby.app.R
import com.abby.app.domain.model.SessionMode

/** How each [SessionMode] looks. Kept out of the domain so it stays Android-free. */
@get:DrawableRes
val SessionMode.icon: Int
    get() = when (this) {
        SessionMode.Chat -> R.drawable.ic_chat
        SessionMode.Brainstorm -> R.drawable.ic_bulb
        SessionMode.Write -> R.drawable.ic_pen
        SessionMode.List -> R.drawable.ic_list
        SessionMode.Plan -> R.drawable.ic_calendar
    }

@get:StringRes
val SessionMode.label: Int
    get() = when (this) {
        SessionMode.Chat -> R.string.conversation_mode_chat
        SessionMode.Brainstorm -> R.string.home_action_brainstorm
        SessionMode.Write -> R.string.home_action_write
        SessionMode.List -> R.string.home_action_list
        SessionMode.Plan -> R.string.home_action_plan
    }

@get:StringRes
val SessionMode.subtitle: Int
    get() = when (this) {
        SessionMode.Chat -> R.string.home_mode_chat_sub
        SessionMode.Brainstorm -> R.string.home_action_brainstorm_sub
        SessionMode.Write -> R.string.home_action_write_sub
        SessionMode.List -> R.string.home_action_list_sub
        SessionMode.Plan -> R.string.home_action_plan_sub
    }

/** Abby's opening line in an empty conversation. */
@get:StringRes
val SessionMode.intro: Int
    get() = when (this) {
        SessionMode.Chat -> R.string.conversation_intro_chat
        SessionMode.Brainstorm -> R.string.conversation_intro_brainstorm
        SessionMode.Write -> R.string.conversation_intro_write
        SessionMode.List -> R.string.conversation_intro_list
        SessionMode.Plan -> R.string.conversation_intro_plan
    }
