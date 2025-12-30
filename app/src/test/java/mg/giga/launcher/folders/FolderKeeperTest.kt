package mg.giga.launcher.folders

import mg.giga.launcher.apps.AppId
import mg.giga.launcher.inventory.Inventory
import mg.giga.launcher.items.ItemPicture
import mg.giga.launcher.items.findItem
import mg.giga.launcher.state.LauncherFixture
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FolderKeeperTest {
    private val launcher = LauncherFixture()
    private var folderCount = 0
    private val folderKeeper = FolderKeeper(launcher.settings, launcher.inventory) { "${++folderCount}" }
    private val firstFolder = AppId("custom:1")
    private val carriedItems get() = checkNotNull(launcher.savedInventory).slots.filterNotNull()
    private val folders get() = launcher.itemCatalog.items.value.filter { it.isFolder }

    @Before
    fun carryEverything() =
        launcher.inventory.change { Inventory().pickUp(launcher.phone).pickUp(launcher.camera).pickUp(launcher.maps) }

    @Test
    fun `two items become a folder where the second one was`() {
        folderKeeper.putTogether(launcher.phone, launcher.camera)

        assertEquals(listOf(null, firstFolder, launcher.maps), launcher.savedInventory?.slots?.take(3))
        assertEquals("Holds Camera, Phone.", folders.single().description)
        assertEquals(
            ItemPicture.PaperFolder(listOf(ItemPicture.AppIcon(launcher.camera), ItemPicture.AppIcon(launcher.phone))),
            folders.single().picture,
        )
    }

    @Test
    fun `a folder takes more items, in both directions`() {
        folderKeeper.putTogether(launcher.phone, launcher.camera)

        folderKeeper.putTogether(firstFolder, launcher.maps)

        assertEquals(listOf(firstFolder), carriedItems)
        assertEquals(setOf(launcher.phone, launcher.camera, launcher.maps), folders.single().folderItemIds.toSet())
    }

    @Test
    fun `two folders become one`() {
        launcher.inventory.change { it.pickUp(AppId("music")) }
        folderKeeper.putTogether(launcher.phone, launcher.camera)
        folderKeeper.putTogether(launcher.maps, AppId("music"))

        folderKeeper.putTogether(firstFolder, AppId("custom:2"))

        assertEquals(listOf(AppId("custom:2")), carriedItems)
        assertEquals(4, folders.single().folderItemIds.size)
    }

    @Test
    fun `an item can be taken out of a folder`() {
        folderKeeper.putTogether(launcher.phone, launcher.camera)
        folderKeeper.putTogether(launcher.maps, firstFolder)

        folderKeeper.takeOut(firstFolder, launcher.phone)

        assertTrue(launcher.phone in carriedItems)
        assertEquals(listOf(launcher.camera, launcher.maps), folders.single().folderItemIds)
    }

    @Test
    fun `a folder with one item left becomes that item`() {
        folderKeeper.putTogether(launcher.phone, launcher.camera)

        folderKeeper.takeOut(firstFolder, launcher.phone)

        assertEquals(null, launcher.itemCatalog.items.value.findItem(firstFolder))
        assertEquals(setOf(launcher.phone, launcher.camera, launcher.maps), carriedItems.toSet())
    }

    @Test
    fun `an emptied folder gives everything back`() {
        folderKeeper.putTogether(launcher.phone, launcher.camera)

        folderKeeper.unpack(firstFolder)

        assertEquals(setOf(launcher.phone, launcher.camera, launcher.maps), carriedItems.toSet())
        assertEquals(0, folders.size)
    }
}
