# Calendar (FOSS Android App)

An offline-first, zero-telemetry Android calendar application built with Kotlin, Jetpack Compose, Material 3 (dynamic color), Clean Architecture (MVVM), Hilt, Room, `AlarmManager`, and `CalendarContract` integration.

## Key Specifications
- **App Name:** Calendar
- **Package ID:** `org.foss.calendar`
- **Min SDK:** 26 (Android 8.0)
- **Target / Compile SDK:** 36
- **Architecture:** Clean Architecture (`domain` / `data` / `presentation`) with MVVM + StateFlow
- **DI:** Dagger Hilt
- **Persistence:** Room (`CalendarDatabase`) + optional two-way sync via system `CalendarContract`
- **Reminders:** `AlarmManager` exact alarms + `BootReceiver` to reschedule reminders after reboot
- **Privacy:** Zero telemetry, no internet permission required, strictly FOSS-licensed dependencies

## Views Included
- **Month View:** Classic calendar grid with Sunday highlights, event color dots, and day agenda list.
- **Week View:** Horizontal 7-day selector with per-day event counts and weekly agenda.
- **Day View:** 24-hour timeline with an all-day event header.
- **Event List View:** Chronologically grouped upcoming events.
- **Event Detail & Editor:** Full create, edit, and delete flow with date/time pickers, color palette, all-day toggle, and reminder intervals.

## Icons
Your attached calendar icon has been processed into all Android launcher mipmap densities (`mdpi`, `hdpi`, `xhdpi`, `xxhdpi`, `xxxhdpi`), round icons, and an adaptive icon (`mipmap-anydpi-v26`).

## Building & CI/CD (GitHub Actions)
The repository includes `.github/workflows/build.yml` which triggers on push/PR to `main`, sets up JDK 17, runs `./gradlew assembleRelease`, signs the release APK using `r0adkll/sign-android-release@v1`, and uploads `app-release.apk`.

### Required GitHub Repository Secrets for Signing
Add these under **Settings → Secrets and variables → Actions**:
- `SIGNING_KEY`: Base64-encoded keystore (`base64 -w 0 release.jks`)
- `KEY_ALIAS`: Key alias inside the keystore
- `KEY_STORE_PASSWORD`: Keystore password
- `KEY_PASSWORD`: Private key password

### Gradle Wrapper Note
Before pushing to GitHub, run `gradle wrapper` locally (or open the project once in Android Studio) to generate `gradle/wrapper/gradle-wrapper.jar` and the platform `gradlew` scripts matching `gradle/wrapper/gradle-wrapper.properties`.
