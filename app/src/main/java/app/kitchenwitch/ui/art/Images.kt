package app.kitchenwitch.ui.art

import android.content.res.Resources
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import app.kitchenwitch.R
import kotlin.math.roundToInt

/**
 * The painted pictures (res/drawable-nodpi/art_*, generated from tools/art). What moves or depends on data – the moon,
 * the weather, flames, a jar's contents, a dish's colours – is still drawn in code on top of them.
 */
object Images {
    private lateinit var res: Resources
    fun init(r: Resources) { res = r }
    private fun load(id: Int) = ImageBitmap.imageResource(res, id)

    val forest by lazy { load(R.drawable.art_forest) }
    val window by lazy { load(R.drawable.art_window) }
    val windowMask by lazy { load(R.drawable.art_window_mask) }
    val jar by lazy { load(R.drawable.art_jar) }
    val candle by lazy { load(R.drawable.art_candle) }
    val cauldron by lazy { load(R.drawable.art_cauldron) }
    val plate by lazy { load(R.drawable.art_plate) }

    private val tabIds = listOf(R.drawable.ic_tab_kitchen, R.drawable.ic_tab_moon, R.drawable.ic_tab_book, R.drawable.ic_tab_shelf, R.drawable.ic_tab_wheel, R.drawable.ic_tab_settings)
    private val tabs = HashMap<Int, ImageBitmap>()
    /** The dock's icons in tab order, then the settings gear (5). */
    fun tab(i: Int): ImageBitmap = synchronized(tabs) { tabs.getOrPut(i) { load(tabIds[i]) } }

    private val markIds = mapOf(
        "storm" to R.drawable.mark_storm, "full_bread" to R.drawable.mark_full_bread, "midnight" to R.drawable.mark_midnight, "dawn" to R.drawable.mark_dawn,
        "first_snow" to R.drawable.mark_first_snow, "rain" to R.drawable.mark_rain, "fog" to R.drawable.mark_fog, "kept" to R.drawable.mark_kept,
        "three_moons" to R.drawable.mark_three_moons, "far_jar" to R.drawable.mark_far_jar, "shelf_grows" to R.drawable.mark_shelf_grows,
        "second_chance" to R.drawable.mark_second_chance, "ten" to R.drawable.mark_ten, "fifty" to R.drawable.mark_fifty, "wheel" to R.drawable.mark_wheel,
        "four_feasts" to R.drawable.mark_four_feasts, "solstice" to R.drawable.mark_solstice, "sabbat" to R.drawable.mark_sabbat, "feast" to R.drawable.mark_feast,
        "clean_slate" to R.drawable.mark_clean_slate, "nothing_lost" to R.drawable.mark_nothing_lost, "for_someone" to R.drawable.mark_for_someone,
    )
    private val marks = HashMap<String, ImageBitmap>()
    fun mark(id: String): ImageBitmap? = markIds[id]?.let { r -> synchronized(marks) { marks.getOrPut(id) { load(r) } } }
}

/** Draws [img] into the rectangle at [at] of [size]; [tint] recolours a white line icon, [shade] lays a colour over the picture's own shape. */
fun DrawScope.picture(img: ImageBitmap, at: Offset = Offset.Zero, size: Size = this.size, tint: Color? = null, shade: Color? = null, alpha: Float = 1f, blend: BlendMode = BlendMode.SrcOver) =
    drawImage(img, IntOffset.Zero, IntSize(img.width, img.height), IntOffset(at.x.roundToInt(), at.y.roundToInt()), IntSize(size.width.roundToInt(), size.height.roundToInt()),
        alpha, colorFilter = tint?.let { ColorFilter.tint(it, BlendMode.SrcIn) } ?: shade?.let { ColorFilter.tint(it, BlendMode.SrcAtop) }, blendMode = blend, filterQuality = FilterQuality.High)
