/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.itemsearch

import mezz.jei.api.IIngredientFilter
import mezz.jei.api.IIngredientListOverlay
import mezz.jei.api.IJeiRuntime
import mezz.jei.api.IModPlugin
import mezz.jei.api.ISubtypeRegistry
import mezz.jei.api.JEIPlugin
import mezz.jei.gui.overlay.IngredientListOverlay
import net.minecraft.client.gui.GuiTextField
import net.minecraft.item.ItemStack
import org.ender_development.alltheoverlays.AllTheOverlays

@JEIPlugin
class JeiModule : IModPlugin {
    companion object {
        lateinit var overlay: IIngredientListOverlay
        lateinit var filter: IIngredientFilter

        var textField: GuiTextField? = null

        private var subtypes: ISubtypeRegistry? = null
        private var overlayInternal: IngredientListOverlay? = null

        fun updateModule() {
            if (overlay !is IngredientListOverlay) {
                overlayInternal = null
                textField = null
                return
            }
            overlayInternal = overlay as IngredientListOverlay
            try {
                val searchField = IngredientListOverlay::class.java.getDeclaredField("searchField")
                searchField.isAccessible = true
                textField = searchField.get(overlayInternal) as GuiTextField
            } catch (e: NoSuchFieldError) {
                AllTheOverlays.logger.severe { "Something went wrong. Tried to load JEI Search Text Field object. ${e.message}" }
            } catch (e: IllegalAccessException) {
                AllTheOverlays.logger.severe { "Something went wrong. Tried to load JEI Search Text Field object. ${e.message}" }
            }
        }

        fun hasFocus(): Boolean = overlayInternal != null && overlayInternal!!.hasKeyboardFocus()

        fun areItemsEqualInterpreter(stack1: ItemStack, stack2: ItemStack): Boolean {
            val sub1 = subtypes?.getSubtypeInfo(stack1) ?: return ItemUtils.matchNbt(stack1, stack2)
            val sub2 = subtypes?.getSubtypeInfo(stack2) ?: return ItemUtils.matchNbt(stack1, stack2)
            return sub1 == sub2
        }
    }

    override fun onRuntimeAvailable(jeiRuntime: IJeiRuntime) {
        overlay = jeiRuntime.ingredientListOverlay
        filter = jeiRuntime.ingredientFilter
        updateModule()
    }

    @Deprecated("I just wanna capture the registry. :)")
    override fun registerItemSubtypes(subtypeRegistry: ISubtypeRegistry) {
        subtypes = subtypeRegistry
    }
}
