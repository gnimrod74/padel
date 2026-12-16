package se.consid.paddla

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class StringResourcesTest {

    @Test
    fun `strings - should have the same keys in all languages - when comparing default and Swedish`() {
        val default = stringKeys("src/main/res/values/strings.xml")
        val swedish = stringKeys("src/main/res/values-sv/strings.xml")

        assertFalse("Default strings must not be empty", default.isEmpty())
        assertEquals(default, swedish)
    }

    private fun stringKeys(path: String): Set<String> {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File(path))
        return listOf("string", "plurals").flatMap { tag ->
            val nodes = document.getElementsByTagName(tag)
            (0 until nodes.length).map { "$tag:" + nodes.item(it).attributes.getNamedItem("name").nodeValue }
        }.toSet()
    }
}
