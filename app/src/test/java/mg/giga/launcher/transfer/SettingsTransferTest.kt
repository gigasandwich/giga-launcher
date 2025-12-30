package mg.giga.launcher.transfer

import android.graphics.Bitmap
import java.io.InputStream
import mg.giga.launcher.apps.AppId
import mg.giga.launcher.inventory.Inventory
import mg.giga.launcher.items.CustomAction
import mg.giga.launcher.items.CustomItem
import mg.giga.launcher.items.Hiding
import mg.giga.launcher.items.ItemChanges
import mg.giga.launcher.items.ItemPicture
import mg.giga.launcher.pictures.OwnImageStore
import mg.giga.launcher.security.ProtectedCode
import mg.giga.launcher.settings.LauncherSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsTransferTest {
    private val images = mutableMapOf("face.png" to byteArrayOf(1, 2, 3), "secret.png" to byteArrayOf(9))
    private val transfer = SettingsTransfer(FakeImageStore(images))
    private val maps = AppId("maps")
    private val secret = AppId("secret-app")
    private val settings = LauncherSettings(
        ownerName = "Giga",
        portraitFileName = "face.png",
        ownImageFileNames = listOf("face.png", "secret.png"),
        itemChanges = mapOf(
            maps to ItemChanges(name = "Old map"),
            secret to ItemChanges(hiding = Hiding.BehindCombination(maps, AppId("phone"))),
        ),
        customItems = listOf(
            CustomItem(AppId("custom:1"), "Wiki", "", ItemPicture.OwnImage("face.png"), CustomAction.OpenLink("example.org")),
            CustomItem(AppId("custom:2"), "Folder", "", null, CustomAction.OpenFolder(listOf(maps, secret))),
        ),
        protectedCode = ProtectedCode(salt = listOf(1), hash = listOf(2)),
    )
    private val inventory = Inventory().pickUp(maps).pickUp(secret)

    @Test
    fun `the file has no trace of hidden apps or the code`() {
        val text = transfer.write(settings, inventory, includesHiddenApps = false)

        assertFalse(text.contains("secret"))
        assertNull(checkNotNull(transfer.read(text)).settings.protectedCode)
    }

    @Test
    fun `the user can choose to put hidden apps in the file`() {
        val sharedSetup = checkNotNull(transfer.read(transfer.write(settings, inventory, includesHiddenApps = true)))

        assertTrue(secret in sharedSetup.settings.itemChanges)
        assertNull(sharedSetup.settings.protectedCode)
    }

    @Test
    fun `importing brings names and images back`() {
        val sharedSetup = checkNotNull(transfer.read(transfer.write(settings, inventory, includesHiddenApps = false)))

        val received = transfer.receive(sharedSetup, LauncherSettings())

        assertEquals("Old map", received.settings.itemChanges[maps]?.name)
        assertEquals(maps, received.inventory.slots.first())
        assertEquals(images["face.png"]?.toList(), images[received.settings.portraitFileName]?.toList())
        assertEquals(listOf("example.org"), sharedSetup.linkAddresses)
    }

    @Test
    fun `importing can't be used to see hidden apps or remove the code`() {
        val sharedSetup = SharedSetup(settings = LauncherSettings(), slots = emptyList(), images = emptyMap())

        val received = transfer.receive(sharedSetup, settings)

        assertEquals(settings.itemChanges[secret], received.settings.itemChanges[secret])
        assertEquals(settings.protectedCode, received.settings.protectedCode)
    }

    @Test
    fun `other files are refused`() {
        assertNull(transfer.read("hello"))
        assertNull(transfer.read("{}"))
    }

    private class FakeImageStore(private val images: MutableMap<String, ByteArray>) : OwnImageStore {
        override fun saveCopy(readImage: () -> InputStream?): String? = null
        override fun load(fileName: String): Bitmap? = null
        override fun readBytes(fileName: String): ByteArray? = images[fileName]
        override fun writeBytes(bytes: ByteArray): String = "new-${images.size}.png".also { images[it] = bytes }
        override fun deleteAll() = images.clear()
    }
}
