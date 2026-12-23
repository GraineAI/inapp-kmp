package ai.graine.inapp.kmp.compose

import ai.graine.inapp.kmp.GraineGuideBounds
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.uikit.LocalUIViewController
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.CoreGraphics.CGPointMake
import platform.UIKit.UIAccessibilityIsReduceMotionEnabled
import platform.UIKit.UIView

/** iOS: the Compose host's view, and the mark's place in it in points — where it is, scrolled out of sight or not. */
@Composable
internal actual fun rememberGuideHost(): GuideHost {
    val controller = LocalUIViewController.current
    val density = LocalDensity.current.density.toDouble()
    return remember(controller, density) {
        val view = controller.view
        GuideHost(
            view,
            pixels = density.toFloat(),
            lessMotion = { UIAccessibilityIsReduceMotionEnabled() },
            under = { c -> GuideLayers.under(view, c) },
        ) { c ->
            if (!c.isAttached) return@GuideHost null
            GuideLayers.placed(view, c)
            bounds(c, view, density)
        }
    }
}

/**
 * In the host view's points. Compose says where in the window: a dialog's content is measured over the whole of it, also
 * when the screen it opened over is only a part (a Compose view among the app's own).
 */
@OptIn(ExperimentalForeignApi::class)
private fun bounds(c: LayoutCoordinates, view: UIView, density: Double): GraineGuideBounds {
    val width = c.size.width / density
    val height = c.size.height / density
    val window = view.window
    if (window == null) {
        val p = c.positionInRoot()
        return GraineGuideBounds(p.x / density, p.y / density, width, height)
    }
    val p = c.positionInWindow()
    return window.convertPoint(CGPointMake(p.x / density, p.y / density), toView = view)
        .useContents { GraineGuideBounds(x, y, width, height) }
}
