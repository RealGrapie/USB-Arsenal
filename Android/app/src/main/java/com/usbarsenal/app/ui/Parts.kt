package com.usbarsenal.app.ui

import android.os.Build
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.lazy.LazyListState
import kotlin.math.roundToInt
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.ParentDataModifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.composed
import androidx.compose.runtime.Immutable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.LayoutScopeMarker
import androidx.compose.foundation.ScrollState
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.usbarsenal.app.R
import com.usbarsenal.app.str
import com.usbarsenal.app.lcd.SpriteIcon
import com.usbarsenal.app.lcd.Sprite
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.focusGroup
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.draw.clip
import com.usbarsenal.app.lcd.FRAME_MS
import com.usbarsenal.app.lcd.Haptics
import com.usbarsenal.app.lcd.Inverted
import com.usbarsenal.app.lcd.Lcd
import com.usbarsenal.app.lcd.LcdType
import com.usbarsenal.app.lcd.LocalHaptics
import com.usbarsenal.app.lcd.LocalLcd
import com.usbarsenal.app.lcd.LocalReducedMotion
import com.usbarsenal.app.lcd.cursorOn
import com.usbarsenal.app.lcd.dashedRect
import com.usbarsenal.app.lcd.lcdClickable
import com.usbarsenal.app.lcd.loop
import com.usbarsenal.app.lcd.keyScroll
import com.usbarsenal.app.lcd.stepSpec
import kotlinx.coroutines.delay

// The parts of lcd.css the screens share, each named after its class there

/*
 * .lcd.phone: the gutters, 22dp from the top, and the system bars kept clear. The body scrolls
 * when the window is too short for it (landscape, split screen, a large font), with the
 * scrollbar in the right gutter; the [footer], the screen's keys, stays pinned under it. A
 * [bottomBar] sits outside the gutters, flush to the screen edges, and keeps clear of the
 * navigation bar itself so its ground reaches under it. [scroll] off is for a screen that sizes
 * itself to the window (Keys + mouse's pad).
 */
@Composable
fun Screen(
    bottomBar: (@Composable () -> Unit)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    scroll: Boolean = true,
    content: @Composable ScreenScope.() -> Unit,
) = Column(
    // The keyboard pushes the bar and the content up; the bar's own navigation-bar padding then gives way
    Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
        // A sheet pads for the keyboard itself; the screen behind its scrim stays put
        .then(if (SheetsOpen.count == 0) Modifier.imePadding() else Modifier),
) {
    Column(
        Modifier
            .weight(1f)
            .fillMaxWidth()
            // The sides here, not on the whole screen: the bottom bar's rule and ground reach the edges
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .then(if (bottomBar == null) Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)) else Modifier)
            .padding(bottom = if (bottomBar == null) Lcd.gutter else Lcd.section)
            // Behind an open sheet nothing takes focus: a key pressed there would act unseen
            .focusProperties { onEnter = { if (SheetsOpen.count > 0) cancelFocusChange() } }
            // Nor does TalkBack reach it, whose double tap would act through the scrim
            .then(if (SheetsOpen.count > 0) Modifier.clearAndSetSemantics {} else Modifier)
            .focusGroup(),
        verticalArrangement = Arrangement.spacedBy(Lcd.section),
    ) {
        ScreenBody(Modifier.weight(1f).fillMaxWidth(), scroll, content)
        footer?.let { Column(Modifier.padding(horizontal = Lcd.gutter), verticalArrangement = Arrangement.spacedBy(Lcd.section), content = it) }
    }
    bottomBar?.invoke()
}

/*
 * Back puts focus on what opened the screen. A screen leaves composition when the next one is
 * pushed, so focusRestorer has nothing left to restore: each opener carries an id instead, the
 * stack keeps the id that held focus at each push, and a pop asks for it again. After a touch
 * nothing holds focus, so nothing is asked for.
 */
object ReturnFocus {
    // The opener holding focus now
    var focused: String? = null
    // The opener the screen coming back focuses, once
    var returning by mutableStateOf<String?>(null)
}

/*
 * Initial focus, the one rule for every screen: the primary key or first row asks once per
 * [key], from an effect, never the body. A shade or sheet open at that moment holds the ask
 * until it closes (Welcome under the no-root shade), and a screen Back returns to lets its
 * opener win instead.
 */
@Composable
fun focusOn(key: Any? = Unit): FocusRequester {
    val focus = remember { FocusRequester() }
    val asked = remember { arrayOfNulls<Any?>(1).also { it[0] = Asked } }
    val clear = SheetsOpen.count == 0
    LaunchedEffect(key, clear) {
        if (!clear || asked[0] == key) return@LaunchedEffect
        asked[0] = key
        if (ReturnFocus.returning == null) runCatching { focus.requestFocus() }
    }
    return focus
}

private object Asked

// ponytail: composed{} as lcdClickable is; a Modifier.Node if it ever shows in a trace
fun Modifier.opener(id: String): Modifier = composed {
    val focus = remember { FocusRequester() }
    // A shade on the screen going away holds focus out until its redraw ends, so wait for it
    LaunchedEffect(ReturnFocus.returning, SheetsOpen.count) {
        if (ReturnFocus.returning != id || SheetsOpen.count > 0) return@LaunchedEffect
        runCatching { focus.requestFocus() }
        ReturnFocus.returning = null
    }
    focusRequester(focus).onFocusChanged {
        if (it.hasFocus) ReturnFocus.focused = id else if (ReturnFocus.focused == id) ReturnFocus.focused = null
    }
}

// What a screen's body offers its parts
@LayoutScopeMarker
@Immutable
object ScreenScope {
    // The height the window leaves over the other parts, shared like a Column's weight, and never
    // under [min], so a list or a terminal stays usable when the window is short
    fun Modifier.fill(min: Dp = 0.dp, weight: Float = 1f) = then(Fill(min, weight))
}

private data class Fill(val min: Dp, val weight: Float) : ParentDataModifier {
    override fun Density.modifyParentData(parentData: Any?) = this@Fill
}

/*
 * A Column that knows the window: the parts at their own height, Lcd.section apart, and each
 * [ScreenScope.fill] part given what the window has left. When it all fits, the body is the
 * window's height, as a weighted Column would be; when not, it is as tall as its parts and scrolls.
 * The window's height comes in as the minimum: Screen's weight fixes the body's height, and
 * verticalScroll lifts only the maximum. Without [scroll], each part gets what the parts above
 * it left, as in a Column, so a part that sizes itself to its room (Keys + mouse) still can.
 */
@Composable
private fun ScreenBody(modifier: Modifier, scroll: Boolean, content: @Composable ScreenScope.() -> Unit) = Layout(
    content = { ScreenScope.content() },
    modifier = modifier
        .then(if (scroll) Modifier.lcdScroll(rememberScrollState(), inset = 0.dp) else Modifier)
        .padding(start = Lcd.gutter, end = Lcd.gutter, top = Lcd.topInset),
) { parts, c ->
        val room = c.minHeight
        val gap = Lcd.section.roundToPx()
        val fills = parts.map { it.parentData as? Fill }
        val placed = arrayOfNulls<Placeable>(parts.size)
        var used = gap * (parts.size - 1).coerceAtLeast(0)
        parts.forEachIndexed { i, part ->
            if (fills[i] != null) return@forEachIndexed
            val cap = if (c.hasBoundedHeight) (c.maxHeight - used).coerceAtLeast(0) else Constraints.Infinity
            placed[i] = part.measure(Constraints(maxWidth = c.maxWidth, maxHeight = cap)).also { used += it.height }
        }
        val weights = fills.sumOf { it?.weight?.toDouble() ?: 0.0 }
        val left = (room - used).coerceAtLeast(0)
        parts.forEachIndexed { i, part ->
            val f = fills[i] ?: return@forEachIndexed
            val h = maxOf(f.min.roundToPx(), (left * f.weight / weights).toInt())
            placed[i] = part.measure(Constraints(maxWidth = c.maxWidth, minHeight = h, maxHeight = h))
        }
        val tall = placed.sumOf { it!!.height } + gap * (parts.size - 1).coerceAtLeast(0)
        layout(c.maxWidth, maxOf(tall, room).coerceIn(c.minHeight, c.maxHeight)) {
            var y = 0
            placed.forEach {
                it!!.place(0, y)
                y += it.height + gap
            }
        }
}

/*
 * verticalScroll with the LCD's scrollbar: a 4dp ink thumb, as long as the share of the content
 * in view, there only while there is more to scroll. It sits 8dp to 4dp from the screen's edge,
 * clear of a row's or a rule's 10dp bleed; [inset] is how far the view's right edge is from the screen's.
 */
fun Modifier.lcdScroll(state: ScrollState, inset: Dp = Lcd.gutter) = composed {
    val ink = LocalLcd.current.ink
    drawWithContent {
        drawContent()
        val max = state.maxValue
        if (max in 1 until Int.MAX_VALUE) {
            thumb(ink, size.width + inset.toPx() - 8.dp.toPx(), size.height, size.height + max, state.value.toFloat() / max)
        }
    }.verticalScroll(
        state,
        // No stretch: it is smooth motion, and while it relaxes the scroll takes the next tap.
        // No scroll at all when everything fits, so the keys there have no gesture above them
        // to wait on, and press and click at once as the pinned keys do
        overscrollEffect = null,
        enabled = state.maxValue in 1 until Int.MAX_VALUE,
    )
}

// The thumb, its left edge at [left], for [view] of [total] pixels, [at] from 0 (top) to 1 (end), on the pixel grid
private fun DrawScope.thumb(ink: Color, left: Float, view: Float, total: Float, at: Float) {
    val px = Lcd.pixel.toPx()
    val len = maxOf(24.dp.toPx(), view * view / total)
    fun snap(v: Float) = (v / px).roundToInt() * px
    drawRect(ink, Offset(left, snap((view - len) * at)), Size(4.dp.toPx(), snap(len)))
}

// A row of keys sharing the width, as every screen's and sheet's keys sit
@Composable
fun KeyRow(content: @Composable RowScope.() -> Unit) =
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Lcd.tight), content = content)

/*
 * Silkscreen is a menu face and always uppercase; VT323 keeps its case. Only the first [typed]
 * characters show; the rest is laid out but clear, so text that types on never re-wraps.
 * [cursor] puts the working cursor inline after the typed part; [cursorSpace] keeps its place
 * without drawing it, so text that loses its cursor when it finishes typing keeps its wrap.
 */
@Composable
fun Text(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    cursor: Boolean = false,
    typed: Int = Int.MAX_VALUE,
    cursorSpace: Boolean = false,
    maxLines: Int = Int.MAX_VALUE,
) {
    val shown = text
    val ink = LocalLcd.current.ink
    if (!cursor && !cursorSpace && typed >= shown.length) {
        BasicText(shown, modifier, style.copy(color = ink), maxLines = maxLines, overflow = TextOverflow.Clip)
        return
    }
    // 4dp gap plus the 10x16 block, as .blk's margin and size; on Jersey 10 it is .32em by .62em
    // on the baseline, as .big .blk
    val density = LocalDensity.current
    val big = style.fontSize.value >= 40f
    val block = with(density) {
        if (big) DpSize((style.fontSize * 0.32f).toDp(), (style.fontSize * 0.62f).toDp()) else BLK
    }
    val box = with(density) {
        Placeholder(
            (block.width + 4.dp).toSp(),
            block.height.toSp(),
            if (big) PlaceholderVerticalAlign.AboveBaseline else PlaceholderVerticalAlign.TextCenter,
        )
    }
    BasicText(
        buildAnnotatedString {
            append(shown.take(typed))
            if (cursor || cursorSpace) appendInlineContent("cursor")
            withStyle(SpanStyle(color = Color.Transparent)) { append(shown.drop(typed)) }
        },
        modifier,
        style.copy(color = ink),
        maxLines = maxLines,
        inlineContent = mapOf("cursor" to InlineTextContent(box) { if (cursor) Cursor(Modifier.padding(start = 4.dp), block) }),
    )
}

// Lists type on: element [i] is drawn once [shown] has passed it (DESIGN.md's rows typing on)
fun Modifier.drawnFrom(i: Int, shown: Int) = drawWithContent { if (i < shown) drawContent() }

/*
 * How many of [total] characters have typed: [perFrame] more every 40ms frame, and it carries
 * on when [total] grows. [instant] starts it fully typed (a result that was already there); a
 * new [key] starts it over. With reduced motion everything is typed.
 */
@Composable
fun rememberTyped(total: Int, perFrame: Int, instant: Boolean = false, key: Any? = Unit): Int {
    val reduced = LocalReducedMotion.current
    var n by remember(key) { mutableIntStateOf(if (instant) total else 0) }
    LaunchedEffect(key, total, reduced) {
        while (!reduced && n < total) {
            delay(FRAME_MS.toLong())
            n = minOf(n + perFrame, total)
        }
    }
    return if (reduced) total else n
}

/*
 * The beat between two lines. Text types quickly; it is the hold between lines that makes it
 * read like a machine working.
 */
const val LINE_PAUSE = 7

// What a person types (a command, a title) goes 3 characters every 2 frames, as steps of one frame
fun typeSteps(chars: Int) = (2 * chars + 2) / 3

fun typedIn(steps: Int) = steps * 3 / 2

private suspend fun PointerInputScope.swallowTouches() {
    awaitPointerEventScope {
        while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
    }
}

/*
 * The LCD redraw: a new screen paints over the old one in [frames] bands, top to bottom, one
 * per 40ms frame; going [back] paints from the bottom up. The old screen stays alive underneath
 * until the last band, so nothing in it restarts. Reduced motion cuts. Screens use 4 bands, the
 * bottom bar 2.
 */
@Composable
fun <T> Redraw(
    target: T,
    back: Boolean,
    modifier: Modifier = Modifier,
    frames: Int = 4,
    content: @Composable (T) -> Unit,
) {
    val reduced = LocalReducedMotion.current
    AnimatedContent(
        target,
        modifier,
        transitionSpec = {
            if (reduced) {
                EnterTransition.None togetherWith ExitTransition.None
            } else {
                // Material's shared axis: the new screen slides in a little from the side it comes from and fades
                val d = if (back) -1 else 1
                (fadeIn(tween(210, 90)) + slideInHorizontally(tween(300)) { d * it / 10 }) togetherWith
                    (fadeOut(tween(90)) + slideOutHorizontally(tween(300)) { -d * it / 10 })
            }
        },
        label = "redraw",
    ) { screen ->
        val leaving = transition.targetState == EnterExitState.PostExit
        Box(Modifier.fillMaxSize().then(if (leaving) Modifier.pointerInput(Unit) { swallowTouches() } else Modifier)) { content(screen) }
    }
}

// .blk's size on menu and data text
private val BLK = DpSize(10.dp, 16.dp)

// .blk: on for half of every second; off keeps its place
@Composable
fun Cursor(modifier: Modifier = Modifier, size: DpSize = BLK) {
    val ink = LocalLcd.current.ink
    Box(modifier.size(size).then(if (cursorOn()) Modifier.background(ink) else Modifier))
}

/*
 * A Material 3 button: filled for the screen's primary action, tonal for the rest. A disabled key
 * cannot take focus. [icon] draws in place of the label (arrows), which TalkBack still reads.
 */
@Composable
fun Key(
    label: String,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    enabled: Boolean = true,
    // VirtualKey, unless DESIGN.md's haptics table names another effect for what the key does
    haptic: Haptics.() -> Unit = { keyPress() },
    padding: Dp = 16.dp,
    icon: Sprite? = null,
    minHeight: Dp = Lcd.touch,
    onClick: () -> Unit,
) {
    val haptics = LocalHaptics.current
    val click = {
        haptics.haptic()
        onClick()
    }
    val m = modifier.heightIn(min = minHeight).semantics { if (icon != null) contentDescription = label }
    val pad = PaddingValues(horizontal = padding, vertical = 8.dp)
    val body: @Composable RowScope.() -> Unit = {
        CompositionLocalProvider(LocalLcd provides LocalLcd.current.copy(ink = LocalContentColor.current)) {
            if (icon != null) SpriteIcon(icon, 2.dp) else Text(label, MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
    // Keys packed in a grid (the keyboard) are squarer, as a keyboard's are
    val shape = if (padding < 8.dp) RoundedCornerShape(10.dp) else CircleShape
    if (primary) Button(click, m, enabled = enabled, shape = shape, contentPadding = pad, content = body)
    else FilledTonalButton(click, m, enabled = enabled, shape = shape, contentPadding = pad, content = body)
}

// The back arrow in the top bar: the same as the system Back, so a screen's BackHandler decides
@Composable
fun BackKey(modifier: Modifier = Modifier, enabled: Boolean = true) {
    val dispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    val haptics = LocalHaptics.current
    IconButton(
        onClick = {
            haptics.keyPress()
            dispatcher?.onBackPressed()
        },
        modifier = modifier.offset(x = (-12).dp),
        enabled = enabled,
    ) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = str(R.string.common_back)) }
}

// .top: 44dp, even when empty, so titles line up from screen to screen
@Composable
fun Top(content: @Composable RowScope.() -> Unit = {}) = Row(
    Modifier.fillMaxWidth().heightIn(min = Lcd.touch),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
    content = content,
)

/*
 * Setup's steps in the top bar, in place of `< BACK`: one LED per step, lit up to [at]. A step
 * that joins while the row shows (Controller, once Root finds several) blinks twice, then holds.
 */
@Composable
fun Steps(at: Int, of: Int, joins: Boolean = false) {
    // The count this row first drew; with [joins], a dot past it has just joined
    val first = remember { if (joins) of else Int.MAX_VALUE }
    val spoken = str(R.string.parts_step, at, of)
    Row(
        Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = spoken },
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (i in 0 until of) if (i >= first) JoiningDot() else LedDot(if (i < at) Led.ON else Led.OFF)
    }
}

// Off, on, off, on, 3 frames each, then it stays; with reduced motion it is simply there
@Composable
private fun JoiningDot() {
    val reduced = LocalReducedMotion.current
    var beat by remember { mutableIntStateOf(if (reduced) 3 else 0) }
    LaunchedEffect(Unit) {
        while (beat < 3) {
            delay(3L * FRAME_MS)
            beat++
        }
    }
    if (beat % 2 == 0) Box(Modifier.size(8.dp)) else LedDot(Led.OFF)
}

// A title types on, at typing speed, each time its screen is drawn
@Composable
fun Title(text: String) {
    Text(text, LcdType.title)
}

// A divider between a screen's sections
@Composable
fun Rule(modifier: Modifier = Modifier) = HorizontalDivider(modifier, color = MaterialTheme.colorScheme.outlineVariant)

// A short word beside data, as a small tonal badge
@Composable
fun Tag(text: String) = Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
    Ink(MaterialTheme.colorScheme.onSecondaryContainer) {
        Text(text, MaterialTheme.typography.labelMedium, Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
    }
}

// A consequence, on the error container
@Composable
fun Warn(text: String) = Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.errorContainer) {
    Ink(MaterialTheme.colorScheme.onErrorContainer) {
        Text(text, LcdType.data, Modifier.padding(horizontal = 16.dp, vertical = 12.dp))
    }
}

// Our Text and sprites draw in LocalLcd's ink; this sets it for [content]
@Composable
fun Ink(color: Color, ground: Color = LocalLcd.current.ground, content: @Composable () -> Unit) =
    CompositionLocalProvider(LocalLcd provides LocalLcd.current.copy(ground = ground, ink = color), LocalContentColor provides color, content = content)

enum class Led { OFF, ON, BUSY }

/*
 * .led: lit when the thing works, hollow when there is nothing, and while it works it blinks
 * twice in 1.2s, as lcd.css's led keyframes: off at 30-40% and 55-60%.
 */
@Composable
fun LedDot(led: Led) {
    val hidden = led == Led.BUSY && loop(1200) { it in 360 until 480 || it in 660 until 720 }
    val c = MaterialTheme.colorScheme
    val dot = Modifier.size(10.dp)
    when {
        hidden -> Box(dot)
        led == Led.OFF -> Box(dot.border(1.5.dp, c.outline, CircleShape))
        led == Led.BUSY -> Box(dot.background(c.tertiary, CircleShape))
        else -> Box(dot.background(c.primary, CircleShape))
    }
}

// The phone's codename, as adb shell's prompt shows it; no root needed to read it
val host = listOf(Build.DEVICE, Build.PRODUCT).firstOrNull { !it.isNullOrBlank() && it != "unknown" } ?: "localhost"

// One Enter's worth of a shell: the prompt, what is typed after it, and what that printed. Output
// that came as one piece ([block], check's report) types straight through, its beat only at the end
class ShellLine(val prompt: String, val typed: String = "", val out: List<String> = emptyList(), val block: Boolean = false)

/*
 * A shell session plays on the 40ms frame clock, one step a frame:
 * - a prompt appears at once, the cursor holds on it for a beat, then the command types at
 *   typing speed;
 * - Enter: the output types, 4 characters a frame with a beat between its lines, and the next
 *   prompt comes the moment the output ends;
 * - a session ends on a prompt with nothing typed, whose beat is the last step.
 */
private fun outSteps(line: String) = (line.length + 3) / 4

private fun ShellLine.steps() =
    LINE_PAUSE + typeSteps(typed.length) + out.sumOf(::outSteps) + if (block) 0 else LINE_PAUSE * (out.size - 1).coerceAtLeast(0)

fun List<ShellLine>.steps() = sumOf { it.steps() }

// The step at which line [i]'s command has typed: Enter, when its real work starts
fun List<ShellLine>.enterAt(i: Int) = take(i).steps() + LINE_PAUSE + typeSteps(this[i].typed.length)

// The terminal lines a session shows after [step] steps
fun List<ShellLine>.shownAt(step: Int): List<String> {
    val shown = mutableListOf<String>()
    var left = step
    for (line in this) {
        shown += line.prompt + line.typed.take(typedIn(left - LINE_PAUSE).coerceIn(0, line.typed.length))
        left -= LINE_PAUSE + typeSteps(line.typed.length)
        if (left < 0) return shown
        line.out.forEachIndexed { k, out ->
            if (k > 0 && !line.block) {
                left -= LINE_PAUSE
                if (left < 0) return shown
            }
            // A line shows once its first characters have typed, never as an empty bar
            if (left <= 0) return shown
            shown += out.take(4 * left)
            left -= outSteps(out)
            if (left < 0) return shown
        }
    }
    return shown
}

/*
 * A shell window: a light strip (the LED, what runs, and the phone's codename) over the
 * inverted terminal, inside one 2dp box. Root and Backend both use it.
 */
@Composable
fun Shell(label: String, led: Led, lines: List<String>, modifier: Modifier = Modifier) {
    val haptics = LocalHaptics.current
    // A typewriter: a tick on each frame that lands characters, none in the beat between lines.
    // A session that opens already typed starts from its count, so it stays quiet
    val chars = lines.sumOf { it.length }
    var last by remember { mutableIntStateOf(chars) }
    LaunchedEffect(chars) {
        if (chars > last) haptics.frequentTick()
        last = chars
    }
    ElevatedCard(modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
        Row(
            Modifier.fillMaxWidth().height(44.dp).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                LedDot(led)
                Text(label, LcdType.labelStrong)
            }
            Text(host, LcdType.mono)
        }
        Terminal(lines, Modifier.weight(1f).padding(start = 8.dp, end = 8.dp, bottom = 8.dp))
    }
}

// .kv: a label and its value. Facts nobody taps (.kv.fact) are 32dp, so long lists fit
@Composable
fun Kv(label: String, modifier: Modifier = Modifier, fact: Boolean = false, value: @Composable RowScope.() -> Unit) = Row(
    modifier.fillMaxWidth().heightIn(min = if (fact) 32.dp else Lcd.touch),
    horizontalArrangement = Arrangement.spacedBy(Lcd.tight),
    verticalAlignment = Alignment.CenterVertically,
) {
    Text(label, LcdType.label)
    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(Lcd.tight, Alignment.End), verticalAlignment = Alignment.CenterVertically, content = value)
}

// .grp: a bold heading over a group of facts
@Composable
fun Group(label: String) = Ink(MaterialTheme.colorScheme.primary) {
    Text(label, MaterialTheme.typography.titleSmall, Modifier.padding(top = 8.dp, bottom = 4.dp))
}

// .note: what a missing fact means, under its row
@Composable
fun Note(text: String) = Text(text, LcdType.data, Modifier.padding(bottom = 8.dp))

// The installer's "[+] ", "[-] " and "[!] "
private val GLYPH = Regex("^\\[.] ")

/*
 * .term: live output on a whole inverted panel, its newest line backlit with the cursor. It
 * fills from the top down like a terminal and, once full, keeps the newest line in view. A line
 * that starts with a glyph such as "[+]" puts it in the 28dp column, so wrapped text lines up
 * after it; any other line (a prompt, stderr) uses the whole width. Only the lines on screen
 * are composed, so a long log costs what a short one does.
 */
// [live] false is a document on the panel (a licence): no backlit line, no cursor. It is short and
// composed whole, so its scrollbar measures pixels; lines of a log are one row each, so counting
// them is exact, but a document's paragraphs differ in height and a count made its thumb jump
@Composable
fun Terminal(lines: List<String>, modifier: Modifier = Modifier, live: Boolean = true) {
    val c = MaterialTheme.colorScheme
    // A log opens on its newest line; scrolling there after the first frame showed the top first
    val list = rememberLazyListState(if (live) lines.lastIndex.coerceAtLeast(0) else 0)
    val page = rememberScrollState()
    Ink(c.onSurface, c.surfaceContainerHighest) {
        val state = if (live) list else page
        // Nothing to scroll is no Tab stop
        val panel = modifier.keyScroll(state, c.primary, enabled = state.canScrollForward || state.canScrollBackward)
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(c.surfaceContainerHighest)
        if (live) TerminalList(lines, list, c.primary, panel)
        else Column(panel.lcdScroll(page, inset = 0.dp).padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (line in lines) TerminalLine(line, newest = false, c.primary, mono = false)
        }
    }
}

@Composable
private fun TerminalList(lines: List<String>, list: LazyListState, cursor: Color, modifier: Modifier) {
    // Each new line is brought into view before the frame is measured, so a log filling from
    // empty never draws its top lines first (a scroll from an effect lands a frame late)
    val seen = remember { object { var size = -1; var last: String? = null } }
    SideEffect {
        if (lines.isNotEmpty() && (lines.size != seen.size || lines.last() != seen.last)) {
            seen.size = lines.size
            seen.last = lines.last()
            list.requestScrollToItem(lines.lastIndex)
        }
    }
    val ink = LocalLcd.current.ink
    LazyColumn(
        modifier
            // The scrollbar, by lines: what share of them is in view, and how far down the first is
            .drawWithContent {
                drawContent()
                val info = list.layoutInfo
                val total = info.totalItemsCount
                val seen = info.visibleItemsInfo.size
                if (seen in 1 until total) {
                    val first = list.firstVisibleItemIndex.toFloat()
                    // In the terminal's 10dp padding, 4dp from its edge, as every scrollbar
                    thumb(ink, size.width - 8.dp.toPx(), size.height, size.height * total / seen, first / (total - seen).coerceAtLeast(1))
                }
            }
            .padding(10.dp),
        state = list,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        itemsIndexed(lines) { i, line -> TerminalLine(line, i == lines.lastIndex, cursor) }
    }
}

@Composable
private fun TerminalLine(line: String, newest: Boolean, cursor: Color, mono: Boolean = true) {
    val glyph = GLYPH.find(line)?.value
    val c = MaterialTheme.colorScheme
    val style = if (mono) LcdType.mono else LcdType.data
    Ink(if (newest) c.onSecondaryContainer else c.onSurface) {
        Row(
            Modifier.fillMaxWidth()
                .then(if (newest) Modifier.clip(RoundedCornerShape(6.dp)).background(c.secondaryContainer) else Modifier)
                .padding(horizontal = 6.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (glyph != null) Text(glyph.trim(), style, Modifier.width(28.dp))
            Text(line.removePrefix(glyph.orEmpty()), style, cursor = newest)
        }
    }
}
