/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.biomecolornoise

import net.minecraft.world.gen.NoiseGeneratorPerlin
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.fml.common.event.FMLInitializationEvent
import net.minecraftforge.fml.relauncher.Side
import net.minecraftforge.fml.relauncher.SideOnly
import org.ender_development.alltheoverlays.Reference
import kotlin.random.Random
import kotlin.random.asJavaRandom

@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
object BiomeColorNoiseHandler {
    private val RANDOM = Random(Reference.MOD_ID.hashCode())

    private val SIMPLEX_NOISE_GRASS = OpenSimplexNoise(RANDOM.nextLong())
    private val SIMPLEX_NOISE_WATER = OpenSimplexNoise(RANDOM.nextLong())
    private val SIMPLEX_NOISE_FOLIAGE = OpenSimplexNoise(RANDOM.nextLong())

    private val PERLIN_NOISE_GRASS = NoiseGeneratorPerlin(Random(SIMPLEX_NOISE_GRASS.hashCode()).asJavaRandom(), 2)
    private val PERLIN_NOISE_WATER = NoiseGeneratorPerlin(Random(SIMPLEX_NOISE_WATER.hashCode()).asJavaRandom(), 2)
    private val PERLIN_NOISE_FOLIAGE = NoiseGeneratorPerlin(Random(SIMPLEX_NOISE_FOLIAGE.hashCode()).asJavaRandom(), 2)

    @Mod.EventHandler
    fun init(event: FMLInitializationEvent) {
    }
}
