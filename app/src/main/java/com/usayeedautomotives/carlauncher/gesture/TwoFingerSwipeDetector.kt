package com.usayeedautomotives.carlauncher.gesture

import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.abs

fun Modifier.onTwoFingerSwipeUp(
    enabled: Boolean = true,
    minDistancePx: Float = 120f,
    maxHorizontalDriftPx: Float = 90f,
    onSwipeUp: () -> Unit
): Modifier {
    if (!enabled) return this

    return pointerInput(Unit) {
        var verticalTravel = 0f
        var horizontalTravel = 0f
        var lastTriggerMs = 0L

        detectTransformGestures { _, pan, _, rotation ->
            if (abs(rotation) > 0.08f) {
                verticalTravel = 0f
                horizontalTravel = 0f
                return@detectTransformGestures
            }

            verticalTravel += -pan.y
            horizontalTravel += abs(pan.x)

            val now = System.currentTimeMillis()
            if (verticalTravel >= minDistancePx && horizontalTravel <= maxHorizontalDriftPx && now - lastTriggerMs > 650) {
                lastTriggerMs = now
                onSwipeUp()
                verticalTravel = 0f
                horizontalTravel = 0f
            }
        }
    }
}
