# TAKWatch

<img src="https://raw.githubusercontent.com/TDF-PL/TAKWatch-IQ/main/images/screenshot-2.jpeg" width="200" height="200">

> **Maintained fork.** TAKWatch was created by [TDF-PL](https://github.com/TDF-PL/TAKWatch). This fork, [TX-RX/TAKWatch](https://github.com/TX-RX/TAKWatch), continues its maintenance under the same GPL-3.0 license.
> Watch app fork: [TX-RX/TAKWatch-IQ](https://github.com/TX-RX/TAKWatch-IQ)

## Description
TAKWatch is an ATAK plugin that communicates with Garmin devices running TAKWatch-IQ (https://github.com/TX-RX/TAKWatch-IQ) application.

## Features
- Sending heart rate to ATAK
- Receiving waypoints from ATAK (persisted on the watch)
- Receiving markers from ATAK (not persisted on the watch)
- Triggering Emergency alert from watch (when SELECT button pressed 5 times rapidly)
- Creating vectors to markers
- Sending routes from ATAK to watch
- Sending chat messages
- Triggering ATAK wipe from watch (when BACK button pressed 5 times rapidly)

## Equipment supported
See the [watch app README](https://github.com/TX-RX/TAKWatch-IQ#equipment-supported).

## Building
Targets ATAK 5.6.0 and builds against 5.7 and 5.8 too. In `local.properties` set `sdk.dir` and `takdev.plugin` (path to `atak-gradle-takdev.jar` inside an ATAK SDK), then:

```
./gradlew assembleCivDebug -Patak.version=5.6.0
```

Offline release builds are not obfuscated against ATAK and will not load in a store build of ATAK; submit the source to the TAK.gov third-party pipeline for a signed APK.

## Screenshots

<img src="https://raw.githubusercontent.com/TDF-PL/TAKWatch-IQ/main/images/screenshot-1.png" width="200" height="200">
<img src="https://raw.githubusercontent.com/TDF-PL/TAKWatch-IQ/main/images/screenshot-3.jpeg" width="200" height="200">


## Releases

No releases have been published from this fork yet.
