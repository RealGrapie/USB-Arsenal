package com.usbarsenal.app.ui

import androidx.compose.foundation.background
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.text.style.TextAlign
import com.usbarsenal.app.lcd.stepSpec
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.MutableTransitionState
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.focusable
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.usbarsenal.app.R
import com.usbarsenal.app.str
import com.usbarsenal.app.lcd.dashes
import com.usbarsenal.app.lcd.Dither
import com.usbarsenal.app.lcd.FRAME_MS
import com.usbarsenal.app.lcd.Haptics
import com.usbarsenal.app.lcd.Inverted
import com.usbarsenal.app.lcd.Lcd
import com.usbarsenal.app.lcd.LcdType
import com.usbarsenal.app.lcd.LocalHaptics
import com.usbarsenal.app.lcd.LocalLcd
import com.usbarsenal.app.lcd.LocalReducedMotion
import com.usbarsenal.app.lcd.Pin
import com.usbarsenal.app.lcd.Sprite
import com.usbarsenal.app.lcd.SpriteIcon
import com.usbarsenal.app.lcd.Sprites
import com.usbarsenal.app.lcd.dashedRect
import com.usbarsenal.app.lcd.dither
import com.usbarsenal.app.lcd.ghost
import com.usbarsenal.app.lcd.lcdClickable
import com.usbarsenal.app.lcd.loop
import com.usbarsenal.app.lcd.shoulderStep
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import com.usbarsenal.app.lcd.focusOutline
import com.usbarsenal.app.lcd.focusTick

// The controls of the function screens, each named after its class in lcd.css

/*
 * .st: how far a line that does not fit has slid, 0 to 1, at [ms] into its 16s loop. One pass
 * is 8s, then it comes back: it holds for the first and last 20% of a pass and crosses the
 * middle 60% in 32 steps.
 */
fun marqueeAt(ms: Int): Float {
    val pass = if (ms < 8_000) ms else 16_000 - ms
    return floor(((pass / 8_000f - 0.2f) / 0.6f).coerceIn(0f, 1f) * 32) / 32
}

// Text that does not fit scrolls to show its end (Material's marquee); text that fits stays still, at [end] or the start
@Composable
fun Marquee(text: String, style: TextStyle, modifier: Modifier = Modifier, end: Boolean = false) {
    val reduced = LocalReducedMotion.current
    Box(modifier.clipToBounds(), contentAlignment = if (end) Alignment.CenterEnd else Alignment.CenterStart) {
        Text(
            text, style,
            if (reduced) Modifier else Modifier.basicMarquee(iterations = Int.MAX_VALUE, initialDelayMillis = 1600, repeatDelayMillis = 2400),
            maxLines = 1,
        )
    }
}

// margin: 0 -10px. A list reaches past the gutter while its text stays on the gutter
fun Modifier.bleed(by: Dp) = layout { measurable, constraints ->
    // An unbounded width has no edge to reach past
    val extra = if (constraints.hasBoundedWidth) 2 * by.roundToPx() else 0
    val placeable = measurable.measure(
        constraints.copy(minWidth = constraints.minWidth + extra, maxWidth = constraints.maxWidth + extra),
    )
    layout(placeable.width - extra, placeable.height) { placeable.place(-extra / 2, 0) }
}

/*
 * One choice of several, as a Material segmented button row. L1 and R1 step through the first
 * [steps] options while focus is inside.
 */
@Composable
fun Segs(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    cell: Dp? = null,
    steps: Int = options.size,
    // An option the kernel cannot honour: disabled, never picked, skipped by L1 and R1
    enabled: (Int) -> Boolean = { true },
    // What TalkBack says for an option whose printed label is only a mark
    spoken: (Int) -> String? = { null },
) {
    val haptics = LocalHaptics.current
    fun pick(i: Int) {
        if (i == selected || i !in options.indices || !enabled(i)) return
        haptics.tick()
        onSelect(i)
    }
    SingleChoiceSegmentedButtonRow(
        modifier.shoulderStep { d -> nextEnabled(selected, d, steps, enabled)?.let(::pick) },
    ) {
        options.forEachIndexed { i, label ->
            SegmentedButton(
                selected = i == selected,
                onClick = { pick(i) },
                shape = SegmentedButtonDefaults.itemShape(i, options.size),
                enabled = enabled(i),
                modifier = (if (cell != null) Modifier.width(cell) else Modifier.weight(1f))
                    .focusTick()
                    .semantics { spoken(i)?.let { contentDescription = it } },
                icon = {},
                label = { androidx.compose.material3.Text(label, maxLines = 1, style = MaterialTheme.typography.labelLarge) },
            )
        }
    }
}

// The next option a shoulder key lands on from [from], stepping by [d] past the ghosted ones
fun nextEnabled(from: Int, d: Int, steps: Int, enabled: (Int) -> Boolean): Int? =
    generateSequence(from + d) { it + d }.takeWhile { it in 0 until steps }.firstOrNull(enabled)

// .luns: 0 to 7, then + to add one while there are fewer than eight. L1 and R1 never land on +
@Composable
fun LunStrip(count: Int, selected: Int, onSelect: (Int) -> Unit, onAdd: () -> Unit, modifier: Modifier = Modifier) {
    val options = List(count) { "$it" } + if (count < 8) listOf("+") else emptyList()
    Segs(options, selected, { if (it == count) onAdd() else onSelect(it) }, modifier, cell = Lcd.lunCell, steps = count, spoken = { if (it == count) str(R.string.parts_lun_add) else str(R.string.parts_lun, it) })
}

/*
 * One function on or off, as a Material switch. A function this kernel lacks is disabled. [held]
 * keeps it where it is and dims it, but it keeps focus and takes no flip (a command running, a
 * value not read yet). The thumb moves on the tap and shows that flip while the command holds the
 * switch; then it shows what is really on, so a failure snaps it back under the error shake.
 */
@Composable
// [asks]: a sheet confirms the flip first, so the thumb stays until [on] really changes
fun Dip(on: Boolean, onToggle: (Boolean) -> Unit, label: String, modifier: Modifier = Modifier, enabled: Boolean = true, held: Boolean = false, asks: Boolean = false) {
    val haptics = LocalHaptics.current
    // The flip asked for, until [on] changes or the hold it caused lifts
    var flipped by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(on) { flipped = null }
    LaunchedEffect(held) { if (!held) flipped = null }
    val shown = flipped ?: on
    Switch(
        checked = shown && enabled,
        onCheckedChange = {
            if (held) return@Switch
            if (asks) {
                haptics.keyPress()
            } else {
                flipped = !on
                haptics.toggle(!on)
            }
            onToggle(!on)
        },
        modifier = modifier
            .focusTick()
            .alpha(if (held && enabled) 0.6f else 1f)
            .semantics { contentDescription = label },
        enabled = enabled,
        thumbContent = if (shown && enabled) ({ Icon(Icons.Rounded.Check, null, Modifier.size(SwitchDefaults.IconSize)) }) else null,
    )
}

/*
 * One value from a few dozen steps: the label, a Material slider that snaps to each step, then the
 * value. D-pad Left and Right step it.
 */
@Composable
fun Slider(label: String, value: Int, range: IntRange, text: String, onChange: (Int) -> Unit, modifier: Modifier = Modifier) {
    val haptics = LocalHaptics.current
    val current by rememberUpdatedState(value)
    val change by rememberUpdatedState(onChange)
    fun set(next: Int) {
        val v = next.coerceIn(range)
        if (v == current) return
        haptics.tick()
        change(v)
    }
    Row(
        modifier.fillMaxWidth().heightIn(min = Lcd.touch),
        horizontalArrangement = Arrangement.spacedBy(Lcd.tight),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, LcdType.label)
        androidx.compose.material3.Slider(
            value = value.toFloat(),
            onValueChange = { set(it.roundToInt()) },
            modifier = Modifier.weight(1f).shoulderStep { set(current + it) }.focusTick().semantics { contentDescription = label; stateDescription = text },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            steps = (range.last - range.first - 1).coerceAtLeast(0),
        )
        Box(Modifier.width(52.dp), contentAlignment = Alignment.CenterEnd) { Text(text, LcdType.data) }
    }
}

/*
 * A page that cannot be used yet: it stays drawn under a scrim that takes every touch, with a card
 * holding [pin] and [text] over it. Nothing behind takes focus while it shows (SheetsOpen), and Back
 * still leaves. No key: what it asks for is done elsewhere.
 */
@Composable
fun Shade(text: String, light: Boolean = false, pin: @Composable () -> Unit) {
    DisposableEffect(Unit) {
        SheetsOpen.count++
        onDispose { SheetsOpen.count-- }
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f))
            .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } } },
        contentAlignment = Alignment.Center,
    ) {
        ElevatedCard(Modifier.padding(horizontal = 36.dp), shape = RoundedCornerShape(28.dp)) {
            Column(
                Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Ink(MaterialTheme.colorScheme.primary) { pin() }
                Text(text, LcdType.labelStrong.copy(textAlign = TextAlign.Center))
            }
        }
    }
}

/*
 * A function on Home, as a card: its icon, name and two status lines open the function; the switch
 * beside them flips it. A function this kernel lacks keeps its card, dimmed, its switch disabled,
 * its lines saying why.
 */
@Composable
fun FunctionRow(
    icon: Sprite,
    label: String,
    line1: String,
    line2: String,
    on: Boolean,
    onToggle: (Boolean) -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    available: Boolean = true,
    // false holds the switch where it is (a command running, the backend needing attention)
    enabled: Boolean = available,
    // a flip is asked about first, so the switch moves only once it is confirmed
    asks: Boolean = false,
) {
    val open = remember { MutableInteractionSource() }
    val haptics = LocalHaptics.current
    val c = MaterialTheme.colorScheme
    Surface(
        modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = if (on) c.secondaryContainer else c.surfaceContainerLow,
    ) {
        Ink(if (on) c.onSecondaryContainer else c.onSurface, if (on) c.secondaryContainer else c.surfaceContainerLow) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = Lcd.row).padding(end = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(Lcd.tight),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    Modifier.weight(1f).lcdClickable(open, outline = false, role = Role.Button) {
                        haptics.keyPress()
                        onOpen()
                    }.padding(start = 16.dp, top = 14.dp, bottom = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(44.dp).background(if (on) c.primary else c.secondaryContainer, CircleShape).alpha(if (available) 1f else 0.38f),
                        contentAlignment = Alignment.Center,
                    ) { Ink(if (on) c.onPrimary else c.onSecondaryContainer) { SpriteIcon(icon, 2.dp) } }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(label, LcdType.labelStrong, Modifier.clearAndSetSemantics { contentDescription = label })
                        Ink(LocalLcd.current.ink.copy(alpha = 0.75f)) {
                            Marquee(line1, LcdType.data, Modifier.fillMaxWidth())
                            Marquee(line2, LcdType.data, Modifier.fillMaxWidth())
                        }
                    }
                }
                Dip(on, onToggle, label, enabled = available, held = !enabled, asks = asks)
            }
        }
    }
}

/*
 * A tonal line that is a key: the attention key and the fault line, on the error container. Null
 * [onClick] leaves it a line nobody can press.
 */
@Composable
private fun InvertedKey(
    onClick: (() -> Unit)?,
    modifier: Modifier,
    alignment: Alignment.Vertical,
    content: @Composable RowScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val haptics = LocalHaptics.current
    val c = MaterialTheme.colorScheme
    Surface(modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = c.errorContainer) {
        Ink(c.onErrorContainer, c.errorContainer) {
            Row(
                Modifier.fillMaxWidth()
                    .lcdClickable(interaction, outline = false, role = Role.Button, enabled = onClick != null) {
                        haptics.keyPress()
                        onClick?.invoke()
                    }
                    .heightIn(min = Lcd.touch).padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = alignment,
                content = content,
            )
        }
    }
}

// Home's one line about the backend: the state on the left, the fix on the right; it opens the fix
@Composable
fun Alert(label: String, fix: String, onClick: () -> Unit, modifier: Modifier = Modifier) =
    InvertedKey(onClick, modifier, Alignment.CenterVertically) {
        Icon(Icons.Rounded.Warning, null)
        Text(label, LcdType.labelStrong, Modifier.weight(1f))
        Text(fix, MaterialTheme.typography.labelLarge)
    }

// A big way into a screen: an elevated card with the icon, the name, one line and a chevron
@Composable
fun Card(label: String, line: String, icon: Sprite, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val haptics = LocalHaptics.current
    val c = MaterialTheme.colorScheme
    ElevatedCard(modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
        Ink(c.onSurface, c.surfaceContainerLow) {
            Row(
                Modifier.fillMaxWidth()
                    .lcdClickable(interaction, outline = false, role = Role.Button) {
                        haptics.keyPress()
                        onOpen()
                    }
                    .heightIn(min = 96.dp).padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(56.dp).background(c.primaryContainer, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                    Ink(c.onPrimaryContainer) { SpriteIcon(icon, 3.dp) }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(label, LcdType.labelStrong)
                    Ink(c.onSurfaceVariant) { Text(line, LcdType.data) }
                }
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = c.onSurfaceVariant)
            }
        }
    }
}

// A key-value row that opens something (Identity, Source). Its value scrolls when it does not fit
@Composable
fun LinkRow(label: String, value: String, onClick: (() -> Unit)?, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val haptics = LocalHaptics.current
    Box(
        modifier.bleed(8.dp).clip(RoundedCornerShape(12.dp)).lcdClickable(interaction, outline = false, role = Role.Button, enabled = onClick != null) {
            haptics.keyPress()
            onClick?.invoke()
        },
    ) {
        Kv(label, Modifier.padding(horizontal = 8.dp)) {
            Ink(MaterialTheme.colorScheme.onSurfaceVariant) { Marquee(value, LcdType.data, Modifier.weight(1f), end = true) }
            if (onClick != null) Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/*
 * A choice from a list: a LinkRow names the choice, and opens this sheet of rows, the chosen
 * one highlighted. With nothing to choose, one line says why.
 */
@Composable
// [detail] is a fact shown at each option's right (a controller's state)
fun ChoiceSheet(
    open: Boolean,
    title: String,
    options: List<String>,
    chosen: String,
    empty: String,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
    detail: (String) -> String = { "" },
) =
    Sheet(open, onDismiss) {
        Text(title, MaterialTheme.typography.titleLarge)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (options.isEmpty()) Text(empty, LcdType.data, Modifier.padding(horizontal = 10.dp, vertical = 12.dp))
            options.forEach { FileRow(it, detail(it), null, selected = it == chosen, onPick = { onPick(it) }) }
        }
    }

/*
 * How many sheets are open. Screen keeps focus out of its content while any is: after a touch
 * nothing holds focus, and the first key would otherwise land on a control behind the scrim.
 */
object SheetsOpen {
    var count by mutableIntStateOf(0)
}

/*
 * .sheet and .scrim: a short task over the screen. The screen behind is dithered, so it reads
 * as unavailable, and takes no touch; the sheet rises from the bottom in 4 frames (the scrim
 * on the first) and Back or [onDismiss] plays it in reverse. Its ground reaches under the
 * navigation bar.
 */
@Composable
fun Sheet(
    open: Boolean,
    onDismiss: () -> Unit,
    entry: FocusRequester? = null,
    // The keys: pinned under the body, so they stay above the keyboard while the body scrolls
    footer: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    // While it is open, Screen lets no focus into the screen behind (see SheetsOpen)
    DisposableEffect(open) {
        if (open) SheetsOpen.count++
        onDispose { if (open) SheetsOpen.count-- }
    }
    val state = remember { MutableTransitionState(false) }
    state.targetState = open
    if (!state.currentState && !state.targetState) return
    val reduced = LocalReducedMotion.current
    val risen by rememberTransition(state, label = "sheet").animateFloat({ if (reduced) snap() else tween(300, easing = FastOutSlowInEasing) }, label = "rise") { if (it) 1f else 0f }
    BackHandler(enabled = open, onBack = onDismiss)
    // The scrim's gesture outlives a recomposition; it has to call the newest onDismiss
    val dismiss by rememberUpdatedState(onDismiss)
    val handle = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
    // Keys and pads work the sheet alone: focus moves into it as it opens and cannot leave for
    // the screen behind the scrim, where Enter would press something unseen. It lands on
    // [entry], a key, so no field raises the keyboard unasked. After a touch no key can take
    // focus, so the sheet itself holds it, and the next key steps to its first control
    val group = remember { FocusRequester() }
    // Moved after the focus change that asked for it has been cancelled, never inside it
    var wraps by remember { mutableIntStateOf(0) }
    val focusManager = LocalFocusManager.current
    LaunchedEffect(wraps) {
        if (wraps == 0) return@LaunchedEffect
        runCatching { group.requestFocus() }
        focusManager.moveFocus(FocusDirection.Enter)
    }
    // Closed, focus goes back to the key that opened it (ReturnFocus)
    var from by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(open) {
        if (open) {
            from = ReturnFocus.focused
            withFrameMillis {}
            runCatching { if (entry?.requestFocus(FocusDirection.Enter) != true) group.requestFocus() }
        } else if (from != null) {
            // A Back that left with it (Discard, Apply) is already taking focus somewhere
            if (ReturnFocus.returning == null) ReturnFocus.returning = from
            from = null
        }
    }
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f * risen)).pointerInput(Unit) { detectTapGestures { dismiss() } })
        /*
         * The sheet is drawn beside Screen, not in it, so Screen's keyboard padding never reaches
         * it: it pads for the keyboard itself (safeDrawing, the bars, cutout and keyboard as one,
         * so nothing counts twice), and a tall sheet stops under the status bar. Its body shrinks and
         * scrolls in what is left, which brings the focused field into view above the keys
         */
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
                .fillMaxWidth()
                .layout { measurable, constraints ->
                    val p = measurable.measure(constraints)
                    layout(p.width, p.height) { p.place(0, ((1 - risen) * p.height).roundToInt()) }
                }
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                // The drag handle, Material's 32x4 pill
                .drawBehind {
                    drawRoundRect(
                        handle,
                        topLeft = Offset((size.width - 32.dp.toPx()) / 2, 16.dp.toPx()),
                        size = Size(32.dp.toPx(), 4.dp.toPx()),
                        cornerRadius = CornerRadius(2.dp.toPx()),
                    )
                }
                .pointerInput(Unit) { detectTapGestures {} }
                // safeDrawing holds the keyboard too; the sides keep clear of a landscape cutout and bar
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                .padding(start = 24.dp, end = 24.dp, top = 36.dp, bottom = 24.dp)
                .focusRequester(group)
                .focusProperties {
                    onExit = {
                        if (open) {
                            cancelFocusChange()
                            // Tab past the last control comes round to the first, as it does on a screen.
                            // ponytail: Shift+Tab stops at the first; wrapping to the last needs every sheet's last control
                            if (requestedFocusDirection == FocusDirection.Next) wraps++
                        }
                    }
                }
                .focusable(),
            verticalArrangement = Arrangement.spacedBy(Lcd.section),
        ) {
            Ink(MaterialTheme.colorScheme.onSurface, MaterialTheme.colorScheme.surfaceContainerLow) {
                Column(
                    Modifier.weight(1f, fill = false).lcdScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(Lcd.section),
                    content = content,
                )
            }
            footer?.let { KeyRow(it) }
        }
    }
}

// Work long enough to wait on, in whole tenths
@Composable
fun Cells(tenths: Int, modifier: Modifier = Modifier) =
    LinearProgressIndicator(progress = { tenths / 10f }, modifier.fillMaxWidth().height(8.dp), drawStopIndicator = {})

// Who holds the port, as the bottom bar shows it
sealed interface Port {
    data class Bound(val udc: String) : Port

    // [command] is what is running, in a few words
    data class Replugging(val command: String) : Port

    data class Stopping(val command: String) : Port

    // A command that changes the gadget without a replug: the host keeps every function
    data class Applying(val command: String) : Port

    data class Android(val detail: String = "") : Port
}

// What the bar's row says for a while after a command fails; the fault itself is the fault line
private data object Failed

private val Port.busy get() = this is Port.Replugging || this is Port.Stopping || this is Port.Applying

/*
 * Home's bottom bar: a tonal surface flush to the screen edges, its ground reaching under the
 * navigation bar. One height in every state, so nothing above it moves: what holds the port and
 * its key: Start while Android has the port, else Stop all. [binds] counts the times the port left
 * Android (the app thuds for those, so a replug ending here only ticks); [failed] counts failed
 * commands, each one showing Failed for 2.4s or until the next command starts.
 */
@Composable
// [onStart]: what the key starts while Android holds the port, null with nothing picked;
// [working]: a command runs, which holds Stop all even where the bar still says Bound
fun BottomBar(port: Port, onStopAll: () -> Unit, onStart: (() -> Unit)?, modifier: Modifier, binds: Int, failed: Int, working: Boolean = false) {
    val haptics = LocalHaptics.current
    // A failure from before the bar was drawn (Home opened again) is not played
    var seenFails by remember { mutableIntStateOf(failed) }
    var failing by remember { mutableStateOf(false) }
    LaunchedEffect(failed) {
        if (failed <= seenFails) return@LaunchedEffect
        seenFails = failed
        failing = true
        delay(BONK_MS)
        failing = false
    }
    val busy = port.busy
    // The next command ends the failure, so a short one never brings Failed back after it
    LaunchedEffect(busy) { if (busy) failing = false }
    // A replug that ends bound ticks; a real bind already thudded, from the app
    var seenBinds by remember { mutableIntStateOf(binds) }
    // Applying keeps the link, so it is still bound; a bar drawn while bound does not tick
    val bound = port is Port.Bound || port is Port.Applying
    var wasBound by remember { mutableStateOf(bound) }
    LaunchedEffect(bound) {
        if (bound && !wasBound && binds <= seenBinds) haptics.tick()
        wasBound = bound
        seenBinds = binds
    }
    val row: Any = if (failing && !busy) Failed else port
    val c = MaterialTheme.colorScheme
    Surface(modifier.fillMaxWidth(), color = c.surfaceContainer, shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)) {
        Ink(c.onSurface, c.surfaceContainer) {
            Row(
                Modifier
                    .fillMaxWidth()
                    // Its content keeps clear of the navigation bar and a landscape cutout
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                    .padding(start = 20.dp, end = 16.dp, top = 16.dp, bottom = 16.dp)
                    .heightIn(min = Lcd.touch + 8.dp),
                horizontalArrangement = Arrangement.spacedBy(Lcd.tight),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val (word, detail) = when (row) {
                    is Port.Bound -> str(R.string.parts_port_bound) to row.udc
                    is Port.Replugging -> str(R.string.parts_port_replugging) to row.command
                    is Port.Stopping -> str(R.string.parts_port_stopping) to row.command
                    is Port.Applying -> str(R.string.parts_port_applying) to row.command
                    Failed -> str(R.string.parts_port_failed) to ""
                    is Port.Android -> str(R.string.parts_port_android) to row.detail
                    else -> str(R.string.parts_port_android) to ""
                }
                Box(
                    Modifier.size(40.dp).background(
                        when (row) {
                            is Port.Bound -> c.primary
                            Failed -> c.error
                            else -> c.secondaryContainer
                        },
                        CircleShape,
                    ),
                    contentAlignment = Alignment.Center,
                ) {
                    when (row) {
                        is Port.Replugging, is Port.Stopping, is Port.Applying -> CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.5.dp, color = c.onSecondaryContainer)
                        is Port.Bound -> Icon(Icons.Rounded.Usb, null, tint = c.onPrimary)
                        Failed -> Icon(Icons.Rounded.ErrorOutline, null, tint = c.onError)
                        else -> Icon(Icons.Rounded.PhoneAndroid, null, tint = c.onSecondaryContainer)
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(word, LcdType.labelStrong)
                    // The key and the icon set the row's height, so a missing detail does not move it
                    if (detail.isNotEmpty()) Ink(c.onSurfaceVariant) { Marquee(detail, LcdType.data, Modifier.fillMaxWidth()) }
                }
                // With Android: Start, live once something is picked. Otherwise Stop all, live
                // whenever the gadget really is bound, Failed showing or not
                if (port is Port.Android) {
                    Key(str(R.string.parts_start), Modifier.widthIn(min = 120.dp), primary = true, enabled = onStart != null, onClick = { onStart?.invoke() })
                } else {
                    Key(str(R.string.parts_stop_all), Modifier.widthIn(min = 120.dp), primary = true, enabled = port is Port.Bound && !working, haptic = { gestureEnd() }, onClick = onStopAll)
                }
            }
        }
    }
}

// How long a failure shows in the bar
private const val BONK_MS = 2400L

/*
 * The error shake: Reject, and the element steps 2dp left, 2dp right and home, a frame each.
 * Reduced motion keeps the haptic and drops the movement.
 */
class Shake internal constructor(private val haptics: Haptics) {
    internal var count by mutableIntStateOf(0)

    fun fire() {
        haptics.reject()
        count++
    }
}

@Composable
fun rememberShake(): Shake {
    val haptics = LocalHaptics.current
    return remember(haptics) { Shake(haptics) }
}

// ponytail: composed{} as lcdClickable is; a Modifier.Node if a list of shaking rows ever shows it in a trace
fun Modifier.shake(shake: Shake): Modifier = composed {
    val reduced = LocalReducedMotion.current
    var dx by remember { mutableIntStateOf(0) }
    LaunchedEffect(shake.count) {
        if (shake.count == 0 || reduced) return@LaunchedEffect
        for (x in intArrayOf(-2, 2, 0)) {
            dx = x
            if (x != 0) delay(FRAME_MS.toLong())
        }
    }
    offset { IntOffset(dx.dp.roundToPx(), 0) }
}

/*
 * A failed command, under the element acted on: stderr's last line (up to three lines) and a Log
 * label. It is a key that opens Log, and it stays until the next action.
 */
@Composable
fun Fault(message: String, onLog: (() -> Unit)?, modifier: Modifier = Modifier) = InvertedKey(onLog, modifier, Alignment.Top) {
    Icon(Icons.Rounded.ErrorOutline, null)
    Text(message, LcdType.data, Modifier.weight(1f), maxLines = 3)
    // The label says where it leads; a fault with nothing to open does not promise it
    if (onLog != null) Text(str(R.string.common_log), MaterialTheme.typography.labelLarge)
}
