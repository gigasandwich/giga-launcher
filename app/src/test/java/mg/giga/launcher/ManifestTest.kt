package mg.giga.launcher

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

class ManifestTest {
    private val manifest = DocumentBuilderFactory.newInstance()
        .newDocumentBuilder()
        .parse(File("src/main/AndroidManifest.xml"))
        .documentElement

    @Test
    fun `android can offer the app as a home screen`() {
        val categoriesByIntentFilter = manifest.childElements("intent-filter").map { intentFilter ->
            intentFilter.childElements("category").map { it.getAttribute("android:name") }
        }

        assertTrue(
            categoriesByIntentFilter.any { categories ->
                categories.containsAll(
                    listOf("android.intent.category.HOME", "android.intent.category.DEFAULT"),
                )
            },
        )
    }

    @Test
    fun `pressing home reuses the running screen`() {
        val mainActivity = manifest.childElements("activity").single()

        assertEquals("singleTask", mainActivity.getAttribute("android:launchMode"))
    }

    private fun Element.childElements(tagName: String): List<Element> {
        val matchingNodes = getElementsByTagName(tagName)
        return List(matchingNodes.length) { index -> matchingNodes.item(index) as Element }
    }
}
