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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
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
            .height(270.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF060B12),
                        Color(0xFF102235),
                        Color(0xFF1A3147),
                        Color(0xFF233B52)
                    )
                )
            )
            .border(1.5.dp, BrassGold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
    ) {
        val maxWidthDp = maxWidth
        val maxHeightDp = maxHeight

        // Rich Antarctic Mountain & Cyclopean City artwork
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Aurora Borealis glow behind summit
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ArcanePurple.copy(alpha = 0.35f),
                        GlacialCyan.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.50f, h * 0.22f),
                    radius = w * 0.45f
                ),
                topLeft = Offset(w * 0.05f, 0f),
                size = Size(w * 0.90f, h * 0.50f)
            )

            // Back mountain range
            val backPeaks = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.68f)
                lineTo(w * 0.14f, h * 0.44f)
                lineTo(w * 0.28f, h * 0.58f)
                lineTo(w * 0.50f, h * 0.18f)
                lineTo(w * 0.72f, h * 0.54f)
                lineTo(w * 0.86f, h * 0.42f)
                lineTo(w, h * 0.66f)
                lineTo(w, h)
                close()
            }
            drawPath(
                path = backPeaks,
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF2B4661), Color(0xFF172738)),
                    startY = h * 0.18f,
                    endY = h
                )
            )

            // Snow cap ridges on main peak
            val snowCap = Path().apply {
                moveTo(w * 0.50f, h * 0.18f)
                lineTo(w * 0.38f, h * 0.39f)
                lineTo(w * 0.45f, h * 0.36f)
                lineTo(w * 0.50f, h * 0.42f)
                lineTo(w * 0.56f, h * 0.35f)
                lineTo(w * 0.62f, h * 0.39f)
                close()
            }
            drawPath(snowCap, color = Color(0xFFD8E9F7).copy(alpha = 0.35f))

            // Cyclopean City ruins silhouettes around y=0.35
            val ruinXs = listOf(0.24f, 0.34f, 0.64f, 0.74f)
            ruinXs.forEachIndexed { idx, rx ->
                val rw = w * 0.032f
                val rh = h * (0.06f + (idx % 2) * 0.03f)
                drawRect(
                    color = Color(0xFF0E1824).copy(alpha = 0.85f),
                    topLeft = Offset(w * rx, h * 0.38f - rh),
                    size = Size(rw, rh)
                )
            }

            // Coast ice shelf band at bottom
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color.Transparent, Color(0xFF81D4FA).copy(alpha = 0.18f))
                ),
                topLeft = Offset(0f, h * 0.76f),
                size = Size(w, h * 0.24f)
            )

            // Subtle falling snow particles
            val snowCoords = listOf(
                0.08f to 0.15f, 0.19f to 0.28f, 0.32f to 0.12f, 0.44f to 0.25f,
                0.61f to 0.14f, 0.77f to 0.24f, 0.89f to 0.18f, 0.15f to 0.62f,
                0.42f to 0.55f, 0.68f to 0.60f, 0.85f to 0.72f, 0.25f to 0.82f
            )
            snowCoords.forEach { (sx, sy) ->
                drawCircle(
                    color = Color.White.copy(alpha = 0.35f),
                    radius = 2.2f,
                    center = Offset(w * sx, h * sy)
                )
            }

            // Draw route edges between adjacent nodes
            val byId = nodes.associateBy { it.id }
            nodes.forEach { node ->
                val start = Offset(node.colNormalized * w, node.rowNormalized * h)
                node.adjacentIds.forEach { targetId ->
                    val target = byId[targetId]
                    if (target != null && node.id < target.id) {
                        val end = Offset(target.colNormalized * w, target.rowNormalized * h)
                        val highlighted = (node.id == airplaneNodeId && target.id in availableMoveIds) ||
                            (target.id == airplaneNodeId && node.id in availableMoveIds)
                        drawLine(
                            color = if (highlighted) GlacialCyan.copy(alpha = 0.85f) else Parchment.copy(alpha = 0.24f),
                            start = start,
                            end = end,
                            strokeWidth = if (highlighted) 4.5f else 2.2f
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
            Text("FUGA", color = CrimsonBlood, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
            Text("LIMITE", color = ArcanePurple, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
            Text("CITTÀ", color = BrassGold, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
            Text("MONTAGNA", color = GlacialCyan, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
            Text("COSTA", color = Color(0xFF81D4FA), fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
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

            val nodeSize = if (isAirplane || isMovable || isResearchable) 28.dp else 20.dp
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
                            hasTile -> zoneColor.copy(alpha = 0.9f)
                            else -> Color(0xFF263849)
                        }
                    )
                    .border(
                        width = if (isMovable || isAirplane || isResearchable) 2.2.dp else 1.dp,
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
                        modifier = Modifier.size(17.dp)
                    )
                    isResearchable -> Icon(
                        imageVector = Icons.Default.HelpOutline,
                        contentDescription = "Ricerca",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    hasTile -> Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(DeepArctic.copy(alpha = 0.75f))
                    )
                }
            }
        }
    }
}
