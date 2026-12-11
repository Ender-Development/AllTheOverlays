package org.ender_development.alltheoverlays.features.biomecolornoise

import net.minecraftforge.fml.common.Mod
import net.minecraftforge.fml.common.event.FMLInitializationEvent
import net.minecraftforge.fml.relauncher.Side
import net.minecraftforge.fml.relauncher.SideOnly
import org.ender_development.alltheoverlays.Reference

@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
object BiomeColorNoiseHandler {
    private val NOISE_GRASS = ""

    @Mod.EventHandler
    fun init(event: FMLInitializationEvent) {

    }
}
