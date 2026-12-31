package com.example.data

import com.example.data.local.TileEntity
import com.example.data.model.PositionedTile
import com.example.data.model.TileSize

/**
 * Deterministic Windows Phone / Windows 10 Mobile Metro grid packer.
 * Places SMALL (1x1), MEDIUM (2x2), WIDE (4x2), and LARGE (4x4) tiles tightly
 * from top-left to bottom-right without overlaps, honoring each tile's sortOrder.
 */
object TileLayoutEngine {

    data class LayoutResult(
        val positioned: List<PositionedTile>,
        val totalRows: Int
    )

    fun computeLayout(tiles: List<TileEntity>, columns: Int): LayoutResult {
        val safeColumns = columns.coerceAtLeast(4)
        val occupied = mutableListOf<BooleanArray>()

        fun ensureRows(needed: Int) {
            while (occupied.size < needed) {
                occupied.add(BooleanArray(safeColumns))
            }
        }

        fun canPlace(col: Int, row: Int, spanX: Int, spanY: Int): Boolean {
            if (col + spanX > safeColumns) return false
            ensureRows(row + spanY)
            for (r in row until row + spanY) {
                for (c in col until col + spanX) {
                    if (occupied[r][c]) return false
                }
            }
            return true
        }

        fun mark(col: Int, row: Int, spanX: Int, spanY: Int) {
            ensureRows(row + spanY)
            for (r in row until row + spanY) {
                for (c in col until col + spanX) {
                    occupied[r][c] = true
                }
            }
        }

        val placed = ArrayList<PositionedTile>(tiles.size)
        var maxRow = 0

        for (tile in tiles) {
            val rawSize = TileSize.fromName(tile.size)
            val spanX = rawSize.spanX.coerceAtMost(safeColumns)
            val spanY = rawSize.spanY

            var foundRow = 0
            var foundCol = 0
            var placedFlag = false

            while (!placedFlag) {
                ensureRows(foundRow + spanY)
                for (col in 0..(safeColumns - spanX)) {
                    if (canPlace(col, foundRow, spanX, spanY)) {
                        foundCol = col
                        placedFlag = true
                        break
                    }
                }
                if (!placedFlag) {
                    foundRow++
                }
            }

            mark(foundCol, foundRow, spanX, spanY)
            placed.add(
                PositionedTile(
                    tileId = tile.id,
                    col = foundCol,
                    row = foundRow,
                    spanX = spanX,
                    spanY = spanY
                )
            )
            if (foundRow + spanY > maxRow) {
                maxRow = foundRow + spanY
            }
        }

        return LayoutResult(positioned = placed, totalRows = maxRow)
    }

    /**
     * Find the nearest tile in a directional move (up/down/left/right) for crisp
     * Windows Phone directional edit-mode reordering.
     */
    fun findDirectionalTarget(
        layout: List<PositionedTile>,
        sourceId: Long,
        dx: Int,
        dy: Int
    ): Long? {
        val src = layout.firstOrNull { it.tileId == sourceId } ?: return null
        val srcCx = src.col + src.spanX / 2f
        val srcCy = src.row + src.spanY / 2f

        val candidates = layout.filter { it.tileId != sourceId }.filter { other ->
            val cx = other.col + other.spanX / 2f
            val cy = other.row + other.spanY / 2f
            when {
                dx < 0 -> cx < srcCx - 0.1f && overlapsVertically(src, other)
                dx > 0 -> cx > srcCx + 0.1f && overlapsVertically(src, other)
                dy < 0 -> cy < srcCy - 0.1f
                dy > 0 -> cy > srcCy + 0.1f
                else -> false
            }
        }

        if (candidates.isEmpty() && dx != 0) {
            // Fall back to simple previous/next index
            val idx = layout.indexOfFirst { it.tileId == sourceId }
            val nextIdx = (idx + dx).coerceIn(0, layout.lastIndex)
            return if (nextIdx != idx) layout[nextIdx].tileId else null
        }

        return candidates.minByOrNull { other ->
            val cx = other.col + other.spanX / 2f
            val cy = other.row + other.spanY / 2f
            val distX = kotlin.math.abs(cx - srcCx)
            val distY = kotlin.math.abs(cy - srcCy)
            if (dx != 0) distX + distY * 2f else distY + distX * 1.4f
        }?.tileId
    }

    private fun overlapsVertically(a: PositionedTile, b: PositionedTile): Boolean {
        return a.row < b.row + b.spanY && b.row < a.row + a.spanY
    }
}
