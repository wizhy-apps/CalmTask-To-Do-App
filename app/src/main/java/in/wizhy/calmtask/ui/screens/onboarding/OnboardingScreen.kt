package `in`.wizhy.calmtask.ui.screens.onboarding

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import `in`.wizhy.calmtask.R
import `in`.wizhy.calmtask.ui.components.CalmAuroraBackground
import `in`.wizhy.calmtask.ui.components.CalmTextButton
import `in`.wizhy.calmtask.ui.theme.CalmDimensions
import `in`.wizhy.calmtask.ui.theme.CalmRadius
import `in`.wizhy.calmtask.ui.theme.CalmSpacing
import `in`.wizhy.calmtask.ui.theme.CalmTaskTheme
import kotlinx.coroutines.launch

private data class WelcomeTourPage(
    @DrawableRes val illustrationRes: Int,
    @StringRes val titleRes: Int,
    @StringRes val descRes: Int,
    val badgeTintHex: Color
)

private val tourPages = listOf(
    WelcomeTourPage(
        illustrationRes = R.drawable.img_onboarding_hero,
        titleRes = R.string.tour_page_1_title,
        descRes = R.string.tour_page_1_desc,
        badgeTintHex = Color(0xFFEDE8FF)
    ),
    WelcomeTourPage(
        illustrationRes = R.drawable.img_empty_tasks,
        titleRes = R.string.tour_page_2_title,
        descRes = R.string.tour_page_2_desc,
        badgeTintHex = Color(0xFFE3F2FF)
    ),
    WelcomeTourPage(
        illustrationRes = R.drawable.img_empty_lists,
        titleRes = R.string.tour_page_3_title,
        descRes = R.string.tour_page_3_desc,
        badgeTintHex = Color(0xFFFFE9E1)
    ),
    WelcomeTourPage(
        illustrationRes = R.drawable.img_empty_completed,
        titleRes = R.string.tour_page_4_title,
        descRes = R.string.tour_page_4_desc,
        badgeTintHex = Color(0xFFD8F5EB)
    )
)

/**
 * Original 4-page interactive CalmTask Welcome Tour guiding users through:
 * 1. Calm daily dashboard & focus ring
 * 2. 3-state workflow (To-do -> In Progress -> Done) & swipe gestures
 * 3. Custom Task Groups & logos
 * 4. Privacy, haptics, themes & 21-day Trash safety net
 */
@Composable
fun OnboardingScreen(
    onGetStarted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalmTaskTheme.colors
    val haptics = CalmTaskTheme.haptics
    val reducedMotion = CalmTaskTheme.isReducedMotion
    val pagerState = rememberPagerState(pageCount = { tourPages.size })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == tourPages.lastIndex

    CalmAuroraBackground(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_onboarding")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = CalmSpacing.lg, vertical = CalmSpacing.md)
                .widthIn(max = 520.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar with subtle brand dot + Skip button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(CalmSpacing.xs)
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_brand_logo),
                        contentDescription = null,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary
                    )
                }

                if (!isLastPage) {
                    CalmTextButton(
                        text = stringResource(R.string.tour_skip),
                        onClick = {
                            haptics.tick()
                            onGetStarted()
                        },
                        contentColor = colors.textSecondary,
                        modifier = Modifier.testTag("onboarding_skip_button")
                    )
                } else {
                    Spacer(modifier = Modifier.height(CalmDimensions.minTouchTarget))
                }
            }

            // Swipeable 4-page tutorial pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { index ->
                val page = tourPages[index]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = CalmSpacing.sm),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(258.dp)
                            .clip(CircleShape)
                            .background(
                                if (colors.isDark) {
                                    colors.primaryContainer.copy(alpha = 0.35f)
                                } else {
                                    page.badgeTintHex.copy(alpha = 0.55f)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(page.illustrationRes),
                            contentDescription = stringResource(page.titleRes),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(230.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(CalmSpacing.xl))

                    Text(
                        text = stringResource(page.titleRes),
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(CalmSpacing.sm))

                    Text(
                        text = stringResource(page.descRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = CalmSpacing.xs)
                    )
                }
            }

            // Animated Pill Page Indicators
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = CalmSpacing.md)
            ) {
                repeat(tourPages.size) { index ->
                    val selected = pagerState.currentPage == index
                    val dotWidth by animateDpAsState(
                        targetValue = if (selected) 26.dp else 8.dp,
                        animationSpec = if (reducedMotion) snap() else tween(220),
                        label = "tour_dot_w"
                    )
                    val dotColor by animateColorAsState(
                        targetValue = if (selected) colors.primary else colors.primary.copy(alpha = 0.25f),
                        label = "tour_dot_c"
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(dotWidth)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }
            }

            Spacer(modifier = Modifier.height(CalmSpacing.xs))

            // Primary Next / Get Started CTA
            val ctaShape = RoundedCornerShape(CalmRadius.md)
            Button(
                onClick = {
                    if (isLastPage) {
                        haptics.confirm()
                        onGetStarted()
                    } else {
                        haptics.segmentTick()
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    }
                },
                shape = ctaShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(CalmDimensions.primaryCtaHeight)
                    .shadow(
                        elevation = if (colors.isDark) 4.dp else 10.dp,
                        shape = ctaShape,
                        ambientColor = colors.primary.copy(alpha = 0.35f),
                        spotColor = colors.primary.copy(alpha = 0.45f)
                    )
                    .testTag("onboarding_start_button")
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(if (isLastPage) R.string.onboarding_cta else R.string.tour_next),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.align(Alignment.Center)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(CalmSpacing.md))
        }
    }
}
