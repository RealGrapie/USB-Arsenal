package com.usbarsenal.app.lcd

import androidx.compose.foundation.Canvas
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.Eject
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import kotlin.math.floor
import kotlin.math.max

// A bitmap written as rows of '#' (lit) and '.' (unlit), turned into one path of 1x1 cells
class Sprite(rows: List<String>) {
    // The Material symbol drawn in its place; a sprite without one (Pin) keeps its pixels
    var icon: ImageVector? = null
    val width = rows.maxOf { it.length }
    val height = rows.size
    internal val path = Path().apply {
        rows.forEachIndexed { y, row ->
            var x = 0
            while (x < row.length) {
                if (row[x] != '#') {
                    x++
                    continue
                }
                val start = x
                while (x < row.length && row[x] == '#') x++
                addRect(Rect(start.toFloat(), y.toFloat(), x.toFloat(), y + 1f))
            }
        }
    }
}

/*
 * One sprite pixel is [cell] dp, rounded down to whole device pixels so every edge lands on a
 * pixel boundary. The leftover is split around the sprite.
 */
@Composable
fun SpriteIcon(sprite: Sprite, cell: Dp, modifier: Modifier = Modifier) {
    val color = LocalLcd.current.ink
    sprite.icon?.let {
        // The pixel cell said how big the sprite was meant to read; Material icons come in these sizes
        val size = when {
            cell <= 2.dp -> 24.dp
            cell <= 3.dp -> 32.dp
            cell <= 4.dp -> 40.dp
            else -> 56.dp
        }
        Icon(it, contentDescription = null, modifier.size(size), tint = color)
        return
    }
    Canvas(modifier.size(cell * sprite.width, cell * sprite.height)) {
        val px = max(1f, floor(cell.toPx()))
        val left = floor((size.width - px * sprite.width) / 2)
        val top = floor((size.height - px * sprite.height) / 2)
        translate(left, top) {
            scale(px, pivot = Offset.Zero) { drawPath(sprite.path, color) }
        }
    }
}

// Pin, eyes open. The 2.6s loop shuts them twice, as lcd.css's .shut does at 70-76% and 84-90%
@Composable
fun Pin(cell: Dp, modifier: Modifier = Modifier) {
    val shut = loop(2600) { it in 1820 until 1976 || it in 2184 until 2340 }
    SpriteIcon(if (shut) Sprites.PinBlink else Sprites.Pin, cell, modifier)
}

// Bitmaps from DESIGN.md and the Pixel kit screen (docs/developer/design/screens/Kit.dc.html)
object Sprites {
    private val pinTop = listOf("...##########...", "...#........#...")
    private val pinBody = listOf(
        "..############..",
        ".##############.",
        ".##############.",
        ".######..######.",
        ".##############.",
        ".##############.",
        "..############..",
        "....##.##.##....",
        "....##.##.##....",
        "...###.##.###...",
        ".......##.......",
        ".......####.....",
        "..........##....",
    )

    val Pin = Sprite(pinTop + listOf("...#.##..##.#...", "...#.##..##.#...", "...#........#...") + pinBody)
    val PinBlink = Sprite(pinTop + listOf("...#........#...", "...#.##..##.#...", "...#........#...") + pinBody)

    // Plugged in (^ ^) and after running into the port (x x), in the bottom bar
    val PinHappy = Sprite(pinTop + listOf("...#.#....#.#...", "...##.#..#.##...", "...#........#...") + pinBody)
    val PinDizzy = Sprite(pinTop + listOf("...##.#..#.##...", "...#.#....#.#...", "...##.#..#.##...") + pinBody)

    // No root: a tear under each eye
    val PinSad = Sprite(pinTop + listOf("...#.##..##.#...", "...#.#....#.#...", "...#........#...") + pinBody)

    val Storage = Sprite(
        listOf(
            ".....######.....",
            "...##......##...",
            "..#.#........#..",
            ".#.##.........#.",
            ".#....####....#.",
            "#....#....#....#",
            "#...#......#...#",
            "#...#..##..#...#",
            "#...#..##..#...#",
            "#...#......#...#",
            "#....#....#....#",
            ".#....####....#.",
            ".#............#.",
            "..#..........#..",
            "...##......##...",
            ".....######.....",
        ),
    )

    // A disk: a pen drive, Pin's plug on a wider body. Read-only hangs a padlock off its corner,
    // so both are 18 rows and sit at one height in the drive
    val Stick = Sprite(
        listOf(
            "...##########...",
            "...#........#...",
            "...#.##..##.#...",
            "...#.##..##.#...",
            ".##############.",
            ".#............#.",
            ".#............#.",
            ".#............#.",
            ".#..########..#.",
            ".#............#.",
            ".#............#.",
            ".#............#.",
            ".#............#.",
            ".#............#.",
            ".#............#.",
            ".##############.",
            "................",
            "................",
        ),
    )

    val StickLocked = Sprite(
        listOf(
            "...##########...",
            "...#........#...",
            "...#.##..##.#...",
            "...#.##..##.#...",
            ".##############.",
            ".#............#.",
            ".#............#.",
            ".#............#.",
            ".#..########..#.",
            ".#..............",
            ".#........#####.",
            ".#........#...#.",
            ".#.......#######",
            ".#.......#######",
            ".#.......##...##",
            ".#######.###.###",
            ".........#######",
            ".........#######",
        ),
    )

    val Tether = Sprite(
        listOf(
            "################",
            "#..............#",
            "#..##..##..##..#",
            "#..##..##..##..#",
            "#..............#",
            "#..............#",
            "#..............#",
            "#..............#",
            "###..........###",
            "..#..........#..",
            "..#..........#..",
            "..###......###..",
            "....#......#....",
            "....########....",
        ),
    )

    val Hid = Sprite(
        listOf(
            "###############",
            "#.............#",
            "#.#.#.#.#.#.#.#",
            "#.............#",
            "#..#.#.#.#.#..#",
            "#.............#",
            "#.#..#####..#.#",
            "#.............#",
            "###############",
        ),
    )

    val Usb = Sprite(
        listOf(
            ".......#.......",
            "......###......",
            ".....#####.....",
            ".......#....###",
            "..##...#....###",
            ".####..#....###",
            ".####..#.....#.",
            "..##...#.....#.",
            "...#...#....#..",
            "....#..#...#...",
            ".....#.#..#....",
            "......###......",
            ".......#.......",
            "......###......",
            ".....#####.....",
            "......###......",
        ),
    )

    val Eject = Sprite(
        listOf(
            ".....##.....",
            "....####....",
            "...######...",
            "..########..",
            ".##########.",
            "############",
            "............",
            "............",
            "############",
            "############",
        ),
    )

    // The empty storage screen's question, beside Pin
    val Question = Sprite(listOf("..#####..", ".##...##.", "......##.", ".....##..", "....##...", "....##...", ".........", "....##...", "....##..."))

    // Quacky's: a rubber duck facing left, eye, beak, wing and feet
    val Duck = Sprite(
        listOf(
            "....####........",
            "...######.......",
            "...#.#####......",
            "##########......",
            ".#########......",
            "...######.......",
            "....####......#.",
            "..############.#",
            ".##############.",
            ".###.......####.",
            ".####.....#####.",
            "..############..",
            "...##########...",
            "................",
            "....##...##.....",
            "...###..###.....",
        ),
    )

    // Keys + mouse's arrow keys
    val ArrowUp = Sprite(listOf("...#...", "..###..", ".#####.", "#######", "..###..", "..###..", "..###.."))
    val ArrowRight = Sprite(listOf("...#...", "...##..", "######.", "#######", "######.", "...##..", "...#..."))
    val ArrowDown = Sprite(listOf("..###..", "..###..", "..###..", "#######", ".#####.", "..###..", "...#..."))
    val ArrowLeft = Sprite(listOf("...#...", "..##...", ".######", "#######", ".######", "..##...", "...#..."))

    val Spark = Sprite(listOf("...#...", ".......", "...#...", "#.###.#", "...#...", ".......", "...#..."))

    // The trackpad's way into full screen and back out: corners out, corners in
    val Expand = Sprite(listOf("###...###", "#.......#", "#.......#", ".........", ".........", ".........", "#.......#", "#.......#", "###...###"))
    val Collapse = Sprite(listOf("..#...#..", "..#...#..", "###...###", ".........", ".........", ".........", "###...###", "..#...#..", "..#...#.."))

    // The slider's thumb: a round dot on the pixel grid
    val Dot = Sprite(
        listOf(
            "....######....",
            "..##########..",
            ".############.",
            ".############.",
            "##############",
            "##############",
            "##############",
            "##############",
            "##############",
            "##############",
            ".############.",
            ".############.",
            "..##########..",
            "....######....",
        ),
    )

    val Pointer = Sprite(
        listOf(
            "#.......",
            "##......",
            "###.....",
            "####....",
            "#####...",
            "######..",
            "#######.",
            "####....",
            "##.##...",
            "#..##...",
            "....##..",
            "....##..",
        ),
    )

    init {
        Storage.icon = Icons.Rounded.Album
        Stick.icon = Icons.Rounded.Usb
        StickLocked.icon = Icons.Rounded.Lock
        Tether.icon = Icons.Rounded.SettingsEthernet
        Hid.icon = Icons.Rounded.Keyboard
        Usb.icon = Icons.Rounded.Usb
        Eject.icon = Icons.Rounded.Eject
        Question.icon = Icons.AutoMirrored.Rounded.HelpOutline
        Duck.icon = Icons.Rounded.Terminal
        ArrowUp.icon = Icons.Rounded.KeyboardArrowUp
        ArrowDown.icon = Icons.Rounded.KeyboardArrowDown
        ArrowLeft.icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft
        ArrowRight.icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight
        Expand.icon = Icons.Rounded.OpenInFull
        Collapse.icon = Icons.Rounded.CloseFullscreen
    }
}
