sed -i 's/Canvas(modifier = Modifier.fillMaxSize()) {/val cPrimarySlate = PrimarySlate\n            val cPrimaryInk = PrimaryInk\n            val cTextMuted = TextMuted\n            val cNeumorphicSurface = NeumorphicSurface\n            Canvas(modifier = Modifier.fillMaxSize()) {/g' app/src/main/java/com/example/ui/components/ClockFace.kt
sed -i 's/color = PrimarySlate/color = cPrimarySlate/g' app/src/main/java/com/example/ui/components/ClockFace.kt
sed -i 's/color = PrimaryInk/color = cPrimaryInk/g' app/src/main/java/com/example/ui/components/ClockFace.kt
sed -i 's/color = TextMuted/color = cTextMuted/g' app/src/main/java/com/example/ui/components/ClockFace.kt
sed -i 's/color = NeumorphicSurface/color = cNeumorphicSurface/g' app/src/main/java/com/example/ui/components/ClockFace.kt
