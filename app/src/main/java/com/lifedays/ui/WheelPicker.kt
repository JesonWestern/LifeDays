package com.lifedays.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/**
 * 单列滚轮选择器。
 *
 * 实现要点：
 * - 用 [LazyColumn] 的 `contentPadding` 上下各留 `visibleCount/2` 个条目高度，
 *   于是「第 0 项的顶部对齐 padding 起点」时，它恰好位于视口正中。
 * - [rememberSnapFlingBehavior] 配 [SnapPosition.Center] 做惯性吸附，
 *   松手后自动把最近的条目吸到中间，吸附完成后 `firstVisibleItemScrollOffset` 归零。
 * - 视觉高亮用实时计算的中心索引（跟手），对外回调只在**滚动停止**时触发一次，
 *   避免每帧外抛状态造成的抖动与无效重组。
 * - 上下渐隐用 `drawWithContent` 直接画在列表自身上，不能另加覆盖层 —— 会吃掉点击事件。
 */
@Composable
fun WheelPicker(
    itemCount: Int,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    label: (Int) -> String,
    modifier: Modifier = Modifier,
    itemHeight: Dp = 46.dp,
    visibleCount: Int = 5,
    fontSize: Int = 20,
) {
    if (itemCount <= 0) return

    val safeCount = itemCount
    val safeSelected = selectedIndex.coerceIn(0, safeCount - 1)

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = safeSelected)
    val flingBehavior = rememberSnapFlingBehavior(
        lazyListState = listState,
        snapPosition = SnapPosition.Center,
    )

    val half = visibleCount / 2
    val itemHeightPx = with(LocalDensity.current) { itemHeight.toPx() }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val currentOnSelected by rememberUpdatedState(onSelected)

    val surface = MaterialTheme.colorScheme.surface
    val fadeBrush = remember(surface) {
        Brush.verticalGradient(
            0.00f to surface,
            0.16f to Color.Transparent,
            0.84f to Color.Transparent,
            1.00f to surface,
        )
    }

    // 实时中心索引：第一项已经向上滚过半格时，中心其实是下一项
    val centerIndex by remember(safeCount, itemHeightPx) {
        derivedStateOf {
            val offsetShift = if (listState.firstVisibleItemScrollOffset > itemHeightPx / 2f) 1 else 0
            (listState.firstVisibleItemIndex + offsetShift).coerceIn(0, safeCount - 1)
        }
    }

    // 滚动停止 → 对外汇报一次
    LaunchedEffect(listState, safeCount) {
        snapshotFlow { listState.isScrollInProgress }
            .distinctUntilChanged()
            .collect { scrolling ->
                if (!scrolling) {
                    currentOnSelected(centerIndex)
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            }
    }

    // 外部值变化（切换年份导致天数收敛、点「今天」等）→ 同步滚轮位置
    LaunchedEffect(safeSelected, safeCount) {
        if (listState.firstVisibleItemIndex != safeSelected && !listState.isScrollInProgress) {
            listState.scrollToItem(safeSelected)
        }
    }

    Box(
        modifier = modifier.height(itemHeight * visibleCount),
        contentAlignment = Alignment.Center,
    ) {
        // 中央选中指示条
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(itemHeight)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.09f))
        )

        LazyColumn(
            state = listState,
            flingBehavior = flingBehavior,
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawContent()
                    drawRect(brush = fadeBrush, size = size)
                },
            contentPadding = PaddingValues(vertical = itemHeight * half),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            items(safeCount) { index ->
                WheelItem(
                    text = label(index),
                    selected = index == centerIndex,
                    itemHeight = itemHeight,
                    fontSize = fontSize,
                    onClick = { scope.launch { listState.animateScrollToItem(index) } },
                )
            }
        }
    }
}

@Composable
private fun WheelItem(
    text: String,
    selected: Boolean,
    itemHeight: Dp,
    fontSize: Int,
    onClick: () -> Unit,
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.82f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 900f),
        label = "wheelScale",
    )
    val alpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0.30f,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 900f),
        label = "wheelAlpha",
    )
    val interaction = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(itemHeight)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            fontSize = fontSize.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        )
    }
}
