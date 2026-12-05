/*
 * Copyright (c) 2026 Ender-Development.org
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package org.ender_development.alltheoverlays.features.lightoverlay.api

import net.minecraftforge.fml.common.eventhandler.Event

class LightOverlayReloadEvent(val ignoreSpawner: Boolean, var renderClass: Class<out LightRenderer>, var scannerClass: Class<out LightScanner>) : Event()
