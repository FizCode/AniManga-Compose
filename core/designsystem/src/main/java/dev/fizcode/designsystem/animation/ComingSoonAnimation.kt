package dev.fizcode.designsystem.animation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.Group
import androidx.compose.ui.graphics.vector.Path
import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.graphics.vector.VectorComposable
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.fizcode.designsystem.illustration.comingSoon
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private const val PEN_GROUP = "pen"
private const val DRAWING_ARM_GROUP = "drawingArm"
private const val TYPING_ARM_GROUP = "typingArm"

/** One round of the work: the pen draws all [Strokes] and the other hand presses one shortcut. */
private const val LOOP_MILLIS = 6000

/**
 * The shortcut: the thumb goes for its key first, then the fingers tap twice, like undoing two steps.
 * The rest of the time the hand lies still on the keyboard.
 */
private const val THUMB_TAP_START = 2000
private const val FIRST_FINGER_TAP_START = 2200
private const val SECOND_FINGER_TAP_START = 2500
private const val TAP_MILLIS = 280

/**
 * The directions of the desk's edges. The illustration is drawn in isometric projection, so moving
 * along these keeps the pen on the tablet and the hand over the keyboard.
 */
private val AlongDesk = Offset(0.866f, -0.5f)
private val AcrossDesk = Offset(0.866f, 0.5f)

/**
 * A quick stroke of the pen to the point [along] and [across] the tablet from its place, in viewport
 * units (the illustration is 256 x 256). It starts at [start], lasts [duration] milliseconds and
 * curves [bow] units to the side. The pen then stops until the next stroke.
 */
private class Stroke(val start: Int, val duration: Int, along: Float, across: Float, val bow: Float) {
    val end = AlongDesk * along + AcrossDesk * across
}

/**
 * Uneven strokes and stops, as when sketching. The longest stop is while the other hand presses the
 * shortcut, and the last stroke ends where the first one starts so the loop has no jump.
 */
private val Strokes = listOf(
    Stroke(start = 200, duration = 260, along = 3.5f, across = 1f, bow = 0.8f),
    Stroke(start = 620, duration = 220, along = -2.5f, across = -1f, bow = 0.6f),
    Stroke(start = 980, duration = 260, along = 3f, across = -1.5f, bow = -0.8f),
    Stroke(start = 1400, duration = 300, along = -3f, across = 1.5f, bow = 1f),
    Stroke(start = 3050, duration = 240, along = 2f, across = 2f, bow = -0.8f),
    Stroke(start = 3420, duration = 200, along = -1f, across = -2f, bow = 0.5f),
    Stroke(start = 3760, duration = 260, along = 3.5f, across = 0f, bow = 0.8f),
    Stroke(start = 4300, duration = 320, along = -3.5f, across = 0.5f, bow = -1f),
    Stroke(start = 4800, duration = 220, along = 1.5f, across = -1.5f, bow = 0.6f),
    Stroke(start = 5300, duration = 300, along = 0f, across = 0f, bow = 0.5f)
)

/**
 * The joints of the drawing arm. The bone from the elbow goes on to the tip of the pen, as the
 * forearm, the hand and the pen move as one piece.
 */
private val Shoulder = Offset(114.2f, 98.5f)
private val Elbow = Offset(109.3f, 125f)
private val PenTip = Offset(133.2f, 145.8f)

/** The skin around the elbow, this far to each side of the joint, bends with both halves of the arm. */
private const val ELBOW_BEND = 5f

/** The typing arm is still where it leaves the body and moves fully from the wrist on. */
private const val TYPING_ARM_START_X = 138f
private const val TYPING_WRIST_X = 151f
private const val WRIST_LIFT = 0.5f

/** The fingers and the thumb bend from their knuckles to their tips, which lift the most. */
private const val FINGERS_KNUCKLE_X = 153f
private const val FINGERS_TIP_X = 164f
private const val FINGERS_LIFT = 2f
private const val THUMB_KNUCKLE_Y = 124f
private const val THUMB_TIP_Y = 128f
private const val THUMB_END_X = 157.4f
private const val THUMB_LIFT = 1.5f

private const val FULL_TURN = 2 * PI.toFloat()

/** The blue of the illustration, which [AnimangaComingSoonIllustration] replaces. */
private val IllustrationAccent = SolidColor(Color(0xFF0061A4))

/**
 * The coming soon illustration, whose designer keeps working: one hand sketches on the tablet with
 * quick strokes of the pen while the other one rests on the keyboard and presses a shortcut now and then.
 *
 * @param accentColor replaces the illustration's blue accents, including their shaded and tinted variants.
 * Defaults to the theme's primary color.
 */
@Composable
fun AnimangaComingSoonIllustration(
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    val image = comingSoon
    val loop = rememberInfiniteTransition(label = "comingSoonWork").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(LOOP_MILLIS, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "workLoop"
    )
    val painter = rememberVectorPainter(
        defaultWidth = image.defaultWidth,
        defaultHeight = image.defaultHeight,
        viewportWidth = image.viewportWidth,
        viewportHeight = image.viewportHeight,
        name = image.name,
        autoMirror = image.autoMirror
    ) { _, _ ->
        image.root.forEach { node ->
            when (node) {
                is VectorGroup -> when (node.name) {
                    PEN_GROUP -> Pen(node, accentColor) { loop.value }
                    DRAWING_ARM_GROUP -> Arm(node, accentColor) { it.drawingArm(loop.value) }
                    TYPING_ARM_GROUP -> Arm(node, accentColor) { it.typingArm(loop.value) }
                    else -> Arm(node, accentColor) { it }
                }

                is VectorPath -> RenderVectorPath(node, accentColor)
            }
        }
    }

    Image(
        modifier = modifier,
        painter = painter,
        contentDescription = contentDescription
    )
}

/** How far the pen is from its place in the illustration at this point of the [loop]. */
private fun penOffset(loop: Float): Offset {
    val elapsed = loop * LOOP_MILLIS
    val index = Strokes.indexOfLast { elapsed >= it.start }
    if (index < 0) return Offset.Zero
    val stroke = Strokes[index]
    val from = if (index == 0) Offset.Zero else Strokes[index - 1].end
    val progress = FastOutSlowInEasing.transform(
        ((elapsed - stroke.start) / stroke.duration).coerceIn(0f, 1f)
    )
    val line = stroke.end - from
    val side = Offset(-line.y, line.x) / line.getDistance()
    return from + line * progress + side * (stroke.bow * sin(PI.toFloat() * progress))
}

/**
 * The drawing arm with the pen [penOffset] away from its place. Both bones keep their length: the
 * upper arm turns at the shoulder and the forearm at the elbow, as far as the pen's tip needs.
 */
private class DrawingArmPose(penOffset: Offset) {
    private val upperArmTurn: Float
    val forearmTurn: Float
    val elbowOffset: Offset

    init {
        val penTip = PenTip + penOffset
        val reach = penTip - Shoulder
        val distance = reach.getDistance()
        // The law of cosines gives the angle at the shoulder of the triangle the two bones make.
        val shoulderAngle = acos(
            (UpperArm.getDistanceSquared() + reach.getDistanceSquared() - Forearm.getDistanceSquared()) /
                (2 * UpperArm.getDistance() * distance)
        )
        upperArmTurn = reach.angle() + shoulderAngle - UpperArm.angle()
        val elbow = Shoulder + UpperArm.turned(upperArmTurn)
        forearmTurn = (penTip - elbow).angle() - Forearm.angle()
        elbowOffset = elbow - Elbow
    }

    /** Where [point] of the arm is in this pose. */
    fun move(point: Offset): Offset {
        val withUpperArm = Shoulder + (point - Shoulder).turned(upperArmTurn)
        val withForearm = Elbow + elbowOffset + (point - Elbow).turned(forearmTurn)
        val pastElbow = (point - Elbow).let { it.x * ElbowAxis.x + it.y * ElbowAxis.y }
        return lerp(withUpperArm, withForearm, pastElbow.ramp(-ELBOW_BEND, ELBOW_BEND))
    }

    private companion object {
        val UpperArm = Elbow - Shoulder
        val Forearm = PenTip - Elbow

        /** Points from the upper arm's side of the elbow to the forearm's side. */
        val ElbowAxis = (UpperArm / UpperArm.getDistance() + Forearm / Forearm.getDistance())
            .let { it / it.getDistance() }
    }
}

/** The direction this points in, in radians. */
private fun Offset.angle(): Float = atan2(y, x)

private fun Offset.turned(radians: Float) = Offset(
    x = x * cos(radians) - y * sin(radians),
    y = x * sin(radians) + y * cos(radians)
)

private fun List<PathNode>.drawingArm(loop: Float): List<PathNode> {
    val pose = DrawingArmPose(penOffset(loop))
    return mapPoints { x, y -> pose.move(Offset(x, y)) }
}

/** Lifts the thumb and the fingers when they tap the shortcut, and the hand a little with the fingers. */
private fun List<PathNode>.typingArm(loop: Float): List<PathNode> {
    val thumbUp = loop.tap(THUMB_TAP_START)
    val fingersUp = loop.tap(FIRST_FINGER_TAP_START) + loop.tap(SECOND_FINGER_TAP_START)
    if (thumbUp == 0f && fingersUp == 0f) return this
    return mapPoints { x, y ->
        val isThumb = y > THUMB_KNUCKLE_Y && x < THUMB_END_X
        val tipLift = if (isThumb) {
            THUMB_LIFT * thumbUp * y.ramp(THUMB_KNUCKLE_Y, THUMB_TIP_Y)
        } else {
            FINGERS_LIFT * fingersUp * x.ramp(FINGERS_KNUCKLE_X, FINGERS_TIP_X)
        }
        val wristLift = WRIST_LIFT * fingersUp * x.ramp(TYPING_ARM_START_X, TYPING_WRIST_X)
        Offset(x, y - wristLift - tipLift)
    }
}

/** How far up a finger is, from 0 to 1, at this point of the loop for a tap that starts at [start]. */
private fun Float.tap(start: Int): Float =
    lift(((this * LOOP_MILLIS - start) / TAP_MILLIS).coerceIn(0f, 1f))

/** Goes smoothly from 0 up to 1 and back to 0 for every whole number of [taps]. */
private fun lift(taps: Float): Float = (1 - cos(FULL_TURN * taps)) / 2

/** Rises smoothly from 0 at [start] to 1 at [end]. */
private fun Float.ramp(start: Float, end: Float): Float =
    lift(((this - start) / (end - start)).coerceIn(0f, 1f) / 2)

/**
 * Moves the pen with the forearm. [loop] is read in here, so a new frame only draws the pen again
 * and not the whole illustration.
 */
@Composable
@VectorComposable
private fun Pen(group: VectorGroup, accentColor: Color, loop: () -> Float) {
    val pose = DrawingArmPose(penOffset(loop()))
    Group(
        name = group.name,
        rotation = Math.toDegrees(pose.forearmTurn.toDouble()).toFloat(),
        pivotX = Elbow.x,
        pivotY = Elbow.y,
        translationX = pose.elbowOffset.x,
        translationY = pose.elbowOffset.y
    ) {
        group.forEach { node -> if (node is VectorPath) RenderVectorPath(node, accentColor) }
    }
}

/** Draws the paths of [group] after moving their points with [bend], which is read in here like in [Pen]. */
@Composable
@VectorComposable
private fun Arm(
    group: VectorGroup,
    accentColor: Color,
    bend: (List<PathNode>) -> List<PathNode>
) = group.forEach { node ->
    if (node is VectorPath) RenderVectorPath(node, accentColor, bend(node.pathData))
}

/** The skin has a stroke of its own colour that makes the arms and legs a little thicker, so it is kept. */
@Composable
@VectorComposable
private fun RenderVectorPath(
    path: VectorPath,
    accentColor: Color,
    pathData: List<PathNode> = path.pathData
) = Path(
    pathData = pathData,
    pathFillType = path.pathFillType,
    fill = if (path.fill == IllustrationAccent) SolidColor(accentColor) else path.fill,
    fillAlpha = path.fillAlpha,
    stroke = path.stroke,
    strokeAlpha = path.strokeAlpha,
    strokeLineWidth = path.strokeLineWidth
)

@Composable
@Preview(showBackground = true)
private fun AnimangaComingSoonIllustrationPreview() {
    AnimangaComingSoonIllustration(modifier = Modifier.size(300.dp))
}
