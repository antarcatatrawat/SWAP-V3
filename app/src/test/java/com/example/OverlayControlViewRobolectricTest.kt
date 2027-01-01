package com.example

import android.content.Context
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.example.capture.LiveCaptureConfig
import com.example.capture.LiveCaptureSessionBus
import com.example.capture.LiveCaptureState
import com.example.capture.MatchLockPhase
import com.example.capture.OverlayControlView
import com.example.model.EventParameters
import com.example.model.GameMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OverlayControlViewRobolectricTest {

    private fun collectTextViews(root: View): List<TextView> {
        val out = mutableListOf<TextView>()
        if (root is TextView) out += root
        if (root is android.view.ViewGroup) {
            for (i in 0 until root.childCount) {
                out += collectTextViews(root.getChildAt(i))
            }
        }
        return out
    }

    @Test
    fun rendersCompactBarMiniCapsuleToastAndTwoTabPanelWith48dpTargets() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val view = OverlayControlView(
            context = context,
            onDragMoved = { _, _ -> },
            onDragFinished = {},
            onStopRequested = {},
            onPanelToggled = { LiveCaptureSessionBus.toggleScorePanel() }
        )

        val futureToast = System.currentTimeMillis() + 3000L
        val lockedState = LiveCaptureState(
            isServiceRunning = true,
            matchLockPhase = MatchLockPhase.HARD_LOCKED,
            matchLockToastText = "🔒 Terkunci: Score Rally • Doctor Color • Tele + Hammer",
            matchLockToastUntilMs = futureToast,
            isScorePanelExpanded = true,
            activeOverlayTab = 1,
            effectiveParams = EventParameters(
                activeBoosterId = "doctor_color",
                selectedPerkIds = "teleport" to "hammer"
            )
        )
        val cfg = LiveCaptureConfig(mode = GameMode.SCORE_RALLY)
        view.render(lockedState, cfg)

        val texts = collectTextViews(view).map { it.text?.toString().orEmpty() }
        assertTrue(texts.any { it.contains("🔒 Terkunci: Score Rally") })
        assertTrue(texts.any { it == "Strategi" })
        assertTrue(texts.any { it == "Koreksi" })
        assertTrue(texts.any { it.contains("Buka Kunci Match") })

        // Verify all clickable buttons meet 48dp minimum height accessibility baseline
        val density = context.resources.displayMetrics.density
        val minPx = (48 * density).toInt()
        val clickables = collectTextViews(view).filter { it.hasOnClickListeners() }
        assertTrue(clickables.isNotEmpty())
        assertTrue(clickables.all { it.minimumHeight >= minPx || it.minHeight >= minPx })

        // Minimizing collapses bar into mini capsule
        view.render(lockedState.copy(isBarMinimized = true, isScorePanelExpanded = false), cfg)
        val capsuleText = collectTextViews(view).firstOrNull { it.text.toString().contains("⋮⋮") && it.text.toString().contains("Score Rally") }
        assertTrue(capsuleText != null)
        assertEquals(View.VISIBLE, (capsuleText?.parent as? View)?.visibility)

        // Scaling the bar keeps all clickable buttons >= 48dp minimum height
        val scaledCfg = cfg.copy(overlayBarScale = 1.2f)
        view.render(lockedState.copy(isBarMinimized = false, isScorePanelExpanded = true), scaledCfg)
        val scaledClickables = collectTextViews(view).filter { it.hasOnClickListeners() }
        assertTrue(scaledClickables.all { it.minimumHeight >= minPx || it.minHeight >= minPx })
    }
}
