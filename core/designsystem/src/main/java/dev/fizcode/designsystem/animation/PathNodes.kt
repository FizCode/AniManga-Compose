package dev.fizcode.designsystem.animation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.PathNode

/** Maps every point of these absolute path nodes with [transform]. */
internal fun List<PathNode>.mapPoints(transform: (Float, Float) -> Offset): List<PathNode> {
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
