# SofaScore Island — starter module

A separate Android add-on for Ajitpal's Dynamic Island app. It provides a local one-match editor and a Dynamic Island card/tile bridge.

## Current scope
- Separate application ID: `io.lousic.sofascoreisland`
- Android min SDK 31 / target SDK 35
- Dynamic Island module SDK dependency: `com.github.ajitpal.dynamic-island-android:module-sdk:v2.0.0`
- No permissions, ads, analytics, trackers, or network requests
- Stores the selected match locally and posts a card when the module connects or its tool is tapped

## Important limitation
This starter does **not** fetch SofaScore data or update scores automatically. SofaScore does not provide a confirmed public API for this use, and this project does not scrape private endpoints or read notifications. An authorized provider/API must be selected before automatic live updates can be implemented.

## Build
Open this folder in Android Studio with JDK 17+ and Android SDK 35 installed, then sync Gradle and run `:module:assembleDebug`.

## Test on phone
1. Install the Dynamic Island host app and this module's debug APK.
2. In Dynamic Island → Modules → Developers, enable **Allow unverified modules** for local testing.
3. Enable **Island · Football Match** and open its settings screen to enter a match.
4. Use the module's **Show match** tool to post the card.

The unverified-module setting is only for your own local test build. A public catalogue release needs a developer signing key and maintainer review.
