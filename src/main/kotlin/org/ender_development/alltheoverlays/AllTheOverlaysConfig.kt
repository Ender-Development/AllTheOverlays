/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays

import net.minecraftforge.common.config.Config
import net.minecraftforge.common.config.ConfigManager
import net.minecraftforge.fml.client.event.ConfigChangedEvent
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent
import org.ender_development.alltheoverlays.features.biomecolornoise.BiomeColorNoiseConfig
import org.ender_development.alltheoverlays.features.chunkbounds.ChunkBoundsConfig
import org.ender_development.alltheoverlays.features.controlling.ControlsConfig
import org.ender_development.alltheoverlays.features.durabilitytooltip.DurabilityTooltipConfig
import org.ender_development.alltheoverlays.features.expandtooltips.ExpandTooltipsConfig
import org.ender_development.alltheoverlays.features.f3.F3Config
import org.ender_development.alltheoverlays.features.itemsearch.ItemSearchConfig
import org.ender_development.alltheoverlays.features.lightoverlay.LightOverlayConfig
import org.ender_development.alltheoverlays.features.modnametooltip.ModNameConfig
import org.ender_development.alltheoverlays.features.monitor.MonitorConfig
import org.ender_development.alltheoverlays.features.timeofday.TimeOfDayConfig

@Config(modid = Reference.MOD_ID, name = Reference.MOD_ID, category = "")
@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
object AllTheOverlaysConfig {
    @JvmStatic
    @SubscribeEvent
    fun onConfigChangedEvent(event: ConfigChangedEvent.OnConfigChangedEvent) {
        if (event.modID == Reference.MOD_ID) {
            ConfigManager.sync(Reference.MOD_ID, Config.Type.INSTANCE)
        }
    }

    @JvmField
    @Config.LangKey("config.alltheoverlays.monitor")
    @Config.Comment("Show CPU, RAM, VRAM usage as well as world ms per tick, ping, etc.")
    val MONITOR = MonitorConfig()

    @JvmField
    @Config.LangKey("config.alltheoverlays.light")
    @Config.Comment("Toggleable light overlay to identify spawnable spaces")
    val LIGHTLEVEL = LightOverlayConfig()

    @JvmField
    @Config.LangKey("config.alltheoverlays.chunk")
    @Config.Comment("Toggleable chunk overlay with additional modes")
    val CHUNKBOUNDS = ChunkBoundsConfig()

    @JvmField
    @Config.LangKey("config.alltheoverlays.item")
    @Config.Comment("Use JEI / HEI textbox to search in containers")
    val ITEMSEARCH = ItemSearchConfig()

    @JvmField
    @Config.LangKey("config.alltheoverlays.timeofday")
    @Config.Comment("World time and day counter")
    val TIMEOFDAY = TimeOfDayConfig()

    @JvmField
    @Config.LangKey("config.alltheoverlays.modnametooltip")
    @Config.Comment("Add the mod name to the tooltip")
    val MODNAMETOOLTIP = ModNameConfig()

    @JvmField
    @Config.LangKey("config.alltheoverlays.controls")
    @Config.Comment("Improved Keybind GUI and various Menu tweaks")
    val CONTROLS = ControlsConfig()

    @JvmField
    @Config.LangKey("config.alltheoverlays.f3menu")
    @Config.Comment("Hide and format the F3 debug-screen")
    val F3MENU = F3Config()

    @JvmField
    @Config.LangKey("config.alltheoverlays.biomecolornoise")
    @Config.Comment("Add some color diversity to biome colors")
    val BIOMECOLORNOISE = BiomeColorNoiseConfig()

    @JvmField
    @Config.LangKey("config.alltheoverlays.expandtooltips")
    @Config.Comment("Add additional information to the tooltip of items")
    val EXPANDTOOLTIPS = ExpandTooltipsConfig()

    @JvmField
    @Config.LangKey("config.alltheoverlays.durabilitytooltip")
    @Config.Comment("Add a pretty durability tooltip to damageable items")
    val DURABILTYTOOLTIP = DurabilityTooltipConfig()
}
