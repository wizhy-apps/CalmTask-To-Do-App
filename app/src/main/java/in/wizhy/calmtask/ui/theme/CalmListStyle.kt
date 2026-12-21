package `in`.wizhy.calmtask.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalGroceryStore
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Work
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class CalmListAccentOption(
    val key: String,
    val label: String,
    val lightContainer: Color,
    val darkContainer: Color,
    val lightIconTint: Color,
    val darkIconTint: Color,
    val lightCardBg: Color,
    val darkCardBg: Color,
    val lightBarColor: Color,
    val darkBarColor: Color
) {
    @Composable
    fun containerColor(): Color =
        if (CalmTaskTheme.colors.isDark) darkContainer else lightContainer

    @Composable
    fun iconTint(): Color =
        if (CalmTaskTheme.colors.isDark) darkIconTint else lightIconTint

    @Composable
    fun carouselCardColor(): Color =
        if (CalmTaskTheme.colors.isDark) darkCardBg else lightCardBg

    @Composable
    fun progressColor(): Color =
        if (CalmTaskTheme.colors.isDark) darkBarColor else lightBarColor
}

data class CalmListIconOption(
    val key: String,
    val label: String,
    val icon: ImageVector,
    val defaultAccentKey: String
)

/**
 * Curated CalmTask two-tone category icons (16) and pastel accent pairs (8)
 * harmonious in both Light and Dark themes.
 * Legacy keys ("blush", "folder") remain mapped cleanly for backward compatibility.
 */
object CalmListStyle {
    val accentOptions: List<CalmListAccentOption> = listOf(
        CalmListAccentOption(
            key = "pink",
            label = "Pink",
            lightContainer = CalmPalette.ListPinkLight,
            darkContainer = CalmPalette.ListPinkDark,
            lightIconTint = CalmPalette.ListPinkIconLight,
            darkIconTint = CalmPalette.ListPinkIconDark,
            lightCardBg = CalmPalette.ListPinkCardLight,
            darkCardBg = CalmPalette.ListPinkCardDark,
            lightBarColor = CalmPalette.ListPinkBarLight,
            darkBarColor = CalmPalette.ListPinkBarDark
        ),
        CalmListAccentOption(
            key = "lavender",
            label = "Lavender",
            lightContainer = CalmPalette.ListLavenderLight,
            darkContainer = CalmPalette.ListLavenderDark,
            lightIconTint = CalmPalette.ListLavenderIconLight,
            darkIconTint = CalmPalette.ListLavenderIconDark,
            lightCardBg = CalmPalette.ListLavenderCardLight,
            darkCardBg = CalmPalette.ListLavenderCardDark,
            lightBarColor = CalmPalette.ListLavenderBarLight,
            darkBarColor = CalmPalette.ListLavenderBarDark
        ),
        CalmListAccentOption(
            key = "peach",
            label = "Peach",
            lightContainer = CalmPalette.ListPeachLight,
            darkContainer = CalmPalette.ListPeachDark,
            lightIconTint = CalmPalette.ListPeachIconLight,
            darkIconTint = CalmPalette.ListPeachIconDark,
            lightCardBg = CalmPalette.ListPeachCardLight,
            darkCardBg = CalmPalette.ListPeachCardDark,
            lightBarColor = CalmPalette.ListPeachBarLight,
            darkBarColor = CalmPalette.ListPeachBarDark
        ),
        CalmListAccentOption(
            key = "sky",
            label = "Sky",
            lightContainer = CalmPalette.ListSkyLight,
            darkContainer = CalmPalette.ListSkyDark,
            lightIconTint = CalmPalette.ListSkyIconLight,
            darkIconTint = CalmPalette.ListSkyIconDark,
            lightCardBg = CalmPalette.ListSkyCardLight,
            darkCardBg = CalmPalette.ListSkyCardDark,
            lightBarColor = CalmPalette.ListSkyBarLight,
            darkBarColor = CalmPalette.ListSkyBarDark
        ),
        CalmListAccentOption(
            key = "mint",
            label = "Mint",
            lightContainer = CalmPalette.ListMintLight,
            darkContainer = CalmPalette.ListMintDark,
            lightIconTint = CalmPalette.ListMintIconLight,
            darkIconTint = CalmPalette.ListMintIconDark,
            lightCardBg = CalmPalette.ListMintCardLight,
            darkCardBg = CalmPalette.ListMintCardDark,
            lightBarColor = CalmPalette.ListMintBarLight,
            darkBarColor = CalmPalette.ListMintBarDark
        ),
        CalmListAccentOption(
            key = "gold",
            label = "Gold",
            lightContainer = CalmPalette.ListGoldLight,
            darkContainer = CalmPalette.ListGoldDark,
            lightIconTint = CalmPalette.ListGoldIconLight,
            darkIconTint = CalmPalette.ListGoldIconDark,
            lightCardBg = CalmPalette.ListGoldCardLight,
            darkCardBg = CalmPalette.ListGoldCardDark,
            lightBarColor = CalmPalette.ListGoldBarLight,
            darkBarColor = CalmPalette.ListGoldBarDark
        ),
        CalmListAccentOption(
            key = "coral",
            label = "Coral",
            lightContainer = CalmPalette.ListCoralLight,
            darkContainer = CalmPalette.ListCoralDark,
            lightIconTint = CalmPalette.ListCoralIconLight,
            darkIconTint = CalmPalette.ListCoralIconDark,
            lightCardBg = CalmPalette.ListCoralCardLight,
            darkCardBg = CalmPalette.ListCoralCardDark,
            lightBarColor = CalmPalette.ListCoralBarLight,
            darkBarColor = CalmPalette.ListCoralBarDark
        ),
        CalmListAccentOption(
            key = "sage",
            label = "Sage",
            lightContainer = CalmPalette.ListSageLight,
            darkContainer = CalmPalette.ListSageDark,
            lightIconTint = CalmPalette.ListSageIconLight,
            darkIconTint = CalmPalette.ListSageIconDark,
            lightCardBg = CalmPalette.ListSageCardLight,
            darkCardBg = CalmPalette.ListSageCardDark,
            lightBarColor = CalmPalette.ListSageBarLight,
            darkBarColor = CalmPalette.ListSageBarDark
        )
    )

    val iconOptions: List<CalmListIconOption> = listOf(
        CalmListIconOption("work", "Work", Icons.Rounded.Work, "pink"),
        CalmListIconOption("person", "Personal", Icons.Rounded.Person, "lavender"),
        CalmListIconOption("book", "Study", Icons.AutoMirrored.Rounded.MenuBook, "peach"),
        CalmListIconOption("favorite", "Health", Icons.Rounded.Favorite, "mint"),
        CalmListIconOption("fitness", "Fitness", Icons.Rounded.FitnessCenter, "coral"),
        CalmListIconOption("shopping_bag", "Shopping", Icons.Rounded.ShoppingBag, "gold"),
        CalmListIconOption("grocery", "Grocery", Icons.Rounded.LocalGroceryStore, "mint"),
        CalmListIconOption("home", "Home", Icons.Rounded.Home, "sky"),
        CalmListIconOption("travel", "Travel", Icons.Rounded.Flight, "sky"),
        CalmListIconOption("finance", "Finance", Icons.Rounded.AccountBalanceWallet, "gold"),
        CalmListIconOption("code", "Tech", Icons.Rounded.Code, "sky"),
        CalmListIconOption("creative", "Creative", Icons.Rounded.Palette, "peach"),
        CalmListIconOption("music", "Music", Icons.Rounded.MusicNote, "lavender"),
        CalmListIconOption("food", "Food", Icons.Rounded.Restaurant, "coral"),
        CalmListIconOption("pets", "Pets", Icons.Rounded.Pets, "sage"),
        CalmListIconOption("star", "Star", Icons.Rounded.Star, "gold")
    )

    fun resolveIcon(iconKey: String): ImageVector = when (iconKey) {
        "folder" -> Icons.Rounded.Folder
        else -> iconOptions.firstOrNull { it.key == iconKey }?.icon ?: Icons.Rounded.Folder
    }

    fun resolveAccent(accentKey: String): CalmListAccentOption {
        val normalized = when (accentKey) {
            "blush" -> "pink"
            else -> accentKey
        }
        return accentOptions.firstOrNull { it.key == normalized } ?: accentOptions[1] // lavender default
    }

    @Composable
    fun resolveAccentContainer(accentKey: String): Color =
        resolveAccent(accentKey).containerColor()

    @Composable
    fun resolveIconTint(accentKey: String): Color =
        resolveAccent(accentKey).iconTint()

    @Composable
    fun resolveCarouselCardColor(accentKey: String): Color =
        resolveAccent(accentKey).carouselCardColor()

    @Composable
    fun resolveProgressColor(accentKey: String): Color =
        resolveAccent(accentKey).progressColor()
}
