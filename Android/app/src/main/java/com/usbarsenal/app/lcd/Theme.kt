package com.usbarsenal.app.lcd

import android.app.Activity
import android.content.Context
import android.os.Build
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.core.graphics.drawable.toDrawable
import androidx.core.view.WindowCompat
import com.materialkolor.dynamicColorScheme
import com.usbarsenal.app.R
import com.usbarsenal.app.str
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

// Spacing shared by every screen
object Lcd {
    val pixel = 1.dp
    val keyDepth = 0.dp
    val lines = 4.dp
    val tight = 12.dp
    val section = 16.dp
    val gutter = 16.dp
    val topInset = 8.dp
    val touch = 48.dp
    val row = 80.dp
    val lunCell = 48.dp
}

// The roles the screens use, mapped onto the Material 3 type scale
object LcdType {
    val hero: TextStyle @Composable @ReadOnlyComposable get() = MaterialTheme.typography.displayMedium
    val title: TextStyle @Composable @ReadOnlyComposable get() = MaterialTheme.typography.headlineMedium
    val label: TextStyle @Composable @ReadOnlyComposable get() = MaterialTheme.typography.bodyLarge
    val labelStrong: TextStyle @Composable @ReadOnlyComposable get() = MaterialTheme.typography.titleMedium
    val data: TextStyle @Composable @ReadOnlyComposable get() = MaterialTheme.typography.bodyMedium
    val mono: TextStyle @Composable @ReadOnlyComposable get() = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
}

// Light, dark, or dark on true black for OLED panels; System follows the phone
enum class Mode(@StringRes private val labelId: Int) {
    System(R.string.m3_mode_system),
    Light(R.string.m3_mode_light),
    Dark(R.string.m3_mode_dark),
    Amoled(R.string.m3_mode_amoled),
    ;

    val label: String get() = str(labelId)
}

/*
 * Where the colours come from: the wallpaper (Material You, Android 12 and later), or a seed.
 * The seeds are the old LCD themes' lit colours, so a palette still reads as the same app.
 */
enum class Palette(@StringRes private val labelId: Int, val seed: Color?) {
    Dynamic(R.string.m3_palette_wallpaper, null),
    Amber(R.string.parts_theme_amber, Color(0xFFFFA62E)),
    Orange(R.string.parts_theme_orange, Color(0xFFFF8200)),
    Pea(R.string.parts_theme_pea, Color(0xFF9BBC0F)),
    Phosphor(R.string.parts_theme_phosphor, Color(0xFF3DF07A)),
    Vfd(R.string.parts_theme_vfd, Color(0xFF5EFFD2)),
    Ocean(R.string.m3_palette_ocean, Color(0xFF3D7BFF)),
    Violet(R.string.m3_palette_violet, Color(0xFF8E5CFF)),
    Rose(R.string.m3_palette_rose, Color(0xFFFF4F8B)),
    Plasma(R.string.parts_theme_plasma, Color(0xFFFF6A2A)),
    ;

    val label: String get() = str(labelId)

    companion object {
        val supported get() = if (Build.VERSION.SDK_INT >= 31) entries else entries - Dynamic
        val default get() = if (Build.VERSION.SDK_INT >= 31) Dynamic else Amber
    }
}

/*
 * The colours a custom-drawn part (the trackpad, sprites, the pin) paints with: [ground] behind,
 * [ink] on top. Inverted swaps to the tonal accent pair, so a highlighted part reads as Material's
 * secondary container, and back again inside it.
 */
@Immutable
data class LcdColors(val ground: Color, val ink: Color, val accentGround: Color, val accentInk: Color) {
    fun inverted() = LcdColors(accentGround, accentInk, ground, ink)

    val lit get() = ground.luminance() > ink.luminance()
}

private fun ColorScheme.lcd() = LcdColors(surface, onSurface, secondaryContainer, onSecondaryContainer)

val LocalLcd = staticCompositionLocalOf { LcdColors(Color.White, Color.Black, Color.LightGray, Color.Black) }

// [on] swaps to the accent pair for [content]; the composition is the same either way, so focus survives it
@Composable
fun Inverted(on: Boolean = true, content: @Composable () -> Unit) {
    val colors = LocalLcd.current
    CompositionLocalProvider(LocalLcd provides if (on) colors.inverted() else colors, content = content)
}

// The in-app motion and haptics switches and the look, kept across launches
class Switches(context: Context) {
    private val prefs = context.getSharedPreferences("switches", Context.MODE_PRIVATE)
    var motion by pref("motion")
    var haptics by pref("haptics")

    private val modeState = mutableStateOf(Mode.entries.firstOrNull { it.name == prefs.getString("mode", null) } ?: Mode.System)
    var mode: Mode
        get() = modeState.value
        set(value) {
            modeState.value = value
            prefs.edit { putString("mode", value.name) }
        }

    private val paletteState = mutableStateOf(Palette.supported.firstOrNull { it.name == prefs.getString("palette", null) } ?: Palette.default)
    var palette: Palette
        get() = paletteState.value
        set(value) {
            paletteState.value = value
            prefs.edit { putString("palette", value.name) }
        }

    // Compose state, so a screen redraws when it changes, written through to the prefs
    private fun pref(key: String) = object : ReadWriteProperty<Any?, Boolean> {
        private val state = mutableStateOf(prefs.getBoolean(key, true))
        override fun getValue(thisRef: Any?, property: KProperty<*>) = state.value
        override fun setValue(thisRef: Any?, property: KProperty<*>, value: Boolean) {
            state.value = value
            prefs.edit { putBoolean(key, value) }
        }
    }
}

val LocalSwitches = staticCompositionLocalOf<Switches> { error("LcdTheme not set") }

// AMOLED keeps the dark scheme's accents and puts every surface on black, the containers a step above it
private fun ColorScheme.amoled() = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceDim = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0B0B0B),
    surfaceContainer = Color(0xFF121212),
    surfaceContainerHigh = Color(0xFF1A1A1A),
    surfaceContainerHighest = Color(0xFF222222),
)

@Composable
fun colorScheme(mode: Mode, palette: Palette): ColorScheme {
    val dark = when (mode) {
        Mode.System -> isSystemInDarkTheme()
        Mode.Light -> false
        Mode.Dark, Mode.Amoled -> true
    }
    val context = LocalContext.current
    val base = remember(dark, palette) {
        val seed = palette.seed
        when {
            seed == null && Build.VERSION.SDK_INT >= 31 -> if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            else -> dynamicColorScheme(seed ?: Palette.Amber.seed!!, isDark = dark, isAmoled = false)
        }
    }
    return if (mode == Mode.Amoled) base.amoled() else base
}

@Composable
fun LcdTheme(switches: Switches, content: @Composable () -> Unit) {
    val view = LocalView.current
    val feedback = LocalHapticFeedback.current
    val haptics = remember(view, feedback, switches) { Haptics(view, feedback, switches) }
    val scheme = colorScheme(switches.mode, switches.palette)
    val light = scheme.background.luminance() > 0.5f
    val focusManager = LocalFocusManager.current
    // The window behind Compose shows wherever Compose does not paint (a resize, the keyboard)
    if (!view.isInEditMode) SideEffect {
        val window = (view.context as Activity).window
        window.setBackgroundDrawable(scheme.background.toArgb().toDrawable())
        WindowCompat.getInsetsController(window, view).run {
            isAppearanceLightStatusBars = light
            isAppearanceLightNavigationBars = light
        }
    }
    MaterialTheme(colorScheme = scheme) {
        CompositionLocalProvider(
            LocalSwitches provides switches,
            LocalLcd provides scheme.lcd(),
            // No Surface wraps the screens, and without one Material icons would be black on every theme
            LocalContentColor provides scheme.onBackground,
            LocalReducedMotion provides rememberReducedMotion(switches),
            LocalHaptics provides haptics,
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(scheme.background)
                    // A tap nothing else took lets go of a field: its outline and the keyboard go
                    .pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } },
            ) { content() }
        }
    }
}
