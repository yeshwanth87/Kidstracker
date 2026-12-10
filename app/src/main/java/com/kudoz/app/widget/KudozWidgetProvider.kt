package com.kudoz.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.kudoz.app.MainActivity
import com.kudoz.app.R
import com.kudoz.app.data.local.AppPreferences
import com.kudoz.app.data.local.KudozDatabase
import com.kudoz.app.data.model.MonthlySummary
import com.kudoz.app.data.model.StreakCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.YearMonth
import java.time.ZoneId

class KudozWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                updateWidgets(context.applicationContext, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val EXTRA_QUICK_ADD_STARS = "extra_quick_add_stars"

        fun requestUpdate(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val component = ComponentName(appContext, KudozWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isEmpty()) return

            val intent = Intent(appContext, KudozWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            }
            appContext.sendBroadcast(intent)
        }

        private suspend fun updateWidgets(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            val dao = KudozDatabase.getInstance(context).kudozDao()
            val prefs = AppPreferences(context)
            val profiles = dao.getAllProfilesOnce()
            val savedId = prefs.getSelectedProfileId()
            val profile = profiles.find { it.id == savedId } ?: profiles.firstOrNull()

            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openAppPending = PendingIntent.getActivity(
                context,
                2101,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val quickAddIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_QUICK_ADD_STARS, true)
            }
            val quickAddPending = PendingIntent.getActivity(
                context,
                2102,
                quickAddIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val views = RemoteViews(context.packageName, R.layout.kudoz_widget)
            views.setOnClickPendingIntent(R.id.widget_root, openAppPending)
            views.setOnClickPendingIntent(R.id.widget_add_stars_btn, quickAddPending)

            if (profile == null) {
                views.setTextViewText(R.id.widget_profile_title, "🌟 Kudoz")
                views.setViewVisibility(R.id.widget_streak_badge, View.GONE)
                views.setTextViewText(R.id.widget_score_text, "Tap to add your first child")
                views.setProgressBar(R.id.widget_goal_progress, 100, 0, false)
                views.setTextViewText(R.id.widget_next_milestone, "6 Explorer Realms • Offline & Kid-Safe")
            } else {
                val now = YearMonth.now()
                val zone = ZoneId.systemDefault()
                val start = now.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
                val end = now.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()

                val monthEntries = dao.getEntriesForProfileInRangeOnce(profile.id, start, end)
                val allEntries = dao.getAllEntriesOnce().filter { it.profileId == profile.id }
                val overrides = dao.getOverridesForProfile(profile.id).first().associateBy { it.milestoneId }

                val summary = MonthlySummary(
                    yearMonth = now,
                    profile = profile,
                    entries = monthEntries,
                    milestoneOverrides = overrides
                )
                val streak = StreakCalculator.calculate(allEntries)
                val scoreStr = if (summary.netScore >= 0) "+${summary.netScore}" else "${summary.netScore}"

                views.setTextViewText(
                    R.id.widget_profile_title,
                    "${profile.avatarEmoji} ${profile.name} • ${summary.activeAgeGroup.shortLabel}"
                )
                if (streak.currentStreakDays > 0) {
                    views.setViewVisibility(R.id.widget_streak_badge, View.VISIBLE)
                    views.setTextViewText(R.id.widget_streak_badge, "🔥 ${streak.currentStreakDays}d")
                } else {
                    views.setViewVisibility(R.id.widget_streak_badge, View.GONE)
                }

                views.setTextViewText(
                    R.id.widget_score_text,
                    "$scoreStr ⭐ / Goal: ${profile.monthlyGoal}"
                )
                views.setProgressBar(
                    R.id.widget_goal_progress,
                    100,
                    (summary.goalProgress * 100).toInt().coerceIn(0, 100),
                    false
                )

                val next = summary.nextMilestone
                val milestoneLine = if (next != null) {
                    "${summary.activeRealm.emoji} Next: ${next.emoji} ${next.name} (${summary.starsToNextMilestone} ⭐ left)"
                } else {
                    "${summary.activeRealm.emoji} All ${summary.monthlyMilestones.size} milestones unlocked! 🎉"
                }
                views.setTextViewText(R.id.widget_next_milestone, milestoneLine)
            }

            appWidgetIds.forEach { id ->
                appWidgetManager.updateAppWidget(id, views)
            }
        }
    }
}
