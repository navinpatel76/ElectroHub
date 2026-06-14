# ElectroHub Bulk Upload

Node.js scripts to bulk upload electronics products from a CSV file to **Firebase Firestore** for the ElectroHub Android app.

**Free tier friendly:** product images are **static HTTPS URLs** in the CSV (Unsplash, your website, etc.). **Firebase Storage is not used** — no Storage plan or bucket required.

## Prerequisites

- Node.js 18+ installed
- A Firebase project with **Firestore** enabled (free Spark plan is enough for catalog data)
- Firebase Admin service account key (never commit this file)

### Enable Firestore (required)

If upload fails with `NOT_FOUND`, Firestore is not created yet:

1. [Firebase Console](https://console.firebase.google.com/) → project **electrohub-43264**
2. **Build → Firestore Database**
3. Click **Create database**
4. Choose **production mode** (deploy rules from `firebase/firestore.rules`)
5. Select region (e.g. **asia-south1**)
6. Click **Enable**

### Firebase Storage — not required

Product and category images are **URL strings** stored in Firestore. The Android app loads them with Coil from any public HTTPS host.

## Folder structure

```
bulk-upload/
├── upload.js                 # Bulk upload all products
├── update-product.js         # Update a single product
├── check-firebase.js         # Diagnose Firestore readiness
├── utils.js                  # Shared parsing/upload helpers
├── products.csv              # Product data + image URLs
├── categories.json           # Category metadata + icon URLs
├── serviceAccountKey.json    # Firebase Admin key (you add this)
├── package.json
├── upload-log.txt            # Generated log file
└── README.md
```

## 1. Get `serviceAccountKey.json` (Admin SDK — not `google-services.json`)

The Android app's `app/google-services.json` **cannot** be used for bulk upload. You need a separate **Firebase Admin SDK** private key.

Your ElectroHub Firebase project (from `app/google-services.json`):

- **Project ID:** `electrohub-43264`

### Steps

1. Open [Firebase Console](https://console.firebase.google.com/)
2. Select project **electrohub-43264**
3. Go to **Project settings** (gear icon) → **Service accounts**
4. Click **Generate new private key** → download JSON
5. Save the downloaded file as:

```
bulk-upload/serviceAccountKey.json
```

**Never commit this file.** It is listed in `.gitignore`.

## 2. Image URLs (static hosting)

Put **HTTPS** image URLs directly in `products.csv`. No local `images/` folder needed.

| Column | Description |
|--------|-------------|
| `thumbnailUrl` | Main image for product cards (single URL) |
| `images` | Gallery URLs, pipe-separated: `url1\|url2\|url3` |

**Free hosting options:**

- [Unsplash](https://unsplash.com) direct image links (demo/sample products)
- Your own website or CDN
- GitHub raw URLs (public repo)
- [Cloudinary](https://cloudinary.com) free tier

The sample `products.csv` uses Unsplash URLs. Replace with your own product photos when ready.

Category icons are set in `categories.json` as `iconUrl` (also static HTTPS URLs).

## 3. Install dependencies

```bash
cd bulk-upload
npm install
```

## 4. Check Firebase readiness

```bash
npm run check
```

Should show ✅ Firestore database exists. Storage is not checked (not needed).

## 5. Dry run first (recommended)

Validates CSV parsing and image URLs **without writing to Firebase**:

```bash
npm run upload:dry
```

## 6. Run the bulk upload

```bash
npm run upload
```

You will be prompted:

```
This will upload 5 product(s) to PRODUCTION Firestore (static image URLs, no Storage).
Continue? (yes/no):
```

Type `yes` to proceed.

## 7. Update a single product

```bash
node update-product.js P001
```

## CSV format

| Column | Description |
|--------|-------------|
| `id` | Firestore document ID (e.g. `P001`) |
| `name` | Product name |
| `brand` | Brand name |
| `category` | Display category (mapped to `categoryId`, e.g. `Mobiles` → `mobiles`) |
| `price` | Current price (number) |
| `originalPrice` | MRP before discount (optional) |
| `description` | Product description |
| `specifications` | Pipe-separated `key:value` pairs |
| `thumbnailUrl` | HTTPS URL for list/card thumbnail |
| `images` | Pipe-separated HTTPS gallery URLs |
| `stockStatus` | `IN_STOCK`, `FEW_LEFT`, `OUT_OF_STOCK`, `COMING_SOON` |
| `rating` | e.g. `4.5` |
| `reviewCount` | Integer |
| `isFeatured` | `TRUE` or `FALSE` |
| `isNewArrival` | `TRUE` or `FALSE` |
| `tags` | Comma-separated tags |

### Example row

```csv
P001,Samsung Galaxy A54,Samsung,Mobiles,28999,34999,"Description here","RAM:8GB|Storage:128GB",https://example.com/p001-thumb.jpg,https://example.com/p001-1.jpg|https://example.com/p001-2.jpg,IN_STOCK,4.5,128,TRUE,TRUE,"mobile,samsung"
```

## What gets written to Firestore

### `/categories/{id}`

From `categories.json`, plus `productCount` updated after upload.

### `/products/{id}`

```json
{
  "id": "P001",
  "name": "Samsung Galaxy A54 5G",
  "images": ["https://images.unsplash.com/..."],
  "thumbnailUrl": "https://images.unsplash.com/...",
  "categoryId": "mobiles",
  "price": 28999,
  "stockStatus": "IN_STOCK"
}
```

Field names match the ElectroHub app's `ProductDto` schema. The app loads `images` / `thumbnailUrl` with Coil — any HTTPS URL works.

## Verify in Firebase Console

1. Firebase Console → **Firestore Database**
2. Open `products` collection → confirm documents and image URL fields
3. Open `categories` collection → confirm `iconUrl` values

### Android app

1. Ensure `google-services.json` points to the same Firebase project
2. Open ElectroHub → pull to refresh on Home
3. Products and images should appear (Coil fetches URLs from Firestore)

## Security notes

- `serviceAccountKey.json` grants **admin access** — keep it private
- Firestore security rules remain **read-only** for products/categories from the app
- Image hosts must serve over **HTTPS** (Android network security config blocks HTTP)

## Troubleshooting

| Issue | Fix |
|-------|-----|
| `serviceAccountKey.json not found` | Download from Firebase Console Service Accounts |
| `Firestore NOT_FOUND` | Create Firestore in Console; run `npm run check` |
| Images not showing in app | URLs must be HTTPS; test URL in browser |
| `invalid stockStatus` | Use `IN_STOCK`, `FEW_LEFT`, `OUT_OF_STOCK`, or `COMING_SOON` |
| Products not in app | Pull to refresh; check same Firebase project as `google-services.json` |

## Logs

All operations are appended to `upload-log.txt` in this folder.
