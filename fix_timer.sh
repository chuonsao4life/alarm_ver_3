sed -i 's/Canvas(modifier = Modifier.fillMaxSize().padding(22.dp)) {/val cNeumorphicSurfaceVariant = NeumorphicSurfaceVariant\n        val cPrimarySlate = PrimarySlate\n        Canvas(modifier = Modifier.fillMaxSize().padding(22.dp)) {/g' app/src/main/java/com/example/ui/components/TimerCircle.kt
sed -i 's/color = NeumorphicSurfaceVariant/color = cNeumorphicSurfaceVariant/g' app/src/main/java/com/example/ui/components/TimerCircle.kt
sed -i 's/color = PrimarySlate/color = cPrimarySlate/g' app/src/main/java/com/example/ui/components/TimerCircle.kt
