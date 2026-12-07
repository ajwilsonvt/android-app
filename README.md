# Pocket Math

**Java · Android SDK 24 · AppCompat · SQLite · minSdk 15**

An offline math and text companion for Android. The calculator evaluates integer expressions **exactly**, with every operation overflow-checked and no floating-point rounding, and explains each step. A second screen cleans up text and counts words, characters and lines. Recent calculations are kept in on-device SQLite.

## Requirements

- Android Studio 2.1+ with the Android SDK (platform 24, build-tools 24.0.1)
- JDK 8
- An Android device or emulator running Android 4.0.3 (API 15) or newer

## Build and run

Open the project in Android Studio and run the `app` configuration, or use the Gradle wrapper:

```sh
./gradlew installDebug       # build and install on a connected device or emulator
./gradlew test               # JVM unit tests for the engine and text tools
```

## Layout

```
app/src/main/java/org/example/pocketmath/
  engine/     lexer, recursive-descent parser, checked evaluator (pure Java, no Android imports)
  text/       text clean-up and Unicode-aware counts (pure Java)
  history/    SQLite storage for recent calculations
  MainActivity, TextToolsActivity
app/src/test/ JUnit tests for engine and text
```

[How it works](docs/DEEP_DIVE.md)
