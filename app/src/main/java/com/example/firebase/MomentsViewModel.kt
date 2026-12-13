package com.example.firebase

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import java.security.SecureRandom
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

enum class MomentsFeedFilter {
  TRENDING,
  FOLLOWING,
}

data class MomentsUiState(
  val filter: MomentsFeedFilter = MomentsFeedFilter.TRENDING,
  val items: List<MomentDoc> = emptyList(),
  val isInitialLoading: Boolean = true,
  val isLoadingMore: Boolean = false,
  val hasMore: Boolean = true,
  val feedError: String? = null,
  val followingCreators: Map<String, FollowingCreatorDoc> = emptyMap(),
  val userReactions: Map<String, String> = emptyMap(),
  val activeCommentsMomentId: String? = null,
  val comments: List<MomentCommentDoc> = emptyList(),
  val isLoadingComments: Boolean = false,
  val isPublishing: Boolean = false,
  val statusBanner: String? = null,
)

class MomentsViewModel(
  private val uid: String,
  appContext: Context,
) : ViewModel() {

  private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
    appContext.getString(R.string.firestore_database_id),
  )
  private val random = SecureRandom()

  private val _uiState = MutableStateFlow(MomentsUiState())
  val uiState: StateFlow<MomentsUiState> = _uiState.asStateFlow()

  private var followingReg: ListenerRegistration? = null
  private var commentsReg: ListenerRegistration? = null
  private var lastCursorSnapshot: DocumentSnapshot? = null
  private val viewedInSession = mutableSetOf<String>()
  private var seededCurated = false

  init {
    observeFollowing()
    refreshFeed()
  }

  override fun onCleared() {
    followingReg?.remove()
    commentsReg?.remove()
    super.onCleared()
  }

  private fun observeFollowing() {
    followingReg?.remove()
    followingReg = db.collection("users").document(uid).collection("following")
      .addSnapshotListener { snap, _ ->
        val map = snap?.documents.orEmpty()
          .mapNotNull {
            it.toObject(
              FollowingCreatorDoc::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
          }
          .associateBy { it.creatorKey }
        val prevKeys = _uiState.value.followingCreators.keys
        _uiState.update { it.copy(followingCreators = map) }
        if (_uiState.value.filter == MomentsFeedFilter.FOLLOWING && prevKeys != map.keys) {
          refreshFeed()
        }
      }
  }

  fun setFilter(filter: MomentsFeedFilter) {
    if (_uiState.value.filter == filter) return
    _uiState.update { it.copy(filter = filter) }
    refreshFeed()
  }

  fun refreshFeed() {
    lastCursorSnapshot = null
    _uiState.update {
      it.copy(
        items = emptyList(),
        isInitialLoading = true,
        isLoadingMore = false,
        hasMore = true,
        feedError = null,
      )
    }
    loadMore(isInitial = true)
  }

  fun loadMore(isInitial: Boolean = false) {
    val curr = _uiState.value
    if (!isInitial && (curr.isLoadingMore || curr.isInitialLoading || !curr.hasMore)) return
    viewModelScope.launch {
      if (!isInitial) {
        _uiState.update { it.copy(isLoadingMore = true, feedError = null) }
      }
      try {
        val pageSize = 6L
        val collected = mutableListOf<MomentDoc>()
        var exhausted = false
        var loops = 0
        val followingKeys = _uiState.value.followingCreators.keys

        do {
          var q = db.collection("moments")
            .orderBy("trendingScore", Query.Direction.DESCENDING)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(pageSize)
          lastCursorSnapshot?.let { cursor -> q = q.startAfter(cursor) }

          var snap = q.get().await()
          if (snap.isEmpty && lastCursorSnapshot == null && !seededCurated) {
            seededCurated = true
            seedInitialVideoMoments()
            snap = q.get().await()
          }

          if (snap.isEmpty) {
            exhausted = true
            break
          }

          lastCursorSnapshot = snap.documents.lastOrNull()
          if (snap.size() < pageSize) {
            exhausted = true
          }

          val parsed = snap.documents.mapNotNull { doc ->
            doc.toObject(
              MomentDoc::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
          }
          val filtered = if (_uiState.value.filter == MomentsFeedFilter.FOLLOWING) {
            parsed.filter { it.creatorKey in followingKeys }
          } else {
            parsed
          }
          collected.addAll(filtered)
          loops++
        } while (_uiState.value.filter == MomentsFeedFilter.FOLLOWING && collected.size < 3 && !exhausted && loops < 4)

        val merged = if (isInitial) {
          collected.distinctBy { it.id }
        } else {
          (_uiState.value.items + collected).distinctBy { it.id }
        }

        // Hydrate current user's reactions for newly loaded moments
        val reactionUpdates = mutableMapOf<String, String>()
        collected.forEach { m ->
          runCatching {
            val rSnap = db.collection("moments").document(m.id)
              .collection("reactions").document(uid).get().await()
            if (rSnap.exists()) {
              val emoji = rSnap.getString("emoji").orEmpty()
              if (emoji.isNotBlank()) reactionUpdates[m.id] = emoji
            }
          }
        }

        _uiState.update { state ->
          state.copy(
            items = merged,
            isInitialLoading = false,
            isLoadingMore = false,
            hasMore = !exhausted,
            feedError = null,
            userReactions = state.userReactions + reactionUpdates,
          )
        }
      } catch (e: Exception) {
        _uiState.update {
          it.copy(
            isInitialLoading = false,
            isLoadingMore = false,
            feedError = e.localizedMessage ?: "Unable to load Moments right now.",
          )
        }
      }
    }
  }

  private suspend fun seedInitialVideoMoments() {
    val samples = listOf(
      MomentDoc(
        id = "curated_blaze_01",
        authorUid = uid,
        authorName = "BlazeCreator",
        authorHandle = "@blazecreator",
        authorAvatarUrl = "",
        creatorKey = "creator_blaze",
        title = "Boss Arena Combo Highlights",
        caption = "Clean dragon combo & aerial finish on stage 4!",
        videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
        thumbnailUrl = "",
        sourceType = "CURATED",
        durationMs = 15_000L,
        trendingScore = 95L,
      ),
      MomentDoc(
        id = "curated_escape_02",
        authorUid = uid,
        authorName = "SkyRunner",
        authorHandle = "@skyrunner",
        authorAvatarUrl = "",
        creatorKey = "creator_escape",
        title = "Rooftop Parkour Shortcut",
        caption = "Found a fast obby route across the skyline.",
        videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
        thumbnailUrl = "",
        sourceType = "CURATED",
        durationMs = 15_000L,
        trendingScore = 82L,
      ),
      MomentDoc(
        id = "curated_fun_03",
        authorUid = uid,
        authorName = "PixelStudio",
        authorHandle = "@pixelstudio",
        authorAvatarUrl = "",
        creatorKey = "creator_fun",
        title = "Weekend Squad Lobby",
        caption = "Testing new emotes and avatar lighting in the hub.",
        videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
        thumbnailUrl = "",
        sourceType = "CURATED",
        durationMs = 60_000L,
        trendingScore = 74L,
      ),
      MomentDoc(
        id = "curated_joy_04",
        authorUid = uid,
        authorName = "NovaBuilder",
        authorHandle = "@novabuilder",
        authorAvatarUrl = "",
        creatorKey = "creator_joy",
        title = "Neon City Drift",
        caption = "Cruising through downtown neon sector.",
        videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoy.mp4",
        thumbnailUrl = "",
        sourceType = "CURATED",
        durationMs = 15_000L,
        trendingScore = 66L,
      ),
    )
    val batch = db.batch()
    samples.forEach { doc ->
      batch.set(db.collection("moments").document(doc.id), doc.toCreateMap())
    }
    runCatching { batch.commit().await() }
  }

  fun toggleReaction(moment: MomentDoc, emoji: String = "FIRE") {
    val existing = _uiState.value.userReactions[moment.id]
    viewModelScope.launch {
      val momentRef = db.collection("moments").document(moment.id)
      val reactionRef = momentRef.collection("reactions").document(uid)
      runCatching {
        if (existing == emoji) {
          val batch = db.batch()
          batch.delete(reactionRef)
          batch.update(
            momentRef,
            mapOf(
              "reactionCount" to FieldValue.increment(-1L),
              "trendingScore" to FieldValue.increment(-2L),
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
          batch.commit().await()
          _uiState.update { state ->
            state.copy(
              userReactions = state.userReactions - moment.id,
              items = state.items.map {
                if (it.id == moment.id) it.copy(reactionCount = (it.reactionCount - 1).coerceAtLeast(0)) else it
              },
            )
          }
        } else {
          val batch = db.batch()
          batch.set(
            reactionRef,
            mapOf(
              "userId" to uid,
              "emoji" to emoji,
              "createdAt" to FieldValue.serverTimestamp(),
            ),
          )
          if (existing == null) {
            batch.update(
              momentRef,
              mapOf(
                "reactionCount" to FieldValue.increment(1L),
                "trendingScore" to FieldValue.increment(2L),
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
          }
          batch.commit().await()
          _uiState.update { state ->
            state.copy(
              userReactions = state.userReactions + (moment.id to emoji),
              items = state.items.map {
                if (it.id == moment.id && existing == null) {
                  it.copy(reactionCount = it.reactionCount + 1)
                } else {
                  it
                }
              },
            )
          }
        }
      }
    }
  }

  fun recordViewOnce(moment: MomentDoc) {
    if (!viewedInSession.add(moment.id)) return
    viewModelScope.launch {
      runCatching {
        db.collection("moments").document(moment.id).update(
          mapOf(
            "viewCount" to FieldValue.increment(1L),
            "trendingScore" to FieldValue.increment(1L),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        ).await()
      }
    }
  }

  fun incrementShare(moment: MomentDoc) {
    viewModelScope.launch {
      runCatching {
        db.collection("moments").document(moment.id).update(
          mapOf(
            "shareCount" to FieldValue.increment(1L),
            "trendingScore" to FieldValue.increment(2L),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        ).await()
        _uiState.update { state ->
          state.copy(
            items = state.items.map {
              if (it.id == moment.id) it.copy(shareCount = it.shareCount + 1) else it
            },
          )
        }
      }
    }
  }

  fun toggleFollowCreator(moment: MomentDoc) {
    val cleanKey = sanitizeCreatorKey(moment.creatorKey.ifBlank { moment.authorHandle.ifBlank { moment.authorName } })
    val isCurrentlyFollowing = _uiState.value.followingCreators.containsKey(cleanKey)
    viewModelScope.launch {
      val docRef = db.collection("users").document(uid).collection("following").document(cleanKey)
      runCatching {
        if (isCurrentlyFollowing) {
          docRef.delete().await()
        } else {
          val doc = FollowingCreatorDoc(
            id = cleanKey,
            creatorKey = cleanKey,
            creatorName = moment.authorName.ifBlank { "Creator" },
            creatorHandle = moment.authorHandle.ifBlank { "@${cleanKey}" },
            avatarUrl = moment.authorAvatarUrl,
          )
          docRef.set(doc.toCreateMap()).await()
        }
      }
    }
  }

  fun openComments(momentId: String) {
    commentsReg?.remove()
    _uiState.update {
      it.copy(
        activeCommentsMomentId = momentId,
        comments = emptyList(),
        isLoadingComments = true,
      )
    }
    commentsReg = db.collection("moments").document(momentId)
      .collection("comments")
      .orderBy("createdAt", Query.Direction.ASCENDING)
      .addSnapshotListener { snap, _ ->
        val list = snap?.documents.orEmpty().mapNotNull {
          it.toObject(
            MomentCommentDoc::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        _uiState.update { it.copy(comments = list, isLoadingComments = false) }
      }
  }

  fun closeComments() {
    commentsReg?.remove()
    commentsReg = null
    _uiState.update { it.copy(activeCommentsMomentId = null, comments = emptyList()) }
  }

  fun postComment(
    momentId: String,
    authorName: String,
    authorAvatarUrl: String,
    text: String,
  ) {
    val clean = text.trim().take(300)
    if (clean.isEmpty()) return
    viewModelScope.launch {
      val commentId = "c_${System.currentTimeMillis()}_${random.nextInt(9000) + 1000}"
      val momentRef = db.collection("moments").document(momentId)
      val commentRef = momentRef.collection("comments").document(commentId)
      val doc = MomentCommentDoc(
        id = commentId,
        authorUid = uid,
        authorName = authorName.ifBlank { "Player" },
        authorAvatarUrl = authorAvatarUrl,
        text = clean,
      )
      runCatching {
        val batch = db.batch()
        batch.set(commentRef, doc.toCreateMap())
        batch.update(
          momentRef,
          mapOf(
            "commentCount" to FieldValue.increment(1L),
            "trendingScore" to FieldValue.increment(2L),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
        batch.commit().await()
        _uiState.update { state ->
          state.copy(
            items = state.items.map {
              if (it.id == momentId) it.copy(commentCount = it.commentCount + 1) else it
            },
          )
        }
      }
    }
  }

  fun reportMoment(
    momentId: String,
    reason: String,
    ownerUid: String,
    observerUids: List<String>,
  ) {
    val cleanReason = reason.trim().ifBlank { "Inappropriate content" }.take(200)
    viewModelScope.launch {
      val reportId = "rep_${System.currentTimeMillis()}_${random.nextInt(9000) + 1000}"
      runCatching {
        db.collection("moment_reports").document(reportId).set(
          mapOf(
            "reporterUid" to uid,
            "momentId" to momentId,
            "reason" to cleanReason,
            "ownerUid" to ownerUid,
            "observerUids" to observerUids.take(10),
            "createdAt" to FieldValue.serverTimestamp(),
          ),
        ).await()
        _uiState.update { it.copy(statusBanner = "Report submitted for review.") }
      }
    }
  }

  fun publishMoment(
    authorName: String,
    authorHandle: String,
    authorAvatarUrl: String,
    title: String,
    caption: String,
    videoUrl: String,
    thumbnailUrl: String,
    sourceType: String,
    durationMs: Long,
    onSuccess: () -> Unit,
  ) {
    val trimmedVideo = videoUrl.trim()
    if (!trimmedVideo.startsWith("https://") && !trimmedVideo.startsWith("content://")) {
      _uiState.update { it.copy(statusBanner = "Video must be a valid HTTPS link or device video.") }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isPublishing = true) }
      val momentId = "mom_${System.currentTimeMillis()}_${random.nextInt(9000) + 1000}"
      val creatorKey = sanitizeCreatorKey(authorHandle.ifBlank { uid.take(16) })
      val doc = MomentDoc(
        id = momentId,
        authorUid = uid,
        authorName = authorName.ifBlank { "Player" },
        authorHandle = authorHandle.ifBlank { "@player" },
        authorAvatarUrl = authorAvatarUrl,
        creatorKey = creatorKey,
        title = title.trim().ifBlank { "My Moment" },
        caption = caption.trim(),
        videoUrl = trimmedVideo,
        thumbnailUrl = thumbnailUrl.trim(),
        sourceType = if (sourceType == "DEVICE_PICKER") "DEVICE_PICKER" else "URL",
        durationMs = durationMs.coerceAtLeast(0L),
        trendingScore = 100L,
      )
      runCatching {
        db.collection("moments").document(momentId).set(doc.toCreateMap()).await()
        _uiState.update { it.copy(isPublishing = false, statusBanner = "Moment published!") }
        refreshFeed()
        onSuccess()
      }.onFailure { err ->
        _uiState.update {
          it.copy(
            isPublishing = false,
            statusBanner = err.localizedMessage ?: "Failed to publish Moment.",
          )
        }
      }
    }
  }

  fun clearStatusBanner() {
    _uiState.update { it.copy(statusBanner = null) }
  }

  private fun sanitizeCreatorKey(raw: String): String =
    raw.trim().removePrefix("@").lowercase()
      .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
      .take(72)
      .ifBlank { "creator" }
}
