package ai.graine.inapp.kmp.compose

import ai.graine.inapp.kmp.GraineGuideBounds
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalView

/** Android: the Compose view, and the mark's place in its window's pixels — where it is, scrolled out of sight or not. */
@Composable
internal actual fun rememberGuideHost(): GuideHost {
    val view = LocalView.current
    return remember(view) {
        // "Remove animations" reaches the scroll through Compose's own motion scale. A dialog, a menu and a sheet are
        // windows here: the SDK knows which one is in front.
        GuideHost(view, pixels = 1f, lessMotion = { false }, under = { false }) { c ->
            if (!c.isAttached) return@GuideHost null
            val p = c.positionInWindow()
            GraineGuideBounds(p.x.toDouble(), p.y.toDouble(), c.size.width.toDouble(), c.size.height.toDouble())
        }
    }
}
