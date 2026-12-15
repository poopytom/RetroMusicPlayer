package code.name.monkey.retromusic.fragments.player.deck

import android.graphics.Color

/**
 * Sidephone fork: color rules borrowed from LockDeck. Turns the palette color of the album art
 * into a bright accent that reads on a dark screen, plus a deep version for the background wash.
 */
object DeckColors {

    const val FALLBACK_ACCENT = 0xFFFF6E6E.toInt()

    /** Bright, saturated version of the art color; soft grey for black/white/grey art. */
    fun accent(artColor: Int): Int {
        if (artColor == 0) return FALLBACK_ACCENT
        val hsv = FloatArray(3)
        Color.colorToHSV(artColor, hsv)
        if (hsv[1] < 0.18f) return 0xFFD8D8D8.toInt()
        hsv[1] = hsv[1].coerceIn(0.45f, 0.85f)
        hsv[2] = hsv[2].coerceIn(0.80f, 0.98f)
        return Color.HSVToColor(hsv)
    }

    /** Deep, dark version of the accent for the background. */
    fun deep(accent: Int): Int {
        val hsv = FloatArray(3)
        Color.colorToHSV(accent, hsv)
        hsv[1] *= 0.7f
        hsv[2] = 0.22f
        return Color.HSVToColor(hsv)
    }

    /** Top and bottom colors of the wash laid over the blurred art. */
    fun wash(accent: Int): IntArray {
        val deep = deep(accent)
        val top = (deep and 0x00FFFFFF) or 0x66000000
        val darker = Color.rgb(Color.red(deep) / 2, Color.green(deep) / 2, Color.blue(deep) / 2)
        val bottom = (darker and 0x00FFFFFF) or 0xF0000000.toInt()
        return intArrayOf(top, bottom)
    }

    /** Black or white, whichever reads better on the given color. */
    fun onColor(c: Int): Int {
        val lum = (0.299 * Color.red(c) + 0.587 * Color.green(c) + 0.114 * Color.blue(c)) / 255.0
        return if (lum > 0.62) 0xFF1A1A1A.toInt() else Color.WHITE
    }
}
