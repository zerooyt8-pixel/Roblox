package com.example.model

import androidx.annotation.DrawableRes
import com.example.R
import com.example.ui.screens.GameDetailInfo

data class RobloxExperience(
  val id: Long,
  val title: String,
  val subtitle: String,
  val ratingPercent: String,
  val activeCount: String,
  val compactActive: String,
  @DrawableRes val localImageRes: Int = R.drawable.thumb_continue_skull,
  @DrawableRes val localBannerRes: Int = localImageRes,
  val iconUrl: String? = null,
  val bannerUrl: String? = null,
  val bannerHasBuiltInDots: Boolean = false,
  val creatorName: String = "Roblox",
  val genre: String = "Adventure",
  val testTag: String? = null,
) {
  fun toGameDetailInfo(): GameDetailInfo = GameDetailInfo(
    title = title,
    subtitle = subtitle,
    ratingPercent = ratingPercent,
    activeCount = activeCount,
    iconRes = localImageRes,
    bannerRes = localBannerRes,
    bannerHasBuiltInDots = bannerHasBuiltInDots,
    iconUrl = iconUrl,
    bannerUrl = bannerUrl ?: iconUrl,
    creatorName = creatorName,
  )
}

data class WornAssetItem(
  val id: Long,
  val name: String,
  val priceText: String = "Offsale",
  val imageUrl: String? = null,
)

data class UserCommunityItem(
  val id: Long,
  val name: String,
  val roleName: String = "Member",
  val memberCountText: String = "",
  val imageUrl: String? = null,
  val isOwner: Boolean = false,
)

data class RobloxPerson(
  val id: Long,
  val displayName: String,
  val username: String,
  val isVerified: Boolean = false,
  @DrawableRes val localAvatarRes: Int? = null,
  val avatarUrl: String? = null,
  val fullAvatarUrl: String? = null,
  val description: String = "",
  val createdDate: String = "",
  val presenceText: String = "Roblox Player",
  val friendsCount: Int = 0,
  val followersCount: Int = 0,
  val followingCount: Int = 0,
  val wearingItems: List<WornAssetItem> = emptyList(),
  val favoriteGames: List<RobloxExperience> = emptyList(),
  val communities: List<UserCommunityItem> = emptyList(),
)

enum class CatalogCategoryFilter(
  val label: String,
  val apiCategory: Int? = null,
  val apiSubcategory: Int? = null,
  val fallbackKeyword: String? = null,
) {
  ALL("All", apiCategory = null, apiSubcategory = null),
  ACCESSORIES("Accessories", apiCategory = 11, apiSubcategory = null),
  HATS("Hats", apiCategory = 11, apiSubcategory = 9),
  HAIR("Hair", apiCategory = 11, apiSubcategory = 20),
  FACES("Faces", apiCategory = 4, apiSubcategory = 10),
  HEADS("Heads", apiCategory = 4, apiSubcategory = 15),
  BODIES("Bodies", apiCategory = 17, apiSubcategory = 37),
  SHIRTS("Shirts", apiCategory = 3, apiSubcategory = 12),
  PANTS("Pants", apiCategory = 3, apiSubcategory = 14),
  TSHIRTS("T-Shirts", apiCategory = 3, apiSubcategory = 13),
  SHOES("Shoes", apiCategory = 3, apiSubcategory = 64, fallbackKeyword = "shoes"),
  BUNDLES("Bundles", apiCategory = 17, apiSubcategory = null),
  CHARACTERS("Characters", apiCategory = 17, apiSubcategory = 37),
  ANIMATIONS("Animations", apiCategory = 12, apiSubcategory = null),
  EMOTES("Emotes", apiCategory = 12, apiSubcategory = 39),
  OTHER("Other", apiCategory = 11, apiSubcategory = 19),
}

enum class CatalogSortOption(val label: String, val sortType: Int) {
  RELEVANCE("Relevance", 0),
  MOST_FAVORITED("Most Favorited", 1),
  BEST_SELLING("Best Selling", 2),
  RECENTLY_UPDATED("Recently Updated", 3),
  PRICE_LOW_HIGH("Price: Low-High", 4),
  PRICE_HIGH_LOW("Price: High-Low", 5),
}

data class RobloxMarketplaceItem(
  val id: Long,
  val name: String,
  val creatorName: String,
  val priceText: String,
  val itemType: String = "Asset",
  val description: String = "",
  @DrawableRes val localImageRes: Int = R.drawable.mkt_starwisp,
  val imageUrl: String? = null,
  val priceRobux: Int? = null,
  val isForSale: Boolean = true,
  val isLimited: Boolean = false,
  val categoryLabel: String = itemType,
  val creatorHasVerifiedBadge: Boolean = false,
  val assetTypeId: Int = 0,
) {
  val isFree: Boolean
    get() = isForSale && ((priceRobux != null && priceRobux <= 0) || priceText.equals("Free", ignoreCase = true))

  val externalRobloxUrl: String
    get() = if (itemType.equals("Bundle", ignoreCase = true)) {
      "https://www.roblox.com/bundles/$id"
    } else {
      "https://www.roblox.com/catalog/$id"
    }
}

data class CatalogPageResult(
  val items: List<RobloxMarketplaceItem> = emptyList(),
  val nextPageCursor: String? = null,
  val errorMessage: String? = null,
)

data class HomeFeedSection(
  val id: String,
  val title: String,
  val experiences: List<RobloxExperience>,
)

data class GlobalSearchResults(
  val experiences: List<RobloxExperience> = emptyList(),
  val people: List<RobloxPerson> = emptyList(),
  val marketplace: List<RobloxMarketplaceItem> = emptyList(),
  val hadExperiencesError: Boolean = false,
  val hadPeopleError: Boolean = false,
  val hadMarketplaceError: Boolean = false,
)

object DefaultRobloxCatalog {
  val bloxFruits = RobloxExperience(
    id = 994732206L,
    title = "Blox Fruits",
    subtitle = "By Gamer Robot Inc",
    ratingPercent = "92%",
    activeCount = "264K active",
    compactActive = "26...",
    localImageRes = R.drawable.thumb_continue_skull,
    localBannerRes = R.drawable.thumb_continue_skull,
    creatorName = "Gamer Robot Inc",
    genre = "RPG",
    testTag = "continue_card",
  )

  val snipeForAnimals = RobloxExperience(
    id = 1001L,
    title = "Snipe For Animals",
    subtitle = "and Collect Rare Pets",
    ratingPercent = "96%",
    activeCount = "840K active",
    compactActive = "840K",
    localImageRes = R.drawable.thumb_snipe_for_animals,
    creatorName = "Wild Hunt Studio",
    genre = "Simulator",
    testTag = "card_snipe_for_animals",
  )

  val stealAnEgg = RobloxExperience(
    id = 1002L,
    title = "Steal An Egg",
    subtitle = "and Collect Rare Pets",
    ratingPercent = "91%",
    activeCount = "1.2M active",
    compactActive = "1.2M",
    localImageRes = R.drawable.thumb_steal_an_egg,
    localBannerRes = R.drawable.game_steal_egg_banner,
    bannerHasBuiltInDots = true,
    creatorName = "Egg Tycoon Labs",
    genre = "Tycoon",
    testTag = "card_steal_an_egg",
  )

  val throwAnEgg = RobloxExperience(
    id = 1003L,
    title = "Throw An Egg Into Sp…",
    subtitle = "and Collect Rare Pets",
    ratingPercent = "94%",
    activeCount = "612K active",
    compactActive = "612K",
    localImageRes = R.drawable.thumb_throw_an_egg,
    creatorName = "Cosmic Launch",
    genre = "Arcade",
    testTag = "card_throw_an_egg",
  )

  val animePixelLegends = RobloxExperience(
    id = 1004L,
    title = "Anime Pixel Legends",
    subtitle = "and Collect Rare Pets",
    ratingPercent = "93%",
    activeCount = "950K active",
    compactActive = "950K",
    localImageRes = R.drawable.thumb_anime_pixel_legends,
    creatorName = "Pixel Blade Devs",
    genre = "Action",
    testTag = "card_anime_pixel_legends",
  )

  val recommendedGrid = listOf(
    snipeForAnimals,
    stealAnEgg,
    throwAnEgg,
    animePixelLegends,
  )

  val trendingPhilippines = listOf(
    RobloxExperience(
      id = 2001L,
      title = "Fish It! 🐟",
      subtitle = "Sail between islands & catch rare fish",
      ratingPercent = "95%",
      activeCount = "182K active",
      compactActive = "182K",
      localImageRes = R.drawable.thumb_throw_an_egg,
      creatorName = "Ocean Studio",
      genre = "Adventure",
    ),
    RobloxExperience(
      id = 2002L,
      title = "Steal a Brainrot",
      subtitle = "Build your collection & raid rivals",
      ratingPercent = "90%",
      activeCount = "310K active",
      compactActive = "310K",
      localImageRes = R.drawable.game_event_banner,
      creatorName = "DoBig Studios",
      genre = "Tycoon",
    ),
    RobloxExperience(
      id = 2003L,
      title = "99 Nights in the Forest",
      subtitle = "Survive the wilderness together",
      ratingPercent = "94%",
      activeCount = "215K active",
      compactActive = "215K",
      localImageRes = R.drawable.thumb_snipe_for_animals,
      creatorName = "Grandma's Studio",
      genre = "Survival",
    ),
    bloxFruits,
    stealAnEgg,
    animePixelLegends,
  )

  val todaysPicks = listOf(
    RobloxExperience(
      id = 3001L,
      title = "Brookhaven 🏡RP",
      subtitle = "Hang out, own houses, drive vehicles",
      ratingPercent = "88%",
      activeCount = "520K active",
      compactActive = "520K",
      localImageRes = R.drawable.thumb_steal_an_egg,
      creatorName = "Wolfpaq",
      genre = "Roleplay",
    ),
    RobloxExperience(
      id = 3002L,
      title = "Grow a Garden 🌱",
      subtitle = "Plant seeds, trade mutations & relax",
      ratingPercent = "96%",
      activeCount = "410K active",
      compactActive = "410K",
      localImageRes = R.drawable.thumb_snipe_for_animals,
      creatorName = "Splitting Point",
      genre = "Simulation",
    ),
    RobloxExperience(
      id = 3003L,
      title = "RIVALS",
      subtitle = "Fast-paced 1v1 to 5v5 arena duels",
      ratingPercent = "93%",
      activeCount = "198K active",
      compactActive = "198K",
      localImageRes = R.drawable.thumb_anime_pixel_legends,
      creatorName = "Nosniy Games",
      genre = "Shooter",
    ),
    RobloxExperience(
      id = 3004L,
      title = "Dress To Impress ⭐",
      subtitle = "Runway fashion & avatar styling",
      ratingPercent = "92%",
      activeCount = "245K active",
      compactActive = "245K",
      localImageRes = R.drawable.thumb_throw_an_egg,
      creatorName = "DTI Team",
      genre = "Fashion",
    ),
  )

  val popularExperiences = listOf(
    bloxFruits,
    RobloxExperience(
      id = 4001L,
      title = "Adopt Me!",
      subtitle = "Adopt and raise cute pets with friends",
      ratingPercent = "86%",
      activeCount = "165K active",
      compactActive = "165K",
      localImageRes = R.drawable.thumb_steal_an_egg,
      creatorName = "Uplift Games",
      genre = "Roleplay",
    ),
    RobloxExperience(
      id = 4002L,
      title = "Doors 👁️",
      subtitle = "Escape through 100 mysterious doors",
      ratingPercent = "94%",
      activeCount = "74K active",
      compactActive = "74K",
      localImageRes = R.drawable.thumb_continue_skull,
      creatorName = "LSPLASH",
      genre = "Horror",
    ),
    RobloxExperience(
      id = 4003L,
      title = "Pet Simulator 99!",
      subtitle = "Unlock worlds & hatch giant pets",
      ratingPercent = "91%",
      activeCount = "89K active",
      compactActive = "89K",
      localImageRes = R.drawable.thumb_throw_an_egg,
      creatorName = "BIG Games",
      genre = "Simulator",
    ),
  )

  val trySearchingSuggestions = listOf(
    "sail between islands",
    "ocean island fantasy",
    "blox fruits",
    "steal an egg",
    "brookhaven",
    "anime",
  )

  val localPeople = listOf(
    RobloxPerson(101L, "king7373777", "@king7373777", isVerified = true, R.drawable.avatar_king, presenceText = "Active now"),
    RobloxPerson(102L, "lifeisbwesit1", "@lifeisbwesit1", isVerified = false, R.drawable.avatar_king, presenceText = "Played together"),
    RobloxPerson(103L, "Potatoking10119", "@Potatoking10119", isVerified = false, R.drawable.avatar_potatoking, presenceText = "Played together"),
    RobloxPerson(104L, "ravemark_123456", "@ravemark_123456", isVerified = false, R.drawable.avatar_ravemark, presenceText = "Roblox Player"),
    RobloxPerson(1L, "Roblox", "@Roblox", isVerified = true, R.drawable.avatar_ravemark, presenceText = "Official Account"),
  )

  val localMarketplace = listOf(
    RobloxMarketplaceItem(501L, "Starwisp", "Roblox", "Free", "Bundle", "Vibrant starlit avatar bundle.", R.drawable.mkt_starwisp),
    RobloxMarketplaceItem(502L, "John", "Roblox", "Free", "Bundle", "Classic Roblox starter avatar.", R.drawable.mkt_john),
    RobloxMarketplaceItem(503L, "Knit Sweater Layered", "Roblox", "Free", "Clothing", "Cozy layered knit sweater.", R.drawable.mkt_knit_sweater),
    RobloxMarketplaceItem(504L, "Necklace", "Roblox", "Free", "Accessory", "Classic silver chain necklace.", R.drawable.mkt_necklace),
    RobloxMarketplaceItem(505L, "Roblox Cap", "Roblox", "Free", "Hat", "Signature red Roblox baseball cap.", R.drawable.mkt_red_cap),
    RobloxMarketplaceItem(506L, "Sunglasses", "Roblox", "Free", "Face", "Cool retro shades.", R.drawable.mkt_sunglasses),
    RobloxMarketplaceItem(507L, "Tall 6 Pack Muscle", "Roblox", "93", "Bundle", "Athletic R15 body bundle.", R.drawable.cust_tall_muscle),
    RobloxMarketplaceItem(508L, "Mini Plushie", "Roblox", "95", "Bundle", "Cute mini plushie character.", R.drawable.cust_mini_plushie),
    RobloxMarketplaceItem(509L, "R6 Classic", "Roblox", "95", "Bundle", "Retro R6 blocky avatar style.", R.drawable.cust_r6),
  )

  val allLocalExperiences: List<RobloxExperience>
    get() = (recommendedGrid + trendingPhilippines + todaysPicks + popularExperiences).distinctBy { it.title }
}
