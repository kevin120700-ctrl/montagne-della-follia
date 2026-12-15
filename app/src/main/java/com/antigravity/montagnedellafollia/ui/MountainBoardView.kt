package com.antigravity.montagnedellafollia.ui

import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
            .height(250.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0A131E),
                        Color(0xFF152538),
                        Color(0xFF1E3246)
                    )
                )
            )
            .border(1.dp, GlacialCyan.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()
        val maxWidthDp = maxWidth
        val maxHeightDp = maxHeight

        // Mountain silhouette + connection lines
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Mountain peak silhouette in background
            val peakPath = Path().apply {
                moveTo(0f, size.height)
                lineTo(size.width * 0.22f, size.height * 0.45f)
                lineTo(size.width * 0.50f, size.height * 0.16f)
                lineTo(size.width * 0.78f, size.height * 0.48f)
                lineTo(size.width, size.height)
                close()
            }
            drawPath(
                path = peakPath,
                color = Color(0xFF22374D).copy(alpha = 0.55f)
            )

            // Draw edges between adjacent nodes
            val byId = nodes.associateBy { it.id }
            nodes.forEach { node ->
                val start = Offset(node.colNormalized * size.width, node.rowNormalized * size.height)
                node.adjacentIds.forEach { targetId ->
                    val target = byId[targetId]
                    if (target != null && node.id < target.id) {
                        val end = Offset(target.colNormalized * size.width, target.rowNormalized * size.height)
                        drawLine(
                            color = GlacialCyan.copy(alpha = 0.28f),
                            start = start,
                            end = end,
                            strokeWidth = 2.5f
                        )
                    }
                }
            }
        }

        // Zone labels on the left
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(start = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text("FUGA", color = CrimsonBlood, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text("LIMITE", color = ArcanePurple, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text("CITTÀ", color = BrassGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text("MONTAGNA", color = GlacialCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text("COSTA", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }

        // Render clickable nodes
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

            val nodeSize = if (isAirplane || isMovable || isResearchable) 26.dp else 19.dp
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
                            isMovable -> GlacialCyan
                            isResearchable -> ArcanePurple
                            hasTile -> zoneColor.copy(alpha = 0.85f)
                            else -> Color(0xFF263849)
                        }
                    )
                    .border(
                        width = if (isMovable || isAirplane || isResearchable) 2.dp else 1.dp,
                        color = if (isMovable || isResearchable) Color.White else DeepArctic,
                        shape = CircleShape
                    )
                    .clickable(enabled = isMovable || isResearchable) { onNodeClick(node) }
            ) {
                when {
                    isAirplane -> Icon(
                        imageVector = Icons.Default.AirplanemodeActive,
                        contentDescription = "Aereo",
                        tint = DeepArctic,
                        modifier = Modifier.size(16.dp)
                    )
                    isResearchable -> Icon(
                        imageVector = Icons.Default.HelpOutline,
                        contentDescription = "Ricerca",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    hasTile -> Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(DeepArctic.copy(alpha = 0.7f))
                    )
                }
            }
        }
    }
}
