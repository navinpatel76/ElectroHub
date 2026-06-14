# Security

ElectroHub is a catalog showcase app — no payments, no ads, minimal permissions.

## What must stay private (never commit)

| File | Purpose |
|------|---------|
| `app/google-services.json` | Firebase Android client config (contains API key) |
| `bulk-upload/serviceAccountKey.json` | Firebase Admin SDK — full project write access |
| `bulk-upload/*-firebase-adminsdk-*.json` | Same — alternate download filename from Firebase Console |
| `local.properties` | Android SDK path (machine-specific) |
| `keystore.properties` / `*.jks` | Release signing keys |
| `.firebaserc` | Your Firebase project id (use `.firebaserc.example` as template) |

All of the above are listed in `.gitignore`. Use the committed `*.example` files as templates.

## Before pushing to GitHub

```bash
# 1. Confirm no secrets are staged
git status
git check-ignore -v app/google-services.json bulk-upload/serviceAccountKey.json local.properties

# 2. If google-services.json was ever committed, rotate the API key in
#    Google Cloud Console → APIs & Services → Credentials, then purge git history.

# 3. Restrict Firebase / Google Cloud API keys (Console):
#    - Android app restriction: package com.navin.electrohub + SHA-1
#    - API restriction: Firebase APIs + Maps SDK only (if using maps)

# 4. Deploy Firestore rules before production
npm run firebase:deploy:firestore
```

## App security (implemented)

- **Firestore rules** — catalog read-only; enquiries write-only with field validation
- **App Check** — Play Integrity (release), debug provider (debug builds)
- **Enquiry rate limiting** — 5 submissions per device per hour
- **Input validation** — name, phone, message length + HTML stripping
- **Network** — cleartext HTTP disabled (`network_security_config.xml`)
- **Permissions** — `INTERNET` + `ACCESS_NETWORK_STATE` only; Call uses `ACTION_DIAL` (no `CALL_PHONE`)
- **Release build** — R8 minify + resource shrink enabled
- **Backup** — DataStore preferences excluded from cloud backup / device transfer
- **Analytics** — disabled in debug builds

## Firebase Console checklist

1. Enable **App Check** for Cloud Firestore and enforce it
2. Register a **debug App Check token** for local development
3. Populate **Remote Config** (store phone, WhatsApp, hours, map coordinates)
4. Review **enquiries** only in Firebase Console (not exposed to the app)

See [PRE_LAUNCH_CHECKLIST.md](PRE_LAUNCH_CHECKLIST.md) for the full Play Store launch list.
