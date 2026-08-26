sed -i 's/Canvas(modifier = Modifier.fillMaxSize()) {/val cPrimarySlate = PrimarySlate\n            val cTextMuted = TextMuted\n            Canvas(modifier = Modifier.fillMaxSize()) {/g' app/src/main/java/com/example/ui/components/StopwatchCircle.kt
sed -i 's/PrimarySlate.copy/cPrimarySlate.copy/g' app/src/main/java/com/example/ui/components/StopwatchCircle.kt
sed -i 's/TextMuted.copy/cTextMuted.copy/g' app/src/main/java/com/example/ui/components/StopwatchCircle.kt
