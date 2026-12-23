# OmniApp

OmniApp is an all-in-one Android application built with Kotlin and Jetpack Compose.

## Modules
- **DompetKu** — personal finance tracking and budgets.
- **SekolahKu** — schedules, assignments, exams, and study notes.
- **Ingatkan** — tasks, reminders, calendar, and goals.
- **DokumenKu** — document templates and PDF-oriented workflows.
- **Asisten AI** — a dedicated assistant interface prepared for an online AI backend.

## Design
Bright white dashboard, soft light-blue gradients, restrained pastel accents, rounded cards, and a friendly robot-head assistant control.

## Build
The project uses JDK 17 and Gradle. Run `gradle :app:assembleDebug`.

GitHub Actions builds and uploads the debug APK as the `OmniApp-debug` artifact.

## Current scope
This repository contains the Android app foundation and interactive navigation/UI prototype. Finance persistence, reminder scheduling, document generation/PDF export, and secure online AI backend integration are planned implementation stages. No API key is embedded in the APK.
