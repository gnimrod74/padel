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

    @Test
    fun `strings - should take the same arguments in all languages - when comparing default and Swedish`() {
        assertEquals(
            placeholders("src/main/res/values/strings.xml"),
            placeholders("src/main/res/values-sv/strings.xml")
        )
    }

    /** The format arguments of every string and plural item, such as `%1$d`. */
    private fun placeholders(path: String): Map<String, List<String>> {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File(path))
        return listOf("string", "item").flatMap { tag ->
            val nodes = document.getElementsByTagName(tag)
            (0 until nodes.length).map { index ->
                val node = nodes.item(index)
                val owner = if (tag == "item") node.parentNode else node
                val quantity = node.attributes.getNamedItem("quantity")?.nodeValue.orEmpty()
                val name = owner.attributes.getNamedItem("name").nodeValue + quantity
                name to Regex("%\\d+\\$[ds]").findAll(node.textContent).map { it.value }.sorted().toList()
            }
        }.toMap()
    }

    private fun stringKeys(path: String): Set<String> {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File(path))
        return listOf("string", "plurals").flatMap { tag ->
            val nodes = document.getElementsByTagName(tag)
            (0 until nodes.length).map { "$tag:" + nodes.item(it).attributes.getNamedItem("name").nodeValue }
        }.toSet()
    }
}
