/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.biomecolornoise

import net.minecraftforge.common.config.Config

class BiomeColorNoiseConfig {
    @JvmField
    @Config.RequiresMcRestart
    @Config.Comment("Should this feature be enabled?")
    var enabled = true

    @JvmField
    @Config.RequiresMcRestart
    @Config.Comment("Which noise generator to use?")
    var noiseMode = NoiseGeneratorMode.PERLIN

    @JvmField
    @Config.RequiresMcRestart
    @Config.Comment("Seed for the grass noise generator")
    var grassSeed = "NOISE_GRASS"

    @JvmField
    @Config.RequiresMcRestart
    @Config.RangeDouble(min = 1.0, max = 64.0)
    @Config.Comment("Scale for the grass noise generator")
    var grassScale = 8.0

    @JvmField
    @Config.RequiresMcRestart
    @Config.RangeDouble(min = 0.0, max = 1.0)
    @Config.Comment("Darkness multiplier for the grass noise generator")
    var grassDarkness = 0.25

    @JvmField
    @Config.RequiresMcRestart
    @Config.Comment("Seed for the water noise generator")
    var waterSeed = "NOISE_WATER"

    @JvmField
    @Config.RequiresMcRestart
    @Config.RangeDouble(min = 1.0, max = 64.0)
    @Config.Comment("Scale for the water noise generator")
    var waterScale = 16.0

    @JvmField
    @Config.RequiresMcRestart
    @Config.RangeDouble(min = 0.0, max = 1.0)
    @Config.Comment("Darkness multiplier for the water noise generator")
    var waterDarkness = 0.3

    @JvmField
    @Config.RequiresMcRestart
    @Config.Comment("Seed for the foliage noise generator")
    var foliageSeed = "NOISE_FOLIAGE"

    @JvmField
    @Config.RequiresMcRestart
    @Config.RangeDouble(min = 1.0, max = 64.0)
    @Config.Comment("Scale for the foliage noise generator")
    var foliageScale = 8.0

    @JvmField
    @Config.RequiresMcRestart
    @Config.RangeDouble(min = 0.0, max = 1.0)
    @Config.Comment("Darkness multiplier for the foliage noise generator")
    var foliageDarkness = 1.0
}
