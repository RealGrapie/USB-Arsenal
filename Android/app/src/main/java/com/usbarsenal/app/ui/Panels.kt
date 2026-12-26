package com.usbarsenal.app.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Eject
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.usbarsenal.app.R
import com.usbarsenal.app.str
import com.usbarsenal.app.lcd.dashes
import com.usbarsenal.app.lcd.Inverted
import com.usbarsenal.app.lcd.Lcd
import com.usbarsenal.app.lcd.LcdType
import com.usbarsenal.app.lcd.LocalHaptics
import com.usbarsenal.app.lcd.LocalLcd
import com.usbarsenal.app.lcd.SpriteIcon
import com.usbarsenal.app.lcd.Sprites
import com.usbarsenal.app.lcd.focusOutline
import com.usbarsenal.app.lcd.focusTick
import com.usbarsenal.app.lcd.dashedRect
import com.usbarsenal.app.lcd.ghost
import com.usbarsenal.app.lcd.lcdClickable
import com.usbarsenal.app.lcd.loop
import com.usbarsenal.app.lcd.stepSpec

// The panels of the function screens, each named after its class in lcd.css

// What a LUN serves: [kind] is the mode the host sees (dvd, cdrom, disk), [access] ro or rw
data class DriveImage(val name: String, val size: String, val kind: String, val access: String)

/*
 * A LUN as a card: a header with the LED, the LUN and eject, over the disc (a pen drive for a
 * disk, padlocked when read-only), the file and `size · kind` with its access tag. Empty, a dimmed
 * disc says the tray is out. The body is the setup; the LED is what runs: it blinks while the host
 * is served, even with the pick ejected, is lit for a pick not served yet, and hollow with neither.
 */
@Composable
fun Drive(lun: Int, image: DriveImage?, serving: Boolean, onEject: () -> Unit, modifier: Modifier = Modifier) {
    val haptics = LocalHaptics.current
    val c = MaterialTheme.colorScheme
    val out = image == null
    OutlinedCard(modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
        Ink(c.onSurface, c.surfaceContainerHigh) {
            Row(
                Modifier.fillMaxWidth().height(48.dp).background(c.surfaceContainerHigh).padding(start = 16.dp, end = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LedDot(if (serving) Led.BUSY else if (out) Led.OFF else Led.ON)
                Text("LUN $lun", LcdType.labelStrong)
                Spacer(Modifier.weight(1f))
                if (image != null) {
                    IconButton({
                        haptics.gestureEnd()
                        onEject()
                    }) { Icon(Icons.Rounded.Eject, contentDescription = str(R.string.parts_eject)) }
                }
            }
        }
        Ink(c.onSurface, c.surface) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 100.dp).padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // The disc is a cd or dvd; a disk is a pen drive, locked when the host cannot write it
                val sprite = when {
                    image == null || image.kind != "disk" -> Sprites.Storage
                    image.access == "rw" -> Sprites.Stick
                    else -> Sprites.StickLocked
                }
                Box(
                    Modifier.size(56.dp).background(if (out) c.surfaceContainerHighest else c.primaryContainer, RoundedCornerShape(16.dp)).alpha(if (out) 0.5f else 1f),
                    contentAlignment = Alignment.Center,
                ) { Ink(if (out) c.onSurfaceVariant else c.onPrimaryContainer) { SpriteIcon(sprite, 3.dp) } }
                if (image != null) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Marquee(image.name, LcdType.labelStrong, Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            // A file outside the folder has no size to show here
                            Ink(c.onSurfaceVariant) { Text(listOf(image.size, image.kind).filter { it.isNotEmpty() }.joinToString(" · "), LcdType.data) }
                            Tag(image.access)
                        }
                    }
                } else {
                    Ink(c.onSurfaceVariant) { Text(str(R.string.m3_drive_empty), LcdType.data, Modifier.weight(1f)) }
                }
            }
        }
    }
}

// Files and the folder the list reads
@Composable
fun FilesHeader(path: String, modifier: Modifier = Modifier, label: String = str(R.string.parts_files)) = Row(
    modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, bottom = 4.dp),
    horizontalArrangement = Arrangement.spacedBy(Lcd.tight),
    verticalAlignment = Alignment.CenterVertically,
) {
    Ink(MaterialTheme.colorScheme.primary) { Text(label, MaterialTheme.typography.titleSmall) }
    // A path longer than the room left scrolls; it never wraps under the label
    Ink(MaterialTheme.colorScheme.onSurfaceVariant) { Marquee(path, LcdType.data, Modifier.weight(1f), end = true) }
}

/*
 * A file in the list: its name, the LUN that holds it as a tag, its size. The picked file is on
 * the secondary container. A file another LUN holds cannot be picked.
 */
@Composable
fun FileRow(name: String, size: String, lun: String?, selected: Boolean, onPick: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val haptics = LocalHaptics.current
    val c = MaterialTheme.colorScheme
    val ground = if (selected) c.secondaryContainer else LocalLcd.current.ground
    Ink(if (selected) c.onSecondaryContainer else c.onSurface, ground) {
        Row(
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(ground)
                .lcdClickable(interaction, outline = false, role = Role.RadioButton, enabled = lun == null) {
                    haptics.tick()
                    onPick()
                }
                .semantics { this.selected = selected }
                .heightIn(min = 52.dp)
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .alpha(if (lun == null) 1f else 0.6f),
            horizontalArrangement = Arrangement.spacedBy(Lcd.tight),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Marquee(name, LcdType.label, Modifier.weight(1f))
            if (lun != null) Tag(lun)
            Text(size, LcdType.data)
        }
    }
}

// A card with a header row, as Identity's profile draws it
@Composable
fun Panel(face: @Composable RowScope.() -> Unit, edge: Color = LocalLcd.current.ink, modifier: Modifier = Modifier, body: @Composable () -> Unit) {
    val c = MaterialTheme.colorScheme
    OutlinedCard(modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
        Ink(c.onSecondaryContainer, c.secondaryContainer) {
            Row(
                Modifier.fillMaxWidth().height(48.dp).background(c.secondaryContainer).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = face,
            )
        }
        Ink(c.onSurface, c.surface) { body() }
    }
}

// One end of the tether chain, its name left and its value right; the phone is highlighted
@Composable
fun Node(label: String, value: String? = null, inverted: Boolean = false) {
    val c = MaterialTheme.colorScheme
    val ground = if (inverted) c.primaryContainer else c.surfaceContainerLow
    Ink(if (inverted) c.onPrimaryContainer else c.onSurface, ground) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = Lcd.touch + 8.dp).background(ground, RoundedCornerShape(16.dp)).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, LcdType.labelStrong)
            if (value != null) Text(value, LcdType.data)
        }
    }
}

/*
 * .wire: a dashed 6dp line joining two nodes, a packet stepping along it (4 steps a 1.2s
 * loop, against the line when [up]) and what carries it to the right. Reduced motion, or a link
 * that is not [moving], holds the packet at its first step.
 */
@Composable
fun Wire(label: String, up: Boolean = false, moving: Boolean = true) {
    val ink = MaterialTheme.colorScheme.outline
    val packet = MaterialTheme.colorScheme.primary
    // A link that is down carries nothing: its packet rests
    val step = loop(1200, moving) { it * 4 / 1200 }
    Box(Modifier.fillMaxWidth().height(40.dp)) {
        Box(Modifier.padding(start = 44.dp).size(6.dp, 40.dp).dashes(ink))
        Box(
            Modifier
                .padding(start = 39.dp)
                .offset(y = (if (up) 32 - 8 * step else 8 * step).dp)
                .size(16.dp, 8.dp)
                .background(packet, RoundedCornerShape(4.dp)),
        )
        Text(label, LcdType.data, Modifier.padding(start = 66.dp, top = 10.dp))
    }
}

// A value under its label, for counters such as Tx and Rx
@Composable
fun ValueBox(label: String, value: String, modifier: Modifier = Modifier) = Column(
    modifier.background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(16.dp)).padding(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(Lcd.lines),
) {
    Ink(MaterialTheme.colorScheme.onSurfaceVariant) { Text(label, MaterialTheme.typography.labelMedium) }
    Text(value, LcdType.labelStrong)
}

// One line of text in a Material outlined field. The placeholder states the default
@Composable
fun Input(
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboard: KeyboardOptions = KeyboardOptions.Default,
    // false locks it: what it sets cannot change now, and its value stays readable
    enabled: Boolean = true,
    singleLine: Boolean = true,
) {
    OutlinedTextField(
        value,
        onChange,
        modifier.focusTick().fillMaxWidth(),
        enabled = enabled,
        textStyle = LcdType.label,
        placeholder = if (placeholder.isEmpty()) null else ({ androidx.compose.material3.Text(placeholder) }),
        singleLine = singleLine,
        keyboardOptions = keyboard,
        shape = RoundedCornerShape(12.dp),
    )
}

// .field: a label over its input
@Composable
fun Field(label: String, modifier: Modifier = Modifier, input: @Composable () -> Unit) = Column(
    modifier,
    verticalArrangement = Arrangement.spacedBy(6.dp),
) {
    Ink(MaterialTheme.colorScheme.onSurfaceVariant) { Text(label, MaterialTheme.typography.labelLarge) }
    input()
}
