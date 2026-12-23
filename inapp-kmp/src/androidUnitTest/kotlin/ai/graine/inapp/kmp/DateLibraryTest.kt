package ai.graine.inapp.kmp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * The app chooses the version of kotlinx-datetime, and that library moves its
 * functions between versions: one this library was built with stops the app
 * where it is called. So the shipped code names its two plain types, which the
 * public API carries, and nothing else of it ([CivilDay]).
 */
class DateLibraryTest {

    @Test
    fun theShippedCodeUsesTheDateLibrarysTwoTypesAndNoneOfItsFunctions() {
        val modules = listOf(File("."), File("../inapp-kmp-compose"))
        val shipped = modules.flatMap { module ->
            listOf("commonMain", "androidMain", "iosMain").flatMap { File(module, "src/$it").walkTopDown().filter { f -> f.extension == "kt" } }
        }
        assertTrue("the shipped sources were read: ${shipped.size} files", shipped.size > 30)
        val uses = shipped.flatMap { file ->
            file.readLines().filterNot { it.trimStart().startsWith("*") || it.trimStart().startsWith("//") }
                .flatMap { Regex("""kotlinx\.datetime\.([A-Za-z.*]+)""").findAll(it) }
                .map { it.groupValues[1] to file.name }
        }
        val others = uses.filterNot { it.first == "LocalDate" || it.first == "TimeZone" }
        assertEquals("a function or type the app's version may not have: reckon it in CivilDay instead", emptyList<Pair<String, String>>(), others)

        // Of a LocalDate: made of three numbers, and its text. Of a TimeZone: the phone's own, and its id.
        val calls = shipped.flatMap { f -> Regex("""\bTimeZone\.([A-Za-z]+)|\bLocalDate\.([A-Za-z]+)""").findAll(f.readText()).map { it.value } }
            .filterNot { it == "TimeZone.getTimeZone" || it == "TimeZone.getDefault" }
        assertEquals(setOf("TimeZone.currentSystemDefault"), calls.toSet())
    }
}
