package com.charshine.app

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.hct.Hct
import com.materialkolor.scheme.DynamicScheme
import com.materialkolor.scheme.SchemeTonalSpot
import top.yukonga.miuix.kmp.theme.Colors as MiuixColors
import top.yukonga.miuix.kmp.theme.darkColorScheme as miuixDarkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme as miuixLightColorScheme

/** 用 TonalSpot 动态取色方案，从种子色生成 Material 3 与 MIUIX 的完整配色 */
object TonalTheme {

    fun scheme(seedArgb: Int, dark: Boolean): DynamicScheme {
        val hct = Hct.fromInt(seedArgb)
        return SchemeTonalSpot(
            hct, dark, 0.0,
            ColorSpec.SpecVersion.SPEC_2025,
            DynamicScheme.Platform.PHONE,
        )
    }

    fun material(seedArgb: Int, dark: Boolean): ColorScheme {
        val s = scheme(seedArgb, dark)
        return if (dark) {
            darkColorScheme(
                primary = Color(s.primary),
                onPrimary = Color(s.onPrimary),
                primaryContainer = Color(s.primaryContainer),
                onPrimaryContainer = Color(s.onPrimaryContainer),
                secondary = Color(s.secondary),
                onSecondary = Color(s.onSecondary),
                secondaryContainer = Color(s.secondaryContainer),
                onSecondaryContainer = Color(s.onSecondaryContainer),
                tertiary = Color(s.tertiary),
                onTertiary = Color(s.onTertiary),
                tertiaryContainer = Color(s.tertiaryContainer),
                onTertiaryContainer = Color(s.onTertiaryContainer),
                background = Color(s.background),
                onBackground = Color(s.onBackground),
                surface = Color(s.surface),
                onSurface = Color(s.onSurface),
                surfaceVariant = Color(s.surfaceVariant),
                onSurfaceVariant = Color(s.onSurfaceVariant),
                surfaceContainerLowest = Color(s.surfaceContainerLowest),
                surfaceContainerLow = Color(s.surfaceContainerLow),
                surfaceContainer = Color(s.surfaceContainer),
                surfaceContainerHigh = Color(s.surfaceContainerHigh),
                surfaceContainerHighest = Color(s.surfaceContainerHighest),
                outline = Color(s.outline),
                outlineVariant = Color(s.outlineVariant),
                error = Color(s.error),
                onError = Color(s.onError),
                errorContainer = Color(s.errorContainer),
                onErrorContainer = Color(s.onErrorContainer),
            )
        } else {
            lightColorScheme(
                primary = Color(s.primary),
                onPrimary = Color(s.onPrimary),
                primaryContainer = Color(s.primaryContainer),
                onPrimaryContainer = Color(s.onPrimaryContainer),
                secondary = Color(s.secondary),
                onSecondary = Color(s.onSecondary),
                secondaryContainer = Color(s.secondaryContainer),
                onSecondaryContainer = Color(s.onSecondaryContainer),
                tertiary = Color(s.tertiary),
                onTertiary = Color(s.onTertiary),
                tertiaryContainer = Color(s.tertiaryContainer),
                onTertiaryContainer = Color(s.onTertiaryContainer),
                background = Color(s.background),
                onBackground = Color(s.onBackground),
                surface = Color(s.surface),
                onSurface = Color(s.onSurface),
                surfaceVariant = Color(s.surfaceVariant),
                onSurfaceVariant = Color(s.onSurfaceVariant),
                surfaceContainerLowest = Color(s.surfaceContainerLowest),
                surfaceContainerLow = Color(s.surfaceContainerLow),
                surfaceContainer = Color(s.surfaceContainer),
                surfaceContainerHigh = Color(s.surfaceContainerHigh),
                surfaceContainerHighest = Color(s.surfaceContainerHighest),
                outline = Color(s.outline),
                outlineVariant = Color(s.outlineVariant),
                error = Color(s.error),
                onError = Color(s.onError),
                errorContainer = Color(s.errorContainer),
                onErrorContainer = Color(s.onErrorContainer),
            )
        }
    }

    fun miuix(seedArgb: Int, dark: Boolean): MiuixColors {
        val s = scheme(seedArgb, dark)
        return if (dark) {
            miuixDarkColorScheme(
                primary = Color(s.primary),
                onPrimary = Color(s.onPrimary),
                primaryContainer = Color(s.primaryContainer),
                onPrimaryContainer = Color(s.onPrimaryContainer),
                secondary = Color(s.secondaryContainer),
                onSecondary = Color(s.onSecondaryContainer),
                background = Color(s.background),
                onBackground = Color(s.onBackground),
                onBackgroundVariant = Color(s.onSurfaceVariant),
                surface = Color(s.surface),
                onSurface = Color(s.onSurface),
                surfaceContainer = Color(s.surfaceContainer),
                surfaceContainerHigh = Color(s.surfaceContainerHigh),
                surfaceContainerHighest = Color(s.surfaceContainerHighest),
                outline = Color(s.outline),
                dividerLine = Color(s.outlineVariant),
            )
        } else {
            miuixLightColorScheme(
                primary = Color(s.primary),
                onPrimary = Color(s.onPrimary),
                primaryContainer = Color(s.primaryContainer),
                onPrimaryContainer = Color(s.onPrimaryContainer),
                secondary = Color(s.secondaryContainer),
                onSecondary = Color(s.onSecondaryContainer),
                background = Color(s.background),
                onBackground = Color(s.onBackground),
                onBackgroundVariant = Color(s.onSurfaceVariant),
                surface = Color(s.surface),
                onSurface = Color(s.onSurface),
                surfaceContainer = Color(s.surfaceContainer),
                surfaceContainerHigh = Color(s.surfaceContainerHigh),
                surfaceContainerHighest = Color(s.surfaceContainerHighest),
                outline = Color(s.outline),
                dividerLine = Color(s.outlineVariant),
            )
        }
    }
}
