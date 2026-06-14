# ElectroHub — Pre-Launch Security Checklist

Complete every item before publishing to Google Play.

## Firebase backend

- [ ] **Firestore rules deployed** — read-only catalog + write-only validated enquiries (`npm run firebase:deploy:firestore`)
- [ ] **Storage rules** — optional; product images use static HTTPS URLs, not Firebase Storage
- [ ] **App Check enabled** for Cloud Firestore in Firebase Console
- [ ] **App Check enforced** — unverified requests rejected (Play Integrity for release; debug token registered for dev builds)
- [ ] **Remote Config** populated (store contact, hours, coordinates, about text, privacy policy URL)
- [ ] **Firestore security rules tested** — verify catalogue reads work and enquiry create succeeds only with valid payload
- [ ] **Enquiry collection** — confirm admin reads enquiries only via Firebase Console (not from app)

## App security (implemented in codebase)

- [ ] **Enquiry rate limiting** — max 5 submissions per device per hour (`EnquiryRateLimiter`)
- [ ] **Input validation** — name (2–100 chars), 10-digit phone, message max 500 chars, HTML/script stripped (`EnquiryInputValidator`)
- [ ] **`.gitignore` comprehensive** — no `google-services.json`, keystores, or `local.properties` in git
- [ ] **No secrets in git history** — run `git log --all --full-history -- app/google-services.json` and rotate keys if ever committed
- [ ] **ProGuard / R8 enabled** on release (`isMinifyEnabled = true`, `isShrinkResources = true`)
- [ ] **Release build tested** — install release APK/AAB, verify catalog sync, enquiry submit, maps, and no Crashlytics mapping issues
- [ ] **Network security config** — cleartext HTTP disabled (`res/xml/network_security_config.xml`)
- [ ] **Permissions minimal** — only `INTERNET` + `ACCESS_NETWORK_STATE`; no `CALL_PHONE`, no storage write permissions

## Google Play

- [ ] **Privacy Policy** published (URL in Remote Config `privacy_policy_url`) — must mention:
  - Catalog browsing and cached product data stored locally
  - Enquiry form collects name and phone number
  - No payment or financial data collected
  - Data used only to respond to customer enquiries
- [ ] **Data Safety form** — declare **Personal info** (name, phone via enquiry form) collected; not shared with third parties for advertising
- [ ] **Google Maps API key** restricted (Android app restriction + Maps SDK only) if using in-app map
- [ ] **Signing key** stored securely (`keystore.properties` gitignored)

## Operational

- [ ] **Catalog refresh** — manual refresh and periodic sync verified on Wi‑Fi
- [ ] **Offline mode** — app usable with cached Room data when offline
- [ ] **Contact actions** — Call (ACTION_DIAL), WhatsApp, email, and directions intents tested on Android 11+
