# HASHI BANK — Android App

Native Android app built with **Kotlin**, **Jetpack Compose**, and **Material 3** for the [HASHI BANK](../README.md) personal savings tracker.

## Features

- **PIN Lock Screen**: Tactile numeric keypad with 4-digit auto-submit, shake animation on invalid PIN, and server status indicator.
- **Dashboard (`Totals`)**:
  - Hero **Bank Total** card with savings/debt state and member/transaction counts.
  - Per-member balance cards with pool share progress bars.
  - Recent transactions list with type filters (`All`, `Deposits`, `Withdrawals`) and member filters.
  - Tappable transaction rows opening a detail bottom sheet.
- **Add Deposit (`Deposit`)**: Member chips showing current balance, numeric amount input with quick-amount chips (`৳500`, `৳1000`, `৳2000`, `৳5000`), month dropdown, year field, 4-digit PIN confirmation, and confirmation checkbox.
- **Process Withdrawal (`Withdraw`)**: Same secure workflow with live balance readout and warning notice if a withdrawal creates a debt balance.
- **Connection Settings**:
  - Connects by default to the live backend at `https://hashibank.vercel.app`.
  - Test connectivity (`GET /api/health`) and configure a custom HTTPS server URL (`http://` is permitted only for `localhost`, `127.0.0.1`, and `10.0.2.2`).
  - **Offline Demo Mode** toggle seeded with sample data matching `prisma/seed.ts` (`Habib`, `Shitu`, PIN `7042`).

## Backend API Endpoints Used

- `GET /api/health`
- `POST /api/auth/verify-pin`
- `POST /api/init`
- `GET /api/users`
- `GET /api/totals`
- `GET /api/deposits` / `POST /api/deposits`
- `POST /api/withdrawals`

## Build & Test

Requirements: JDK 17+ and Android SDK 36 (`compileSdk = 36`, `minSdk = 26`).

```bash
cd android
./gradlew testDebugUnitTest assembleDebug
```

The debug APK is written to:

```text
android/app/build/outputs/apk/debug/app-debug.apk
```

## Project Structure

```text
android/app/src/main/java/com/hashibank/app/
├── MainActivity.kt               # Edge-to-edge host, top bar, bottom nav, snackbars
├── data/
│   ├── AppPreferences.kt         # Server URL & demo mode prefs (PIN is never stored)
│   ├── CurrencyFormatter.kt      # BDT (৳) formatting, debt labels, date parsing
│   ├── HasiBankRepository.kt     # OkHttp API client + offline Demo repository
│   ├── Models.kt                 # Kotlinx Serialization DTOs + flexible ID serializer
│   └── UrlValidator.kt           # Server URL normalization & HTTPS enforcement
└── ui/
    ├── HasiBankViewModel.kt      # Auth, dashboard, filter, form, and settings state
    ├── screens/
    │   ├── PinLockScreen.kt
    │   ├── ServerSettingsDialog.kt
    │   ├── TotalsScreen.kt
    │   └── TransactionFormScreen.kt
    └── theme/
        ├── Color.kt
        └── Theme.kt
```
