package com.kudoz.app.data.export

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.kudoz.app.data.model.AgeGroup
import com.kudoz.app.data.model.BehaviorEntry
import com.kudoz.app.data.model.BehaviorPreset
import com.kudoz.app.data.model.ExplorerRealm
import com.kudoz.app.data.model.KidProfile
import com.kudoz.app.data.model.MilestoneOverride
import com.kudoz.app.data.model.RewardItem
import com.kudoz.app.data.model.RewardRedemption
import com.kudoz.app.data.model.RoutineSlot
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class KudozBackupData(
    val profiles: List<KidProfile>,
    val entries: List<BehaviorEntry>,
    val presets: List<BehaviorPreset>,
    val redemptions: List<RewardRedemption> = emptyList(),
    val milestoneOverrides: List<MilestoneOverride> = emptyList(),
    val rewardItems: List<RewardItem> = emptyList()
)

object DataExporter {

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.US)
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.US)

    fun buildCsv(
        profiles: List<KidProfile>,
        entries: List<BehaviorEntry>
    ): String {
        val profileMap = profiles.associateBy { it.id }
        val sb = StringBuilder()
        sb.appendLine("Date,Time,Child Name,Type,Behavior,Stars/Zaps,Notes")

        entries.sortedByDescending { it.timestamp }.forEach { entry ->
            val dt = Instant.ofEpochMilli(entry.timestamp).atZone(ZoneId.systemDefault())
            val dateStr = dt.format(dateFormatter)
            val timeStr = dt.format(timeFormatter)
            val childName = profileMap[entry.profileId]?.name ?: "Unknown"
            val typeStr = if (entry.points >= 0) "Star (+)" else "Zap (-)"

            sb.append(csvEscape(dateStr)).append(',')
            sb.append(csvEscape(timeStr)).append(',')
            sb.append(csvEscape(childName)).append(',')
            sb.append(csvEscape(typeStr)).append(',')
            sb.append(csvEscape(entry.title)).append(',')
            sb.append(entry.points).append(',')
            sb.appendLine(csvEscape(entry.notes))
        }
        return sb.toString()
    }

    fun buildBackupJson(
        profiles: List<KidProfile>,
        entries: List<BehaviorEntry>,
        presets: List<BehaviorPreset>,
        redemptions: List<RewardRedemption> = emptyList(),
        milestoneOverrides: List<MilestoneOverride> = emptyList(),
        rewardItems: List<RewardItem> = emptyList()
    ): String {
        val root = JSONObject()
        root.put("schemaVersion", 5)
        root.put("exportedAt", System.currentTimeMillis())

        val profilesArray = JSONArray()
        profiles.forEach { p ->
            profilesArray.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("avatarEmoji", p.avatarEmoji)
                    put("accentColorHex", p.accentColorHex)
                    put("monthlyGoal", p.monthlyGoal)
                    put("rewardTitle", p.rewardTitle)
                    put("createdAt", p.createdAt)
                    put("ageGroup", AgeGroup.fromName(p.ageGroup).name)
                    put("milestoneTheme", ExplorerRealm.fromName(p.milestoneTheme).name)
                }
            )
        }
        root.put("profiles", profilesArray)

        val entriesArray = JSONArray()
        entries.forEach { e ->
            entriesArray.put(
                JSONObject().apply {
                    put("id", e.id)
                    put("profileId", e.profileId)
                    put("title", e.title)
                    put("points", e.points)
                    put("notes", e.notes)
                    put("timestamp", e.timestamp)
                }
            )
        }
        root.put("entries", entriesArray)

        val presetsArray = JSONArray()
        presets.forEach { pr ->
            presetsArray.put(
                JSONObject().apply {
                    put("id", pr.id)
                    put("title", pr.title)
                    put("defaultPoints", pr.defaultPoints)
                    put("emoji", pr.emoji)
                    put("isDailyQuest", pr.isDailyQuest)
                    put("routineSlot", pr.routineSlotEnum.name)
                    put("tiersJson", pr.tiersJson)
                }
            )
        }
        root.put("presets", presetsArray)

        val redemptionsArray = JSONArray()
        redemptions.forEach { r ->
            redemptionsArray.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("profileId", r.profileId)
                    put("yearMonth", r.yearMonth)
                    put("rewardTitle", r.rewardTitle)
                    put("starsTarget", r.starsTarget)
                    put("starsAchieved", r.starsAchieved)
                    put("redeemedAt", r.redeemedAt)
                    put("pointsSpent", r.pointsSpent)
                }
            )
        }
        root.put("redemptions", redemptionsArray)

        val overridesArray = JSONArray()
        milestoneOverrides.forEach { ov ->
            overridesArray.put(
                JSONObject().apply {
                    put("id", ov.id)
                    put("profileId", ov.profileId)
                    put("milestoneId", ov.milestoneId)
                    put("customName", ov.customName)
                    put("customEmoji", ov.customEmoji)
                    put("customRequiredStars", ov.customRequiredStars)
                    put("customFact", ov.customFact)
                    put("customLesson", ov.customLesson)
                }
            )
        }
        root.put("milestoneOverrides", overridesArray)

        val rewardItemsArray = JSONArray()
        rewardItems.forEach { item ->
            rewardItemsArray.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("profileId", item.profileId)
                    put("title", item.title)
                    put("emoji", item.emoji)
                    put("starCost", item.starCost)
                    put("createdAt", item.createdAt)
                }
            )
        }
        root.put("rewardItems", rewardItemsArray)

        return root.toString(2)
    }

    fun parseBackupJson(jsonString: String): KudozBackupData {
        val root = JSONObject(jsonString)

        val profiles = mutableListOf<KidProfile>()
        val profilesArray = root.optJSONArray("profiles") ?: JSONArray()
        for (i in 0 until profilesArray.length()) {
            val obj = profilesArray.getJSONObject(i)
            profiles.add(
                KidProfile(
                    id = obj.optLong("id", 0L),
                    name = obj.getString("name"),
                    avatarEmoji = obj.optString("avatarEmoji", "🦁"),
                    accentColorHex = obj.optLong("accentColorHex", 0xFF4F46E5L),
                    monthlyGoal = obj.optInt("monthlyGoal", 100),
                    rewardTitle = obj.optString("rewardTitle", ""),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                    ageGroup = AgeGroup.fromName(obj.optString("ageGroup", "")).name,
                    milestoneTheme = ExplorerRealm.fromName(obj.optString("milestoneTheme", "")).name
                )
            )
        }

        val entries = mutableListOf<BehaviorEntry>()
        val entriesArray = root.optJSONArray("entries") ?: JSONArray()
        for (i in 0 until entriesArray.length()) {
            val obj = entriesArray.getJSONObject(i)
            entries.add(
                BehaviorEntry(
                    id = obj.optLong("id", 0L),
                    profileId = obj.getLong("profileId"),
                    title = obj.getString("title"),
                    points = obj.getInt("points"),
                    notes = obj.optString("notes", ""),
                    timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                )
            )
        }

        val presets = mutableListOf<BehaviorPreset>()
        val presetsArray = root.optJSONArray("presets") ?: JSONArray()
        for (i in 0 until presetsArray.length()) {
            val obj = presetsArray.getJSONObject(i)
            presets.add(
                BehaviorPreset(
                    id = obj.optLong("id", 0L),
                    title = obj.getString("title"),
                    defaultPoints = obj.getInt("defaultPoints"),
                    emoji = obj.optString("emoji", "⭐"),
                    isDailyQuest = obj.optBoolean("isDailyQuest", false),
                    routineSlot = RoutineSlot.fromName(obj.optString("routineSlot", "")).name,
                    tiersJson = obj.optString("tiersJson", "")
                )
            )
        }

        val redemptions = mutableListOf<RewardRedemption>()
        val redemptionsArray = root.optJSONArray("redemptions") ?: JSONArray()
        for (i in 0 until redemptionsArray.length()) {
            val obj = redemptionsArray.getJSONObject(i)
            redemptions.add(
                RewardRedemption(
                    id = obj.optLong("id", 0L),
                    profileId = obj.getLong("profileId"),
                    yearMonth = obj.getString("yearMonth"),
                    rewardTitle = obj.getString("rewardTitle"),
                    starsTarget = obj.optInt("starsTarget", 100),
                    starsAchieved = obj.optInt("starsAchieved", 100),
                    redeemedAt = obj.optLong("redeemedAt", System.currentTimeMillis()),
                    pointsSpent = obj.optInt("pointsSpent", 0)
                )
            )
        }

        val overrides = mutableListOf<MilestoneOverride>()
        val overridesArray = root.optJSONArray("milestoneOverrides") ?: JSONArray()
        for (i in 0 until overridesArray.length()) {
            val obj = overridesArray.getJSONObject(i)
            overrides.add(
                MilestoneOverride(
                    id = obj.optLong("id", 0L),
                    profileId = obj.getLong("profileId"),
                    milestoneId = obj.getString("milestoneId"),
                    customName = obj.getString("customName"),
                    customEmoji = obj.optString("customEmoji", "🌟"),
                    customRequiredStars = obj.optInt("customRequiredStars", 10),
                    customFact = obj.optString("customFact", ""),
                    customLesson = obj.optString("customLesson", "")
                )
            )
        }

        val rewardItems = mutableListOf<RewardItem>()
        val rewardItemsArray = root.optJSONArray("rewardItems") ?: JSONArray()
        for (i in 0 until rewardItemsArray.length()) {
            val obj = rewardItemsArray.getJSONObject(i)
            rewardItems.add(
                RewardItem(
                    id = obj.optLong("id", 0L),
                    profileId = obj.getLong("profileId"),
                    title = obj.getString("title"),
                    emoji = obj.optString("emoji", "🎁"),
                    starCost = obj.optInt("starCost", 20),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }

        return KudozBackupData(
            profiles = profiles,
            entries = entries,
            presets = presets,
            redemptions = redemptions,
            milestoneOverrides = overrides,
            rewardItems = rewardItems
        )
    }

    fun shareExportFile(
        context: Context,
        fileName: String,
        mimeType: String,
        content: String,
        subject: String,
        recipientEmail: String? = null
    ) {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, fileName)
        file.writeText(content, Charsets.UTF_8)

        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_STREAM, uri)
            if (!recipientEmail.isNullOrBlank()) {
                putExtra(Intent.EXTRA_EMAIL, arrayOf(recipientEmail))
            }
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(intent, subject))
    }

    private fun csvEscape(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        return if (needsQuotes) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }
}
