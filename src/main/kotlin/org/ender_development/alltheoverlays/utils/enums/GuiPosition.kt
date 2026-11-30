package org.ender_development.alltheoverlays.utils.enums

import net.minecraft.client.gui.Gui

enum class GuiPosition(
    private val horizontal: Float,
    private val vertical: Float
) {
    TOP_LEFT(0f, 0f),
    TOP_CENTER(0.5f, 0f),
    TOP_RIGHT(1f, 0f),
    MIDDLE_LEFT(0f, 0.5f),
    MIDDLE_CENTER(0.5f, 0.5f),
    MIDDLE_RIGHT(1f, 0.5f),
    BOTTOM_LEFT(0f, 1f),
    BOTTOM_CENTER(0.5f, 1f),
    BOTTOM_RIGHT(1f, 1f);

    /**
     * Translates an offset (x, y) relative to this anchor into absolute
     * top-left screen coordinates for drawing a box.
     *
     * Offsets act as padding from the anchored edge:
     *  - left/top: positive moves right/down
     *  - right/bottom: positive moves left/up (away from the edge)
     *  - center: positive moves right/down from the centered position
     */
    fun translate(
        x: Int,
        y: Int,
        boxWidth: Int,
        boxHeight: Int,
        screenWidth: Int,
        screenHeight: Int
    ): Pair<Int, Int> {
        val drawX = when (horizontal) {
            0f -> x
            1f -> screenWidth - boxWidth - x
            else -> (screenWidth - boxWidth) / 2 + x
        }
        val drawY = when (vertical) {
            0f -> y
            1f -> screenHeight - boxHeight - y
            else -> (screenHeight - boxHeight) / 2 + y
        }
        return drawX to drawY
    }

    /**
     * Translates the position and draws a box with a border (and optional fill).
     * Returns the top-left point of the box so content can be drawn inside it.
     */
    fun drawBox(
        x: Int, y: Int,
        width: Int, height: Int,
        screenWidth: Int, screenHeight: Int,
        borderColor: Int,
        backgroundColor: Int? = null,
        thickness: Int = 1
    ): Pair<Int, Int> {
        val p = translate(x, y, width, height, screenWidth, screenHeight)
        val right = p.first + width
        val bottom = p.second + height

        backgroundColor?.let { Gui.drawRect(p.first, p.second, right, bottom, it) }

        Gui.drawRect(p.first, p.second, right, p.second + thickness, borderColor)
        Gui.drawRect(p.first, bottom - thickness, right, bottom, borderColor)
        Gui.drawRect(p.first, p.second, p.first + thickness, bottom, borderColor)
        Gui.drawRect(right - thickness, p.second, right, bottom, borderColor)

        return p
    }
}
