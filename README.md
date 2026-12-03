# Car Monitor Pro (Kotlin / Jetpack Compose)

## Ochish va yig'ish
1. Android Studio (Koala yoki yangiroq) o'rnating.
2. File > Open > shu papkani tanlang. Gradle sync tugashini kuting (internet kerak).
3. Testlar: app/src/test/.../ObdParserTest.kt ustida o'ng tugma > Run.
4. APK: Build > Build Bundle(s) / APK(s) > Build APK(s).
   Natija: app/build/outputs/apk/debug/app-debug.apk

Eslatma: gradle-wrapper.jar kiritilmagan. Android Studio uni o'zi yuklaydi;
terminaldan ./gradlew kerak bo'lsa, Studio ichidagi Terminal'da `gradle wrapper` ishga tushiring.

## Hozirgi holat (1-bosqich + 4-bosqichning parser qismi)
- Skelet, dark tema, 5 ta pastki tab, Room sxemasi (13 jadval), Hilt.
- OBD2 parser + ELM327 javob tozalagich + JUnit testlar.
- Bluetooth, DTC lug'ati, katalog, yoqilg'i, xarajat va h.k. — keyingi bosqichlarda.
