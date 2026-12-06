# Cashoped

![Version](https://img.shields.io/badge/version-1.0--beta-00AA13)
![Platform](https://img.shields.io/badge/platform-Android%207.0%2B-1F2328)
![License](https://img.shields.io/badge/license-MIT-FF6B00)
![Languages](https://img.shields.io/badge/languages-English%20%7C%20Indonesia-00AA13)

> **EN:** Game top-up & bill payments (PPOB), fast, secure, automated.  
> **ID:** Top up game & PPOB, cepat, aman, otomatis.

---

## 🇬🇧 English Documentation

### 1. Overview
Cashoped is an Android client application built with Kotlin, Material Design 2 (XML View System), and defense-in-depth mobile security for digital bill payments (PPOB) and automated game top-ups. Users can manage an in-app wallet balance, purchase game credits, pay utility bills, inspect real-time transaction statuses, and switch seamlessly between English and Bahasa Indonesia.

### 2. Core Features
- **Game Top-Up:** Mobile Legends, Free Fire, PUBG Mobile, Genshin Impact, Valorant, Call of Duty Mobile, Honkai Star Rail, and Honor of Kings with per-game User ID / Zone ID regex validation, nominal grid, and instant checkout.
- **PPOB Services:** Mobile credit (Pulsa), Data plans, PLN Prepaid Tokens, PDAM water bills, TV & Internet (IndiHome, Biznet), E-Money top-ups (GoPay, OVO, DANA), Digital Vouchers (Google Play, Steam), and Bank Transfers.
- **Payment Gateway & Wallet:** Cashoped Balance, QRIS (rendered via ZXing), Virtual Accounts (BCA, BNI, BRI, Mandiri), E-Wallets, and Retail outlets with a 15-minute payment countdown and exponential-backoff status polling.
- **Security & Privacy:**
  - TLS 1.2+ only (`usesCleartextTraffic="false"`), configurable OkHttp `CertificatePinner`
  - HMAC-SHA256 request signing with timestamp + nonce anti-replay headers
  - JWT + Refresh Token stored in hardware-backed `EncryptedSharedPreferences`
  - Local Room database encrypted via **SQLCipher**
  - 6-digit transaction PIN (salted SHA-256), AndroidX Biometric login, RootBeer root detection, Play Integrity API check, and `FLAG_SECURE` screenshot protection on payment screens.

### 3. Screenshots
- `docs/screenshots/home_dashboard.png` — Balance card, service categories, popular products
- `docs/screenshots/game_detail.png` — Game ID validation & nominal selector
- `docs/screenshots/payment_instruction.png` — QRIS & Virtual Account countdown
- `docs/screenshots/history_detail.png` — Transaction history & CSV export

### 4. Architecture (CRITICAL)
```text
+-------------------+        HTTPS + JWT + HMAC        +------------------------+
|  Cashoped Android |  ----------------------------->  |  Cashoped Backend API  |
|  (Frontend App)   |  <-----------------------------  |  (Node.js / Go / PHP)  |
+-------------------+      JSON + FCM Push Updates     +-----------+------------+
                                                                   |
                          +----------------------------------------+----------------------------------------+
                          |                                                                                 |
                          v                                                                                 v
         +---------------------------------+                                               +---------------------------------+
         |   Top-Up Provider Orchestrator  |                                               |     Payment Gateway Provider    |
         |   (Digiflazz / VIP / IRS)       |                                               | (Midtrans / Xendit / Tripay)    |
         +---------------------------------+                                               +---------------------------------+
```

**Why Provider API Keys MUST NOT Be Stored in the Android App:**
1. Any secret packaged inside an APK can be extracted via reverse engineering (`apktool`, `jadx`, memory inspection).
2. Cashoped Android **never** calls Digiflazz, VIP Reseller, IRS, Midtrans Server API, Xendit, or Tripay directly.
3. The Android app signs requests to your **Cashoped Backend**, and only the backend holds server keys, executes provider/gateway API calls, verifies payment webhooks, and updates user balances atomically.

### 5. Installation & Configuration
1. **Clone & Configure `.env.kt`:**
   ```bash
   cp .env.example.kt .env.kt
   ```
   Edit `.env.kt` with your `APP_BASE_URL`, `HMAC_SECRET` (client request signing key), `CERT_PIN_SHA256`, and feature flags. `.env.kt` is listed in `.gitignore` and never committed.
2. **Backend Setup:**
   Deploy a companion backend (e.g., Node.js/Express, Go/Fiber, or Laravel) implementing the REST endpoints defined in `app/src/main/java/com/cashoped/network/ApiService.kt` (`/auth/*`, `/user/*`, `/catalog/products`, `/topup/order`, `/payments/*`, `/transactions`, `/notifications`).
3. **Build APK:**
   ```bash
   gradle assembleDebug
   ```

### 6. Usage Guide
1. **Register / Login:** Create an account with email/phone + password, verify via SMS/WhatsApp OTP, or enable Biometric Sign-In in Security settings.
2. **Top Up Balance:** Tap **Top Up** on the Home balance card, enter an amount (min Rp 10.000), choose QRIS/VA/E-Wallet, and complete payment before the 15-minute timer expires.
3. **Buy Game Top-Up or PPOB:** Select a game or PPOB service, enter your User ID / Customer ID, choose a nominal, confirm via the modal bottom sheet, and authorize with your 6-digit PIN.
4. **Track History:** View real-time status under the **History** tab (`All`, `Success`, `Pending`, `Failed`) or export records to CSV.

### 7. Tech Stack
- **Language:** Kotlin
- **UI:** Classic XML Layouts + ViewBinding + Material Design 2 (`com.google.android.material:material`)
- **Networking:** Retrofit + OkHttp + Gson + CertificatePinner
- **Database:** Room + SQLCipher (`net.zetetic:sqlcipher-android`)
- **Security:** EncryptedSharedPreferences, AndroidX Biometric, RootBeer, Play Integrity API, HMAC-SHA256
- **Localization:** AndroidX AppCompat (`AppCompatDelegate.setApplicationLocales()`) for English (`values`) & Indonesian (`values-in`)
- **Messaging & QR:** Firebase Cloud Messaging + ZXing Core

### 8. Project Structure
```text
.
├── .env.example.kt
├── .env.kt (gitignored)
├── app/src/main/java/com/cashoped/
│   ├── CashopedApp.kt
│   ├── auth/          # AuthRepository
│   ├── data/          # CashopedDatabase (SQLCipher), DAOs, CatalogSeed
│   ├── model/         # User, Product, Game, Transaction, Auth DTOs
│   ├── network/       # ApiService, ApiClient, AuthInterceptor, ApiResponse
│   ├── notifications/ # CashopedMessagingService (FCM)
│   ├── payment/       # PaymentRepository, PaymentGatewayClient, PaymentStatusPoller
│   ├── ppob/          # PpobRepository
│   ├── security/      # SecurePrefs, PinManager, HmacSigner, RootDetector, IntegrityChecker, ScreenProtector
│   ├── topup/         # TopupRepository, TopupProviderClient
│   ├── ui/            # Splash, Auth, Main, Home, TopUp, PPOB, Payment, History, Notifications, Profile, Settings
│   └── utils/         # LocaleHelper, ThemeHelper, CurrencyFormatter, DateFormatter, QrGenerator, CsvExporter
└── app/src/main/res/
    ├── values/strings.xml      # English
    └── values-in/strings.xml   # Bahasa Indonesia
```

### 9. System Requirements
- Android 7.0 (API 24) or higher
- Minimum 2 GB RAM & 100 MB free storage
- Active HTTPS internet connection

### 10. Known Limitations
- **Requires a Backend Server:** This Android app is a client frontend and cannot process live financial transactions standalone without a deployed backend API.
- **Provider Accounts Required:** Integrating Digiflazz / VIP Reseller / IRS requires an active merchant deposit account.
- **Payment Gateway Verification:** Midtrans / Xendit / Tripay / Duitku production access requires business/legal KYC verification.
- **Server Keys Must Stay on Backend:** Never place `DIGIFLAZZ_API_KEY`, `MIDTRANS_SERVER_KEY`, `JWT_SECRET`, or `TRIPAY_PRIVATE_KEY` in client APK code.
- **KYC Limits:** High-value wallet transfers and large top-ups may require backend KYC verification depending on local regulations.

### 11. Roadmap
- **v1.0 Beta:** Core Game Top-Up, PPOB, Payment Gateway instructions, SQLCipher + HMAC + PIN security, EN/IN localization.
- **v1.0 Stable:** Automated KYC upload flow, multi-currency wallet support, receipt PDF sharing.
- **v2.0:** Saved favorite game IDs, scheduled monthly bill auto-pay, merchant reseller sub-accounts.

### 12. Contributing & License
Contributions are welcome via Pull Requests. Licensed under the **MIT License**.

### 13. Disclaimer
- Cashoped is an independent application and is **not** affiliated with or an official app of Digiflazz, VIP Reseller, Midtrans, Xendit, Tripay, Moonton, Garena, Riot Games, or any listed biller/game publisher.
- Financial transactions carry inherent operational risk; ensure your backend, webhook signature verification, and database locks are thoroughly audited before production deployment.
- Operators deploying PPOB / wallet services in Indonesia must comply with applicable **OJK** and **Bank Indonesia (BI)** payment regulations.

### 14. Repository
- Android Client: `https://github.com/cashoped/cashoped-android`
- Companion Backend Reference: `https://github.com/cashoped/cashoped-backend`

---

## 🇮🇩 Dokumentasi Bahasa Indonesia

### 1. Deskripsi Singkat
**Cashoped** adalah aplikasi Android PPOB dan top-up game otomatis yang dirancang dengan antarmuka Material Design 2 yang bersih, cepat, dan keamanan berlapis. Pengguna dapat mengisi saldo dompet, membeli voucher game, membayar tagihan rumah tangga, memantau status transaksi secara real-time, serta mengganti bahasa aplikasi antara English dan Bahasa Indonesia kapan saja.

### 2. Fitur Utama
- **Top Up Game:** Mobile Legends, Free Fire, PUBG Mobile, Genshin Impact, Valorant, CODM, Honkai Star Rail, dan Honor of Kings dengan validasi format User ID / Zone ID.
- **PPOB Lengkap:** Pulsa, Paket Data, Token Listrik PLN, PDAM, TV Kabel & Internet, E-Money (GoPay, OVO, DANA, ShopeePay), Voucher Digital, dan Transfer Bank.
- **Pembayaran Otomatis:** Saldo Cashoped, QRIS, Virtual Account (BCA, BNI, BRI, Mandiri), E-Wallet, dan Gerai Retail dengan batas waktu 15 menit dan polling status *exponential backoff*.
- **Keamanan Berlapis:** Enkripsi TLS 1.2+, *Certificate Pinning*, penandatanganan request HMAC-SHA256 + nonce anti-replay, JWT di `EncryptedSharedPreferences`, database Room terenkripsi **SQLCipher**, PIN transaksi 6 digit (salted SHA-256), Biometrik, deteksi root (RootBeer), Play Integrity, dan anti-screenshot (`FLAG_SECURE`) di halaman pembayaran.

### 3. Arsitektur Sistem (PENTING)
```text
[ Aplikasi Android Cashoped ] ──(HTTPS + JWT + HMAC)──▶ [ Backend Server Cashoped ]
                                                               │
                     ┌─────────────────────────────────────────┴─────────────────────────────────────────┐
                     ▼                                                                                   ▼
     [ Provider Top-Up: Digiflazz / VIP / IRS ]                                     [ Payment Gateway: Midtrans / Xendit / Tripay ]
```
- **Aplikasi Android** bertindak sebagai frontend klien.
- **Backend Server (Node.js / Go / PHP)** menangani autentikasi JWT, validasi saldo, pemanggilan API provider top-up, pembuatan transaksi payment gateway, verifikasi webhook, dan pembaruan status database.
- **JANGAN PERNAH** memanggil API provider top-up atau payment gateway secara langsung dari aplikasi Android karena API key dapat diekstrak dari APK.

### 4. Cara Instalasi & Penggunaan
1. Salin `.env.example.kt` menjadi `.env.kt` dan sesuaikan `APP_BASE_URL` serta `HMAC_SECRET` agar cocok dengan backend Anda.
2. Jalankan backend Cashoped terlebih dahulu sesuai kontrak endpoint di `ApiService.kt`.
3. Build APK dengan `gradle assembleDebug`, masuk/daftar akun, isi saldo melalui menu **Isi Saldo**, pilih layanan game atau PPOB, konfirmasi pesanan, dan masukkan PIN 6 digit.

### 5. Batasan yang Diketahui & Disclaimer
- Aplikasi membutuhkan **backend server aktif**, akun **provider top-up berbayar**, dan verifikasi bisnis **payment gateway** untuk transaksi produksi.
- Aplikasi ini bukan aplikasi resmi dari penerbit game maupun penyedia layanan pembayaran mana pun.
- Pastikan keamanan backend dan kepatuhan terhadap regulasi **OJK & Bank Indonesia (BI)** sebelum digunakan secara komersial.
