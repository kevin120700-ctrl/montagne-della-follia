package com.antigravity.montagnedellafollia.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
    modifier: Modifier = Modifier,
    showZoomControls: Boolean = true
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var isFullscreen by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        if (showZoomControls) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Plancia (${(scale * 100).toInt()}%)",
                    color = TextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    SmallBoardButton(Icons.Default.ZoomOut, "Riduci") {
                        scale = (scale - 0.5f).coerceIn(1f, 3f)
                        if (scale == 1f) offset = Offset.Zero
                    }
                    SmallBoardButton(Icons.Default.ZoomIn, "Ingrandisci") {
                        scale = (scale + 0.5f).coerceIn(1f, 3f)
                    }
                    if (scale > 1f) {
                        SmallBoardButton(Icons.Default.RestartAlt, "Reset") {
                            scale = 1f
                            offset = Offset.Zero
                        }
                    }
                    SmallBoardButton(Icons.Default.Fullscreen, "Schermo intero") {
                        isFullscreen = true
                    }
                }
            }
        }

        BoardCanvasContent(
            nodes = nodes,
            airplaneNodeId = airplaneNodeId,
            availableMoveIds = availableMoveIds,
            researchMode = researchMode,
            onNodeClick = onNodeClick,
            scale = scale,
            offset = offset,
            onGesture = { zoomChange, panChange ->
                val newScale = (scale * zoomChange).coerceIn(1f, 3f)
                scale = newScale
                offset = if (newScale > 1f) offset + panChange else Offset.Zero
            },
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        )
    }

    if (isFullscreen) {
        Dialog(
            onDismissRequest = { isFullscreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            var fsScale by remember { mutableFloatStateOf(1f) }
            var fsOffset by remember { mutableStateOf(Offset.Zero) }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DeepArctic)
                    .padding(8.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    BoardCanvasContent(
                        nodes = nodes,
                        airplaneNodeId = airplaneNodeId,
                        availableMoveIds = availableMoveIds,
                        researchMode = researchMode,
                        onNodeClick = onNodeClick,
                        scale = fsScale,
                        offset = fsOffset,
                        onGesture = { zoomChange, panChange ->
                            val ns = (fsScale * zoomChange).coerceIn(1f, 3.5f)
                            fsScale = ns
                            fsOffset = if (ns > 1f) fsOffset + panChange else Offset.Zero
                        },
                        modifier = Modifier
                            .fillMaxHeight()
                            .aspectRatio(1f, matchHeightConstraintsFirst = true)
                    )
                }

                // Controls bar (works on both touch tablets and non-touch TVs)
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .background(DeepArctic.copy(alpha = 0.85f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "PLANCIA MONTAGNA (${(fsScale * 100).toInt()}%)",
                        color = BrassGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        SmallBoardButton(Icons.Default.ZoomOut, "Zoom -") {
                            fsScale = (fsScale - 0.5f).coerceIn(1f, 3.5f)
                            if (fsScale == 1f) fsOffset = Offset.Zero
                        }
                        SmallBoardButton(Icons.Default.ZoomIn, "Zoom +") {
                            fsScale = (fsScale + 0.5f).coerceIn(1f, 3.5f)
                        }
                        if (fsScale > 1f) {
                            SmallBoardButton(Icons.Default.KeyboardArrowLeft, "Sinistra") { fsOffset += Offset(120f, 0f) }
                            SmallBoardButton(Icons.Default.KeyboardArrowUp, "Su") { fsOffset += Offset(0f, 120f) }
                            SmallBoardButton(Icons.Default.KeyboardArrowDown, "Giù") { fsOffset += Offset(0f, -120f) }
                            SmallBoardButton(Icons.Default.KeyboardArrowRight, "Destra") { fsOffset += Offset(-120f, 0f) }
                            SmallBoardButton(Icons.Default.RestartAlt, "Reset") {
                                fsScale = 1f
                                fsOffset = Offset.Zero
                            }
                        }
                        SmallBoardButton(Icons.Default.Close, "Chiudi") { isFullscreen = false }
                    }
                }
            }
        }
    }
}

@Composable
private fun SmallBoardButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = CardSlate,
        shape = RoundedCornerShape(6.dp),
        modifier = Modifier
            .size(30.dp)
            .border(1.dp, GlacialCyan.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = description, tint = TextIce, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun BoardCanvasContent(
    nodes: List<BoardNode>,
    airplaneNodeId: String?,
    availableMoveIds: Set<String>,
    researchMode: Boolean,
    onNodeClick: (BoardNode) -> Unit,
    scale: Float,
    offset: Offset,
    onGesture: (Float, Offset) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .border(1.5.dp, BrassGold.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    onGesture(zoom, pan)
                }
            }
    ) {
        val maxWidthDp = maxWidth
        val maxHeightDp = maxHeight

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y
                )
        ) {
            Image(
                painter = painterResource(id = R.drawable.board_mountain),
                contentDescription = "Plancia Le Montagne della Follia",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )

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
}
