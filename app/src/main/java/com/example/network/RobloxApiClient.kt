package com.example.network

import com.example.model.CatalogCategoryFilter
import com.example.model.CatalogPageResult
import com.example.model.CatalogSortOption
import com.example.model.DefaultRobloxCatalog
import com.example.model.GlobalSearchResults
import com.example.model.HomeFeedSection
import com.example.model.RobloxExperience
import com.example.model.RobloxMarketplaceItem
import com.example.model.RobloxPerson
import com.example.model.UserCommunityItem
import com.example.model.WornAssetItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit

object RobloxApiClient {
  private val sessionId = UUID.randomUUID().toString()
  private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
  private const val BROWSER_USER_AGENT =
    "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"

  private val client = OkHttpClient.Builder()
    .connectTimeout(10, TimeUnit.SECONDS)
    .readTimeout(12, TimeUnit.SECONDS)
    .build()

  suspend fun fetchDiscoverSorts(country: String = "PH"): List<HomeFeedSection> = withContext(Dispatchers.IO) {
    val url = "https://apis.roblox.com/explore-api/v1/get-sorts?device=phone&country=$country&sessionId=$sessionId"
    val body = executeGet(url) ?: return@withContext emptyList()
    val root = runCatching { JSONObject(body) }.getOrNull() ?: return@withContext emptyList()
    val sortsArray = root.optJSONArray("sorts") ?: return@withContext emptyList()

    val rawSections = mutableListOf<Pair<String, List<RobloxExperience>>>()
    val allUniverseIds = linkedSetOf<Long>()

    for (i in 0 until sortsArray.length()) {
      val sortObj = sortsArray.optJSONObject(i) ?: continue
      val title = sortObj.optString("sortDisplayName").ifBlank { sortObj.optString("displayName") }
      if (title.isBlank()) continue
      val gamesArr = sortObj.optJSONArray("games") ?: continue
      val parsedGames = mutableListOf<RobloxExperience>()
      for (g in 0 until minOf(gamesArr.length(), 15)) {
        val gameObj = gamesArr.optJSONObject(g) ?: continue
        val exp = parseExperienceJson(gameObj) ?: continue
        parsedGames.add(exp)
        if (exp.id > 0L) allUniverseIds.add(exp.id)
      }
      if (parsedGames.isNotEmpty()) {
        rawSections.add(title to parsedGames)
      }
    }

    if (allUniverseIds.isEmpty()) return@withContext emptyList()
    val iconMap = fetchGameIcons(allUniverseIds.take(60))

    rawSections.mapIndexed { idx, (title, list) ->
      HomeFeedSection(
        id = "live_sort_$idx",
        title = title,
        experiences = list.map { exp ->
          val urlIcon = iconMap[exp.id] ?: exp.iconUrl
          exp.copy(iconUrl = urlIcon, bannerUrl = urlIcon)
        },
      )
    }
  }

  suspend fun searchGlobally(query: String): GlobalSearchResults = coroutineScope {
    val cleanQuery = query.trim().removePrefix("@").trim()
    if (cleanQuery.isEmpty()) {
      return@coroutineScope GlobalSearchResults(
        experiences = DefaultRobloxCatalog.allLocalExperiences,
        people = DefaultRobloxCatalog.localPeople,
        marketplace = DefaultRobloxCatalog.localMarketplace,
      )
    }

    val expDeferred = async { searchExperiences(cleanQuery) }
    val peopleDeferred = async { searchPeople(cleanQuery) }
    val marketDeferred = async { searchMarketplace(cleanQuery) }

    val (liveExp, expErr) = expDeferred.await()
    val (livePeople, peopleErr) = peopleDeferred.await()
    val (liveMarket, marketErr) = marketDeferred.await()

    val localExp = DefaultRobloxCatalog.allLocalExperiences.filter {
      it.title.contains(cleanQuery, ignoreCase = true) ||
        it.subtitle.contains(cleanQuery, ignoreCase = true) ||
        it.genre.contains(cleanQuery, ignoreCase = true) ||
        it.creatorName.contains(cleanQuery, ignoreCase = true)
    }
    val localPeople = DefaultRobloxCatalog.localPeople.filter {
      it.displayName.contains(cleanQuery, ignoreCase = true) ||
        it.username.contains(cleanQuery, ignoreCase = true)
    }
    val localMarket = DefaultRobloxCatalog.localMarketplace.filter {
      it.name.contains(cleanQuery, ignoreCase = true) ||
        it.creatorName.contains(cleanQuery, ignoreCase = true) ||
        it.itemType.contains(cleanQuery, ignoreCase = true)
    }

    val mergedExp = (liveExp + localExp).distinctBy { it.title.lowercase(Locale.US) }
    val mergedPeople = (livePeople + localPeople).distinctBy {
      it.username.removePrefix("@").lowercase(Locale.US)
    }
    val mergedMarket = (liveMarket + localMarket).distinctBy {
      "${it.id}_${it.name.lowercase(Locale.US)}"
    }

    GlobalSearchResults(
      experiences = mergedExp,
      people = mergedPeople,
      marketplace = mergedMarket,
      hadExperiencesError = expErr,
      hadPeopleError = peopleErr,
      hadMarketplaceError = marketErr,
    )
  }

  suspend fun searchPeopleOnly(rawQuery: String): Pair<List<RobloxPerson>, Boolean> {
    val clean = rawQuery.trim().removePrefix("@").trim()
    if (clean.isEmpty()) return emptyList<RobloxPerson>() to false
    val (live, err) = searchPeople(clean)
    return live to err
  }

  @Volatile
  private var cachedHazemUrl: String? = null

  suspend fun fetchHazemAvatarUrl(): String? = withContext(Dispatchers.IO) {
    cachedHazemUrl?.let { return@withContext it }
    val (matches, _) = lookupExactUsernames("hazem")
    val hazem = matches.firstOrNull { it.username.equals("@hazem", ignoreCase = true) } ?: matches.firstOrNull()
    val id = hazem?.id ?: return@withContext null
    val heads = fetchUserHeadshotsWithRetry(listOf(id))
    val resolved = heads[id] ?: fetchUserFullAvatars(listOf(id))[id]
    if (!resolved.isNullOrBlank()) {
      cachedHazemUrl = resolved
    }
    resolved
  }

  suspend fun fetchRobloxUserForSignIn(rawIdentifier: String): RobloxPerson? = withContext(Dispatchers.IO) {
    val clean = rawIdentifier.trim().removePrefix("@").trim()
    if (clean.isEmpty()) return@withContext null

    val (exactMatches, _) = lookupExactUsernames(clean)
    var candidate = exactMatches.firstOrNull {
      it.username.removePrefix("@").equals(clean, ignoreCase = true)
    } ?: exactMatches.firstOrNull()

    if (candidate == null) {
      val (omniList, _) = searchPeopleViaOmni(clean)
      candidate = omniList.firstOrNull {
        it.username.removePrefix("@").equals(clean, ignoreCase = true)
      } ?: omniList.firstOrNull()
    }
    if (candidate == null && clean.length >= 3) {
      val (kwList, _) = searchPeopleViaKeyword(clean)
      candidate = kwList.firstOrNull {
        it.username.removePrefix("@").equals(clean, ignoreCase = true)
      } ?: kwList.firstOrNull()
    }
    val person = candidate ?: return@withContext null

    val headshotDeferred = async { fetchUserHeadshotsWithRetry(listOf(person.id)) }
    val fullAvatarDeferred = async { fetchUserFullAvatars(listOf(person.id)) }
    val detailsDeferred = async { executeGet("https://users.roblox.com/v1/users/${person.id}") }

    val headshot = headshotDeferred.await()[person.id]
    val fullAvatar = fullAvatarDeferred.await()[person.id]
    val detailsJson = detailsDeferred.await()?.let { runCatching { JSONObject(it) }.getOrNull() }

    person.copy(
      displayName = detailsJson?.optString("displayName")?.takeIf { it.isNotBlank() } ?: person.displayName,
      username = detailsJson?.optString("name")?.takeIf { it.isNotBlank() }?.let { "@$it" } ?: person.username,
      isVerified = detailsJson?.optBoolean("hasVerifiedBadge", person.isVerified) ?: person.isVerified,
      avatarUrl = headshot ?: fullAvatar,
      fullAvatarUrl = fullAvatar ?: headshot,
    )
  }

  suspend fun resolveCatalogThumbnails(
    styleKeyToSearchTerm: Map<String, String>,
  ): Map<String, String> = withContext(Dispatchers.IO) {
    val result = mutableMapOf<String, String>()
    coroutineScope {
      val jobs = styleKeyToSearchTerm.map { (styleKey, keyword) ->
        async {
          val (items, _) = searchMarketplace(keyword)
          val best = items.firstOrNull { !it.imageUrl.isNullOrBlank() }
          styleKey to best?.imageUrl
        }
      }
      jobs.forEach { deferred ->
        val (key, url) = deferred.await()
        if (!url.isNullOrBlank()) {
          result[key] = url
        }
      }
    }
    result
  }

  suspend fun searchMarketplaceCatalog(keyword: String): List<RobloxMarketplaceItem> {
    val (items, _) = searchMarketplace(keyword)
    return items
  }

  suspend fun fetchUserProfileDetail(person: RobloxPerson): RobloxPerson = withContext(Dispatchers.IO) {
    if (person.id in 101L..200L) return@withContext person

    val profileDeferred = async { executeGet("https://users.roblox.com/v1/users/${person.id}") }
    val fullAvatarDeferred = async {
      if (person.fullAvatarUrl.isNullOrBlank()) fetchUserFullAvatars(listOf(person.id)) else emptyMap()
    }
    val headshotDeferred = async {
      if (person.avatarUrl.isNullOrBlank()) fetchUserHeadshotsWithRetry(listOf(person.id)) else emptyMap()
    }
    val friendsCountDeferred = async { fetchCountEndpoint("https://friends.roblox.com/v1/users/${person.id}/friends/count") }
    val followersCountDeferred = async { fetchCountEndpoint("https://friends.roblox.com/v1/users/${person.id}/followers/count") }
    val followingCountDeferred = async { fetchCountEndpoint("https://friends.roblox.com/v1/users/${person.id}/followings/count") }
    val wearingDeferred = async { fetchCurrentlyWearing(person.id) }
    val favoritesDeferred = async { fetchFavoriteGames(person.id) }
    val communitiesDeferred = async { fetchUserCommunities(person.id) }

    val profileJson = profileDeferred.await()?.let { runCatching { JSONObject(it) }.getOrNull() }
    val fullAvatarMap = fullAvatarDeferred.await()
    val headshotMap = headshotDeferred.await()

    val description = profileJson?.optString("description")?.trim().orEmpty()
    val createdRaw = profileJson?.optString("created")?.take(10).orEmpty()
    val isVerified = profileJson?.optBoolean("hasVerifiedBadge", person.isVerified) ?: person.isVerified
    val displayName = profileJson?.optString("displayName")?.takeIf { it.isNotBlank() } ?: person.displayName
    val username = profileJson?.optString("name")?.takeIf { it.isNotBlank() }?.let { "@$it" } ?: person.username

    person.copy(
      displayName = displayName,
      username = username,
      isVerified = isVerified,
      avatarUrl = person.avatarUrl ?: headshotMap[person.id],
      fullAvatarUrl = fullAvatarMap[person.id] ?: person.fullAvatarUrl,
      description = description,
      createdDate = createdRaw,
      friendsCount = friendsCountDeferred.await(),
      followersCount = followersCountDeferred.await(),
      followingCount = followingCountDeferred.await(),
      wearingItems = wearingDeferred.await(),
      favoriteGames = favoritesDeferred.await(),
      communities = communitiesDeferred.await(),
    )
  }

  private suspend fun searchExperiences(query: String): Pair<List<RobloxExperience>, Boolean> =
    withContext(Dispatchers.IO) {
      val encoded = URLEncoder.encode(query, "UTF-8")
      val url =
        "https://apis.roblox.com/search-api/omni-search?searchQuery=$encoded&sessionId=$sessionId&pageType=all"
      val body = executeGet(url) ?: return@withContext emptyList<RobloxExperience>() to true
      val root = runCatching { JSONObject(body) }.getOrNull()
        ?: return@withContext emptyList<RobloxExperience>() to true

      val results = root.optJSONArray("searchResults")
        ?: return@withContext emptyList<RobloxExperience>() to false
      val parsed = mutableListOf<RobloxExperience>()
      val universeIds = linkedSetOf<Long>()

      for (i in 0 until results.length()) {
        val group = results.optJSONObject(i) ?: continue
        val contents = group.optJSONArray("contents") ?: continue
        for (j in 0 until contents.length()) {
          val item = contents.optJSONObject(j) ?: continue
          val contentType = item.optString("contentType")
          val itemType = item.optString("itemType")
          if (contentType.isNotEmpty() && !contentType.equals("Game", ignoreCase = true) &&
            !contentType.equals("Universe", ignoreCase = true)
          ) {
            continue
          }
          if (itemType.isNotEmpty() && !itemType.equals("Universe", ignoreCase = true) &&
            !itemType.equals("Game", ignoreCase = true)
          ) {
            continue
          }
          val exp = parseExperienceJson(item) ?: continue
          parsed.add(exp)
          if (exp.id > 0L) universeIds.add(exp.id)
        }
      }

      if (parsed.isEmpty()) return@withContext emptyList<RobloxExperience>() to false

      val iconMap = fetchGameIcons(universeIds.take(40))
      val enriched = parsed.map { exp ->
        val remoteIcon = iconMap[exp.id] ?: exp.iconUrl
        exp.copy(iconUrl = remoteIcon, bannerUrl = remoteIcon)
      }
      enriched to false
    }

  private suspend fun searchPeople(cleanQuery: String): Pair<List<RobloxPerson>, Boolean> = coroutineScope {
    val exactDeferred = async(Dispatchers.IO) { lookupExactUsernames(cleanQuery) }
    val omniDeferred = async(Dispatchers.IO) { searchPeopleViaOmni(cleanQuery) }
    val keywordDeferred = async(Dispatchers.IO) { searchPeopleViaKeyword(cleanQuery) }

    val (exactList, exactErr) = exactDeferred.await()
    val (omniList, omniErr) = omniDeferred.await()
    val (keywordList, keywordErr) = keywordDeferred.await()

    val combined = (exactList + omniList + keywordList)
      .distinctBy { it.id }
      .sortedByDescending { person ->
        val handle = person.username.removePrefix("@")
        when {
          handle.equals(cleanQuery, ignoreCase = true) -> 3
          person.displayName.equals(cleanQuery, ignoreCase = true) -> 2
          handle.startsWith(cleanQuery, ignoreCase = true) -> 1
          else -> 0
        }
      }

    if (combined.isEmpty()) {
      val allFailed = exactErr && omniErr && keywordErr
      return@coroutineScope emptyList<RobloxPerson>() to allFailed
    }

    val ids = combined.map { it.id }.filter { it > 0L }.distinct().take(40)
    val avatarsDeferred = async(Dispatchers.IO) { fetchUserHeadshotsWithRetry(ids) }
    val fullAvatarsDeferred = async(Dispatchers.IO) { fetchUserFullAvatars(ids.take(8)) }
    val avatars = avatarsDeferred.await()
    val fullAvatars = fullAvatarsDeferred.await()

    val enriched = combined.map { person ->
      person.copy(
        avatarUrl = avatars[person.id] ?: person.avatarUrl,
        fullAvatarUrl = fullAvatars[person.id] ?: person.fullAvatarUrl,
      )
    }
    enriched to false
  }

  private fun lookupExactUsernames(cleanQuery: String): Pair<List<RobloxPerson>, Boolean> {
    val candidates = linkedSetOf(cleanQuery)
    val noSpaces = cleanQuery.replace(" ", "")
    if (noSpaces.isNotBlank()) candidates.add(noSpaces)
    val validCandidates = candidates.filter { it.length in 2..30 }
    if (validCandidates.isEmpty()) return emptyList<RobloxPerson>() to false

    val payload = JSONObject().apply {
      put("usernames", JSONArray(validCandidates))
      put("excludeBannedUsers", false)
    }.toString()

    val body = executePost("https://users.roblox.com/v1/usernames/users", payload)
      ?: return emptyList<RobloxPerson>() to true
    val root = runCatching { JSONObject(body) }.getOrNull()
      ?: return emptyList<RobloxPerson>() to true
    val data = root.optJSONArray("data") ?: return emptyList<RobloxPerson>() to false

    val list = mutableListOf<RobloxPerson>()
    for (i in 0 until data.length()) {
      val obj = data.optJSONObject(i) ?: continue
      val id = obj.optLong("id", -1L)
      val name = obj.optString("name")
      val display = obj.optString("displayName").ifBlank { name }
      val verified = obj.optBoolean("hasVerifiedBadge", false)
      if (id > 0L && name.isNotBlank()) {
        list.add(
          RobloxPerson(
            id = id,
            displayName = display,
            username = "@$name",
            isVerified = verified,
            presenceText = "Exact username match",
          ),
        )
      }
    }
    return list to false
  }

  private fun searchPeopleViaOmni(cleanQuery: String): Pair<List<RobloxPerson>, Boolean> {
    val encoded = URLEncoder.encode(cleanQuery, "UTF-8")
    val url =
      "https://apis.roblox.com/search-api/omni-search?searchQuery=$encoded&sessionId=$sessionId&pageType=all&verticalType=Users"
    val body = executeGet(url) ?: return emptyList<RobloxPerson>() to true
    val root = runCatching { JSONObject(body) }.getOrNull()
      ?: return emptyList<RobloxPerson>() to true
    val results = root.optJSONArray("searchResults") ?: return emptyList<RobloxPerson>() to false

    val list = mutableListOf<RobloxPerson>()
    for (i in 0 until results.length()) {
      val group = results.optJSONObject(i) ?: continue
      val vertical = group.optString("vertical")
      val contents = group.optJSONArray("contents")
      if (contents != null) {
        for (j in 0 until contents.length()) {
          val obj = contents.optJSONObject(j) ?: continue
          val cType = obj.optString("contentType")
          val iType = obj.optString("itemType")
          if (vertical.equals("Users", ignoreCase = true) ||
            cType.equals("User", ignoreCase = true) ||
            iType.equals("User", ignoreCase = true)
          ) {
            parseUserObject(obj)?.let { list.add(it) }
          }
        }
      }
      val entries = group.optJSONArray("entries")
      if (entries != null) {
        for (j in 0 until entries.length()) {
          val entry = entries.optJSONObject(j) ?: continue
          val userObj = entry.optJSONObject("user") ?: entry
          parseUserObject(userObj)?.let { list.add(it) }
        }
      }
    }
    return list to false
  }

  private fun searchPeopleViaKeyword(cleanQuery: String): Pair<List<RobloxPerson>, Boolean> {
    if (cleanQuery.length < 3) return emptyList<RobloxPerson>() to false
    val encoded = URLEncoder.encode(cleanQuery, "UTF-8")
    val url = "https://users.roblox.com/v1/users/search?keyword=$encoded&limit=25"
    val body = executeGet(url) ?: return emptyList<RobloxPerson>() to true
    val root = runCatching { JSONObject(body) }.getOrNull()
      ?: return emptyList<RobloxPerson>() to true
    val data = root.optJSONArray("data") ?: return emptyList<RobloxPerson>() to false

    val list = mutableListOf<RobloxPerson>()
    for (i in 0 until data.length()) {
      val obj = data.optJSONObject(i) ?: continue
      parseUserObject(obj)?.let { list.add(it) }
    }
    return list to false
  }

  private fun parseUserObject(obj: JSONObject): RobloxPerson? {
    val id = when {
      obj.has("id") -> obj.optLong("id", -1L)
      obj.has("userId") -> obj.optLong("userId", -1L)
      obj.has("contentId") -> obj.optLong("contentId", -1L)
      else -> -1L
    }
    val name = obj.optString("name").ifBlank { obj.optString("username") }
    if (id <= 0L || name.isBlank()) return null
    val display = obj.optString("displayName").ifBlank { name }
    val verified = obj.optBoolean("hasVerifiedBadge", false)
    return RobloxPerson(
      id = id,
      displayName = display,
      username = "@$name",
      isVerified = verified,
    )
  }

  suspend fun browseGlobalCatalog(
    keyword: String = "",
    category: CatalogCategoryFilter = CatalogCategoryFilter.ALL,
    sort: CatalogSortOption = CatalogSortOption.RELEVANCE,
    cursor: String? = null,
    limit: Int = 30,
  ): CatalogPageResult = withContext(Dispatchers.IO) {
    val cleanQuery = keyword.trim()
    val queryParams = buildList {
      add("limit=${limit.coerceIn(10, 50)}")
      add("sortType=${sort.sortType}")
      if (category.apiCategory != null) {
        add("category=${category.apiCategory}")
      }
      if (category.apiSubcategory != null) {
        add("subcategory=${category.apiSubcategory}")
      }
      val effectiveKeyword = when {
        cleanQuery.startsWith("@") && cleanQuery.length > 1 -> ""
        cleanQuery.isNotBlank() -> cleanQuery
        !category.fallbackKeyword.isNullOrBlank() -> category.fallbackKeyword
        else -> ""
      }
      if (cleanQuery.startsWith("@") && cleanQuery.length > 1) {
        add("creatorName=${URLEncoder.encode(cleanQuery.removePrefix("@"), "UTF-8")}")
      } else if (effectiveKeyword.isNotBlank()) {
        add("keyword=${URLEncoder.encode(effectiveKeyword, "UTF-8")}")
      }
      if (!cursor.isNullOrBlank()) {
        add("cursor=${URLEncoder.encode(cursor, "UTF-8")}")
      }
    }
    val url = "https://catalog.roblox.com/v1/search/items/details?${queryParams.joinToString("&")}"
    val body = executeGet(url)
      ?: return@withContext CatalogPageResult(
        errorMessage = "Unable to reach Roblox Catalog right now. Check connection and retry.",
      )
    val root = runCatching { JSONObject(body) }.getOrNull()
      ?: return@withContext CatalogPageResult(errorMessage = "Invalid catalog response.")
    val nextCursor = root.optString("nextPageCursor").takeIf { it.isNotBlank() && it != "null" }
    val data = root.optJSONArray("data")
      ?: return@withContext CatalogPageResult(nextPageCursor = nextCursor)

    val rawItems = mutableListOf<RobloxMarketplaceItem>()
    val assetIds = mutableListOf<Long>()
    val bundleIds = mutableListOf<Long>()

    for (i in 0 until data.length()) {
      val obj = data.optJSONObject(i) ?: continue
      val parsed = parseCatalogItemObject(obj, fallbackCategory = category.label) ?: continue
      rawItems.add(parsed)
      if (parsed.itemType.equals("Bundle", ignoreCase = true)) {
        bundleIds.add(parsed.id)
      } else {
        assetIds.add(parsed.id)
      }
    }

    if (rawItems.isEmpty()) {
      return@withContext CatalogPageResult(emptyList(), nextPageCursor = nextCursor)
    }

    val assetThumbs = fetchAssetThumbnails(assetIds)
    val bundleThumbs = fetchBundleThumbnails(bundleIds)
    val enriched = rawItems.map { item ->
      val thumb = if (item.itemType.equals("Bundle", ignoreCase = true)) {
        bundleThumbs[item.id]
      } else {
        assetThumbs[item.id]
      }
      item.copy(imageUrl = thumb)
    }
    CatalogPageResult(items = enriched, nextPageCursor = nextCursor)
  }

  suspend fun fetchCatalogItemDetail(
    itemId: Long,
    itemType: String = "Asset",
  ): RobloxMarketplaceItem? = withContext(Dispatchers.IO) {
    if (itemId <= 0L) return@withContext null
    val reqItem = JSONObject().apply {
      put("itemType", itemType)
      put("id", itemId)
    }
    val payload = JSONObject().put("items", JSONArray().put(reqItem)).toString()
    val batchBody = executePost("https://catalog.roblox.com/v1/catalog/items/details", payload)
    val data = batchBody?.let { runCatching { JSONObject(it).optJSONArray("data") }.getOrNull() }
    val obj = data?.optJSONObject(0)
    if (obj != null) {
      val parsed = parseCatalogItemObject(obj, fallbackCategory = itemType) ?: return@withContext null
      val thumb = if (parsed.itemType.equals("Bundle", ignoreCase = true)) {
        fetchBundleThumbnails(listOf(parsed.id))[parsed.id]
      } else {
        fetchAssetThumbnails(listOf(parsed.id))[parsed.id]
      }
      return@withContext parsed.copy(imageUrl = thumb ?: parsed.imageUrl)
    }
    null
  }

  suspend fun fetchUserCurrentlyWearingItems(userId: Long): List<RobloxMarketplaceItem> =
    withContext(Dispatchers.IO) {
      val body = executeGet("https://avatar.roblox.com/v1/users/$userId/currently-wearing")
        ?: return@withContext emptyList()
      val root = runCatching { JSONObject(body) }.getOrNull() ?: return@withContext emptyList()
      val assetArr = root.optJSONArray("assetIds") ?: return@withContext emptyList()
      val assetIds = buildList {
        for (i in 0 until minOf(assetArr.length(), 30)) {
          val id = assetArr.optLong(i, -1L)
          if (id > 0L) add(id)
        }
      }
      if (assetIds.isEmpty()) return@withContext emptyList()

      val itemsArr = JSONArray().apply {
        assetIds.forEach { id ->
          put(JSONObject().apply {
            put("itemType", "Asset")
            put("id", id)
          })
        }
      }
      val payload = JSONObject().put("items", itemsArr).toString()
      val batchBody = executePost("https://catalog.roblox.com/v1/catalog/items/details", payload)
      val thumbs = fetchAssetThumbnails(assetIds)
      val detailsMap = mutableMapOf<Long, RobloxMarketplaceItem>()
      val data = batchBody?.let { runCatching { JSONObject(it).optJSONArray("data") }.getOrNull() }
      if (data != null) {
        for (i in 0 until data.length()) {
          val obj = data.optJSONObject(i) ?: continue
          val item = parseCatalogItemObject(obj, fallbackCategory = "Worn Item") ?: continue
          detailsMap[item.id] = item.copy(imageUrl = thumbs[item.id])
        }
      }
      assetIds.map { id ->
        detailsMap[id] ?: RobloxMarketplaceItem(
          id = id,
          name = "Worn Asset #$id",
          creatorName = "Roblox",
          priceText = "Synced",
          itemType = "Asset",
          categoryLabel = "Accessories",
          isForSale = false,
          imageUrl = thumbs[id],
        )
      }
    }

  private fun parseCatalogItemObject(
    obj: JSONObject,
    fallbackCategory: String,
  ): RobloxMarketplaceItem? {
    val id = obj.optLong("id", -1L)
    val name = obj.optString("name")
    if (id <= 0L || name.isBlank()) return null
    val itemType = obj.optString("itemType", "Asset").ifBlank { "Asset" }
    val assetTypeId = obj.optInt("assetType", 0)
    val creator = obj.optString("creatorName", "Roblox").ifBlank { "Roblox" }
    val creatorVerified = obj.optBoolean("creatorHasVerifiedBadge", false)
    val desc = obj.optString("description", "")
    val priceStatus = obj.optString("priceStatus", "")
    val isForSale = if (obj.has("isForSale")) obj.optBoolean("isForSale", true) else {
      !priceStatus.equals("OffSale", ignoreCase = true)
    }
    val rawPrice = when {
      obj.has("lowestPrice") && !obj.isNull("lowestPrice") -> obj.optInt("lowestPrice", -1)
      obj.has("price") && !obj.isNull("price") -> obj.optInt("price", -1)
      else -> -1
    }
    val isLimited = priceStatus.contains("Limited", ignoreCase = true) ||
      (obj.optJSONArray("itemRestrictions")?.length() ?: 0) > 0
    val priceText = when {
      !isForSale && rawPrice < 0 -> "Offsale"
      rawPrice == 0 -> "Free"
      rawPrice > 0 -> formatCount(rawPrice.toLong())
      isForSale -> "Free"
      else -> "Offsale"
    }
    val categoryLabel = mapAssetTypeLabel(assetTypeId, itemType, fallbackCategory)

    return RobloxMarketplaceItem(
      id = id,
      name = name,
      creatorName = creator,
      priceText = priceText,
      itemType = itemType,
      description = desc,
      priceRobux = rawPrice.takeIf { it >= 0 },
      isForSale = isForSale,
      isLimited = isLimited,
      categoryLabel = categoryLabel,
      creatorHasVerifiedBadge = creatorVerified,
      assetTypeId = assetTypeId,
    )
  }

  private fun mapAssetTypeLabel(
    assetTypeId: Int,
    itemType: String,
    fallback: String,
  ): String {
    if (itemType.equals("Bundle", ignoreCase = true)) return "Bundles"
    return when (assetTypeId) {
      2 -> "T-Shirts"
      8 -> "Hats"
      11 -> "Shirts"
      12 -> "Pants"
      17 -> "Heads"
      18 -> "Faces"
      19 -> "Gear"
      24, 48, 49, 50, 51, 52, 53, 54, 55, 56 -> "Animations"
      41 -> "Hair"
      42, 43, 44, 45, 46, 47 -> "Accessories"
      61 -> "Emotes"
      64, 65, 66, 67, 68, 69, 70, 71, 72 -> "Clothing"
      else -> fallback.ifBlank { itemType }
    }
  }

  private suspend fun searchMarketplace(query: String): Pair<List<RobloxMarketplaceItem>, Boolean> {
    val page = browseGlobalCatalog(keyword = query, limit = 30)
    return page.items to (page.errorMessage != null)
  }

  private fun parseExperienceJson(obj: JSONObject): RobloxExperience? {
    val id = when {
      obj.has("universeId") -> obj.optLong("universeId", -1L)
      obj.has("contentId") -> obj.optLong("contentId", -1L)
      else -> obj.optLong("id", -1L)
    }
    val name = obj.optString("name").ifBlank { obj.optString("title") }
    if (name.isBlank()) return null

    val playerCount = obj.optLong("playerCount", obj.optLong("playing", 0L))
    val upVotes = obj.optLong("totalUpVotes", 0L)
    val downVotes = obj.optLong("totalDownVotes", 0L)
    val totalVotes = upVotes + downVotes
    val pct = if (totalVotes > 0) ((upVotes * 100L) / totalVotes).coerceIn(1L, 100L) else 90L
    val compact = formatCount(playerCount.coerceAtLeast(100L))
    val creator = obj.optString("creatorName").ifBlank { "Roblox Creator" }
    val desc = obj.optString("description").ifBlank { "By $creator" }
    val directIcon = obj.optString("iconImageUri").ifBlank { null }

    return RobloxExperience(
      id = id,
      title = name,
      subtitle = desc,
      ratingPercent = "$pct%",
      activeCount = "$compact active",
      compactActive = compact,
      iconUrl = directIcon,
      bannerUrl = directIcon,
      creatorName = creator,
      genre = obj.optString("genre", "Experience").ifBlank { "Experience" },
    )
  }

  private fun fetchGameIcons(universeIds: List<Long>): Map<Long, String> {
    if (universeIds.isEmpty()) return emptyMap()
    val csv = universeIds.joinToString(",")
    val url = "https://thumbnails.roblox.com/v1/games/icons?universeIds=$csv&size=256x256&format=Png&isCircular=false"
    return parseThumbnailBatch(url)
  }

  private suspend fun fetchUserHeadshotsWithRetry(userIds: List<Long>): Map<Long, String> {
    if (userIds.isEmpty()) return emptyMap()
    val csv = userIds.joinToString(",")
    val headshotUrl =
      "https://thumbnails.roblox.com/v1/users/avatar-headshot?userIds=$csv&size=150x150&format=Png&isCircular=false"
    val firstMap = parseThumbnailBatch(headshotUrl).toMutableMap()

    val missing = userIds.filter { it !in firstMap }
    if (missing.isNotEmpty()) {
      delay(400)
      val retryCsv = missing.joinToString(",")
      val retryUrl =
        "https://thumbnails.roblox.com/v1/users/avatar-headshot?userIds=$retryCsv&size=150x150&format=Png&isCircular=false"
      firstMap.putAll(parseThumbnailBatch(retryUrl))

      val stillMissing = missing.filter { it !in firstMap }
      if (stillMissing.isNotEmpty()) {
        val bustCsv = stillMissing.joinToString(",")
        val bustUrl =
          "https://thumbnails.roblox.com/v1/users/avatar-bust?userIds=$bustCsv&size=150x150&format=Png&isCircular=false"
        firstMap.putAll(parseThumbnailBatch(bustUrl))
      }
    }
    return firstMap
  }

  private suspend fun fetchUserFullAvatars(userIds: List<Long>): Map<Long, String> {
    if (userIds.isEmpty()) return emptyMap()
    val csv = userIds.joinToString(",")
    val url = "https://thumbnails.roblox.com/v1/users/avatar?userIds=$csv&size=352x352&format=Png&isCircular=false"
    val firstMap = parseThumbnailBatch(url).toMutableMap()
    val missing = userIds.filter { it !in firstMap }
    if (missing.isNotEmpty()) {
      delay(350)
      val retryCsv = missing.joinToString(",")
      val retryUrl =
        "https://thumbnails.roblox.com/v1/users/avatar?userIds=$retryCsv&size=352x352&format=Png&isCircular=false"
      firstMap.putAll(parseThumbnailBatch(retryUrl))
      val stillMissing = missing.filter { it !in firstMap }
      if (stillMissing.isNotEmpty()) {
        val bustCsv = stillMissing.joinToString(",")
        val bustUrl =
          "https://thumbnails.roblox.com/v1/users/avatar-bust?userIds=$bustCsv&size=352x352&format=Png&isCircular=false"
        firstMap.putAll(parseThumbnailBatch(bustUrl))
      }
    }
    return firstMap
  }

  private suspend fun fetchAssetThumbnails(assetIds: List<Long>): Map<Long, String> {
    if (assetIds.isEmpty()) return emptyMap()
    val result = mutableMapOf<Long, String>()
    assetIds.chunked(30).forEach { chunk ->
      val csv = chunk.joinToString(",")
      val url = "https://thumbnails.roblox.com/v1/assets?assetIds=$csv&size=150x150&format=Png&isCircular=false"
      result.putAll(parseThumbnailBatch(url))
    }
    val missing = assetIds.filter { it !in result }
    if (missing.isNotEmpty()) {
      delay(350)
      missing.chunked(30).forEach { chunk ->
        val csv = chunk.joinToString(",")
        val retryUrl = "https://thumbnails.roblox.com/v1/assets?assetIds=$csv&size=150x150&format=Png&isCircular=false"
        result.putAll(parseThumbnailBatch(retryUrl))
      }
    }
    return result
  }

  private fun fetchBundleThumbnails(bundleIds: List<Long>): Map<Long, String> {
    if (bundleIds.isEmpty()) return emptyMap()
    val csv = bundleIds.joinToString(",")
    val url = "https://thumbnails.roblox.com/v1/bundles/thumbnails?bundleIds=$csv&size=150x150&format=Png&isCircular=false"
    return parseThumbnailBatch(url)
  }

  private fun parseThumbnailBatch(url: String): Map<Long, String> {
    val body = executeGet(url) ?: return emptyMap()
    val root = runCatching { JSONObject(body) }.getOrNull() ?: return emptyMap()
    val data = root.optJSONArray("data") ?: return emptyMap()
    val result = mutableMapOf<Long, String>()
    for (i in 0 until data.length()) {
      val item = data.optJSONObject(i) ?: continue
      val targetId = item.optLong("targetId", -1L)
      val state = item.optString("state")
      val imageUrl = item.optString("imageUrl")
      if (targetId > 0L && imageUrl.isNotBlank() &&
        (state.isBlank() || state.equals("Completed", ignoreCase = true))
      ) {
        result[targetId] = imageUrl
      }
    }
    return result
  }

  private fun executeGet(url: String): String? {
    return runCatching {
      val req = Request.Builder()
        .url(url)
        .header("Accept", "application/json")
        .header("User-Agent", BROWSER_USER_AGENT)
        .get()
        .build()
      client.newCall(req).execute().use { resp ->
        if (!resp.isSuccessful) return null
        resp.body?.string()
      }
    }.getOrNull()
  }

  private fun fetchCountEndpoint(url: String): Int {
    val body = executeGet(url) ?: return 0
    val json = runCatching { JSONObject(body) }.getOrNull() ?: return 0
    return json.optInt("count", 0)
  }

  private suspend fun fetchCurrentlyWearing(userId: Long): List<WornAssetItem> = coroutineScope {
    val body = executeGet("https://avatar.roblox.com/v1/users/$userId/currently-wearing")
      ?: return@coroutineScope emptyList()
    val root = runCatching { JSONObject(body) }.getOrNull() ?: return@coroutineScope emptyList()
    val assetArr = root.optJSONArray("assetIds") ?: return@coroutineScope emptyList()
    val assetIds = mutableListOf<Long>()
    for (i in 0 until minOf(assetArr.length(), 30)) {
      val id = assetArr.optLong(i, -1L)
      if (id > 0L) assetIds.add(id)
    }
    if (assetIds.isEmpty()) return@coroutineScope emptyList()

    val thumbsDeferred = async(Dispatchers.IO) { fetchAssetThumbnails(assetIds) }
    val detailsDeferred = async(Dispatchers.IO) { fetchAssetItemDetails(assetIds) }
    val thumbs = thumbsDeferred.await()
    val details = detailsDeferred.await()

    val items = assetIds.map { id ->
      val meta = details[id]
      WornAssetItem(
        id = id,
        name = meta?.name ?: "Item $id",
        priceText = meta?.priceText ?: "Offsale",
        imageUrl = thumbs[id],
      ) to (meta?.isBodyPart ?: false)
    }
    // Show accessories, hats, hair, faces, and clothing before generic body part meshes
    items.sortedBy { it.second }.map { it.first }
  }

  private data class AssetMeta(
    val name: String,
    val priceText: String,
    val isBodyPart: Boolean,
  )

  private fun fetchAssetItemDetails(assetIds: List<Long>): Map<Long, AssetMeta> {
    if (assetIds.isEmpty()) return emptyMap()
    val bodyPartTypes = setOf(27, 28, 29, 30, 31, 32)
    val result = mutableMapOf<Long, AssetMeta>()
    assetIds.chunked(30).forEach { chunk ->
      val itemsArr = JSONArray().apply {
        chunk.forEach { id ->
          put(
            JSONObject().apply {
              put("itemType", "Asset")
              put("id", id)
            },
          )
        }
      }
      val payload = JSONObject().put("items", itemsArr).toString()
      val batchBody = executePost("https://catalog.roblox.com/v1/catalog/items/details", payload)
      if (batchBody != null) {
        val data = runCatching { JSONObject(batchBody).optJSONArray("data") }.getOrNull()
        if (data != null) {
          for (i in 0 until data.length()) {
            val obj = data.optJSONObject(i) ?: continue
            val id = obj.optLong("id", -1L)
            val name = obj.optString("name")
            if (id <= 0L || name.isBlank()) continue
            val assetType = obj.optInt("assetType", 0)
            val isForSale = obj.optBoolean("isForSale", false)
            val price = if (obj.has("price") && !obj.isNull("price")) obj.optInt("price", -1) else -1
            val priceStatus = obj.optString("priceStatus")
            val priceText = when {
              priceStatus.equals("OffSale", ignoreCase = true) || (!isForSale && price < 0) -> "Offsale"
              price == 0 -> "Free"
              price > 0 -> formatCount(price.toLong())
              else -> "Offsale"
            }
            result[id] = AssetMeta(
              name = name,
              priceText = priceText,
              isBodyPart = assetType in bodyPartTypes || name.contains("2.0", ignoreCase = true) && (
                name.contains("Torso", ignoreCase = true) ||
                  name.contains("Arm", ignoreCase = true) ||
                  name.contains("Leg", ignoreCase = true)
                ),
            )
          }
        }
      }
    }
    if (result.isEmpty()) {
      assetIds.take(15).forEach { id ->
        val ecoBody = executeGet("https://economy.roblox.com/v2/assets/$id/details")
        val obj = ecoBody?.let { runCatching { JSONObject(it) }.getOrNull() }
        if (obj != null) {
          val name = obj.optString("Name")
          if (name.isNotBlank()) {
            val assetType = obj.optInt("AssetTypeId", 0)
            val isForSale = obj.optBoolean("IsForSale", false)
            val price = if (obj.has("PriceInRobux") && !obj.isNull("PriceInRobux")) obj.optInt("PriceInRobux", -1) else -1
            val priceText = when {
              !isForSale && price < 0 -> "Offsale"
              price == 0 -> "Free"
              price > 0 -> formatCount(price.toLong())
              else -> "Offsale"
            }
            result[id] = AssetMeta(
              name = name,
              priceText = priceText,
              isBodyPart = assetType in bodyPartTypes,
            )
          }
        }
      }
    }
    return result
  }

  private fun fetchFavoriteGames(userId: Long): List<RobloxExperience> {
    val body = executeGet("https://games.roblox.com/v2/users/$userId/favorite/games?accessFilter=2&limit=10")
      ?: return emptyList()
    val data = runCatching { JSONObject(body).optJSONArray("data") }.getOrNull() ?: return emptyList()
    val games = mutableListOf<RobloxExperience>()
    val universeIds = mutableListOf<Long>()
    for (i in 0 until data.length()) {
      val obj = data.optJSONObject(i) ?: continue
      val exp = parseExperienceJson(obj) ?: continue
      games.add(exp)
      if (exp.id > 0L) universeIds.add(exp.id)
    }
    if (games.isEmpty()) return emptyList()
    val icons = fetchGameIcons(universeIds)
    return games.map { exp ->
      val url = icons[exp.id] ?: exp.iconUrl
      exp.copy(iconUrl = url, bannerUrl = url)
    }
  }

  private fun fetchUserCommunities(userId: Long): List<UserCommunityItem> {
    val body = executeGet("https://groups.roblox.com/v1/users/$userId/groups/roles")
      ?: return emptyList()
    val data = runCatching { JSONObject(body).optJSONArray("data") }.getOrNull() ?: return emptyList()
    val rawList = mutableListOf<UserCommunityItem>()
    val groupIds = mutableListOf<Long>()
    for (i in 0 until minOf(data.length(), 10)) {
      val entry = data.optJSONObject(i) ?: continue
      val group = entry.optJSONObject("group") ?: continue
      val role = entry.optJSONObject("role")
      val id = group.optLong("id", -1L)
      val name = group.optString("name")
      if (id <= 0L || name.isBlank()) continue
      val memberCount = group.optLong("memberCount", 0L)
      val roleName = role?.optString("name")?.ifBlank { "Member" } ?: "Member"
      val rank = role?.optInt("rank", 0) ?: 0
      groupIds.add(id)
      rawList.add(
        UserCommunityItem(
          id = id,
          name = name,
          roleName = roleName,
          memberCountText = if (memberCount > 0L) "${formatCount(memberCount)} Members" else "",
          isOwner = rank == 255 || roleName.equals("Owner", ignoreCase = true),
        ),
      )
    }
    if (rawList.isEmpty()) return emptyList()
    val iconUrl = "https://thumbnails.roblox.com/v1/groups/icons?groupIds=${groupIds.joinToString(",")}&size=150x150&format=Png&isCircular=false"
    val icons = parseThumbnailBatch(iconUrl)
    return rawList.map { it.copy(imageUrl = icons[it.id]) }
  }

  private fun executePost(url: String, jsonBody: String): String? {
    return runCatching {
      fun buildReq(csrfToken: String? = null): Request {
        return Request.Builder()
          .url(url)
          .header("Accept", "application/json")
          .header("Content-Type", "application/json")
          .header("User-Agent", BROWSER_USER_AGENT)
          .apply { if (!csrfToken.isNullOrBlank()) header("x-csrf-token", csrfToken) }
          .post(jsonBody.toRequestBody(jsonMediaType))
          .build()
      }
      client.newCall(buildReq()).execute().use { resp ->
        if (resp.code == 403) {
          val token = resp.header("x-csrf-token")
          if (!token.isNullOrBlank()) {
            resp.close()
            client.newCall(buildReq(token)).execute().use { retryResp ->
              if (!retryResp.isSuccessful) return null
              return retryResp.body?.string()
            }
          }
        }
        if (!resp.isSuccessful) return null
        resp.body?.string()
      }
    }.getOrNull()
  }

  private fun formatCount(count: Long): String {
    return when {
      count >= 1_000_000L -> String.format(Locale.US, "%.1fM", count / 1_000_000.0).replace(".0M", "M")
      count >= 1_000L -> String.format(Locale.US, "%.1fK", count / 1_000.0).replace(".0K", "K")
      else -> count.toString()
    }
  }
}
