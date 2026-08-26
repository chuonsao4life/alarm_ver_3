package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.absoluteValue

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WheelTimePicker(
    value: Int,
    range: IntRange,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    format: String = "%02d",
    visibleItemsCount: Int = 5,
    itemHeight: Dp = 56.dp
) {
    val items = range.toList()
    val itemCount = items.size
    
    // Virtual infinite scrolling
    val virtualItemCount = Int.MAX_VALUE
    val centerOfVirtual = virtualItemCount / 2
    val initialIndex = centerOfVirtual - (centerOfVirtual % itemCount) + items.indexOf(value)
    
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex - visibleItemsCount / 2)
    val hapticFeedback = LocalHapticFeedback.current
    val itemHeightPx = with(LocalDensity.current) { itemHeight.toPx() }
    
    var lastSelectedIndex by remember { mutableIntStateOf(value) }
    
    val snapFlingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    
    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
            .collect { (index, offset) ->
                val centerIndex = index + visibleItemsCount / 2
                val adjustedIndex = if (offset > itemHeightPx / 2f) centerIndex + 1 else centerIndex
                val selectedItem = items[adjustedIndex % itemCount]
                
                if (selectedItem != lastSelectedIndex) {
                    lastSelectedIndex = selectedItem
                    onValueChange(selectedItem)
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            }
    }
    
    Box(
        modifier = modifier
            .height(itemHeight * visibleItemsCount)
            .background(Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        LazyColumn(
            state = listState,
            flingBehavior = snapFlingBehavior,
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(virtualItemCount) { index ->
                val item = items[index % itemCount]
                
                val isSelected by remember(listState) {
                    derivedStateOf {
                        val centerIndex = listState.firstVisibleItemIndex + visibleItemsCount / 2
                        val offset = listState.firstVisibleItemScrollOffset
                        val adjustedIndex = if (offset > itemHeightPx / 2f) centerIndex + 1 else centerIndex
                        index == adjustedIndex
                    }
                }
                
                Box(
                    modifier = Modifier
                        .height(itemHeight)
                        .fillMaxWidth()
                        .graphicsLayer {
                            val layoutInfo = listState.layoutInfo
                            val visibleItemInfo = layoutInfo.visibleItemsInfo.find { it.index == index }
                            if (visibleItemInfo != null) {
                                val itemCenter = visibleItemInfo.offset + visibleItemInfo.size / 2f
                                val containerCenter = layoutInfo.viewportSize.height / 2f
                                val distance = (itemCenter - containerCenter).absoluteValue
                                
                                val maxDistance = layoutInfo.viewportSize.height / 2f
                                val fraction = 1f - (distance / maxDistance).coerceIn(0f, 1f)
                                
                                // Scale
                                val scale = if (fraction > 0.9f) 1.1f else 0.6f + 0.3f * fraction
                                scaleX = scale
                                scaleY = scale
                                
                                // Opacity
                                alpha = if (fraction > 0.9f) 1f else 0.15f + 0.4f * fraction
                                
                                // Cylindrical 3D rotation
                                val rotation = (distance / maxDistance) * 60f
                                val sign = if (itemCenter > containerCenter) -1f else 1f
                                rotationX = sign * rotation
                            } else {
                                alpha = 0f
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = String.format(format, item),
                        fontSize = 36.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = Color.White // Con số màu trắng sáng
                    )
                }
            }
        }
    }
}
