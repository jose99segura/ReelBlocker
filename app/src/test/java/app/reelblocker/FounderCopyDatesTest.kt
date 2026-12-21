package app.reelblocker

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * The Founder copy must take its dates from [Premium.FOUNDER_CUTOFF_MS]
 * (cutoffDayLabel / lastFounderDayLabel), never hard-code them: the cutoff
 * moved twice and 3.0.1 shipped saying "15 December" for a 15 January cutoff.
 */
class FounderCopyDatesTest {
    private val keys = mapOf(
        "founder_notice_body" to listOf("%3\$s"),
        "reminder_founder_7_body" to listOf("%3\$s", "%4\$s"),
    )

    @Test
    fun founder_copy_uses_date_placeholders_in_every_locale() {
        val res = File("src/main/res")
        val files = res.listFiles { f -> f.name == "values" || f.name.startsWith("values-") }!!
            .map { File(it, "strings.xml") }.filter { it.exists() }
        assertTrue("expected 6 locales, found ${files.size}", files.size >= 6)
        for (file in files) {
            val xml = file.readText()
            for ((key, placeholders) in keys) {
                val line = Regex("<string name=\"$key\">(.*?)</string>").find(xml)?.groupValues?.get(1)
                    ?: error("$key missing in ${file.parentFile.name}")
                placeholders.forEach { assertTrue("$key in ${file.parentFile.name} lacks $it", line.contains(it)) }
                assertFalse("$key in ${file.parentFile.name} hard-codes a day: $line", Regex("\\b1[45]\\b").containsMatchIn(line))
            }
        }
    }
}
