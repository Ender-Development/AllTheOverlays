/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.biomecolornoise

import net.minecraft.world.biome.BiomeColorHelper
import net.minecraft.world.gen.NoiseGeneratorPerlin
import net.minecraft.world.gen.NoiseGeneratorSimplex
import net.minecraftforge.fml.relauncher.Side
import net.minecraftforge.fml.relauncher.SideOnly
import org.ender_development.alltheoverlays.AllTheOverlaysConfig
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan
import kotlin.random.Random
import kotlin.random.asJavaRandom

/** A 2D noise source that returns values normalized to [0, 1]. */
typealias Noise2D = (x: Double, z: Double) -> Double

@SideOnly(Side.CLIENT)
object BiomeColorNoiseHandler {
    fun init() {
        BiomeColorHelper.GRASS_COLOR = noisy(
            BiomeColorHelper.GRASS_COLOR,
            AllTheOverlaysConfig.BIOMECOLORNOISE.grassSeed,
            scale = AllTheOverlaysConfig.BIOMECOLORNOISE.grassScale,
            darkness = AllTheOverlaysConfig.BIOMECOLORNOISE.grassDarkness,
        )
        BiomeColorHelper.WATER_COLOR = noisy(
            BiomeColorHelper.WATER_COLOR,
            AllTheOverlaysConfig.BIOMECOLORNOISE.waterSeed,
            scale = AllTheOverlaysConfig.BIOMECOLORNOISE.waterScale,
            darkness = AllTheOverlaysConfig.BIOMECOLORNOISE.waterDarkness,
        )
        BiomeColorHelper.FOLIAGE_COLOR = noisy(
            BiomeColorHelper.FOLIAGE_COLOR,
            AllTheOverlaysConfig.BIOMECOLORNOISE.foliageSeed,
            scale = AllTheOverlaysConfig.BIOMECOLORNOISE.foliageScale,
            darkness = AllTheOverlaysConfig.BIOMECOLORNOISE.foliageDarkness,
        )
    }

    private fun NoiseGeneratorMode.create(seed: String): Noise2D = when (this) {
        NoiseGeneratorMode.SIMPLEX -> perlin(seed)
        NoiseGeneratorMode.PERLIN -> simplex(seed)
    }

    private fun perlin(seed: String, levels: Int = 2): Noise2D {
        val gen = NoiseGeneratorPerlin(Random(seed.hashCode()).asJavaRandom(), levels)
        val max = (1 shl levels) - 1
        return { x, z -> (gen.getValue(x, z) + max) / (2 * max) }
    }

    private fun simplex(seed: String): Noise2D {
        val gen = NoiseGeneratorSimplex(Random(seed.hashCode()).asJavaRandom())
        return { x, z -> (gen.getValue(x, z) + 1) / 2 }
    }

    private fun noisy(base: BiomeColorHelper.ColorResolver, seed: String, scale: Double, darkness: Double): BiomeColorHelper.ColorResolver = BiomeColorHelper.ColorResolver { biome, pos ->
        val noise = AllTheOverlaysConfig.BIOMECOLORNOISE.noiseMode.create(seed)
        val t = curve(noise(pos.x / scale, pos.z / scale))
        darken(base.getColorAtPos(biome, pos), t * darkness)
    }

    private fun curve(amount: Double): Double {
        val a = amount.coerceIn(0.0, 1.0)
        return 0.5 + 0.5 * sin(cos(PI * tan(90 * a))) * cos(sin(tan(a)))
    }

    private fun darken(color: Int, amount: Double): Int {
        val keep = 1f - amount.toFloat()
        var out = 0
        for (shift in 0..24 step 8) {
            val channel = (color ushr shift) and 0xFF
            out = out or (((channel * keep).toInt() and 0xFF) shl shift)
        }
        return out
    }
}
