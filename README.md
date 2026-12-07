# Pocket Math

**Java 17 · Android · Material 3 · SQLite · minSdk 23 · targetSdk 36**

An offline math and text companion for Android. The calculator evaluates integer expressions **exactly**, with every operation overflow-checked and no floating-point rounding, and explains each step, and can draw the expression as a tree you can explore. A second screen cleans up text and counts words, characters and lines. Recent calculations are kept in on-device SQLite, where you can search, share or save them as CSV.

## Requirements

- Android Studio or the command-line tools with SDK platform 36 (Android Gradle Plugin 9.5)
- JDK 17 or newer
- A device or emulator running Android 6.0 (API 23) or newer. A debug APK can be built locally; there is no way to run it without Android.

## Build and run

Open the project in Android Studio and run the `app` configuration, or use the Gradle wrapper:

```sh
./gradlew installDebug       # build and install on a connected device or emulator
./gradlew test               # JVM unit tests for the pure Java packages
./gradlew connectedAndroidTest   # main flow and database migration, on a device
```

## Layout

```
app/src/main/java/org/example/pocketmath/
  engine/     lexer, recursive-descent parser, checked evaluator (pure Java, no Android imports)
  text/       text clean-up and Unicode-aware counts (pure Java)
  tree/       expression tree layout (pure Java)
  history/    SQLite storage, schema versions, search and export
  Main, TextTools and Workbench screens
app/src/test/ JUnit tests for engine and text
```

[How it works](docs/DEEP_DIVE.md)
