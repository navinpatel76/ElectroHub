# Firebase Setup (ElectroHub)

## google-services.json

1. Open [Firebase Console](https://console.firebase.google.com/) → your project → **Project settings**.
2. Under **Your apps**, add an Android app with package name `com.navin.electrohub`.
3. Download `google-services.json`.
4. Place it at `app/google-services.json` (this path is **gitignored**).
5. Use `app/google-services.json.example` as a structural reference only — replace all placeholder values.

**Never commit** the real `google-services.json` or API keys to version control.

## Security rules (deploy before launch)

From the project root:

```bash
npm run firebase:deploy:firestore
```

Optional Storage rules (only if hosting images on Firebase Storage):

```bash
npm run firebase:deploy:storage
```

Rule files:

- `firebase/firestore.rules` — read-only catalog, write-only validated enquiries
- `firebase/storage.rules` — public read for product/banner images, no client writes (optional; app uses static HTTPS URLs)

## App Check (required for enquiry spam protection)

1. Firebase Console → **App Check** → register the Android app.
2. **Debug builds:** add your debug token from Logcat (`DebugAppCheckProvider`) under **Manage debug tokens**.
3. **Release builds:** enable **Play Integrity** provider.
4. Enable App Check for **Cloud Firestore** and set enforcement to **Enforced**.

Without App Check enforcement, unverified clients can spam the open enquiry write endpoint.

## Remote Config

Populate store contact fields, map coordinates, about text, and `privacy_policy_url` in the Firebase Console.

## Firestore enquiries

Client writes to `/enquiries/{autoId}` only. Configure security rules so reads/updates/deletes are denied from the app.
