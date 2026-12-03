package org.ender_development.alltheoverlays.chunkbounds

import net.minecraft.client.settings.KeyBinding
import net.minecraftforge.client.settings.KeyConflictContext
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.fml.client.registry.ClientRegistry
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent
import net.minecraftforge.fml.common.gameevent.InputEvent
import net.minecraftforge.fml.relauncher.Side
import net.minecraftforge.fml.relauncher.SideOnly
import org.ender_development.alltheoverlays.Reference
import org.lwjgl.input.Keyboard

class ChunkInputHandler {
    companion object {
        lateinit var toggleOverlay: KeyBinding

        fun init() {
            toggleOverlay = KeyBinding("key.${Reference.MOD_ID}.toggle_chunk_overlay", KeyConflictContext.IN_GAME, Keyboard.KEY_F9, "key.categories.misc")
            ClientRegistry.registerKeyBinding(toggleOverlay)
            MinecraftForge.EVENT_BUS.register(ChunkInputHandler())
        }
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent(receiveCanceled = true)
    fun onKeyInput(event: InputEvent.KeyInputEvent) {
        if (toggleOverlay.isPressed) ChunkBoundsHandler.toggleMode()
    }
}
