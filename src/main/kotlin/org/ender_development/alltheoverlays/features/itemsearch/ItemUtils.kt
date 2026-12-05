/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.itemsearch

import net.minecraft.enchantment.Enchantment
import net.minecraft.enchantment.EnchantmentData
import net.minecraft.item.ItemEnchantedBook
import net.minecraft.item.ItemStack
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.nbt.NBTTagList

object ItemUtils {
    fun matchNbt(a: ItemStack, b: ItemStack): Boolean = a.hasTagCompound() == b.hasTagCompound() && (!a.hasTagCompound() || a.tagCompound?.equals(b.tagCompound) == true)

    fun enchantmentData(nbtList: NBTTagList?): List<EnchantmentData> = nbtList?.filterIsInstance<NBTTagCompound>()?.map {
        val id = it.getShort("id").toInt()
        val lvl = it.getShort("lvl").takeIf { lvl -> lvl > 0 } ?: return@map null
        val ench = Enchantment.getEnchantmentByID(id) ?: return@map null
        EnchantmentData(ench, lvl.toInt())
    }?.filterNotNull() ?: emptyList()

    fun matchIngredient(ingredient: Any, itemStack: ItemStack): Boolean = when {
        ingredient is ItemStack -> ingredient.isItemEqualIgnoreDurability(itemStack) && JeiModule.areItemsEqualInterpreter(ingredient, itemStack)

        ingredient is EnchantmentData -> enchantmentData(if (itemStack.item is ItemEnchantedBook) ItemEnchantedBook.getEnchantments(itemStack) else itemStack.enchantmentTagList).any {
            it.enchantment.equals(ingredient.enchantment) && it.enchantmentLevel == ingredient.enchantmentLevel
        }

        else -> false
    }
}
