# Hairline — Free, Private Hair Loss & Recovery Tracker (Android)

**Hairline** is a 100% free, offline-first Android app built for people tracking male or female pattern hair loss recovery. All photos, treatment logs, and scale analyses stay **strictly on your device**—no accounts, no cloud uploads, no subscriptions, and no ads.

---

## Key Features

- **Guided 5-Angle Camera & Day-1 Ghost Overlay**
  - Capture **Front Hairline**, **Left Temple**, **Right Temple**, **Crown**, and **Top View** photos.
  - Overlay your Day-1 baseline photo at adjustable opacity (`10%–70%`) with a precision alignment reticle so every photo matches the same angle and distance.
  - **Post-Capture Review**: Inspect sharpness and lighting, add an optional note, and **Retake** or **Save**.
- **Twice-Weekly (2x/Week) Tracking Rhythm**
  - Hair grows slowly, so daily photos cause burnout. Pick your 2 preferred scan days (e.g., **Mon & Thu**) with optional offline **2x/week reminder notifications**.
- **Side-by-Side & Split-Slider Comparison**
  - Compare any two dates side-by-side or drag an interactive **Before / After Split Slider** across your timeline.
- **On-Device Norwood (1–7) & Ludwig (I–III) Scale Analyzer**
  - Locally analyzes your saved photos for **Temple / Hairline Coverage %**, **Crown Density %**, and **Top / Mid-Scalp Density %**, plus a lighting & sharpness check, to estimate your current stage and track changes over time.
- **Treatment Protocol & Shedding Log**
  - Track daily or weekly treatments (**Topical Minoxidil + Finasteride**, **Topical Minoxidil**, **Oral Finasteride**, **Ketoconazole Shampoo**, **Microneedling**, or custom items) alongside 1–5 shedding and scalp comfort logs.

---

## How to Install (Android 8.0+)

1. Download the latest `app-debug.apk` from the **Releases** section.
2. Tap the downloaded `.apk` file on your Android phone.
3. If prompted, allow **Install unknown apps** for your browser/Files app.
4. *(If Google Play Protect asks about an unverified developer, tap **More details → Install anyway**.)*

---

## Tech Stack

- **Kotlin + Jetpack Compose** (Material 3)
- **CameraX** for guided photo capture
- **Room (SQLite)** for local photo metadata and treatment logs
- **WorkManager** for offline 2x/week scan reminders
- **Android Bitmap / YCbCr Vision Heuristics** for on-device scalp & hairline analysis

---

## Disclaimer

Hairline is an informational progress-tracking tool and **does not provide medical advice or diagnosis**. Consult a qualified dermatologist for medical treatment decisions.
