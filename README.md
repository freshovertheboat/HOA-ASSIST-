# Hoa - Cat assistant (Android / Kotlin)

A Jetpack Compose + Room + AlarmManager Android companion for cat parents.

## Tabs & Features
- **Care**: Feeding, Hydration, Litter, Medicine, and Vet reminders (one-time & daily), quick `+3h Water Check`, and `BOOT_COMPLETED` rescheduling.
- **Cat Language**: Tail positions (vertical question mark, puffed/bottlebrush, low/tucked, fast whipping), slow blinks, kneading, situations, and what to do.
- **Health Guide**: Stool color/consistency meanings, skipped meals vs. 24h+ not eating, mood/urinary red flags, and Safe vs. Toxic food reference.
- **Cats**: Multi-cat profiles with weight (kg), age, and diet/med notes.

## GitHub Actions CI
- Includes `gradle.properties` with `android.useAndroidX=true` and `android.nonTransitiveRClass=true`.
- Includes `.github/workflows/android.yml`, which installs Gradle 8.11.1 automatically via `gradle/actions/setup-gradle@v4` so it compiles without a committed `gradlew` / `gradle-wrapper.jar`.
- Extract this zip and upload the contents (`settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `app/`, `gradle/`, `.github/`) directly to your GitHub repo root.
