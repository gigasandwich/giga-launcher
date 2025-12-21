package mg.giga.launcher.settings

import kotlinx.serialization.Serializable

@Serializable
data class ColorChoice(val panel: Int, val case: Int, val accent: Int, val text: Int)

enum class ColorTheme(val label: String, val colors: ColorChoice) {
    DrownedArchive("Drowned archive", colorChoiceOf(0x17594F, 0xA5834A, 0xC4281F, 0xEFE6CF)),
    ColdWard("Cold ward", colorChoiceOf(0x3A4347, 0xC9C3AD, 0x1F8F8A, 0xF1EFE6)),
    RustChapel("Rust chapel", colorChoiceOf(0x5C1A1C, 0x59534D, 0xB8862F, 0xF0DDB0)),
    MidnightSteel("Midnight steel", colorChoiceOf(0x1A1F86, 0x86838F, 0xC9201C, 0xE9E9E4)),
}

private const val OPAQUE = 0xFF shl 24

private fun colorChoiceOf(panel: Int, case: Int, accent: Int, text: Int) =
    ColorChoice(OPAQUE or panel, OPAQUE or case, OPAQUE or accent, OPAQUE or text)
