# AkhirKab

A small Android app that tells you how long it has been since a date. Birthdays, a new job, the day you started something. "Akhir kab" is Urdu for "when, finally?".

## What I built

- Dashboard with all saved dates and the years, months and days passed since each one
- Calculator for the gap between any two dates, with totals from years down to seconds
- Title and emoji for each date
- Dark and light theme toggle

Everything is stored on the phone with Room.

## Screenshots

<img src="docs/screenshots/dashboard-empty.jpg" alt="Dashboard empty state: No occasions yet, tap + to add your first one" width="270">

Dashboard on first launch, before any occasion is added.

## Stack

Kotlin, Jetpack Compose, Material 3, Room, Koin, Navigation Compose, kotlinx-datetime. MVVM, with separate data, domain and presentation packages.

## How to run

```bash
git clone https://github.com/Alyasa62/AkhirKab.git
```

Open it in Android Studio and run the `app` configuration. Min SDK is 24.
