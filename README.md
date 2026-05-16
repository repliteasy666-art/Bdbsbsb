# SkinAI – Smart Skin Analysis & Routine Builder

Production-ready Android scaffolding for an AI-powered skin analysis app.
Kotlin + Jetpack Compose, single-activity, Room for local persistence,
CameraX for face scanning, Google ML Kit for face detection, and a
pluggable on-device skin-analysis engine.

> **Disclaimer**: SkinAI provides cosmetic skincare guidance only.
> This is **not a medical diagnosis**. Consult a dermatologist for
> clinical concerns.

---

## Build & Run

```bash
./gradlew :app:assembleDebug
# APK at app/build/outputs/apk/debug/app-debug.apk
```

Requirements:

- JDK 17
- Android SDK 34
- A wrapper-less environment will need Gradle 8.7+ on PATH; otherwise add
  the standard `gradle wrapper` files locally.

---

## Architecture

```
ui (Compose screens + components + nav)
        │
        ▼
viewmodel (ScanVM, ResultsVM, ProductsVM)
        │
        ▼
ai ─────┐         routine ────┐         product ────┐
SkinAnalyzer     RoutineBuilder        ProductIntelligence
LightingDetector DecisionRules         ProductCatalog
FaceDetector     IngredientCompatibility
        │             │                       │
        └─────► domain.model ◄─────────────────┘
                      │
                      ▼
              data.db (Room: 5 entities, 4 DAOs, repos)
```

- `ai/SkinAnalyzer` is an interface. The default `HeuristicSkinAnalyzer`
  computes per-region image statistics (luminance, redness, edge density,
  highlight density) and blends them with self-report flags to produce
  0-100 severity scores per concern. To upgrade to a learned model, drop
  in a `TFLiteSkinAnalyzer` that implements the same interface and wire
  it in `AppContainer`.
- `routine/DecisionRules` encodes the spec's clinical rules
  (acne → SA/BPO/retinoid; barrier damage → no acids, ceramides + panthenol;
  pigmentation → vit C / niacinamide / SPF; sensitive → fragrance-free;
  oily → oil control + lightweight hydration; dry → lipid + humectants).
- `routine/RoutineBuilder` matches owned products first, then fills gaps
  from `product/ProductCatalog`, tagging each step with one of:
  `OWNED ✔`, `RECOMMENDED ➕`, `INCOMPATIBLE ⚠`, `REDUNDANT ⚠`.

---

## Skin concern coverage

The taxonomy lives in `domain/model/SkinConcern.kt`, grouped by
`ConcernCategory`:

- **Texture & Pores** — enlarged / visible / clogged pores, sebaceous
  filaments, uneven texture, bumpy skin / closed comedones, open
  comedones, blackheads, whiteheads.
- **Acne mapping** — forehead, cheek, chin (hormonal), jawline, nose,
  cystic, stress, sweat / mask, recurrent breakouts, under-skin bumps.
- **Pigmentation & tone** — PIE, PIH, dark spots, uneven tone, redness,
  melasma, sun damage.
- **Barrier & sensitivity** — irritated / reactive, burning / stinging,
  over-exfoliation, dehydration lines, flaky / peeling, barrier damage.
- **Aging & structure** — fine lines, loss of firmness, sagging,
  under-eye bags, crepey skin.

---

## Database schema

```
skin_profile (1) ──< routine (1) ──< routine_step
product (catalog + user-owned via `owned` flag)
progress_entry (one row per analysis run)
```

Defined in `data/db/Entities.kt`. Type converters live in
`data/db/Converters.kt`. Repositories provide a clean façade in
`data/db/Repositories.kt`.

---

## Permissions

- `android.permission.CAMERA` (front camera scan; runtime-prompted).
- `android.permission.INTERNET` is declared for an optional cloud AI
  upgrade layer; the default build is fully on-device.

---

## Privacy

- All image analysis runs on-device. Frames are downscaled to ≤ 240 px on
  the camera thread before any computation.
- Frames are never written to disk. Only derived scores and routine data
  are persisted to the local Room database.

---

## Roadmap (not implemented in this scaffold)

- TFLite multi-head classifier for higher-precision concern scoring.
- Optional cloud AI upgrade layer (gated by user opt-in).
- Product OCR scan (read ingredient lists from a photo of the back of a
  bottle to populate `Product.keyIngredients`).
- Routine reminders / notifications.
