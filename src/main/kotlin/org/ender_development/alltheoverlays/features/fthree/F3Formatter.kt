/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.fthree

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap
import it.unimi.dsi.fastutil.objects.ObjectArrayList

class F3Formatter(private val drop: (String) -> Boolean, private val format: (String) -> String) {
    private var cur = Object2ObjectOpenHashMap<String, String>(512)
    private var prev = Object2ObjectOpenHashMap<String, String>(512)

    private val out = ObjectArrayList<String>(512)
    private val lastInput = ObjectArrayList<String>(512)
    private var valid = false

    fun invalidate() {
        cur.clear()
        prev.clear()
        valid = false
    }

    inline fun render(lines: List<String>, draw: (IndexedValue<String>) -> Unit) = resolve(lines).let { it.indices.forEach { i -> draw(IndexedValue(i, it[i])) } }

    fun resolve(lines: List<String>): List<String> {
        if (valid && sameAsLast(lines)) return out

        val t = prev
        prev = cur
        cur = t
        cur.clear()
        out.clear()

        lines.indices.forEach { i ->
            val s = lines[i]
            var f = cur[s]
            if (f == null) {
                f = prev[s] ?: (if (drop(s)) DROPPED else format(s))
                cur[s] = f
            }
            if (f != DROPPED) out.add(f)
        }

        lastInput.clear()
        lastInput.addAll(lines)
        valid = true
        return out
    }

    private fun sameAsLast(lines: List<String>): Boolean = lines.size == lastInput.size && lines.withIndex().none { (i, element) -> element != lastInput[i] }

    private companion object {
        const val DROPPED = "dropped"
    }
}
