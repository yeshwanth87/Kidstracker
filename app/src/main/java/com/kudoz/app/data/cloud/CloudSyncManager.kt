package com.kudoz.app.data.cloud

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.kudoz.app.data.export.KudozBackupData
import com.kudoz.app.data.model.AgeGroup
import com.kudoz.app.data.model.BehaviorEntry
import com.kudoz.app.data.model.BehaviorPreset
import com.kudoz.app.data.model.ExplorerRealm
import com.kudoz.app.data.model.KidProfile
import com.kudoz.app.data.model.MilestoneOverride
import com.kudoz.app.data.model.RewardItem
import com.kudoz.app.data.model.RewardRedemption
import com.kudoz.app.data.model.RoutineSlot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

data class CloudAccountState(
    val isSignedIn: Boolean = false,
    val uid: String? = null,
    val email: String? = null,
    val isSyncing: Boolean = false,
    val lastSyncMillis: Long? = null
)

class CloudSyncManager {

    private val auth: FirebaseAuth by lazy { Firebase.auth }
    private val db: FirebaseFirestore by lazy { Firebase.firestore }

    private val _accountState = MutableStateFlow(readAuthState())
    val accountState: StateFlow<CloudAccountState> = _accountState.asStateFlow()

    init {
        auth.addAuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            _accountState.value = _accountState.value.copy(
                isSignedIn = user != null,
                uid = user?.uid,
                email = user?.email
            )
        }
    }

    private fun readAuthState(): CloudAccountState {
        val user = runCatching { auth.currentUser }.getOrNull()
        return CloudAccountState(
            isSignedIn = user != null,
            uid = user?.uid,
            email = user?.email
        )
    }

    suspend fun signUp(email: String, password: String): Result<String> = runCatching {
        val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val user = result.user ?: error("Account creation failed.")
        user.uid
    }

    suspend fun signIn(email: String, password: String): Result<String> = runCatching {
        val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
        val user = result.user ?: error("Sign-in failed.")
        user.uid
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> = runCatching {
        auth.sendPasswordResetEmail(email.trim()).await()
        Unit
    }

    fun signOut() {
        auth.signOut()
        _accountState.value = CloudAccountState()
    }

    suspend fun pushBackupToCloud(backup: KudozBackupData): Result<Unit> = runCatching {
        val user = auth.currentUser ?: error("Not signed in.")
        val userDoc = db.collection("users").document(user.uid)

        _accountState.value = _accountState.value.copy(isSyncing = true)
        try {
            // Update user root document
            userDoc.set(
                mapOf(
                    "email" to (user.email ?: "").take(254),
                    "updatedAt" to System.currentTimeMillis()
                )
            ).await()

            // Sync each subcollection cleanly (upsert current items + remove deleted items)
            syncSubcollection(
                parentDoc = userDoc,
                subcollectionName = "profiles",
                desiredDocs = backup.profiles.associate { p ->
                    p.id.toString() to mapOf(
                        "id" to p.id,
                        "name" to p.name.trim().take(80).ifEmpty { "Child" },
                        "avatarEmoji" to p.avatarEmoji.take(16).ifEmpty { "🦁" },
                        "accentColorHex" to p.accentColorHex,
                        "monthlyGoal" to p.monthlyGoal.coerceIn(10, 100_000),
                        "rewardTitle" to p.rewardTitle.trim().take(120),
                        "createdAt" to p.createdAt.coerceAtLeast(0L),
                        "ageGroup" to AgeGroup.fromName(p.ageGroup).name,
                        "milestoneTheme" to ExplorerRealm.fromName(p.milestoneTheme).name
                    )
                }
            )

            syncSubcollection(
                parentDoc = userDoc,
                subcollectionName = "entries",
                desiredDocs = backup.entries
                    .associate { e ->
                        e.id.toString() to mapOf(
                            "id" to e.id,
                            "profileId" to e.profileId,
                            "title" to e.title.trim().take(120).ifEmpty { "Entry" },
                            "points" to e.points.coerceIn(-1000, 1000),
                            "notes" to e.notes.trim().take(1000),
                            "timestamp" to e.timestamp.coerceAtLeast(0L)
                        )
                    }
            )

            syncSubcollection(
                parentDoc = userDoc,
                subcollectionName = "presets",
                desiredDocs = backup.presets
                    .associate { pr ->
                        pr.id.toString() to mapOf(
                            "id" to pr.id,
                            "title" to pr.title.trim().take(120).ifEmpty { "Habit" },
                            "defaultPoints" to pr.defaultPoints.coerceIn(-1000, 1000),
                            "emoji" to pr.emoji.take(16).ifEmpty { "⭐" },
                            "isDailyQuest" to pr.isDailyQuest,
                            "routineSlot" to pr.routineSlotEnum.name,
                            "tiersJson" to pr.tiersJson.take(2000)
                        )
                    }
            )

            // Best-effort sync for redemptions (safe if older Firestore rules are still deployed)
            runCatching {
                syncSubcollection(
                    parentDoc = userDoc,
                    subcollectionName = "redemptions",
                    desiredDocs = backup.redemptions
                        .filter { it.rewardTitle.isNotBlank() }
                        .associate { r ->
                            r.id.toString() to mapOf(
                                "id" to r.id,
                                "profileId" to r.profileId,
                                "yearMonth" to r.yearMonth.take(7),
                                "rewardTitle" to r.rewardTitle.trim().take(120),
                                "starsTarget" to r.starsTarget.coerceIn(1, 100_000),
                                "starsAchieved" to r.starsAchieved.coerceIn(-100_000, 1_000_000),
                                "redeemedAt" to r.redeemedAt.coerceAtLeast(0L),
                                "pointsSpent" to r.pointsSpent.coerceIn(0, 100_000)
                            )
                        }
                )
            }

            // Best-effort sync for parent milestone overrides
            runCatching {
                syncSubcollection(
                    parentDoc = userDoc,
                    subcollectionName = "milestoneOverrides",
                    desiredDocs = backup.milestoneOverrides
                        .filter { it.milestoneId.isNotBlank() && it.id > 0 }
                        .associate { ov ->
                            ov.id.toString() to mapOf(
                                "id" to ov.id,
                                "profileId" to ov.profileId,
                                "milestoneId" to ov.milestoneId.trim().take(80),
                                "customName" to ov.customName.trim().take(80).ifEmpty { "Milestone" },
                                "customEmoji" to ov.customEmoji.take(16).ifEmpty { "🌟" },
                                "customRequiredStars" to ov.customRequiredStars.coerceIn(1, 100_000),
                                "customFact" to ov.customFact.trim().take(500),
                                "customLesson" to ov.customLesson.trim().take(500)
                            )
                        }
                )
            }

            // Best-effort sync for Reward Shop items (v1.4.0+)
            runCatching {
                syncSubcollection(
                    parentDoc = userDoc,
                    subcollectionName = "rewardItems",
                    desiredDocs = backup.rewardItems
                        .filter { it.title.isNotBlank() && it.id > 0 }
                        .associate { item ->
                            item.id.toString() to mapOf(
                                "id" to item.id,
                                "profileId" to item.profileId,
                                "title" to item.title.trim().take(100),
                                "emoji" to item.emoji.take(16).ifEmpty { "🎁" },
                                "starCost" to item.starCost.coerceIn(1, 100_000),
                                "createdAt" to item.createdAt.coerceAtLeast(0L)
                            )
                        }
                )
            }

            _accountState.value = _accountState.value.copy(
                isSyncing = false,
                lastSyncMillis = System.currentTimeMillis()
            )
        } catch (t: Throwable) {
            _accountState.value = _accountState.value.copy(isSyncing = false)
            throw t
        }
    }

    suspend fun pullBackupFromCloud(): Result<KudozBackupData> = runCatching {
        val user = auth.currentUser ?: error("Not signed in.")
        val userDoc = db.collection("users").document(user.uid)

        _accountState.value = _accountState.value.copy(isSyncing = true)
        try {
            val profilesSnap = userDoc.collection("profiles").get().await()
            val profiles = profilesSnap.documents.mapNotNull { doc ->
                val id = doc.getLong("id") ?: return@mapNotNull null
                val name = doc.getString("name") ?: return@mapNotNull null
                KidProfile(
                    id = id,
                    name = name,
                    avatarEmoji = doc.getString("avatarEmoji") ?: "🦁",
                    accentColorHex = doc.getLong("accentColorHex") ?: 0xFF4F46E5L,
                    monthlyGoal = (doc.getLong("monthlyGoal") ?: 100L).toInt(),
                    rewardTitle = doc.getString("rewardTitle") ?: "",
                    createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                    ageGroup = AgeGroup.fromName(doc.getString("ageGroup")).name,
                    milestoneTheme = ExplorerRealm.fromName(doc.getString("milestoneTheme")).name
                )
            }

            val entriesSnap = userDoc.collection("entries").get().await()
            val entries = entriesSnap.documents.mapNotNull { doc ->
                val id = doc.getLong("id") ?: return@mapNotNull null
                val profileId = doc.getLong("profileId") ?: return@mapNotNull null
                val title = doc.getString("title") ?: return@mapNotNull null
                val points = (doc.getLong("points") ?: return@mapNotNull null).toInt()
                BehaviorEntry(
                    id = id,
                    profileId = profileId,
                    title = title,
                    points = points,
                    notes = doc.getString("notes") ?: "",
                    timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
                )
            }

            val presetsSnap = userDoc.collection("presets").get().await()
            val presets = presetsSnap.documents.mapNotNull { doc ->
                val id = doc.getLong("id") ?: return@mapNotNull null
                val title = doc.getString("title") ?: return@mapNotNull null
                val defaultPoints = (doc.getLong("defaultPoints") ?: return@mapNotNull null).toInt()
                BehaviorPreset(
                    id = id,
                    title = title,
                    defaultPoints = defaultPoints,
                    emoji = doc.getString("emoji") ?: "⭐",
                    isDailyQuest = doc.getBoolean("isDailyQuest") ?: false,
                    routineSlot = RoutineSlot.fromName(doc.getString("routineSlot")).name,
                    tiersJson = doc.getString("tiersJson") ?: ""
                )
            }

            val redemptions = runCatching {
                val redemptionsSnap = userDoc.collection("redemptions").get().await()
                redemptionsSnap.documents.mapNotNull { doc ->
                    val id = doc.getLong("id") ?: return@mapNotNull null
                    val profileId = doc.getLong("profileId") ?: return@mapNotNull null
                    val yearMonth = doc.getString("yearMonth") ?: return@mapNotNull null
                    val rewardTitle = doc.getString("rewardTitle") ?: return@mapNotNull null
                    RewardRedemption(
                        id = id,
                        profileId = profileId,
                        yearMonth = yearMonth,
                        rewardTitle = rewardTitle,
                        starsTarget = (doc.getLong("starsTarget") ?: 100L).toInt(),
                        starsAchieved = (doc.getLong("starsAchieved") ?: 100L).toInt(),
                        redeemedAt = doc.getLong("redeemedAt") ?: System.currentTimeMillis(),
                        pointsSpent = (doc.getLong("pointsSpent") ?: 0L).toInt()
                    )
                }
            }.getOrDefault(emptyList())

            val milestoneOverrides = runCatching {
                val overridesSnap = userDoc.collection("milestoneOverrides").get().await()
                overridesSnap.documents.mapNotNull { doc ->
                    val id = doc.getLong("id") ?: return@mapNotNull null
                    val profileId = doc.getLong("profileId") ?: return@mapNotNull null
                    val milestoneId = doc.getString("milestoneId") ?: return@mapNotNull null
                    val customName = doc.getString("customName") ?: return@mapNotNull null
                    MilestoneOverride(
                        id = id,
                        profileId = profileId,
                        milestoneId = milestoneId,
                        customName = customName,
                        customEmoji = doc.getString("customEmoji") ?: "🌟",
                        customRequiredStars = (doc.getLong("customRequiredStars") ?: 10L).toInt(),
                        customFact = doc.getString("customFact") ?: "",
                        customLesson = doc.getString("customLesson") ?: ""
                    )
                }
            }.getOrDefault(emptyList())

            val rewardItems = runCatching {
                val rewardsSnap = userDoc.collection("rewardItems").get().await()
                rewardsSnap.documents.mapNotNull { doc ->
                    val id = doc.getLong("id") ?: return@mapNotNull null
                    val profileId = doc.getLong("profileId") ?: return@mapNotNull null
                    val title = doc.getString("title") ?: return@mapNotNull null
                    RewardItem(
                        id = id,
                        profileId = profileId,
                        title = title,
                        emoji = doc.getString("emoji") ?: "🎁",
                        starCost = (doc.getLong("starCost") ?: 20L).toInt(),
                        createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
                    )
                }
            }.getOrDefault(emptyList())

            _accountState.value = _accountState.value.copy(
                isSyncing = false,
                lastSyncMillis = System.currentTimeMillis()
            )
            KudozBackupData(
                profiles = profiles,
                entries = entries,
                presets = presets,
                redemptions = redemptions,
                milestoneOverrides = milestoneOverrides,
                rewardItems = rewardItems
            )
        } catch (t: Throwable) {
            _accountState.value = _accountState.value.copy(isSyncing = false)
            throw t
        }
    }

    suspend fun deleteAccountAndCloudData(): Result<Unit> = runCatching {
        val user = auth.currentUser ?: error("Not signed in.")
        val userDoc = db.collection("users").document(user.uid)

        _accountState.value = _accountState.value.copy(isSyncing = true)
        try {
            runCatching { deleteAllInSubcollection(userDoc, "rewardItems") }
            runCatching { deleteAllInSubcollection(userDoc, "milestoneOverrides") }
            runCatching { deleteAllInSubcollection(userDoc, "redemptions") }
            deleteAllInSubcollection(userDoc, "entries")
            deleteAllInSubcollection(userDoc, "profiles")
            deleteAllInSubcollection(userDoc, "presets")
            userDoc.delete().await()
            user.delete().await()
            _accountState.value = CloudAccountState()
        } catch (t: Throwable) {
            _accountState.value = _accountState.value.copy(isSyncing = false)
            throw t
        }
    }

    private suspend fun syncSubcollection(
        parentDoc: DocumentReference,
        subcollectionName: String,
        desiredDocs: Map<String, Map<String, Any>>
    ) {
        val collection = parentDoc.collection(subcollectionName)
        val existingIds = collection.get().await().documents.map { it.id }.toSet()
        val idsToDelete = existingIds - desiredDocs.keys

        // Commit writes in safe chunks (< 500 ops per Firestore batch)
        desiredDocs.entries.chunked(400).forEach { chunk ->
            val batch = db.batch()
            chunk.forEach { (docId, payload) ->
                batch.set(collection.document(docId), payload)
            }
            batch.commit().await()
        }

        // Commit deletes in safe chunks
        idsToDelete.chunked(400).forEach { chunk ->
            val batch = db.batch()
            chunk.forEach { docId ->
                batch.delete(collection.document(docId))
            }
            batch.commit().await()
        }
    }

    private suspend fun deleteAllInSubcollection(
        parentDoc: DocumentReference,
        subcollectionName: String
    ) {
        val docs = parentDoc.collection(subcollectionName).get().await().documents
        docs.chunked(400).forEach { chunk ->
            val batch = db.batch()
            chunk.forEach { doc -> batch.delete(doc.reference) }
            batch.commit().await()
        }
    }
}
