package com.antigravity.montagnedellafollia.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.antigravity.montagnedellafollia.R
import com.antigravity.montagnedellafollia.model.BoardNode
import com.antigravity.montagnedellafollia.model.ZoneType
import com.antigravity.montagnedellafollia.ui.theme.*

@Composable
fun MountainBoardView(
    nodes: List<BoardNode>,
    airplaneNodeId: String?,
    availableMoveIds: Set<String>,
    researchMode: Boolean,
    onNodeClick: (BoardNode) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(14.dp))
            .border(1.5.dp, BrassGold.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
    ) {
        val maxWidthDp = maxWidth
        val maxHeightDp = maxHeight

        // Official Mountain Board artwork
        Image(
            painter = painterResource(id = R.drawable.board_mountain),
            contentDescription = "Plancia Le Montagne della Follia",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        // Highlighted route lines for valid moves
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val byId = nodes.associateBy { it.id }
            nodes.forEach { node ->
                val start = Offset(node.colNormalized * w, node.rowNormalized * h)
                node.adjacentIds.forEach { targetId ->
                    val target = byId[targetId]
                    if (target != null && node.id < target.id) {
                        val highlighted = (node.id == airplaneNodeId && target.id in availableMoveIds) ||
                            (target.id == airplaneNodeId && node.id in availableMoveIds)
                        if (highlighted) {
                            val end = Offset(target.colNormalized * w, target.rowNormalized * h)
                            drawLine(
                                color = GlacialCyan.copy(alpha = 0.90f),
                                start = start,
                                end = end,
                                strokeWidth = 6f
                            )
                        }
                    }
                }
            }
        }

        // Interactive board spaces aligned with the printed board tiles
        nodes.forEach { node ->
            val isAirplane = node.id == airplaneNodeId
            val isMovable = node.id in availableMoveIds
            val isResearchable = researchMode && node.tile != null
            val hasTile = node.tile != null

            val zoneColor = when (node.zone) {
                ZoneType.COAST -> Color(0xFF4FC3F7)
                ZoneType.MOUNTAIN -> Color(0xFF81C784)
                ZoneType.CITY -> BrassGold
                ZoneType.EDGE_OF_MADNESS -> ArcanePurple
                ZoneType.ESCAPE -> CrimsonBlood
            }

            val nodeSize = when {
                isAirplane -> 34.dp
                isMovable || isResearchable -> 30.dp
                else -> 22.dp
            }
            val xOffset = maxWidthDp * node.colNormalized - (nodeSize / 2)
            val yOffset = maxHeightDp * node.rowNormalized - (nodeSize / 2)

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .offset(x = xOffset, y = yOffset)
                    .size(nodeSize)
                    .clip(CircleShape)
                    .background(
                        when {
                            isAirplane -> BrassGold
                            isMovable -> GlacialCyan.copy(alpha = 0.88f)
                            isResearchable -> ArcanePurple.copy(alpha = 0.90f)
                            hasTile -> zoneColor.copy(alpha = 0.25f)
                            else -> Color.Black.copy(alpha = 0.45f)
                        }
                    )
                    .border(
                        width = if (isMovable || isAirplane || isResearchable) 2.5.dp else 1.dp,
                        color = when {
                            isAirplane -> Color.White
                            isMovable || isResearchable -> Color.White
                            hasTile -> zoneColor.copy(alpha = 0.7f)
                            else -> Color.White.copy(alpha = 0.25f)
                        },
                        shape = CircleShape
                    )
                    .clickable(enabled = isMovable || isResearchable) { onNodeClick(node) }
            ) {
                when {
                    isAirplane -> Icon(
                        imageVector = Icons.Default.AirplanemodeActive,
                        contentDescription = "Aereo",
                        tint = DeepArctic,
                        modifier = Modifier.size(20.dp)
                    )
                    isResearchable -> Icon(
                        imageVector = Icons.Default.HelpOutline,
                        contentDescription = "Ricerca",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    hasTile -> Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.75f))
                    )
                }
            }
        }
    }
}
