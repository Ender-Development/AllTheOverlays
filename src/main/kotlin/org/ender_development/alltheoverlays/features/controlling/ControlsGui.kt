/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.controlling

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiButton
import net.minecraft.client.gui.GuiControls
import net.minecraft.client.gui.GuiListExtended
import net.minecraft.client.gui.GuiOptionButton
import net.minecraft.client.gui.GuiOptionSlider
import net.minecraft.client.gui.GuiScreen
import net.minecraft.client.gui.GuiTextField
import net.minecraft.client.settings.GameSettings
import net.minecraft.client.settings.KeyBinding
import net.minecraftforge.client.event.GuiScreenEvent
import net.minecraftforge.client.settings.KeyModifier
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.fml.client.config.GuiCheckBox
import net.minecraftforge.fml.relauncher.Side
import net.minecraftforge.fml.relauncher.SideOnly
import org.ender_development.alltheoverlays.utils.enums.SortingMode
import org.ender_development.alltheoverlays.utils.extensions.translate
import org.lwjgl.input.Mouse
import java.awt.Color

@SideOnly(Side.CLIENT)
class ControlsGui(val screen: GuiScreen?, val settings: GameSettings) : GuiControls(screen, settings) {
    private companion object {
        val topOptions = arrayListOf(
            GameSettings.Options.INVERT_MOUSE,
            GameSettings.Options.SENSITIVITY,
            GameSettings.Options.TOUCHSCREEN,
            GameSettings.Options.AUTO_JUMP,
        )

        val excludedKeyCodes = setOf(
            0xDB, 0x64, 0x65, 0x66, 0x67, 0x68, 0x69, 0x70, 0x71, 0x29, 0x79, 0x57, 0x7B, 0x7D, 0x8D, 0x90, 0x92, 0x93, 0x94, 0x95, 0x96, 0x97, 0x9C, 0xA7, 0xB3, 0xC5, 0x91, 0xC4, 0xDA,
        )

        const val BTN_DONE = 200
        const val BTN_RESET = 201

        const val BTN_CONFLICT = 2906
        const val BTN_NONE = 2907
        const val BTN_SORTING = 2908
        const val BTN_CATEGORY = 2909
        const val BTN_KEY = 2910
        const val BTN_TOGGLE = 2911
    }

    private lateinit var controlsKeybindList: ControlsKeybindList

    private lateinit var keyboardView: ControlsKeyboard

    private lateinit var buttonConflict: GuiButton
    private lateinit var buttonNone: GuiButton
    private lateinit var buttonSorting: GuiButton
    private lateinit var buttonToggle: GuiButton
    private lateinit var buttonReset: GuiButton

    private lateinit var boxSearchCategory: GuiCheckBox
    private lateinit var boxSearchKey: GuiCheckBox

    private lateinit var searchBox: GuiTextField

    private var searchString = ""
    private var toggleFree = false
    private var conflicts = false
    private var none = false
    private var sortMode = SortingMode.DEFAULT
    private var touchCount = 0
    private var eventButton = 0
    private var lastMouseEvent = 0L

    override fun initGui() {
        conflicts = false
        none = false
        sortMode = SortingMode.DEFAULT
        controlsKeybindList = ControlsKeybindList(this, mc)
        screenTitle = "controls.title".translate()
        searchBox = GuiTextField(0, mc.fontRenderer, width / 2 - 154, height - 52, 148, 18).apply { setCanLoseFocus(true) }
        buttonList.add(GuiButton(BTN_DONE, width / 2 - 155, height - 29, 150, 20, "gui.done".translate()))
        buttonReset = addButton(GuiButton(BTN_RESET, width / 2 + 5, height - 29, 155, 20, "controls.resetAll".translate()))
        topOptions.forEachIndexed { i, o ->
            val x = width / 2 - 155 + i % 2 * 160
            val y = 18 + 24 * (i shr 1)
            buttonList.add(
                if (o.isFloat) {
                    GuiOptionSlider(o.ordinal, x, y, o)
                } else {
                    GuiOptionButton(o.ordinal, x, y, o, settings.getKeyBinding(o))
                },
            )
        }
        keyboardView = ControlsKeyboard(fontRenderer, excludedKeyCodes)
        buttonConflict = addButton(GuiButton(BTN_CONFLICT, width / 2 + 5, height - 29 - 24, 150 / 2, 20, "gui.alltheoverlays.controls.show.conflicts".translate()))
        buttonNone = addButton(GuiButton(BTN_NONE, width / 2 + 85, height - 29 - 24, 150 / 2, 20, "gui.alltheoverlays.controls.show.none".translate()))
        buttonSorting = addButton(GuiButton(BTN_SORTING, width / 2 + 85, height - 29 - 24 - 24, 150 / 2, 20, "gui.alltheoverlays.controls.sort.${sortMode.id()}".translate()))
        buttonToggle = addButton(GuiButton(BTN_TOGGLE, width / 2 + 5, height - 29 - 24 - 24, 150 / 2, 20, "gui.alltheoverlays.controls.togglefree".translate()))
        boxSearchCategory = addButton(GuiCheckBox(BTN_CATEGORY, width / 2 - (155 / 2) + 20, height - 66, "gui.alltheoverlays.controls.category".translate(), false))
        boxSearchKey = addButton(GuiCheckBox(BTN_KEY, width / 2 - (155 / 2) + 20, height - 79, "gui.alltheoverlays.controls.key".translate(), false))
    }

    override fun handleMouseInput() {
        val mouseX = Mouse.getEventX() * width / mc.displayWidth
        val mouseY = height - Mouse.getEventY() * height / mc.displayHeight.dec()
        val state = Mouse.getEventButton()
        when {
            Mouse.getEventButtonState() -> {
                if (mc.gameSettings.touchscreen && touchCount++ > 0) return
                eventButton = state
                lastMouseEvent = Minecraft.getSystemTime()
                mouseClicked(mouseX, mouseY, eventButton)
            }

            state != -1 -> {
                if (mc.gameSettings.touchscreen && --touchCount > 0) return
                eventButton = -1
                mouseReleased(mouseX, mouseY, state)
            }

            eventButton != -1 && lastMouseEvent > 0L -> mouseClickMove(mouseX, mouseY, eventButton, Minecraft.getSystemTime() - lastMouseEvent)
        }
        controlsKeybindList.handleMouseInput()
    }

    override fun updateScreen() {
        searchBox.updateCursorCounter()
        if (searchBox.text != searchString) refreshKeys()
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        when {
            buttonId != null -> {
                buttonId.setKeyModifierAndCode(KeyModifier.getActiveModifier(), -100 + mouseButton)
                settings.setOptionKeyBinding(buttonId, -100 + mouseButton)
                buttonId = null
                KeyBinding.resetKeyBindingArrayAndHash()
            }

            mouseButton == 0 && !controlsKeybindList.mouseClicked(mouseX, mouseY, mouseButton) ->
                buttonList.filter { it.mousePressed(mc, mouseX, mouseY) }.forEach {
                    val event = GuiScreenEvent.ActionPerformedEvent.Pre(this, it, buttonList)
                    if (MinecraftForge.EVENT_BUS.post(event)) return@forEach
                    selectedButton = event.button
                    event.button.playPressSound(mc.soundHandler)
                    actionPerformed(event.button)
                    if (this == mc.currentScreen) MinecraftForge.EVENT_BUS.post(GuiScreenEvent.ActionPerformedEvent.Post(this, event.button, buttonList))
                }
        }
        searchBox.mouseClicked(mouseX, mouseY, mouseButton)
        if (mouseButton == 1 && mouseX >= searchBox.x && mouseX < searchBox.x + searchBox.width && mouseY >= searchBox.y && mouseY < searchBox.y + searchBox.height) searchBox.text = ""
    }

    override fun mouseReleased(mouseX: Int, mouseY: Int, state: Int) {
        if (!(state != 0 || !controlsKeybindList.mouseReleased(mouseX, mouseY, state)) || !(selectedButton != null && state == 0)) return
        selectedButton.mouseReleased(mouseX, mouseY)
        selectedButton = null
    }

    override fun keyTyped(typedChar: Char, keyCode: Int) {
        when {
            buttonId == null -> {
                when {
                    searchBox.isFocused -> searchBox.textboxKeyTyped(typedChar, keyCode)

                    keyCode == 1 -> {
                        mc.displayGuiScreen(null)
                        if (mc.currentScreen == null) mc.setIngameFocus()
                    }
                }
                return
            }

            keyCode == 1 -> {
                buttonId.setKeyModifierAndCode(KeyModifier.NONE, 0)
                settings.setOptionKeyBinding(buttonId, 0)
            }

            keyCode != 0 -> {
                buttonId.setKeyModifierAndCode(KeyModifier.getActiveModifier(), keyCode)
                settings.setOptionKeyBinding(buttonId, keyCode)
            }

            typedChar.code > 0 -> {
                buttonId.setKeyModifierAndCode(KeyModifier.getActiveModifier(), typedChar.code + 256)
                settings.setOptionKeyBinding(buttonId, typedChar.code + 256)
            }
        }
        if (!KeyModifier.isKeyCodeModifier(keyCode)) buttonId = null
        time = Minecraft.getSystemTime()
        KeyBinding.resetKeyBindingArrayAndHash()
    }

    override fun actionPerformed(button: GuiButton) = when {
        button.id == 200 -> mc.displayGuiScreen(screen)

        button.id == 201 -> {
            mc.gameSettings.keyBindings.forEach { it.setToDefault() }
            KeyBinding.resetKeyBindingArrayAndHash()
            toggleFree = false
        }

        button.id < 100 && button is GuiOptionButton -> {
            settings.setOptionValue(button.option, 1)
            button.displayString = settings.getKeyBinding(GameSettings.Options.byOrdinal(button.id))
        }

        button.id == BTN_CONFLICT -> {
            toggleFree = false
            none = false
            conflicts = !conflicts
            updateLabels()
            refreshKeys()
        }

        button.id == BTN_NONE -> {
            toggleFree = false
            conflicts = false
            none = !none
            updateLabels()
            refreshKeys()
        }

        button.id == BTN_SORTING -> {
            toggleFree = false
            sortMode = sortMode.cycle()
            buttonSorting.displayString = "gui.alltheoverlays.controls.sort.${sortMode.id()}".translate()
            refreshKeys()
        }

        button.id == BTN_KEY -> {
            toggleFree = false
            // We can't use property access here as the property is private and the kotlin one is final
            @Suppress("UsePropertyAccessSyntax")
            boxSearchCategory.setIsChecked(false)
            refreshKeys()
        }

        button.id == BTN_CATEGORY -> {
            toggleFree = false
            // We can't use property access here as the property is private and the kotlin one is final
            @Suppress("UsePropertyAccessSyntax")
            boxSearchKey.setIsChecked(false)
            refreshKeys()
        }

        button.id == BTN_TOGGLE -> {
            buttonToggle.displayString = "gui.alltheoverlays.controls.togglefree".translate()
            toggleFree = !toggleFree
        }

        else -> error("How did we get here?")
    }

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        drawDefaultBackground()
        controlsKeybindList.drawScreen(mouseX, mouseY, partialTicks)
        drawCenteredString(fontRenderer, screenTitle, width / 2, 8, Color.WHITE.rgb)
        drawCenteredString(fontRenderer, "gui.alltheoverlays.controls.search".translate(), width / 2 - (155 / 2), height - 68, Color.WHITE.rgb)
        buttonReset.enabled = settings.keyBindings.any { !it.isSetToDefaultValue }

        buttonList.forEach { it.drawButton(mc, mouseX, mouseY, partialTicks) }
        labelList.forEach { it.drawLabel(mc, mouseX, mouseY) }
        searchBox.drawTextBox()
        if (!toggleFree) return

        val boundCodes = controlsKeybindList.originalEntries
            .filterIsInstance<ControlsKeybindList.KeyEntry>()
            .map { it.name.keyCode }
            .toSet()

        keyboardView.draw(controlsKeybindList.left, controlsKeybindList.top, controlsKeybindList.right, controlsKeybindList.bottom, boundCodes)
    }

    private fun refreshKeys() {
        val all = controlsKeybindList.originalEntries
        val keyEntries = all.filterIsInstance<ControlsKeybindList.KeyEntry>()
        val bound = keyEntries.filter { it.name.keyCode != 0 }

        val workingList: List<GuiListExtended.IGuiListEntry> = when {
            none -> keyEntries.filter { it.name.keyCode == 0 }

            conflicts -> bound.filter { entry ->
                bound.any { it !== entry && entry.name.conflicts(it.name) }
            }

            else -> all
        }

        val query = searchBox.text
        val result = if (query.isEmpty()) {
            workingList
        } else {
            workingList.filterIsInstance<ControlsKeybindList.KeyEntry>().filter {
                val field = when {
                    boxSearchKey.isChecked -> it.name.displayName
                    boxSearchCategory.isChecked -> it.name.keyCategory
                    else -> it.name.keyDescription
                }
                field.translate().contains(query, ignoreCase = true)
            }
        }

        searchString = query
        controlsKeybindList.listEntries.clear()
        controlsKeybindList.listEntries.addAll(sortKeys(result))
    }

    private fun sortKeys(list: List<GuiListExtended.IGuiListEntry>): List<GuiListExtended.IGuiListEntry> {
        if (sortMode == SortingMode.DEFAULT) return list
        val keyEntries = list.filterIsInstance<ControlsKeybindList.KeyEntry>()

        return when (sortMode) {
            SortingMode.AZ -> keyEntries.sortedBy { it.name.keyDescription.translate() }
            SortingMode.ZA -> keyEntries.sortedByDescending { it.name.keyDescription.translate() }
            else -> keyEntries
        }
    }

    private fun updateLabels() {
        buttonConflict.displayString = "gui.alltheoverlays.controls.show.${if (conflicts) "all" else "conflicts"}".translate()
        buttonNone.displayString = "gui.alltheoverlays.controls.show.${if (none) "all" else "none"}".translate()
    }
}
