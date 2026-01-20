package com.example.orientationcontrol.ui.composable

import android.content.pm.ActivityInfo
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.StayCurrentLandscape
import androidx.compose.material.icons.filled.StayCurrentPortrait
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun FloatingButton(
    onSingleClick: () -> Unit,
    onOrientationSelected: (Int) -> Unit,
    onDrag: (IntOffset) -> Unit,
    onLongPress: () -> Unit,
    expanded: Boolean
) {
    var offset by remember { mutableStateOf(IntOffset.Zero) }

    Box(
        modifier = Modifier
            .offset { offset }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onSingleClick() },
                    onLongPress = { onLongPress() }
                )
            }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    offset = IntOffset(
                        (offset.x + dragAmount.x).roundToInt(),
                        (offset.y + dragAmount.y).roundToInt()
                    )
                    onDrag(offset)
                }
            }
    ) {
        Column {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.6f)),
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Orientation Control",
                    tint = Color.White
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column {
                    IconButton(onClick = { onOrientationSelected(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT) }) {
                        Icon(imageVector = Icons.Default.StayCurrentPortrait, contentDescription = "Portrait", tint = Color.White)
                    }
                    IconButton(onClick = { onOrientationSelected(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE) }) {
                        Icon(imageVector = Icons.Default.StayCurrentLandscape, contentDescription = "Landscape", tint = Color.White)
                    }
                    IconButton(onClick = { onOrientationSelected(ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT) }) {
                        Icon(imageVector = Icons.Default.ScreenRotation, contentDescription = "Reverse Portrait", tint = Color.White)
                    }
                    IconButton(onClick = { onOrientationSelected(ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE) }) {
                        Icon(imageVector = Icons.Default.ScreenRotation, contentDescription = "Reverse Landscape", tint = Color.White)
                    }
                }
            }
        }
    }
}
