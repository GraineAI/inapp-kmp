package ai.graine.inapp.kmp.compose

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.findRootCoordinates
import kotlin.experimental.ExperimentalNativeApi
import kotlin.native.ref.WeakReference
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.CoreGraphics.CGPointMake
import platform.UIKit.UIView

/*
 * WHAT COMPOSE OPENS OVER A SCREEN, ON iOS — a dialog, a menu, a sheet: the person can't reach the screen under it, so the
 * guide doesn't either (contract page-guide/1 §10.5). Android opens each in a window of its own, and so does Compose 1.10
 * on iOS, where the iOS SDK looks in the window in front. Up to 1.9 — and for a menu in a dialog on 1.10 — each is a view
 * over the others in the same window, newest on top.
 *
 * Which of them is open is told by what Compose itself does with a touch: a dialog takes every touch there is, a tooltip
 * only its own. Which one a mark is in, by its composition: each has one root for as long as it is open.
 */
@OptIn(ExperimentalNativeApi::class, ExperimentalForeignApi::class)
internal object GuideLayers {
    /** A composition of one host's, by its root: the screen itself, or what is drawn in [layer], or not told yet. */
    private class Scene(host: UIView, root: LayoutCoordinates) {
        private val hostRef = WeakReference(host)
        private val rootRef = WeakReference(root)
        var screen = false
        var layer: WeakReference<UIView>? = null
        /** Its layer was told with the screen known, not only by where it is seen. */
        var sure = false

        /** False once Compose has dropped it: a host that comes back to the screen composes anew. */
        val live get() = rootRef.value?.isAttached == true
        fun isOf(host: UIView) = hostRef.value == host
        fun has(root: LayoutCoordinates) = rootRef.value === root
    }

    private val scenes = ArrayList<Scene>()

    /** A mark was laid out. Asked then and not only when the guide looks: a screen is told from what opens over it later. */
    fun placed(host: UIView, c: LayoutCoordinates) {
        val scene = sceneOf(host, c)
        if (!scene.screen && !scene.sure && host.window != null) layerOf(scene, host, c, layersOver(host))
    }

    /** Whether something that takes every touch is open over what is at [c], in the host view [host]. */
    fun under(host: UIView, c: LayoutCoordinates): Boolean {
        if (!c.isAttached) return false
        val layers = layersOver(host)
        val front = layers.indexOfLast(::takesEveryTouch)
        return front >= 0 && layers.indexOf(layerOf(sceneOf(host, c), host, c, layers)) < front
    }

    private fun sceneOf(host: UIView, c: LayoutCoordinates): Scene {
        val root = c.findRootCoordinates()
        return scenes.firstOrNull { it.has(root) } ?: Scene(host, root).also {
            scenes.removeAll { s -> !s.live }
            scenes += it
        }
    }

    /**
     * The layer [scene] is drawn in: null for the screen, and for one that can't be told yet. Compose shows a layer before
     * it draws in it, so with none left over this is the screen; with the screen known, it is in the newest one left over.
     * When neither tells — a screen that opened with a dialog over it — it goes by where [c] is seen: what is in a layer is
     * never seen outside of it.
     */
    private fun layerOf(scene: Scene, host: UIView, c: LayoutCoordinates, layers: List<UIView>): UIView? {
        if (scene.screen) return null
        val screenKnown = scenes.any { it.screen && it.isOf(host) && it.live }
        val others = scenes.mapNotNull { if (it === scene) null else it.layer?.value }
        val free = layers.filter { it !in others }
        val now = scene.layer?.value?.takeIf { it in free }
        val at = seen(c)
        val mine = when {
            now != null && (at == null || holds(now, at)) -> now
            else -> at?.let { p -> free.lastOrNull { holds(it, p) } } ?: if (screenKnown) now ?: free.lastOrNull() else null
        }
        scene.layer = mine?.let { WeakReference(it) }
        scene.sure = screenKnown && mine != null
        scene.screen = mine == null && !screenKnown && (free.isEmpty() || at != null)
        return mine
    }

    /** The middle of what is seen of [c], in the window's pixels: null when nothing of it is. */
    private fun seen(c: LayoutCoordinates): Offset? = c.boundsInWindow().takeIf { it.width > 0 && it.height > 0 }?.center

    /** The point is in the layer's content: a touch there goes to a view in it, not to the layer. */
    private fun holds(layer: UIView, p: Offset): Boolean {
        val window = layer.window ?: return false
        val scale = window.screen.scale
        val hit = layer.hitTest(window.convertPoint(CGPointMake(p.x / scale, p.y / scale), toView = layer), withEvent = null)
        return hit != null && hit != layer
    }

    /** The layers over the host, in the host's own window, oldest first. */
    private fun layersOver(host: UIView): List<UIView> {
        val out = ArrayList<UIView>()
        layersIn(host, 1, out)
        var child = host
        while (true) {
            val parent = child.superview ?: break
            val beside = parent.subviews
            for (i in beside.indexOf(child) + 1 until beside.size) (beside[i] as? UIView)?.let { layersIn(it, 2, out) }
            child = parent
        }
        return out
    }

    private fun layersIn(view: UIView, depth: Int, out: MutableList<UIView>) {
        if (view::class.simpleName?.startsWith(LAYER) == true) { out += view; return }
        if (depth > 0) for (v in view.subviews) (v as? UIView)?.let { layersIn(it, depth - 1, out) }
    }

    /** In the middle and near each corner, a touch stays with it. */
    private fun takesEveryTouch(layer: UIView): Boolean {
        val (w, h) = layer.bounds.useContents { size.width to size.height }
        if (layer.hidden || w <= 0 || h <= 0) return false
        return SPOTS.all { (x, y) -> layer.hitTest(CGPointMake(w * x, h * y), withEvent = null) != null }
    }

    /** Compose's view for a dialog, menu or sheet on iOS (1.8 to 1.10), by its class: Kotlin puts a number after the name. */
    private const val LAYER = "UIKitComposeSceneLayerView"
    private val SPOTS = listOf(0.5 to 0.5, 0.02 to 0.02, 0.98 to 0.02, 0.02 to 0.98, 0.98 to 0.98)
}
