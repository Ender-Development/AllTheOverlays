/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.utils.enums

enum class SortingMode {
    DEFAULT,
    AZ,
    ZA,
    ;

    fun cycle(): SortingMode = when (this) {
        DEFAULT -> AZ
        AZ -> ZA
        else -> DEFAULT
    }

    fun id(): String = name.lowercase()

    override fun toString(): String = when (this) {
        AZ -> "A->Z"
        ZA -> "Z->A"
        else -> "Default"
    }
}
