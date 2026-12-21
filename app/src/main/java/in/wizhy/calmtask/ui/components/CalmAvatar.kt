package `in`.wizhy.calmtask.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import `in`.wizhy.calmtask.R
import `in`.wizhy.calmtask.ui.theme.CalmTaskTheme

data class CalmAvatarOption(
    val key: String,
    val label: String,
    @DrawableRes val drawableRes: Int
)

object CalmAvatars {
    val options: List<CalmAvatarOption> = listOf(
        CalmAvatarOption("avatar_1", "Calm Mint", R.drawable.ic_avatar_1),
        CalmAvatarOption("avatar_2", "Lavender Glasses", R.drawable.ic_avatar_2),
        CalmAvatarOption("avatar_3", "Warm Peach", R.drawable.ic_avatar_3),
        CalmAvatarOption("avatar_4", "Fox Mascot", R.drawable.ic_avatar_4)
    )

    @DrawableRes
    fun resolveDrawable(key: String?): Int =
        options.firstOrNull { it.key == key }?.drawableRes ?: R.drawable.ic_avatar_1
}

@Composable
fun CalmAvatar(
    avatarKey: String?,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    showRing: Boolean = true,
    contentDescription: String? = null
) {
    val colors = CalmTaskTheme.colors
    Image(
        painter = painterResource(CalmAvatars.resolveDrawable(avatarKey)),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .then(
                if (showRing) {
                    Modifier.border(
                        width = 2.dp,
                        color = if (colors.isDark) colors.primary.copy(alpha = 0.65f) else colors.primaryContainer,
                        shape = CircleShape
                    )
                } else {
                    Modifier
                }
            )
    )
}
