package `in`.wizhy.calmtask.ui.haptics

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Centralized tactile feedback controller for CalmTask.
 * Uses Android [HapticFeedbackConstants] (never forcing FLAG_IGNORE_GLOBAL_SETTING so user OS
 * preferences always win) and respects the in-app [enabled] preference toggle.
 */
@Immutable
interface CalmHaptics {
    val isEnabled: Boolean

    /** Light crisp detent for tabs, chips, pickers, and toggles. */
    fun tick()

    /** Subtle ruler tick for date strip selection and status filter pills. */
    fun segmentTick()

    /** Springy tactile tap for primary buttons, center '+' FAB, and status progression. */
    fun press()

    /** Soft reverse tap for reopening tasks and flipping switches. */
    fun softToggle()

    /** Firm confirmation for saving tasks/projects, completing a task, and Undo restore. */
    fun confirm()

    /** Clear refusal/warning feedback for validation errors and destructive actions. */
    fun reject()

    /** Firm tick for long-press speed-dial activation. */
    fun heavyTick()

    /** Magnetic snap feedback when a swipe gesture crosses action threshold. */
    fun swipeThreshold()

    /** Subtle two-tap celebratory pulse when daily progress reaches 100%. */
    fun celebrateAllDone()
}

private class AndroidCalmHaptics(
    private val view: View,
    private val scope: CoroutineScope,
    override val isEnabled: Boolean
) : CalmHaptics {

    private fun perform(constant: Int) {
        if (!isEnabled) return
        runCatching { view.performHapticFeedback(constant) }
    }

    override fun tick() = perform(HapticFeedbackConstants.CLOCK_TICK)

    override fun segmentTick() {
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            HapticFeedbackConstants.SEGMENT_TICK
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        }
        perform(code)
    }

    override fun press() = perform(HapticFeedbackConstants.VIRTUAL_KEY)

    override fun softToggle() = perform(HapticFeedbackConstants.CONTEXT_CLICK)

    override fun confirm() {
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.VIRTUAL_KEY
        }
        perform(code)
    }

    override fun reject() {
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.REJECT
        } else {
            HapticFeedbackConstants.LONG_PRESS
        }
        perform(code)
    }

    override fun heavyTick() = perform(HapticFeedbackConstants.LONG_PRESS)

    override fun swipeThreshold() {
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.GESTURE_START
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        }
        perform(code)
    }

    override fun celebrateAllDone() {
        if (!isEnabled) return
        scope.launch {
            perform(HapticFeedbackConstants.CLOCK_TICK)
            delay(95L)
            confirm()
        }
    }
}

/**
 * Safe no-op instance used in previews, unit tests, and default CompositionLocal fallback.
 */
object NoOpCalmHaptics : CalmHaptics {
    override val isEnabled: Boolean = false
    override fun tick() = Unit
    override fun segmentTick() = Unit
    override fun press() = Unit
    override fun softToggle() = Unit
    override fun confirm() = Unit
    override fun reject() = Unit
    override fun heavyTick() = Unit
    override fun swipeThreshold() = Unit
    override fun celebrateAllDone() = Unit
}

val LocalCalmHaptics = staticCompositionLocalOf<CalmHaptics> { NoOpCalmHaptics }

@Composable
fun rememberCalmHaptics(enabled: Boolean = true): CalmHaptics {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    return remember(view, scope, enabled) {
        if (enabled) AndroidCalmHaptics(view, scope, true) else NoOpCalmHaptics
    }
}
