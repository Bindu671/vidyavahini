# Deployment Guide

## Firebase

1. Create a Firebase project in the nearest region for your users.
2. Enable Phone Authentication.
3. Create a Realtime Database instance.
4. Upload `firebase/database.rules.json`.
5. Import starter routes from `firebase/sample-database.json`.
6. Add admin UIDs under `/admins`.
7. Replace `app/google-services.json` with the production file.

## Map View

This build is billing-free and does not use Google Maps SDK. The Live Bus Status screen uses a custom Compose route view, so no Google Cloud billing account or Maps API key is required.

## Release Build

1. Create a signing key in Android Studio.
2. Add signing config through Android Studio's Generate Signed Bundle wizard.
3. Build an Android App Bundle.
4. Test the release build on a real phone with slow network.
5. Upload to Play Console internal testing first.

## Operations

- Keep route writes admin-only.
- Monitor Realtime Database usage; pings can grow quickly.
- Add scheduled cleanup for old ping updates.
- Add Firebase Cloud Messaging topics per route for production notifications.
- Add a Cloud Function or trusted backend for SMS/WhatsApp parent notifications.
