package mg.giga.launcher.ui.components

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.createBitmap
import androidx.core.graphics.set
import kotlin.random.Random

private const val TEXTURE_SIDE_LENGTH = 128
private const val SCRATCH_COUNT = 2400
private const val STRONGEST_SCRATCH_ALPHA = 50
private const val WHITE_WITHOUT_ALPHA = 0xFFFFFF

val WornMetalBrush: ShaderBrush by lazy {
    ShaderBrush(ImageShader(createWornMetalTexture(Random(seed = 7)), TileMode.Repeated, TileMode.Repeated))
}

private fun createWornMetalTexture(random: Random): ImageBitmap {
    val texture = createBitmap(TEXTURE_SIDE_LENGTH, TEXTURE_SIDE_LENGTH)
    repeat(SCRATCH_COUNT) {
        val left = random.nextInt(TEXTURE_SIDE_LENGTH)
        val top = random.nextInt(TEXTURE_SIDE_LENGTH)
        val scratchLength = random.nextInt(1, 4)
        val scratchAlpha = random.nextInt(STRONGEST_SCRATCH_ALPHA)
        val scratchColor = if (random.nextBoolean()) WHITE_WITHOUT_ALPHA else 0
        for (column in left until minOf(left + scratchLength, TEXTURE_SIDE_LENGTH)) {
            texture[column, top] = (scratchAlpha shl 24) or scratchColor
        }
    }
    return texture.asImageBitmap()
}
