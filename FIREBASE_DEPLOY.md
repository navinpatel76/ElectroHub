# Deploy Firebase Rules (ElectroHub)

The `firebase` command is not installed globally. Use the project-local CLI instead.

## One-time setup

From the **ElectroHub project root** (not `bulk-upload/`):

```bash
npm install
cp .firebaserc.example .firebaserc   # set your Firebase project id
npm run firebase:login
```

`npm install` installs `firebase-tools` locally. `firebase:login` opens a browser — sign in with the Google account that owns your Firebase project.

## Deploy Firestore rules (recommended — free tier)

Product images use **static HTTPS URLs** in Firestore. You only need Firestore rules:

```bash
npm run firebase:deploy:firestore
```

## Deploy Firestore + Storage rules (optional)

Only needed if you later host banners or other assets on Firebase Storage:

```bash
npm run firebase:deploy:rules
```

This deploys:

- `firebase/firestore.rules` → Firestore security rules
- `firebase/storage.rules` → Storage security rules (optional)

## Alternative: global install (optional)

```bash
npm install -g firebase-tools
firebase login
firebase deploy --only firestore:rules
```

## Before first bulk upload

1. **Create Firestore**: Firebase Console → Build → Firestore Database → Create database
2. **Deploy Firestore rules**: `npm run firebase:deploy:firestore`
3. **Check readiness**: `cd bulk-upload && npm run check`
4. **Upload products**: `cd bulk-upload && npm run upload`

**Firebase Storage is not required** for the catalog — images are static URLs in `products.csv`.

## Verify deployment

Firebase Console → **Firestore Database** → **Rules** tab — should show read-only catalog + write-only enquiries.
