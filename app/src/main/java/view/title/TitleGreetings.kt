package view.title

import androidx.annotation.StringRes

import DroidMaster.apps.R

object TitleGreetings {
    val list = listOf(
        R.string.greeting_help,
        R.string.greeting_assistance,
        R.string.greeting_explore,
        R.string.greeting_start,
        R.string.greeting_question,
        R.string.greeting_learn,
        R.string.greeting_know,
        R.string.greeting_thinking,
        R.string.greeting_ready,
        R.string.greeting_today,
        R.string.greeting_simplify,
        R.string.greeting_ideas
    )

    @StringRes
    fun random(): Int {
        return list.random()
    }
}
