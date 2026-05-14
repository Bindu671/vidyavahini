# Testing Guide

## Local Smoke Test

1. Open the project in Android Studio.
2. Sync Gradle.
3. Run on an Android 13+ emulator or a low-end physical Android phone.
4. Confirm splash, language selection, phone login, profile setup, route selection, and dashboard open.
5. Use Firebase test phone numbers for OTP during development.

## Feature Checks

- Route selection: choose route and stop, close the app, reopen, confirm Room restores the selection.
- Ping: tap "Bus Just Crossed", verify `/pingUpdates` and `/busStatus` in Realtime Database.
- ETA: select a stop after the current landmark and confirm positive minutes are shown.
- Breakdown: tap report breakdown and verify `/alerts/{routeId}` plus route alert UI.
- Offline: disable network, send ping/breakdown/safe-reach, open Offline Sync and confirm pending count.
- Sync: restore network, tap Sync Now, confirm pending count returns to zero.
- Notifications: grant notification permission and confirm local route/safety notifications appear.
- Map view: open Live Bus Status and verify the billing-free route line, current bus marker, user stop, and stop list render.

## Accessibility

- Test with Android font size set to Large.
- Test TalkBack focus order on the dashboard buttons.
- Confirm button labels include Kannada and English where helpful.
- Check dark mode in Settings.

## Suggested Automated Tests

- Unit test `EtaCalculator` for before-stop, same-stop, after-stop, and delay cases.
- Room DAO test with an in-memory database.
- Repository tests with fake Firebase data sources before production rollout.
