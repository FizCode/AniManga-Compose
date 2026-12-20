package dev.fizcode.designsystem.animation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.Group
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.Path
import androidx.compose.ui.graphics.vector.PathData
import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.graphics.vector.VectorComposable
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.graphics.vector.toPath
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.fizcode.designsystem.illustration.empty
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private const val OPEN_START = 0
private const val OPEN_MILLIS = 700

/** The fly leaves once the box is half open, so it has a gap to come out of. */
private const val FLY_START = OPEN_START + OPEN_MILLIS / 2
private const val FLY_MILLIS = 2000
private const val FLY_FADE_IN_MILLIS = 150
private const val COBWEB_START = 0
private const val COBWEB_MILLIS = 1000

/** The fly is the last to finish, so the animation ends when it lands. */
private const val STORY_MILLIS = FLY_START + FLY_MILLIS

/**
 * The marks start hidden and beep twice, switching on, off and on again, then stay on.
 * Each switch takes [MARK_SWITCH_MILLIS], with the timing of the gateway timeout marks.
 */
private const val MARK_SWITCH_MILLIS = 26
private const val MARK_FIRST_ON_MILLIS = 94
private const val MARK_OFF_MILLIS = 88
private val SurpriseMarkGroups = setOf("mouthMarks", "handMarks")

private const val FLY_GROUP = "fly"
private const val FLY_TRAIL_GROUP = "flyTrail"
private const val COBWEB_TOP_GROUP = "cobwebTop"
private const val COBWEB_BOTTOM_GROUP = "cobwebBottom"

/**
 * The trail is drawn as a filled outline: its first nodes run along one edge from the box to the fly,
 * the rest come back along the other edge. That first edge is the line the fly follows.
 */
private const val TRAIL_EDGE_NODE_COUNT = 25
private const val TRAIL_WIDTH = 0.45f

/** How far each closed flap reaches across the top, as a fraction of the box: just short of the middle. */
private const val CLOSED_FLAP_REACH = 0.49f

/** The corners of the box's top rim, in viewport units (the illustration is 256 x 256). */
private val BoxLeft = Offset(25.07f, 164.48f)
private val BoxBack = Offset(62.83f, 142.67f)
private val BoxRight = Offset(105.36f, 167.28f)
private val BoxFront = Offset(67.59f, 189.08f)

/**
 * A flap of the box, hinged on the rim edge from [hingeStart] to [hingeEnd]. [freeCorner] is the
 * corner of the open flap above [hingeStart], and [acrossCorner] the rim corner facing [hingeStart]
 * across the box, which gives the direction the flap folds in to close.
 *
 * The box is drawn in isometric projection, so a flap turning about its hinge stays in the plane spanned
 * by the inward direction and the vertical, and lengths along both keep the same scale.
 */
private class BoxFlap(
    val group: String,
    private val hingeStart: Offset,
    hingeEnd: Offset,
    freeCorner: Offset,
    acrossCorner: Offset
) {
    private val hinge = hingeEnd - hingeStart
    private val openTip = freeCorner - hingeStart
    private val inward: Offset
    private val openAngle: Float
    private val openLength: Float
    private val closedLength: Float
    private val determinant = hinge.x * openTip.y - hinge.y * openTip.x

    init {
        val across = acrossCorner - hingeStart
        inward = across / across.getDistance()
        val outward = openTip.x / inward.x
        val height = outward * inward.y - openTip.y
        openAngle = atan2(height, outward)
        openLength = hypot(height, outward)
        closedLength = across.getDistance() * CLOSED_FLAP_REACH
    }

    /** Where the open flap's [freeCorner] is when the flap is [open] of the way open (0 is closed). */
    private fun tip(open: Float): Offset {
        val angle = openAngle * open
        val length = closedLength + (openLength - closedLength) * open
        return inward * (length * cos(angle)) + Offset(0f, -length * sin(angle))
    }

    /** Moves [nodes], drawn on the open flap, to where they are when the flap is [open] of the way open. */
    fun fold(nodes: List<PathNode>, open: Float): List<PathNode> {
        val tip = tip(open)
        return nodes.mapPoints { x, y ->
            val dx = x - hingeStart.x
            val dy = y - hingeStart.y
            val along = (dx * openTip.y - dy * openTip.x) / determinant
            val up = (hinge.x * dy - hinge.y * dx) / determinant
            hingeStart + hinge * along + tip * up
        }
    }
}

private val BoxFlapsByGroup = listOf(
    BoxFlap("boxFlapBackRight", BoxBack, BoxRight, Offset(62.88f, 126.31f), BoxLeft),
    BoxFlap("boxFlapFrontRight", BoxFront, BoxRight, Offset(71.14f, 174.77f), BoxLeft),
    BoxFlap("boxFlapBackLeft", BoxLeft, BoxBack, Offset(20.56f, 149.63f), BoxFront),
    BoxFlap("boxFlapFrontLeft", BoxLeft, BoxFront, Offset(16.18f, 152.2f), BoxBack)
).associateBy { it.group }

/** The edge of the fly's trail, from the box to the fly, and how to follow it. */
private class FlightPath(val edge: List<PathNode>) {
    private val measure = PathMeasure().apply { setPath(edge.toPath(), false) }
    private val end = measure.getPosition(measure.length)

    /** How far the fly is from its place in the illustration once it has flown [progress] of the way. */
    fun offset(progress: Float): Offset = measure.getPosition(measure.length * progress) - end
}

/** The blue of the illustration's box, fly, plant and trousers, which [AnimangaEmptyIllustration] replaces. */
private val IllustrationAccent = SolidColor(Color(0xFF0061A4))

/**
 * The empty illustration, played once when it first appears, with everything starting together: the
 * box opens, the fly inside escapes along its spiral trail, the cobwebs in the cabinet spin down from
 * the top and the marks by the person's hand and mouth beep in twice. It then stays as the still
 * illustration.
 *
 * @param accentColor replaces the illustration's blue accents. Defaults to the theme's primary color.
 */
@Composable
internal fun AnimangaEmptyIllustration(
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    val image = empty
    val flightPath = remember(image) { image.flightPath() }
    val cobwebBounds = remember(image) { image.groupBounds(COBWEB_TOP_GROUP, COBWEB_BOTTOM_GROUP) }
    val story = remember { Animatable(0f) }
    LaunchedEffect(story) {
        story.animateTo(STORY_MILLIS.toFloat(), tween(STORY_MILLIS, easing = LinearEasing))
    }
    val elapsed = story.value
    val open = elapsed.phase(OPEN_START, OPEN_MILLIS)
    val flight = elapsed.phase(FLY_START, FLY_MILLIS)
    val flyAlpha = elapsed.phase(FLY_START, FLY_FADE_IN_MILLIS, LinearEasing)
    val flyOffset = flightPath?.offset(flight) ?: Offset.Zero
    val surpriseAlpha = elapsed.surpriseMarksAlpha()
    val cobwebReveal = mapOf(
        COBWEB_TOP_GROUP to elapsed.phase(COBWEB_START, COBWEB_MILLIS),
        COBWEB_BOTTOM_GROUP to elapsed.phase(COBWEB_START, COBWEB_MILLIS)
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
            if (node is VectorPath) RenderVectorPath(node, accentColor)
            if (node !is VectorGroup) return@forEach
            val flap = BoxFlapsByGroup[node.name]
            val bounds = cobwebBounds[node.name]
            when {
                flap != null -> GroupPaths(node, accentColor) { flap.fold(it, open) }

                node.name == FLY_TRAIL_GROUP -> if (flightPath != null) {
                    FlyTrail(node, flightPath, flight)
                }

                node.name == FLY_GROUP -> Group(translationX = flyOffset.x, translationY = flyOffset.y) {
                    GroupPaths(node, accentColor, flyAlpha)
                }

                bounds != null -> Group(clipPathData = bounds.revealedFromTop(cobwebReveal.getValue(node.name))) {
                    GroupPaths(node, accentColor)
                }

                node.name in SurpriseMarkGroups -> GroupPaths(node, accentColor, surpriseAlpha)
                else -> GroupPaths(node, accentColor)
            }
        }
    }

    Image(
        modifier = modifier,
        painter = painter,
        contentDescription = contentDescription
    )
}

/** Eased progress, from 0 to 1, of a step that starts at [start] and lasts [duration] milliseconds. */
private fun Float.phase(start: Int, duration: Int, easing: Easing = FastOutSlowInEasing): Float =
    easing.transform(((this - start) / duration).coerceIn(0f, 1f))

/** How visible the marks by the hand and mouth are at this point of the animation. */
private fun Float.surpriseMarksAlpha(): Float {
    val firstOff = MARK_SWITCH_MILLIS + MARK_FIRST_ON_MILLIS
    val secondOn = firstOff + MARK_SWITCH_MILLIS + MARK_OFF_MILLIS
    return phase(0, MARK_SWITCH_MILLIS, LinearEasing) -
        phase(firstOff, MARK_SWITCH_MILLIS, LinearEasing) +
        phase(secondOn, MARK_SWITCH_MILLIS, LinearEasing)
}

private fun ImageVector.findGroup(name: String): VectorGroup? =
    root.firstOrNull { it is VectorGroup && it.name == name } as? VectorGroup

private fun ImageVector.flightPath(): FlightPath? {
    val trail = findGroup(FLY_TRAIL_GROUP)?.filterIsInstance<VectorPath>()?.firstOrNull() ?: return null
    return FlightPath(trail.pathData.take(TRAIL_EDGE_NODE_COUNT))
}

/** The area each named group covers, in viewport units. */
private fun ImageVector.groupBounds(vararg names: String): Map<String, Rect> = names.mapNotNull { name ->
    val bounds = findGroup(name)
        ?.filterIsInstance<VectorPath>()
        ?.map { it.pathData.toPath().getBounds() }
        ?.reduceOrNull { all, bounds -> all.union(bounds) }
    bounds?.let { name to it }
}.toMap()

private fun Rect.union(other: Rect) = Rect(
    left = minOf(left, other.left),
    top = minOf(top, other.top),
    right = maxOf(right, other.right),
    bottom = maxOf(bottom, other.bottom)
)

/** A clip showing the top [fraction] of this area, widened slightly so the paths' edges are not cut. */
private fun Rect.revealedFromTop(fraction: Float): List<PathNode> {
    val area = inflate(1f)
    val bottom = area.top + area.height * fraction
    return PathData {
        moveTo(area.left, area.top)
        horizontalLineTo(area.right)
        verticalLineTo(bottom)
        horizontalLineTo(area.left)
        close()
    }
}

/** Draws the fly's trail up to how far the fly has flown, as a line along the trail's edge. */
@Composable
@VectorComposable
private fun FlyTrail(group: VectorGroup, flightPath: FlightPath, flight: Float) {
    val trail = group.filterIsInstance<VectorPath>().firstOrNull() ?: return
    Path(
        pathData = flightPath.edge,
        stroke = trail.fill,
        strokeLineWidth = TRAIL_WIDTH,
        strokeLineCap = StrokeCap.Round,
        trimPathEnd = flight
    )
}

/** Draws the paths of [group] with their opacity multiplied by [alpha], after moving their points with [move]. */
@Composable
@VectorComposable
private fun GroupPaths(
    group: VectorGroup,
    accentColor: Color,
    alpha: Float = 1f,
    move: (List<PathNode>) -> List<PathNode> = { it }
) {
    group.forEach { node ->
        if (node is VectorPath) RenderVectorPath(node, accentColor, alpha, move(node.pathData))
    }
}

@Composable
@VectorComposable
private fun RenderVectorPath(
    path: VectorPath,
    accentColor: Color,
    alpha: Float = 1f,
    pathData: List<PathNode> = path.pathData
) = Path(
    pathData = pathData,
    pathFillType = path.pathFillType,
    fill = if (path.fill == IllustrationAccent) SolidColor(accentColor) else path.fill,
    fillAlpha = path.fillAlpha * alpha
)

/** Maps every point of these absolute path nodes with [transform]. */
private fun List<PathNode>.mapPoints(transform: (Float, Float) -> Offset): List<PathNode> {
    var current = Offset.Zero
    var subpathStart = Offset.Zero
    return map { node ->
        when (node) {
            is PathNode.MoveTo -> {
                current = Offset(node.x, node.y)
                subpathStart = current
                transform(node.x, node.y).let { PathNode.MoveTo(it.x, it.y) }
            }

            is PathNode.LineTo -> {
                current = Offset(node.x, node.y)
                transform(node.x, node.y).let { PathNode.LineTo(it.x, it.y) }
            }

            is PathNode.HorizontalTo -> {
                current = Offset(node.x, current.y)
                transform(current.x, current.y).let { PathNode.LineTo(it.x, it.y) }
            }

            is PathNode.VerticalTo -> {
                current = Offset(current.x, node.y)
                transform(current.x, current.y).let { PathNode.LineTo(it.x, it.y) }
            }

            is PathNode.CurveTo -> {
                current = Offset(node.x3, node.y3)
                val first = transform(node.x1, node.y1)
                val second = transform(node.x2, node.y2)
                val end = transform(node.x3, node.y3)
                PathNode.CurveTo(first.x, first.y, second.x, second.y, end.x, end.y)
            }

            is PathNode.Close -> {
                current = subpathStart
                node
            }

            else -> node
        }
    }
}

@Composable
@Preview(showBackground = true)
private fun AnimangaEmptyIllustrationPreview() {
    AnimangaEmptyIllustration(modifier = Modifier.size(300.dp))
}
