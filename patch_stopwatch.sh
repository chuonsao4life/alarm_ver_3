sed -i '/    Box(/,/        LazyColumn(/!b; /        LazyColumn(/i \
        // Gradient overlay at the bottom to fade out lap list\
        Box(\
            modifier = Modifier\
                .fillMaxWidth()\
                .height(120.dp)\
                .align(Alignment.BottomCenter)\
                .background(\
                    androidx.compose.ui.graphics.Brush.verticalGradient(\
                        colors = listOf(Color.Transparent, NeumorphicBackground),\
                        startY = 0f,\
                        endY = Float.POSITIVE_INFINITY\
                    )\
                )\
        )\
' app/src/main/java/com/example/ui/stopwatch/StopwatchScreen.kt
