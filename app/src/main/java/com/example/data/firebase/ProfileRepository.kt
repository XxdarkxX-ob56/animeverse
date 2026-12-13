package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.AdminRecord
import com.example.data.model.AnimeSummary
import com.example.data.model.AppCustomization
import com.example.data.model.CustomList
import com.example.data.model.CustomVideoSource
import com.example.data.model.FavoriteAnime
import com.example.data.model.MembershipSubscription
import com.example.data.model.PlaybackPreferences
import com.example.data.model.UserAccount
import com.example.data.model.UserProfile
import com.example.data.model.WatchHistoryEntry
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import java.util.Date
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ProfileRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        const val BOOTSTRAPPED_ADMIN_EMAIL = "aybaragustin510@gmail.com"
    }

    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Debes iniciar sesión con Google.")

    private fun sanitizeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            .trim('_')
            .ifBlank { "id_${System.currentTimeMillis()}" }
            .take(128)

    private suspend fun DocumentReference.getCacheFirstOrNull(): DocumentSnapshot? {
        val cached = try {
            get(Source.CACHE).await()
        } catch (_: Exception) {
            null
        }
        if (cached != null && cached.exists()) return cached
        return try {
            get(Source.SERVER).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            val isOfflineOrTransient =
                e.code == FirebaseFirestoreException.Code.UNAVAILABLE ||
                    e.code == FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ||
                    e.message?.contains("offline", ignoreCase = true) == true
            if (isOfflineOrTransient) cached else throw e
        }
    }

    suspend fun ensureUserAccountInitialized(): Result<UserAccount> {
        val currentUser = auth.currentUser ?: return Result.failure(IllegalStateException("Sin sesión"))
        val uid = currentUser.uid
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.getCacheFirstOrNull()
            val email = currentUser.email?.takeIf { it.isNotBlank() } ?: "user_$uid@animeverse.app"
            val displayName = currentUser.displayName?.takeIf { it.isNotBlank() }?.take(100) ?: "Otaku"
            val photoUrl = currentUser.photoUrl?.toString()?.take(1000)
            val isBootstrappedAdmin = email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true) && currentUser.isEmailVerified

            if (snap == null || !snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to displayName,
                    "email" to email.take(320),
                    "photoUrl" to photoUrl,
                    "role" to if (isBootstrappedAdmin) "admin" else "user",
                    "activeProfileId" to "principal",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                docRef.set(payload).await()

                // Create default initial profile
                val profileRef = docRef.collection("profiles").document("principal")
                val profileSnap = profileRef.getCacheFirstOrNull()
                if (profileSnap == null || !profileSnap.exists()) {
                    profileRef.set(
                        mapOf(
                            "name" to displayName.take(30),
                            "avatarKey" to "cyber",
                            "maturityLevel" to "teen",
                            "preferredAudio" to "Español Latino",
                            "subtitlesOn" to true,
                            "autoPlayNext" to true,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            val refreshed = docRef.getCacheFirstOrNull()
                ?.toObject(UserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: UserAccount(userId = uid, displayName = displayName, email = email)
            Result.success(refreshed)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserAccount(userId: String): Flow<UserAccount?> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { it.toObject(UserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid && fsError != null) {
                        handleFirestoreError(fsError, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeIsAdmin(userId: String): Flow<Boolean> = flow {
        val uid = requireUserId()
        val email = auth.currentUser?.email
        val verified = auth.currentUser?.isEmailVerified == true
        if (email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true) && verified) {
            emit(true)
            return@flow
        }
        val path = "admins/$uid"
        emitAll(
            db.collection("admins").document(uid)
                .snapshots()
                .map { it.exists() }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid && fsError != null) {
                        handleFirestoreError(fsError, OperationType.GET, path)
                    }
                    emit(false)
                }
        )
    }

    fun observeProfiles(userId: String): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/profiles"
        emitAll(
            db.collection("users").document(uid).collection("profiles")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid && fsError != null) {
                        handleFirestoreError(fsError, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun selectActiveProfile(profileId: String): Result<Unit> {
        val safeId = sanitizeId(profileId)
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sin sesión"))
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "activeProfileId" to safeId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createOrUpdateProfile(
        profileId: String?,
        name: String,
        avatarKey: String,
        maturityLevel: String,
        preferredAudio: String,
        subtitlesOn: Boolean,
        autoPlayNext: Boolean
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sin sesión"))
        val safeId = if (profileId.isNullOrBlank()) {
            sanitizeId("prof_${System.currentTimeMillis()}")
        } else {
            sanitizeId(profileId)
        }
        val path = "users/$uid/profiles/$safeId"
        return try {
            val cleanName = name.trim().take(30)
            require(cleanName.isNotBlank()) { "El nombre del perfil es obligatorio." }
            val docRef = db.collection("users").document(uid).collection("profiles").document(safeId)
            val exists = docRef.getCacheFirstOrNull()?.exists() == true
            val safeMaturity = if (maturityLevel in listOf("all", "teen", "adult")) maturityLevel else "teen"
            if (!exists) {
                docRef.set(
                    mapOf(
                        "name" to cleanName,
                        "avatarKey" to avatarKey.take(50),
                        "maturityLevel" to safeMaturity,
                        "preferredAudio" to preferredAudio.take(20),
                        "subtitlesOn" to subtitlesOn,
                        "autoPlayNext" to autoPlayNext,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "name" to cleanName,
                        "avatarKey" to avatarKey.take(50),
                        "maturityLevel" to safeMaturity,
                        "preferredAudio" to preferredAudio.take(20),
                        "subtitlesOn" to subtitlesOn,
                        "autoPlayNext" to autoPlayNext,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(safeId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteProfile(profileId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sin sesión"))
        val safeId = sanitizeId(profileId)
        val path = "users/$uid/profiles/$safeId"
        return try {
            db.collection("users").document(uid).collection("profiles").document(safeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeFavorites(userId: String, profileId: String): Flow<List<FavoriteAnime>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val safeProf = sanitizeId(profileId)
        val path = "users/$uid/profiles/$safeProf/favorites"
        emitAll(
            db.collection("users").document(uid)
                .collection("profiles").document(safeProf)
                .collection("favorites")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FavoriteAnime::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid && fsError != null) {
                        handleFirestoreError(fsError, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun toggleFavorite(profileId: String, anime: AnimeSummary, currentlyFavorite: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sin sesión"))
        val safeProf = sanitizeId(profileId)
        val safeAnimeId = sanitizeId(anime.id)
        val path = "users/$uid/profiles/$safeProf/favorites/$safeAnimeId"
        return try {
            val docRef = db.collection("users").document(uid)
                .collection("profiles").document(safeProf)
                .collection("favorites").document(safeAnimeId)
            if (currentlyFavorite) {
                docRef.delete().await()
            } else {
                docRef.set(
                    mapOf(
                        "animeId" to safeAnimeId,
                        "title" to anime.title.trim().take(200).ifBlank { "Anime" },
                        "coverUrl" to anime.coverUrl.trim().take(1000),
                        "score" to anime.rating.coerceIn(0.0, 10.0),
                        "year" to anime.year.coerceIn(1900, 2100),
                        "genres" to anime.genres.take(15),
                        "totalEpisodes" to anime.episodesCount.coerceIn(0, 10000),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeCustomLists(userId: String, profileId: String): Flow<List<CustomList>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val safeProf = sanitizeId(profileId)
        val path = "users/$uid/profiles/$safeProf/lists"
        emitAll(
            db.collection("users").document(uid)
                .collection("profiles").document(safeProf)
                .collection("lists")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CustomList::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid && fsError != null) {
                        handleFirestoreError(fsError, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createCustomList(profileId: String, name: String, description: String): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sin sesión"))
        val safeProf = sanitizeId(profileId)
        val listId = sanitizeId("list_${System.currentTimeMillis()}")
        val path = "users/$uid/profiles/$safeProf/lists/$listId"
        return try {
            val cleanName = name.trim().take(40)
            require(cleanName.isNotBlank()) { "El nombre de la lista es obligatorio." }
            db.collection("users").document(uid)
                .collection("profiles").document(safeProf)
                .collection("lists").document(listId)
                .set(
                    mapOf(
                        "name" to cleanName,
                        "description" to description.trim().take(200),
                        "animeIds" to emptyList<String>(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(listId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateListAnimes(profileId: String, listId: String, animeIds: List<String>): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sin sesión"))
        val safeProf = sanitizeId(profileId)
        val safeListId = sanitizeId(listId)
        val path = "users/$uid/profiles/$safeProf/lists/$safeListId"
        return try {
            db.collection("users").document(uid)
                .collection("profiles").document(safeProf)
                .collection("lists").document(safeListId)
                .update(
                    mapOf(
                        "animeIds" to animeIds.distinct().take(100),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomList(profileId: String, listId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sin sesión"))
        val safeProf = sanitizeId(profileId)
        val safeListId = sanitizeId(listId)
        val path = "users/$uid/profiles/$safeProf/lists/$safeListId"
        return try {
            db.collection("users").document(uid)
                .collection("profiles").document(safeProf)
                .collection("lists").document(safeListId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeWatchHistory(userId: String, profileId: String): Flow<List<WatchHistoryEntry>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val safeProf = sanitizeId(profileId)
        val path = "users/$uid/profiles/$safeProf/watchHistory"
        emitAll(
            db.collection("users").document(uid)
                .collection("profiles").document(safeProf)
                .collection("watchHistory")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WatchHistoryEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid && fsError != null) {
                        handleFirestoreError(fsError, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveWatchProgress(
        profileId: String,
        animeId: String,
        animeTitle: String,
        coverUrl: String,
        seasonNumber: Int,
        episodeNumber: Int,
        episodeId: String,
        episodeTitle: String,
        positionMs: Long,
        durationMs: Long,
        completed: Boolean,
        audioLanguage: String,
        subtitlesOn: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sin sesión"))
        val safeProf = sanitizeId(profileId)
        val safeAnimeId = sanitizeId(animeId)
        val safeEpId = sanitizeId(episodeId)
        val historyId = sanitizeId("${safeAnimeId}_s${seasonNumber}_e$episodeNumber")
        val path = "users/$uid/profiles/$safeProf/watchHistory/$historyId"
        return try {
            val docRef = db.collection("users").document(uid)
                .collection("profiles").document(safeProf)
                .collection("watchHistory").document(historyId)
            val exists = docRef.getCacheFirstOrNull()?.exists() == true
            val clampedPos = positionMs.coerceIn(0L, 86400000L)
            val clampedDur = durationMs.coerceIn(0L, 86400000L)
            if (!exists) {
                docRef.set(
                    mapOf(
                        "animeId" to safeAnimeId,
                        "animeTitle" to animeTitle.trim().take(200).ifBlank { "Anime" },
                        "coverUrl" to coverUrl.trim().take(1000),
                        "seasonNumber" to seasonNumber.coerceIn(1, 100),
                        "episodeNumber" to episodeNumber.coerceIn(1, 10000),
                        "episodeId" to safeEpId,
                        "episodeTitle" to episodeTitle.trim().take(200).ifBlank { "Episodio $episodeNumber" },
                        "positionMs" to clampedPos,
                        "durationMs" to clampedDur,
                        "completed" to completed,
                        "audioLanguage" to audioLanguage.take(20).ifBlank { "ja" },
                        "subtitlesOn" to subtitlesOn,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "animeTitle" to animeTitle.trim().take(200).ifBlank { "Anime" },
                        "coverUrl" to coverUrl.trim().take(1000),
                        "seasonNumber" to seasonNumber.coerceIn(1, 100),
                        "episodeNumber" to episodeNumber.coerceIn(1, 10000),
                        "episodeId" to safeEpId,
                        "episodeTitle" to episodeTitle.trim().take(200).ifBlank { "Episodio $episodeNumber" },
                        "positionMs" to clampedPos,
                        "durationMs" to clampedDur,
                        "completed" to completed,
                        "audioLanguage" to audioLanguage.take(20).ifBlank { "ja" },
                        "subtitlesOn" to subtitlesOn,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeCustomSources(userId: String): Flow<List<CustomVideoSource>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/customSources"
        emitAll(
            db.collection("users").document(uid).collection("customSources")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CustomVideoSource::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid && fsError != null) {
                        handleFirestoreError(fsError, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveCustomSource(
        animeId: String,
        seasonNumber: Int,
        episodeNumber: Int,
        title: String,
        videoUrl: String,
        audioLanguage: String,
        subtitleUrl: String?,
        addAsBackup: Boolean = false
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sin sesión"))
        val safeAnimeId = sanitizeId(animeId)
        val sourceId = if (addAsBackup) {
            sanitizeId("${safeAnimeId}_s${seasonNumber}_e${episodeNumber}_bak_${System.currentTimeMillis() % 100000}")
        } else {
            sanitizeId("${safeAnimeId}_s${seasonNumber}_e$episodeNumber")
        }
        val path = "users/$uid/customSources/$sourceId"
        return try {
            val cleanUrl = videoUrl.trim().take(2000)
            require(cleanUrl.isNotBlank()) { "La URL o fuente de video es obligatoria." }
            val docRef = db.collection("users").document(uid).collection("customSources").document(sourceId)
            val exists = docRef.getCacheFirstOrNull()?.exists() == true
            val cleanSub = subtitleUrl?.trim()?.takeIf { it.isNotBlank() }?.take(2000)
            if (!exists) {
                val payload = mapOf(
                    "animeId" to safeAnimeId,
                    "seasonNumber" to seasonNumber.coerceIn(1, 100),
                    "episodeNumber" to episodeNumber.coerceIn(1, 10000),
                    "title" to title.trim().take(200).ifBlank { "Episodio $episodeNumber" },
                    "videoUrl" to cleanUrl,
                    "audioLanguage" to audioLanguage.take(20).ifBlank { "Español Latino" },
                    "subtitleUrl" to cleanSub,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "title" to title.trim().take(200).ifBlank { "Episodio $episodeNumber" },
                    "videoUrl" to cleanUrl,
                    "audioLanguage" to audioLanguage.take(20).ifBlank { "Español Latino" },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanSub != null) updates["subtitleUrl"] = cleanSub
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomSource(sourceId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sin sesión"))
        val safeId = sanitizeId(sourceId)
        val path = "users/$uid/customSources/$safeId"
        return try {
            db.collection("users").document(uid).collection("customSources").document(safeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Admin User Management ---
    fun observeAllUsersForAdmin(): Flow<List<UserAccount>> =
        db.collection("users")
            .snapshots()
            .map { snap ->
                snap.toObjects(UserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                if (auth.currentUser != null && fsError != null) {
                    handleFirestoreError(fsError, OperationType.LIST, "users")
                }
                throw error
            }

    suspend fun setUserAdminStatus(targetUser: UserAccount, makeAdmin: Boolean): Result<Unit> {
        val adminUid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sin sesión"))
        val safeTargetUid = sanitizeId(targetUser.userId)
        val adminPath = "admins/$safeTargetUid"
        val userPath = "users/$safeTargetUid"
        return try {
            if (makeAdmin) {
                db.collection("admins").document(safeTargetUid).set(
                    mapOf(
                        "uid" to safeTargetUid,
                        "email" to targetUser.email.take(320),
                        "grantedBy" to adminUid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                db.collection("users").document(safeTargetUid).update(
                    mapOf("role" to "admin", "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            } else {
                db.collection("admins").document(safeTargetUid).delete().await()
                db.collection("users").document(safeTargetUid).update(
                    mapOf("role" to "user", "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "$adminPath | $userPath")
            Result.failure(e)
        }
    }

    // --- Membership ($2.000 ARS/mes) & App Customization ---
    fun observeMembership(userId: String): Flow<MembershipSubscription?> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/membership/plus"
        emitAll(
            db.collection("users").document(uid).collection("membership").document("plus")
                .snapshots()
                .map { it.toObject(MembershipSubscription::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid && fsError != null) {
                        handleFirestoreError(fsError, OperationType.GET, path)
                    }
                    emit(null)
                }
        )
    }

    suspend fun setMembershipActive(
        targetUserId: String? = null,
        active: Boolean,
        paymentLabel: String = "Activación Plus ($2.000 ARS/mes)"
    ): Result<Unit> {
        val currentUid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sin sesión"))
        val safeTargetUid = sanitizeId(targetUserId ?: currentUid)
        val path = "users/$safeTargetUid/membership/plus"
        return try {
            val docRef = db.collection("users").document(safeTargetUid).collection("membership").document("plus")
            val exists = docRef.getCacheFirstOrNull()?.exists() == true
            val planId = if (active) "plus_ars_2000" else "free"
            val planName = if (active) "AnimeVerse Plus" else "Plan Gratuito"
            val priceArs = if (active) 2000 else 0
            val cleanLabel = paymentLabel.trim().take(60).ifBlank { "Plan AnimeVerse" }
            val expiresAtTs = if (active) {
                Timestamp(Date(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000))
            } else {
                Timestamp(Date(System.currentTimeMillis() - 1000L))
            }
            if (!exists) {
                docRef.set(
                    mapOf(
                        "userId" to safeTargetUid,
                        "planId" to planId,
                        "planName" to planName,
                        "priceArs" to priceArs,
                        "currency" to "ARS",
                        "active" to active,
                        "paymentLabel" to cleanLabel,
                        "expiresAt" to expiresAtTs,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "planId" to planId,
                        "planName" to planName,
                        "priceArs" to priceArs,
                        "currency" to "ARS",
                        "active" to active,
                        "paymentLabel" to cleanLabel,
                        "expiresAt" to expiresAtTs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    /**
     * Verifies membership directly against the Firestore server (never trusts local UI state)
     * and validates server security rules on the protected /omegaSources collection.
     */
    suspend fun verifyActiveMembershipFromServer(): Boolean {
        val uid = auth.currentUser?.uid ?: return false
        return try {
            val membershipSnap = db.collection("users").document(uid)
                .collection("membership").document("plus")
                .get(Source.SERVER)
                .await()
            val sub = membershipSnap.toObject(
                MembershipSubscription::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            if (sub == null || !sub.isValidAt()) {
                return false
            }
            // Server-enforced rule gate check on protected omegaSources collection
            db.collection("omegaSources").limit(1).get(Source.SERVER).await()
            true
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    fun observeCustomization(userId: String): Flow<AppCustomization> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/preferences/customization"
        emitAll(
            db.collection("users").document(uid).collection("preferences").document("customization")
                .snapshots()
                .map { snap ->
                    snap.toObject(AppCustomization::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: AppCustomization()
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid && fsError != null) {
                        handleFirestoreError(fsError, OperationType.GET, path)
                    }
                    emit(AppCustomization())
                }
        )
    }

    suspend fun saveCustomization(customization: AppCustomization): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sin sesión"))
        val path = "users/$uid/preferences/customization"
        return try {
            val docRef = db.collection("users").document(uid).collection("preferences").document("customization")
            val exists = docRef.getCacheFirstOrNull()?.exists() == true
            val safeTheme = customization.themeKey.takeIf {
                it in listOf("cyber_violet", "super_saiyan", "crimson_eclipse", "emerald_matrix", "sakura_neon")
            } ?: "cyber_violet"
            val safeBg = customization.backgroundStyle.takeIf {
                it in listOf("void", "nebula", "amoled")
            } ?: "void"
            val safeShape = customization.cardShapeStyle.takeIf {
                it in listOf("rounded", "sharp", "pill")
            } ?: "rounded"
            val safeGrid = customization.gridColumnsMode.takeIf {
                it in listOf("auto", "compact", "large")
            } ?: "auto"
            val safeSeek = customization.seekIncrementSeconds.takeIf { it in listOf(5, 10, 15, 30) } ?: 10
            val safeBadge = customization.customBadge.trim().take(30)

            if (!exists) {
                docRef.set(
                    mapOf(
                        "themeKey" to safeTheme,
                        "backgroundStyle" to safeBg,
                        "cardShapeStyle" to safeShape,
                        "gridColumnsMode" to safeGrid,
                        "neonGlowEnabled" to customization.neonGlowEnabled,
                        "seekIncrementSeconds" to safeSeek,
                        "customBadge" to safeBadge,
                        "showWeeklyPick" to customization.showWeeklyPick,
                        "showGenresStrip" to customization.showGenresStrip,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "themeKey" to safeTheme,
                        "backgroundStyle" to safeBg,
                        "cardShapeStyle" to safeShape,
                        "gridColumnsMode" to safeGrid,
                        "neonGlowEnabled" to customization.neonGlowEnabled,
                        "seekIncrementSeconds" to safeSeek,
                        "customBadge" to safeBadge,
                        "showWeeklyPick" to customization.showWeeklyPick,
                        "showGenresStrip" to customization.showGenresStrip,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observePlaybackPreferences(userId: String): Flow<PlaybackPreferences> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/preferences/playback"
        emitAll(
            db.collection("users").document(uid).collection("preferences").document("playback")
                .snapshots()
                .map { snap ->
                    snap.toObject(PlaybackPreferences::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: PlaybackPreferences()
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid && fsError != null) {
                        handleFirestoreError(fsError, OperationType.GET, path)
                    }
                    emit(PlaybackPreferences())
                }
        )
    }

    suspend fun savePlaybackPreferences(prefs: PlaybackPreferences): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sin sesión"))
        val path = "users/$uid/preferences/playback"
        return try {
            val docRef = db.collection("users").document(uid).collection("preferences").document("playback")
            val exists = docRef.getCacheFirstOrNull()?.exists() == true
            val safeServer = prefs.lastServer.takeIf { it in listOf("zeus", "dark", "omega") } ?: "zeus"
            val safeSpeed = prefs.playbackSpeed.coerceIn(0.25, 3.0)
            val safeAudio = prefs.preferredAudio.trim().take(40).ifBlank { "Español Latino" }
            val safeQuality = prefs.preferredQuality.trim().take(30).ifBlank { "Auto" }
            val safeAnimeId = prefs.lastAnimeId.trim().take(128)
            val safeTitle = prefs.lastAnimeTitle.trim().take(200)
            val safeSeason = prefs.lastSeasonNumber.coerceIn(1, 100)
            val safeEp = prefs.lastEpisodeNumber.coerceIn(1, 10000)
            val safePos = prefs.lastPositionMs.coerceIn(0L, 86400000L)

            if (!exists) {
                docRef.set(
                    mapOf(
                        "lastAnimeId" to safeAnimeId,
                        "lastAnimeTitle" to safeTitle,
                        "lastSeasonNumber" to safeSeason,
                        "lastEpisodeNumber" to safeEp,
                        "lastPositionMs" to safePos,
                        "lastServer" to safeServer,
                        "preferredAudio" to safeAudio,
                        "subtitlesOn" to prefs.subtitlesOn,
                        "playbackSpeed" to safeSpeed,
                        "preferredQuality" to safeQuality,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "lastAnimeId" to safeAnimeId,
                        "lastAnimeTitle" to safeTitle,
                        "lastSeasonNumber" to safeSeason,
                        "lastEpisodeNumber" to safeEp,
                        "lastPositionMs" to safePos,
                        "lastServer" to safeServer,
                        "preferredAudio" to safeAudio,
                        "subtitlesOn" to prefs.subtitlesOn,
                        "playbackSpeed" to safeSpeed,
                        "preferredQuality" to safeQuality,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
