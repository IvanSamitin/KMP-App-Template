package com.jetbrains.kmpapp.presentation.ui.components

import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.jetbrains.kmpapp.presentation.ui.util.ToggleItem

@Composable
fun SegmentedControl(
    options: List<ToggleItem>,
    selected: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = updateTransition(targetState = selected, label = "segmentTransition")

    var targetWidth by remember { mutableStateOf(0.dp) }
    var tabWidths by remember { mutableStateOf(mutableMapOf<Int, Dp>()) }

    val density = LocalDensity.current

    val indicatorLeft by transition.animateDp(label = "indicatorLeft") { index ->
        var offset = 0.dp
        for (i in 0 until index) {
            offset += tabWidths[i] ?: 0.dp
        }
        offset
    }

    val indicatorWidth by transition.animateDp(label = "indicatorWidth") { index ->
        tabWidths[index] ?: 141.dp
    }

    Box(
        modifier = modifier.graphicsLayer {
            BlurEffect(
                radiusX = 200f,
                radiusY = 200f
            )
        }
    ) {

        Box(
            modifier = Modifier
                .offset(x = indicatorLeft)
                .size(width = indicatorWidth, height = 36.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.primary)
                .zIndex(2f)
        )
        Row(
            modifier = Modifier
//                .clip(RoundedCornerShape(18.dp))
                .zIndex(3f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEachIndexed { index, toggleItem ->
                Box(
                    modifier = Modifier

                        .then(
                            if (index != 2) Modifier.weight(1f) else Modifier.width(48.dp)
                        )
//                        .weight(1f)
                        .height(36.dp)
                        .onGloballyPositioned { coordinates ->
                            tabWidths = tabWidths.toMutableMap().apply {
                                this[index] = with(density) { coordinates.size.width.toDp() }
                            }
                        }
                        .clickable(
                            interactionSource = MutableInteractionSource(),
                            indication = null
                        ) { onSelected(index) },
                    contentAlignment = Alignment.Center
                ) {
                    toggleItem.text?.let {
                        Text(
                            text = it,
                            color = if (selected == index) MaterialTheme.colorScheme.background else Color.Gray,
                            fontWeight = if (selected == index) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 14.sp
                        )
                    }
                    toggleItem.icon?.let {
                        Icon(
                            imageVector = it,
                            contentDescription = null,
                            tint = if (selected == index) Color.Black else Color.White
                        )
                    }

                }
            }
        }
    }
}