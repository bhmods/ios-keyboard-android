/*
 * BMKeyboard - BMK Theme Store
 * Copyright (c) 2026 BMCodz
 * All rights reserved.
 *
 * This file is part of the BMKeyboard project by BMCodz.
 * Unauthorized copying, modification, or distribution is prohibited.
 */

package org.iosclone.keyboard.store

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import org.iosclone.keyboard.settings.KeyboardPreferences
import java.io.File

/**
 * Converts a downloaded [BMKTheme] into the app's own colour/image format.
 *
 * @author BMCodz
 */
object BMKThemeApplier {

    /** The app's known colour keys → ARGB int. */
    fun bmkColorsOf(theme: BMKTheme): Map<String, Int> = mapOf(
        "keyboardBackground" to bmkParseColor(theme.colors.keyboardBackground),
        "keyFace" to bmkParseColor(theme.colors.keyFace),
        "keyLabel" to bmkParseColor(theme.colors.keyLabel),
        "accentBlue" to bmkParseColor(theme.colors.accentBlue),
        "panelHighlight" to bmkParseColor(theme.colors.panelHighlight),
        "returnKey" to bmkParseColor(theme.colors.returnKey),
        "suggestionBar" to bmkParseColor(theme.colors.suggestionBar)
    )

    /** Local key-face bitmap for image themes, or null. */
    fun bmkKeyFaceBitmap(theme: BMKTheme): Bitmap? =
        theme.localKeyFacePath?.let { p -> File(p).takeIf { it.exists() }?.let { BitmapFactory.decodeFile(it.absolutePath) } }

    /** Local background bitmap for image themes, or null. */
    fun bmkBackgroundBitmap(theme: BMKTheme): Bitmap? =
        theme.localBackgroundPath?.let { p -> File(p).takeIf { it.exists() }?.let { BitmapFactory.decodeFile(it.absolutePath) } }

    /**
     * Applies [themeId] to the live keyboard by writing it to [prefs].activeStoreThemeId.
     *
     * - Blank [themeId]: clears the active store theme (back to the built-in theme).
     * - Otherwise: verifies the theme is actually installed via
     *   [BMKThemeRepository.bmkFindInstalled]; if it isn't, the pref is left untouched.
     *
     * Returning the id that ended up active (or "" when cleared) lets callers update their
     * UI without re-reading prefs.
     */
    fun bmkApplyToKeyboard(
        context: Context,
        prefs: KeyboardPreferences,
        themeId: String
    ): String {
        if (themeId.isBlank()) {
            prefs.activeStoreThemeId = ""
            return ""
        }
        val installed = BMKThemeRepository.bmkFindInstalled(context, themeId)
            ?: return prefs.activeStoreThemeId   // not installed — keep whatever was active
        prefs.activeStoreThemeId = installed.id
        return installed.id
    }

    private fun bmkParseColor(hex: String): Int =
        runCatching { Color.parseColor(hex) }.getOrDefault(Color.TRANSPARENT)
}