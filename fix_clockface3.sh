sed -i 's/val innerDialSize = 220.dp/val innerDialSize = 220.dp\n    val cPrimarySlate = PrimarySlate\n    val cPrimaryInk = PrimaryInk\n    val cTextMuted = TextMuted\n    val cNeumorphicSurface = NeumorphicSurface/g' app/src/main/java/com/example/ui/components/ClockFace.kt
sed -i 's/val cPrimarySlate = PrimarySlate//g' app/src/main/java/com/example/ui/components/ClockFace.kt
sed -i 's/val cPrimaryInk = PrimaryInk//g' app/src/main/java/com/example/ui/components/ClockFace.kt
sed -i 's/val cTextMuted = TextMuted//g' app/src/main/java/com/example/ui/components/ClockFace.kt
sed -i 's/val cNeumorphicSurface = NeumorphicSurface//g' app/src/main/java/com/example/ui/components/ClockFace.kt
