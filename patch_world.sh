sed -i '/        if (uiState.isAddCityDialogOpen) {/i \
        // Gradient overlay at the bottom to fade out list\
        Box(\
            modifier = Modifier\
                .fillMaxWidth()\
                .height(180.dp)\
                .align(Alignment.BottomCenter)\
                .background(\
                    androidx.compose.ui.graphics.Brush.verticalGradient(\
                        0f to Color.Transparent,\
                        0.6f to NeumorphicBackground,\
                        1f to NeumorphicBackground\
                    )\
                )\
        )\
' app/src/main/java/com/example/ui/worldclock/WorldClockScreen.kt
