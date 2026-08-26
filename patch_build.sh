sed -i 's/alias(libs.plugins.secrets)//g' app/build.gradle.kts
sed -i 's/alias(libs.plugins.google.services)//g' app/build.gradle.kts
sed -i '/secrets {/,+4d' app/build.gradle.kts
sed -i '/googleServices {/d' app/build.gradle.kts
sed -i '/implementation(platform(libs.firebase.bom))/d' app/build.gradle.kts
sed -i '/implementation(libs.converter.moshi)/d' app/build.gradle.kts
sed -i '/implementation(libs.firebase.ai)/d' app/build.gradle.kts
sed -i '/implementation(libs.firebase.appcheck.recaptcha)/d' app/build.gradle.kts
sed -i '/implementation(libs.logging.interceptor)/d' app/build.gradle.kts
sed -i '/implementation(libs.moshi.kotlin)/d' app/build.gradle.kts
sed -i '/implementation(libs.okhttp)/d' app/build.gradle.kts
sed -i '/implementation(libs.retrofit)/d' app/build.gradle.kts
sed -i '/"ksp"(libs.moshi.kotlin.codegen)/d' app/build.gradle.kts
