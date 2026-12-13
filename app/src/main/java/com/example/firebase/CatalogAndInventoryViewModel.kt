package com.example.firebase

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.model.AvatarCatalogRepository
import com.example.model.AvatarLoadout
import com.example.model.CatalogCategoryFilter
import com.example.model.CatalogSortOption
import com.example.model.RobloxMarketplaceItem
import com.example.network.RobloxApiClient
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class EmotePreset(
  val key: String,
  val label: String,
  val subtitle: String,
)

val CORE_EMOTE_PRESETS: List<EmotePreset> = listOf(
  EmotePreset("idle", "Idle", "Natural breathing stance"),
  EmotePreset("walk", "Walk", "Steady avatar stride"),
  EmotePreset("run", "Run", "Athletic sprint cycle"),
  EmotePreset("jump", "Jump", "Aerial leap loop"),
  EmotePreset("dance", "Dance", "Rhythmic studio groove"),
  EmotePreset("sit", "Sit", "Relaxed seated pose"),
  EmotePreset("wave", "Wave", "Friendly greeting wave"),
  EmotePreset("vibing", "Vibing", "Upbeat bounce & vibe"),
)

data class CatalogAndInventoryUiState(
  val searchQuery: String = "",
  val selectedCategory: CatalogCategoryFilter = CatalogCategoryFilter.ALL,
  val selectedSort: CatalogSortOption = CatalogSortOption.RELEVANCE,
  val catalogItems: List<RobloxMarketplaceItem> = emptyList(),
  val nextCursor: String? = null,
  val isLoadingCatalog: Boolean = false,
  val isLoadingMore: Boolean = false,
  val catalogError: String? = null,
  val searchSuggestions: List<String> = listOf(
    "Korblox",
    "Valkyrie",
    "Headless",
    "Santa Hat",
    "Black Hair",
    "Sunglasses",
    "Knit Sweater",
    "Emote Dance",
  ),
  val previewItem: RobloxMarketplaceItem? = null,
  val detailItem: RobloxMarketplaceItem? = null,
  val isLoadingDetail: Boolean = false,
  val inventoryItems: List<InventoryItemDoc> = emptyList(),
  val isLoadingInventory: Boolean = true,
  val savedOutfits: List<SavedOutfitDoc> = emptyList(),
  val avatarLoadout: AvatarLoadout = AvatarLoadout(),
  val activeEmoteKey: String = "idle",
  val isEmotePlaying: Boolean = true,
  val isSyncingProfile: Boolean = false,
  val statusBanner: String? = null,
)

class CatalogAndInventoryViewModel(
  private val uid: String,
  appContext: Context,
) : ViewModel() {

  private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
    appContext.getString(R.string.firestore_database_id),
  )

  private val _uiState = MutableStateFlow(CatalogAndInventoryUiState())
  val uiState: StateFlow<CatalogAndInventoryUiState> = _uiState.asStateFlow()

  private var inventoryReg: ListenerRegistration? = null
  private var outfitsReg: ListenerRegistration? = null
  private var searchDebounceJob: Job? = null
  private var starterSeeded = false

  init {
    observeInventory()
    observeOutfits()
    loadCatalogPage(reset = true)
  }

  override fun onCleared() {
    inventoryReg?.remove()
    outfitsReg?.remove()
    super.onCleared()
  }

  private fun userInventoryCol() =
    db.collection("users").document(uid).collection("inventory")

  private fun userOutfitsCol() =
    db.collection("users").document(uid).collection("outfits")

  private fun observeInventory() {
    inventoryReg?.remove()
    inventoryReg = userInventoryCol()
      .orderBy("updatedAt", Query.Direction.DESCENDING)
      .addSnapshotListener { snap, error ->
        if (error != null) {
          _uiState.update { it.copy(isLoadingInventory = false) }
          return@addSnapshotListener
        }
        val items = snap?.documents.orEmpty().mapNotNull { doc ->
          doc.toObject(
            InventoryItemDoc::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        if (items.isEmpty() && !starterSeeded) {
          starterSeeded = true
          seedStarterInventory()
        }
        val equipped = items.filter { it.equipped }
        _uiState.update { current ->
          val rebuilt = rebuildLoadoutWithInventory(current.avatarLoadout, equipped)
          current.copy(
            inventoryItems = items,
            isLoadingInventory = false,
            avatarLoadout = rebuilt,
          )
        }
      }
  }

  private fun observeOutfits() {
    outfitsReg?.remove()
    outfitsReg = userOutfitsCol()
      .orderBy("updatedAt", Query.Direction.DESCENDING)
      .addSnapshotListener { snap, _ ->
        val outfits = snap?.documents.orEmpty().mapNotNull { doc ->
          doc.toObject(
            SavedOutfitDoc::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        _uiState.update { it.copy(savedOutfits = outfits) }
      }
  }

  private fun seedStarterInventory() {
    viewModelScope.launch {
      val starters = AvatarCatalogRepository.marketplaceItems.filter {
        it.id in AvatarCatalogRepository.defaultOwnedItemIds
      }
      val batch = db.batch()
      starters.forEach { starter ->
        val docId = "item_${starter.id}"
        val doc = InventoryItemDoc(
          id = docId,
          assetId = starter.id,
          name = starter.name,
          creatorName = starter.creatorName,
          category = starter.category.label,
          itemType = "Asset",
          priceText = "Free",
          imageUrl = starter.imageUrl.orEmpty(),
          ownershipSource = "STARTER",
          equipped = starter.id == 9009L,
        )
        batch.set(userInventoryCol().document(docId), doc.toCreateMap())
      }
      runCatching { batch.commit().await() }
    }
  }

  fun onSearchQueryChanged(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
    searchDebounceJob?.cancel()
    searchDebounceJob = viewModelScope.launch {
      delay(350)
      loadCatalogPage(reset = true)
    }
  }

  fun selectCategory(category: CatalogCategoryFilter) {
    if (_uiState.value.selectedCategory == category) return
    _uiState.update { it.copy(selectedCategory = category) }
    searchDebounceJob?.cancel()
    loadCatalogPage(reset = true)
  }

  fun selectSort(sort: CatalogSortOption) {
    if (_uiState.value.selectedSort == sort) return
    _uiState.update { it.copy(selectedSort = sort) }
    searchDebounceJob?.cancel()
    loadCatalogPage(reset = true)
  }

  fun retryCatalog() {
    loadCatalogPage(reset = true)
  }

  fun loadNextCatalogPage() {
    val state = _uiState.value
    if (state.isLoadingCatalog || state.isLoadingMore) return
    val cursor = state.nextCursor ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(isLoadingMore = true, catalogError = null) }
      val result = RobloxApiClient.browseGlobalCatalog(
        keyword = state.searchQuery,
        category = state.selectedCategory,
        sort = state.selectedSort,
        cursor = cursor,
        limit = 30,
      )
      _uiState.update { curr ->
        if (result.errorMessage != null) {
          curr.copy(isLoadingMore = false, catalogError = result.errorMessage)
        } else {
          val combined = (curr.catalogItems + result.items).distinctBy { "${it.itemType}_${it.id}" }
          curr.copy(
            catalogItems = combined,
            nextCursor = result.nextPageCursor,
            isLoadingMore = false,
          )
        }
      }
    }
  }

  private fun loadCatalogPage(reset: Boolean) {
    val state = _uiState.value
    viewModelScope.launch {
      _uiState.update {
        it.copy(
          isLoadingCatalog = reset,
          catalogError = null,
          nextCursor = if (reset) null else it.nextCursor,
        )
      }
      val result = RobloxApiClient.browseGlobalCatalog(
        keyword = state.searchQuery,
        category = state.selectedCategory,
        sort = state.selectedSort,
        cursor = null,
        limit = 30,
      )
      _uiState.update { curr ->
        curr.copy(
          catalogItems = if (result.items.isNotEmpty() || result.errorMessage == null) result.items else curr.catalogItems,
          nextCursor = result.nextPageCursor,
          isLoadingCatalog = false,
          catalogError = result.errorMessage,
        )
      }
    }
  }

  fun togglePreviewItem(item: RobloxMarketplaceItem) {
    _uiState.update { curr ->
      val next = if (curr.previewItem?.id == item.id && curr.previewItem.itemType == item.itemType) {
        null
      } else {
        item
      }
      curr.copy(previewItem = next)
    }
  }

  fun clearPreview() {
    _uiState.update { it.copy(previewItem = null) }
  }

  fun openItemDetails(item: RobloxMarketplaceItem) {
    _uiState.update { it.copy(detailItem = item, previewItem = item, isLoadingDetail = true) }
    viewModelScope.launch {
      val enriched = RobloxApiClient.fetchCatalogItemDetail(item.id, item.itemType)
      _uiState.update { curr ->
        val stillSame = curr.detailItem?.id == item.id
        curr.copy(
          detailItem = if (stillSame && enriched != null) enriched else curr.detailItem,
          isLoadingDetail = false,
        )
      }
    }
  }

  fun closeItemDetails() {
    _uiState.update { it.copy(detailItem = null, isLoadingDetail = false) }
  }

  fun claimFreeCatalogItem(
    item: RobloxMarketplaceItem,
    onLogTransaction: (Long, String, String, String, String, String) -> Unit,
  ) {
    if (!item.isFree) return
    viewModelScope.launch {
      val docId = "item_${item.id}"
      val existing = _uiState.value.inventoryItems.firstOrNull { it.assetId == item.id }
      if (existing != null) {
        setInventoryEquipped(existing, true)
        return@launch
      }
      val doc = InventoryItemDoc(
        id = docId,
        assetId = item.id,
        name = item.name,
        creatorName = item.creatorName,
        category = item.categoryLabel,
        itemType = item.itemType,
        priceText = "Free",
        imageUrl = item.imageUrl.orEmpty(),
        ownershipSource = "FREE_CLAIM",
        equipped = true,
      )
      runCatching {
        userInventoryCol().document(docId).set(doc.toCreateMap()).await()
        onLogTransaction(
          item.id,
          item.name,
          item.itemType,
          "Free",
          "FREE_CLAIMED",
          item.externalRobloxUrl,
        )
        _uiState.update {
          it.copy(
            previewItem = null,
            detailItem = null,
            statusBanner = "Claimed & equipped ${item.name}",
          )
        }
      }.onFailure { err ->
        _uiState.update { it.copy(statusBanner = err.localizedMessage ?: "Failed to claim item") }
      }
    }
  }

  fun openExternalRobloxCheckout(
    context: Context,
    item: RobloxMarketplaceItem,
    onLogTransaction: (Long, String, String, String, String, String) -> Unit,
  ) {
    val url = item.externalRobloxUrl
    val launched = runCatching {
      val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
    }.isSuccess
    if (launched) {
      onLogTransaction(
        item.id,
        item.name,
        item.itemType,
        item.priceText,
        "EXTERNAL_CHECKOUT_OPENED",
        url,
      )
      _uiState.update { it.copy(statusBanner = "Opened ${item.name} on Roblox.com") }
    } else {
      _uiState.update { it.copy(statusBanner = "No browser found to open Roblox.com") }
    }
  }

  fun setInventoryEquipped(doc: InventoryItemDoc, equipped: Boolean) {
    viewModelScope.launch {
      val docId = doc.id.ifBlank { "item_${doc.assetId}" }
      runCatching {
        userInventoryCol().document(docId).update(
          mapOf(
            "name" to doc.name.take(120),
            "creatorName" to doc.creatorName.ifBlank { "Roblox" }.take(80),
            "category" to doc.category.ifBlank { "Accessories" }.take(48),
            "itemType" to doc.itemType.ifBlank { "Asset" }.take(48),
            "priceText" to doc.priceText.ifBlank { "Free" }.take(40),
            "imageUrl" to doc.imageUrl.take(600),
            "ownershipSource" to doc.ownershipSource,
            "equipped" to equipped,
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        ).await()
      }
    }
  }

  fun syncPublicProfileInventory(robloxUserId: Long?) {
    if (robloxUserId == null || robloxUserId <= 0L) {
      _uiState.update { it.copy(statusBanner = "Connect a public Roblox profile first.") }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSyncingProfile = true) }
      val worn = RobloxApiClient.fetchUserCurrentlyWearingItems(robloxUserId)
      if (worn.isEmpty()) {
        _uiState.update {
          it.copy(
            isSyncingProfile = false,
            statusBanner = "No public worn items found for that Roblox profile.",
          )
        }
        return@launch
      }
      val existingIds = _uiState.value.inventoryItems.map { it.assetId }.toSet()
      val batch = db.batch()
      worn.take(20).forEach { item ->
        val docId = "item_${item.id}"
        val ref = userInventoryCol().document(docId)
        if (item.id in existingIds) {
          batch.update(
            ref,
            mapOf(
              "name" to item.name.take(120),
              "creatorName" to item.creatorName.ifBlank { "Roblox" }.take(80),
              "category" to item.categoryLabel.ifBlank { "Accessories" }.take(48),
              "itemType" to item.itemType.ifBlank { "Asset" }.take(48),
              "priceText" to item.priceText.ifBlank { "Synced" }.take(40),
              "imageUrl" to item.imageUrl.orEmpty().take(600),
              "ownershipSource" to "ROBLOX_SYNC",
              "equipped" to true,
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
        } else {
          val doc = InventoryItemDoc(
            id = docId,
            assetId = item.id,
            name = item.name,
            creatorName = item.creatorName,
            category = item.categoryLabel,
            itemType = item.itemType,
            priceText = item.priceText.ifBlank { "Synced" },
            imageUrl = item.imageUrl.orEmpty(),
            ownershipSource = "ROBLOX_SYNC",
            equipped = true,
          )
          batch.set(ref, doc.toCreateMap())
        }
      }
      runCatching { batch.commit().await() }
      _uiState.update {
        it.copy(
          isSyncingProfile = false,
          statusBanner = "Synced ${worn.size} public worn items",
        )
      }
    }
  }

  fun playEmote(key: String) {
    val clean = key.lowercase().ifBlank { "idle" }
    _uiState.update { curr ->
      curr.copy(
        activeEmoteKey = clean,
        isEmotePlaying = true,
        avatarLoadout = curr.avatarLoadout.copy(animationKey = clean),
      )
    }
  }

  fun stopEmote() {
    _uiState.update { curr ->
      curr.copy(
        isEmotePlaying = false,
        avatarLoadout = curr.avatarLoadout.copy(animationKey = "idle"),
      )
    }
  }

  fun replayEmote() {
    val current = _uiState.value.activeEmoteKey
    _uiState.update { curr ->
      curr.copy(isEmotePlaying = false)
    }
    viewModelScope.launch {
      delay(40)
      _uiState.update { curr ->
        curr.copy(
          isEmotePlaying = true,
          avatarLoadout = curr.avatarLoadout.copy(animationKey = current),
        )
      }
    }
  }

  fun updateSpawnEffect(effectKey: String) {
    _uiState.update { curr ->
      curr.copy(avatarLoadout = curr.avatarLoadout.copy(spawnEffectKey = effectKey))
    }
  }

  fun applyLocalLoadout(loadout: AvatarLoadout) {
    _uiState.update { curr ->
      curr.copy(
        avatarLoadout = loadout,
        activeEmoteKey = loadout.animationKey,
        isEmotePlaying = loadout.animationKey != "idle",
      )
    }
  }

  fun saveCurrentOutfit(name: String, activeAvatarUrl: String?) {
    val cleanName = name.trim().ifBlank { "Studio Fit" }.take(60)
    val loadout = _uiState.value.avatarLoadout
    viewModelScope.launch {
      val outfitId = "outfit_${System.currentTimeMillis()}"
      val doc = SavedOutfitDoc(
        id = outfitId,
        name = cleanName,
        bodyStyle = loadout.bodyStyle,
        animationKey = loadout.animationKey,
        spawnEffectKey = loadout.spawnEffectKey,
        wornItemIds = loadout.wornItemIds.toList().take(50),
        previewAvatarUrl = (loadout.previewAvatarUrl ?: activeAvatarUrl).orEmpty(),
      )
      runCatching {
        userOutfitsCol().document(outfitId).set(doc.toCreateMap()).await()
        _uiState.update { it.copy(statusBanner = "Saved outfit \"$cleanName\"") }
      }
    }
  }

  fun applySavedOutfit(doc: SavedOutfitDoc) {
    viewModelScope.launch {
      val wornSet = doc.wornItemIds.toSet()
      val batch = db.batch()
      _uiState.value.inventoryItems.forEach { inv ->
        val docId = inv.id.ifBlank { "item_${inv.assetId}" }
        val shouldWear = inv.assetId in wornSet
        if (inv.equipped != shouldWear) {
          batch.update(
            userInventoryCol().document(docId),
            mapOf(
              "equipped" to shouldWear,
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
        }
      }
      runCatching { batch.commit().await() }
      _uiState.update { curr ->
        curr.copy(
          avatarLoadout = curr.avatarLoadout.copy(
            bodyStyle = doc.bodyStyle,
            animationKey = doc.animationKey,
            spawnEffectKey = doc.spawnEffectKey,
            wornItemIds = wornSet,
            previewAvatarUrl = doc.previewAvatarUrl.ifBlank { null },
          ),
          activeEmoteKey = doc.animationKey,
          isEmotePlaying = true,
          statusBanner = "Applied outfit \"${doc.name}\"",
        )
      }
    }
  }

  fun deleteSavedOutfit(outfitId: String) {
    viewModelScope.launch {
      runCatching { userOutfitsCol().document(outfitId).delete().await() }
    }
  }

  fun clearStatusBanner() {
    _uiState.update { it.copy(statusBanner = null) }
  }

  private fun rebuildLoadoutWithInventory(
    base: AvatarLoadout,
    equipped: List<InventoryItemDoc>,
  ): AvatarLoadout {
    val summary = equipped.joinToString(" ") { "${it.name} ${it.category}" }
    val wornIds = equipped.map { it.assetId }.toSet()
    val hasHat = equipped.any {
      it.category.equals("Hats", true) || it.name.contains("cap", true) || it.name.contains("hat", true)
    }
    val hasGlasses = equipped.any {
      it.name.contains("glasses", true) || it.name.contains("shades", true)
    }
    val hasHair = equipped.any {
      it.category.equals("Hair", true) || it.name.contains("hair", true)
    }
    val hasSweater = equipped.any {
      it.name.contains("sweater", true) || it.category.equals("Shirts", true) || it.category.equals("Clothing", true)
    }
    val bodyStyle = when {
      equipped.any { it.name.contains("mini", true) || it.name.contains("plushie", true) } -> "mini_plushie"
      equipped.any { it.name.contains("tall", true) || it.name.contains("muscle", true) } -> "tall_muscle"
      equipped.any { it.name.contains("r6", true) } -> "r6_classic"
      else -> base.bodyStyle
    }

    return base.copy(
      bodyStyle = bodyStyle,
      hatStyle = if (hasHat) "roblox_cap" else "none",
      faceStyle = if (hasGlasses) "sunglasses" else "none",
      hairStyle = if (hasHair) "black_fluffy" else base.hairStyle,
      shirtStyle = if (hasSweater) "knit_sweater" else "money_is_time",
      wornItemIds = wornIds,
      equippedSummary = summary,
    )
  }
}
