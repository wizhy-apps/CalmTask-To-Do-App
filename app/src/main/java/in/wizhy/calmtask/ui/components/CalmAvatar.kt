package `in`.wizhy.calmtask.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.wizhy.calmtask.R
import `in`.wizhy.calmtask.ui.theme.CalmTaskTheme

data class CalmAvatarOption(
    val key: String,
    val label: String,
    @DrawableRes val drawableRes: Int? = null,
    val isMonogram: Boolean = false
)

/**
 * Curated popular productivity-app avatar collection:
 * - Dynamic Monogram Initials badge (modern minimalist favorite)
 * - 8 crisp glossy WebP avatars (Aurora Orb, Cozy Cat, Astronaut, Focus Bot, Zen Mountain,
 *   Lotus Bloom, Cozy Coffee, Spark Star) — legacy keys ("avatar_1".."avatar_4") map cleanly.
 */
object CalmAvatars {
    const val KEY_MONOGRAM = "monogram"

    val options: List<CalmAvatarOption> = listOf(
        CalmAvatarOption(KEY_MONOGRAM, "Initials", isMonogram = true),
        CalmAvatarOption("av_aurora", "Aurora", R.drawable.av_aurora),
        CalmAvatarOption("av_cat", "Cozy Cat", R.drawable.av_cat),
        CalmAvatarOption("av_astronaut", "Astronaut", R.drawable.av_astronaut),
        CalmAvatarOption("av_bot", "Focus Bot", R.drawable.av_bot),
        CalmAvatarOption("av_mountain", "Zen Peak", R.drawable.av_mountain),
        CalmAvatarOption("av_lotus", "Lotus", R.drawable.av_lotus),
        CalmAvatarOption("av_coffee", "Coffee", R.drawable.av_coffee),
        CalmAvatarOption("av_spark", "Spark", R.drawable.av_spark)
    )

    fun resolveOption(key: String?): CalmAvatarOption {
        val normalized = when (key) {
            "avatar_1" -> "av_aurora"
            "avatar_2" -> "av_astronaut"
            "avatar_3" -> "av_bot"
            "avatar_4" -> "av_cat"
            null, "" -> "av_aurora"
            else -> key
        }
        return options.firstOrNull { it.key == normalized } ?: options[1]
    }
}

@Composable
fun CalmAvatar(
    avatarKey: String?,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    showRing: Boolean = true,
    displayName: String = "",
    contentDescription: String? = null
) {
    val colors = CalmTaskTheme.colors
    val option = CalmAvatars.resolveOption(avatarKey)
    val ringModifier = if (showRing) {
        Modifier.border(
            width = 2.dp,
            color = if (colors.isDark) colors.primary.copy(alpha = 0.65f) else colors.primaryContainer,
            shape = CircleShape
        )
    } else {
        Modifier
    }

    if (option.isMonogram || option.drawableRes == null) {
        val initials = displayName.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "CT" }

        Box(
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(colors.primary, Color(0xFF8C52FF), Color(0xFF27B989))
                    )
                )
                .then(ringModifier),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.36f).sp,
                maxLines = 1
            )
        }
    } else {
        Image(
            painter = painterResource(option.drawableRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .then(ringModifier)
        )
    }
}
