package `in`.wizhy.calmtask.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import `in`.wizhy.calmtask.domain.util.ProjectLogoStorage
import `in`.wizhy.calmtask.ui.theme.CalmListStyle
import `in`.wizhy.calmtask.ui.theme.CalmRadius
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Renders either a custom local WebP project logo (when [logoPath] is set and readable)
 * or a crisp two-tone pastel rounded-square icon badge from [CalmListStyle].
 */
@Composable
fun CalmCategoryBadge(
    iconKey: String,
    accentKey: String,
    modifier: Modifier = Modifier,
    logoPath: String? = null,
    size: Dp = 42.dp,
    iconSize: Dp = (size * 0.52f),
    cornerRadius: Dp = CalmRadius.sm
) {
    val customBitmap by produceState<Bitmap?>(
        initialValue = ProjectLogoStorage.getCachedBitmap(logoPath),
        key1 = logoPath
    ) {
        if (value == null && !logoPath.isNullOrBlank()) {
            value = withContext(Dispatchers.IO) {
                ProjectLogoStorage.loadBitmap(logoPath)
            }
        }
    }

    val shape = RoundedCornerShape(cornerRadius)

    val loadedBitmap = customBitmap
    if (loadedBitmap != null) {
        Box(
            modifier = modifier
                .size(size)
                .clip(shape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                bitmap = loadedBitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    } else {
        val bgColor = CalmListStyle.resolveAccentContainer(accentKey)
        val tintColor = CalmListStyle.resolveIconTint(accentKey)
        val icon = CalmListStyle.resolveIcon(iconKey)

        Box(
            modifier = modifier
                .size(size)
                .clip(shape)
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tintColor,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}
