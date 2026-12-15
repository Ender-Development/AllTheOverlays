/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.utils.extensions

import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive
import net.minecraft.nbt.NBTBase
import net.minecraft.nbt.NBTTagByte
import net.minecraft.nbt.NBTTagByteArray
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.nbt.NBTTagDouble
import net.minecraft.nbt.NBTTagFloat
import net.minecraft.nbt.NBTTagInt
import net.minecraft.nbt.NBTTagIntArray
import net.minecraft.nbt.NBTTagList
import net.minecraft.nbt.NBTTagLong
import net.minecraft.nbt.NBTTagShort
import net.minecraft.nbt.NBTTagString

private val PRETTY_GSON = GsonBuilder()
    .setPrettyPrinting()
    .disableHtmlEscaping()
    .serializeSpecialFloatingPointValues()
    .create()

fun NBTBase.toJson(): JsonElement = when (this) {
    is NBTTagCompound -> JsonObject().also { obj ->
        keySet.sorted().forEach { key -> obj.add(key, getTag(key).toJson()) }
    }

    is NBTTagList -> JsonArray().also { arr ->
        for (i in 0 until tagCount()) arr.add(get(i).toJson())
    }

    is NBTTagByte -> JsonPrimitive(byte)

    is NBTTagShort -> JsonPrimitive(short)

    is NBTTagInt -> JsonPrimitive(int)

    is NBTTagLong -> JsonPrimitive(long)

    is NBTTagFloat -> JsonPrimitive(float)

    is NBTTagDouble -> JsonPrimitive(double)

    is NBTTagString -> JsonPrimitive(string)

    is NBTTagByteArray -> JsonArray().also { arr -> byteArray.forEach { arr.add(it) } }

    is NBTTagIntArray -> JsonArray().also { arr -> intArray.forEach { arr.add(it) } }

    else -> JsonPrimitive(toString())
}

fun NBTTagCompound.toPrettyJson(): String = PRETTY_GSON.toJson(toJson())
