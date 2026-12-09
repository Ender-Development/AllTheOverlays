/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.controlling

import net.minecraft.client.gui.FontRenderer
import net.minecraft.client.gui.Gui
import org.ender_development.alltheoverlays.utils.extensions.translate
import org.lwjgl.input.Keyboard
import org.lwjgl.input.Keyboard.KEY_0
import org.lwjgl.input.Keyboard.KEY_1
import org.lwjgl.input.Keyboard.KEY_2
import org.lwjgl.input.Keyboard.KEY_3
import org.lwjgl.input.Keyboard.KEY_4
import org.lwjgl.input.Keyboard.KEY_5
import org.lwjgl.input.Keyboard.KEY_6
import org.lwjgl.input.Keyboard.KEY_7
import org.lwjgl.input.Keyboard.KEY_8
import org.lwjgl.input.Keyboard.KEY_9
import org.lwjgl.input.Keyboard.KEY_A
import org.lwjgl.input.Keyboard.KEY_APOSTROPHE
import org.lwjgl.input.Keyboard.KEY_B
import org.lwjgl.input.Keyboard.KEY_BACK
import org.lwjgl.input.Keyboard.KEY_BACKSLASH
import org.lwjgl.input.Keyboard.KEY_C
import org.lwjgl.input.Keyboard.KEY_CAPITAL
import org.lwjgl.input.Keyboard.KEY_COMMA
import org.lwjgl.input.Keyboard.KEY_D
import org.lwjgl.input.Keyboard.KEY_DOWN
import org.lwjgl.input.Keyboard.KEY_E
import org.lwjgl.input.Keyboard.KEY_EQUALS
import org.lwjgl.input.Keyboard.KEY_ESCAPE
import org.lwjgl.input.Keyboard.KEY_F
import org.lwjgl.input.Keyboard.KEY_F1
import org.lwjgl.input.Keyboard.KEY_F10
import org.lwjgl.input.Keyboard.KEY_F11
import org.lwjgl.input.Keyboard.KEY_F12
import org.lwjgl.input.Keyboard.KEY_F2
import org.lwjgl.input.Keyboard.KEY_F3
import org.lwjgl.input.Keyboard.KEY_F4
import org.lwjgl.input.Keyboard.KEY_F5
import org.lwjgl.input.Keyboard.KEY_F6
import org.lwjgl.input.Keyboard.KEY_F7
import org.lwjgl.input.Keyboard.KEY_F8
import org.lwjgl.input.Keyboard.KEY_F9
import org.lwjgl.input.Keyboard.KEY_G
import org.lwjgl.input.Keyboard.KEY_GRAVE
import org.lwjgl.input.Keyboard.KEY_H
import org.lwjgl.input.Keyboard.KEY_I
import org.lwjgl.input.Keyboard.KEY_J
import org.lwjgl.input.Keyboard.KEY_K
import org.lwjgl.input.Keyboard.KEY_L
import org.lwjgl.input.Keyboard.KEY_LBRACKET
import org.lwjgl.input.Keyboard.KEY_LCONTROL
import org.lwjgl.input.Keyboard.KEY_LEFT
import org.lwjgl.input.Keyboard.KEY_LMENU
import org.lwjgl.input.Keyboard.KEY_LSHIFT
import org.lwjgl.input.Keyboard.KEY_M
import org.lwjgl.input.Keyboard.KEY_MINUS
import org.lwjgl.input.Keyboard.KEY_N
import org.lwjgl.input.Keyboard.KEY_O
import org.lwjgl.input.Keyboard.KEY_P
import org.lwjgl.input.Keyboard.KEY_PERIOD
import org.lwjgl.input.Keyboard.KEY_Q
import org.lwjgl.input.Keyboard.KEY_R
import org.lwjgl.input.Keyboard.KEY_RBRACKET
import org.lwjgl.input.Keyboard.KEY_RCONTROL
import org.lwjgl.input.Keyboard.KEY_RETURN
import org.lwjgl.input.Keyboard.KEY_RIGHT
import org.lwjgl.input.Keyboard.KEY_RMENU
import org.lwjgl.input.Keyboard.KEY_RSHIFT
import org.lwjgl.input.Keyboard.KEY_S
import org.lwjgl.input.Keyboard.KEY_SEMICOLON
import org.lwjgl.input.Keyboard.KEY_SLASH
import org.lwjgl.input.Keyboard.KEY_SPACE
import org.lwjgl.input.Keyboard.KEY_T
import org.lwjgl.input.Keyboard.KEY_TAB
import org.lwjgl.input.Keyboard.KEY_U
import org.lwjgl.input.Keyboard.KEY_UP
import org.lwjgl.input.Keyboard.KEY_V
import org.lwjgl.input.Keyboard.KEY_W
import org.lwjgl.input.Keyboard.KEY_X
import org.lwjgl.input.Keyboard.KEY_Y
import org.lwjgl.input.Keyboard.KEY_Z
import java.awt.Color

class ControlsKeyboard(private val fontRenderer: FontRenderer, private val excludedKeyCodes: Set<Int>) {
    private class Key(val code: Int?, val width: Float = 1f)
    private class Row(val keys: List<Key>, val marginTop: Float = 0f) {
        val width = keys.sumOf { it.width.toDouble() }.toFloat()
    }

    fun draw(left: Int, top: Int, right: Int, bottom: Int, boundCodes: Set<Int>) {
        Gui.drawRect(left, top, right, bottom, Color.BLACK.rgb)

        val availableWidth = right - left - PADDING * 2
        val availableHeight = bottom - top - PADDING * 2
        val unit = minOf(availableWidth / LAYOUT_WIDTH, availableHeight / LAYOUT_HEIGHT)

        val originX = left + (right - left - LAYOUT_WIDTH * unit) / 2f
        var y = top + (bottom - top - LAYOUT_HEIGHT * unit) / 2f

        for (row in LAYOUT) {
            y += row.marginTop * unit
            var x = originX
            for (key in row.keys) {
                val w = key.width * unit
                key.code?.let { drawKey(it, x, y, w, unit, boundCodes) }
                x += w
            }
            y += unit
        }
    }

    private fun drawKey(code: Int, x: Float, y: Float, w: Float, h: Float, boundCodes: Set<Int>) {
        val l = x.toInt() + 1
        val t = y.toInt() + 1
        val r = (x + w).toInt() - 1
        val b = (y + h).toInt() - 1

        val unavailable = code in excludedKeyCodes || (code >= 0 && Keyboard.getKeyName(code).isNullOrEmpty())
        Gui.drawRect(
            l,
            t,
            r,
            b,
            when {
                unavailable -> UNAVAILABLE_COLOR
                code in boundCodes -> BOUND_COLOR
                else -> FREE_COLOR
            },
        )

        val label = if (code >= 0) Keyboard.getKeyName(code).orEmpty() else "gui.alltheoverlays.controls.button".translate(code + 101)
        val text = fontRenderer.trimStringToWidth(label, r - l - 2)
        fontRenderer.drawString(
            text,
            l + (r - l - fontRenderer.getStringWidth(text)) / 2,
            t + (b - t - fontRenderer.FONT_HEIGHT) / 2 + 1,
            Color.WHITE.rgb,
        )
    }

    private companion object {
        const val PADDING = 6

        const val FREE_COLOR = 0xCC2E9E3E.toInt()
        const val BOUND_COLOR = 0xCCB03030.toInt()
        const val UNAVAILABLE_COLOR = 0xCC444444.toInt()

        fun k(code: Int, w: Float = 1f) = Key(code, w)
        fun ks(vararg codes: Int) = codes.map { k(it) }
        fun gap(w: Float = 0.5f) = Key(null, w)

        val LAYOUT: List<Row> = listOf(
            Row(
                listOf(k(KEY_ESCAPE), gap(1f)) + ks(KEY_F1, KEY_F2, KEY_F3, KEY_F4) + gap() +
                    ks(KEY_F5, KEY_F6, KEY_F7, KEY_F8) + gap() + ks(KEY_F9, KEY_F10, KEY_F11, KEY_F12),
            ),
            Row(
                ks(KEY_GRAVE, KEY_1, KEY_2, KEY_3, KEY_4, KEY_5, KEY_6, KEY_7, KEY_8, KEY_9, KEY_0, KEY_MINUS, KEY_EQUALS) +
                    k(KEY_BACK, 2f),
                marginTop = 0.5f,
            ),
            Row(
                listOf(k(KEY_TAB, 1.5f)) +
                    ks(KEY_Q, KEY_W, KEY_E, KEY_R, KEY_T, KEY_Y, KEY_U, KEY_I, KEY_O, KEY_P, KEY_LBRACKET, KEY_RBRACKET) +
                    k(KEY_BACKSLASH, 1.5f),
            ),
            Row(
                listOf(k(KEY_CAPITAL, 1.75f)) +
                    ks(KEY_A, KEY_S, KEY_D, KEY_F, KEY_G, KEY_H, KEY_J, KEY_K, KEY_L, KEY_SEMICOLON, KEY_APOSTROPHE) +
                    k(KEY_RETURN, 2.25f),
            ),
            Row(
                listOf(k(KEY_LSHIFT, 2.25f)) +
                    ks(KEY_Z, KEY_X, KEY_C, KEY_V, KEY_B, KEY_N, KEY_M, KEY_COMMA, KEY_PERIOD, KEY_SLASH) +
                    k(KEY_RSHIFT, 2.75f) + gap(1.5f) + k(KEY_UP),
            ),
            Row(
                listOf(
                    k(KEY_LCONTROL, 1.5f),
                    k(KEY_LMENU, 1.5f),
                    k(KEY_SPACE, 9f),
                    k(KEY_RMENU, 1.5f),
                    k(KEY_RCONTROL, 1.5f),
                    gap(),
                ) + ks(KEY_LEFT, KEY_DOWN, KEY_RIGHT),
            ),
            Row(listOf(gap(4.75f), k(-100, 3f), k(-99, 3f), k(-98, 3f)), marginTop = 0.5f),
        )

        val LAYOUT_WIDTH = LAYOUT.maxOf { it.width }
        val LAYOUT_HEIGHT = LAYOUT.sumOf { (1f + it.marginTop).toDouble() }.toFloat()
    }
}
