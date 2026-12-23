package ai.graine.inapp.kmp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** The page guide's shared types (contract page-guide/1 §10): what a mark is, and the mark you keep. */
class GuideTest {
    private fun target(
        role: GraineGuideRole? = null,
        route: String? = null,
        readable: Boolean = false,
        text: (() -> String?)? = null,
        isOn: (() -> Boolean)? = null,
        options: (() -> List<String>)? = null,
        onTap: (() -> Unit)? = null,
        onText: ((String) -> Unit)? = null,
        onToggle: ((Boolean) -> Unit)? = null,
        onChoose: ((String) -> Unit)? = null,
    ) = GraineGuideTarget(
        name = "Thing", role = role, route = route, readable = readable, bounds = { null }, host = { null },
        text = text, isOn = isOn, options = options, onTap = onTap, onText = onText, onToggle = onToggle, onChoose = onChoose,
    )

    @Test
    fun aMarkWithNoRoleIsWhatItHasInTheNativeSdksOrder() {
        assertEquals(GraineGuideRole.TEXTBOX, target(text = { "" }, onText = {}, onTap = {}).kind, "a text it can set first")
        assertEquals(GraineGuideRole.SWITCH, target(isOn = { true }).kind, "on/off, even one the guide may not change")
        assertEquals(GraineGuideRole.SWITCH, target(onToggle = {}, onTap = {}).kind)
        assertEquals(GraineGuideRole.COMBOBOX, target(options = { listOf("A") }).kind)
        assertEquals(GraineGuideRole.COMBOBOX, target(onChoose = {}, route = "/x").kind)
        assertEquals(GraineGuideRole.LINK, target(route = "/orders", onTap = {}).kind, "a route before a tap")
        assertEquals(GraineGuideRole.BUTTON, target(onTap = {}).kind)
        assertEquals(GraineGuideRole.TEXTBOX, target(text = { "Asha" }).kind, "a text it may not read out: a field")
        assertEquals(GraineGuideRole.REGION, target(text = { "Two items" }, readable = true).kind, "words to read")
        assertEquals(GraineGuideRole.REGION, target().kind)
        assertEquals(GraineGuideRole.TAB, target(role = GraineGuideRole.TAB, onTap = {}).kind, "a role given wins")
    }

    @Test
    fun theRolesAreTheContractsWords() {
        assertEquals(
            listOf("button", "link", "textbox", "switch", "checkbox", "radio", "combobox", "tab", "menuitem", "region"),
            GraineGuideRole.entries.map { it.wire },
        )
        assertEquals(
            setOf(GraineGuideRole.SWITCH, GraineGuideRole.CHECKBOX, GraineGuideRole.RADIO, GraineGuideRole.COMBOBOX),
            GraineGuideRole.entries.filter { it.choosable }.toSet(),
        )
    }

    @Test
    fun aMarkIsRemovedOnceAndSaysNothingAfterwards() {
        var removed = 0
        var changed = 0
        val mark = GraineGuideMark({ removed++ }, { changed++ })
        mark.changed()
        assertEquals(1, changed)
        mark.remove()
        mark.remove()
        mark.changed()
        assertEquals(1, removed, "removed once")
        assertEquals(1, changed, "a removed mark changes nothing")
    }

    @Test
    fun theAppsSwitchIsOnUnlessTheAppSaysOtherwise() {
        assertTrue(GraineConfig(baseUrl = "https://www.graine.ai", publishableKey = "pk_test").pageGuide)
        assertFalse(GraineConfig(baseUrl = "https://www.graine.ai", publishableKey = "pk_test", pageGuide = false).pageGuide)
    }
}
