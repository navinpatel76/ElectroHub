const fs = require('fs');
const path = require('path');
const csv = require('csv-parser');
const admin = require('firebase-admin');

const ROOT_DIR = __dirname;
const LOG_FILE = path.join(ROOT_DIR, 'upload-log.txt');
const CSV_FILE = path.join(ROOT_DIR, 'products.csv');
const CATEGORIES_FILE = path.join(ROOT_DIR, 'categories.json');
const BANNERS_FILE = path.join(ROOT_DIR, 'banners.json');
const SERVICE_ACCOUNT_FILE = path.join(ROOT_DIR, 'serviceAccountKey.json');
const GOOGLE_SERVICES_FILE = path.join(ROOT_DIR, '..', 'app', 'google-services.json');

const BATCH_SIZE = 500;

let logStream = null;

function initLogger() {
  logStream = fs.createWriteStream(LOG_FILE, { flags: 'a' });
  log(`\n========== Session started: ${new Date().toISOString()} ==========`);
}

function log(message) {
  const line = `[${new Date().toISOString()}] ${message}`;
  console.log(message);
  if (logStream) {
    logStream.write(line + '\n');
  }
}

function closeLogger() {
  if (logStream) {
    logStream.end();
    logStream = null;
  }
}

function resolveServiceAccountPath(argv = process.argv) {
  const keyArg = argv.find((arg) => arg.startsWith('--key='));
  if (keyArg) {
    return path.resolve(keyArg.slice('--key='.length));
  }

  if (process.env.GOOGLE_APPLICATION_CREDENTIALS) {
    return path.resolve(process.env.GOOGLE_APPLICATION_CREDENTIALS);
  }

  if (process.env.SERVICE_ACCOUNT_KEY) {
    return path.resolve(process.env.SERVICE_ACCOUNT_KEY);
  }

  const candidates = [
    SERVICE_ACCOUNT_FILE,
    path.join(ROOT_DIR, '..', 'serviceAccountKey.json'),
  ];

  for (const candidate of candidates) {
    if (fs.existsSync(candidate)) {
      return candidate;
    }
  }

  return null;
}

function getFirebaseProjectHint() {
  if (!fs.existsSync(GOOGLE_SERVICES_FILE)) {
    return null;
  }

  try {
    const config = JSON.parse(fs.readFileSync(GOOGLE_SERVICES_FILE, 'utf8'));
    return config.project_info || null;
  } catch {
    return null;
  }
}

function buildServiceAccountHelpMessage() {
  const hint = getFirebaseProjectHint();
  const defaultPath = SERVICE_ACCOUNT_FILE;
  const lines = [
    'Firebase Admin service account key not found.',
    '',
    'Note: app/google-services.json is for the Android app only.',
    'Bulk upload needs a separate Admin SDK private key.',
    '',
    'Setup:',
    '1. Open https://console.firebase.google.com/',
  ];

  if (hint?.project_id) {
    lines.push(`2. Select project: ${hint.project_id}`);
  } else {
    lines.push('2. Select your ElectroHub Firebase project');
  }

  lines.push(
    '3. Project settings (gear) → Service accounts',
    '4. Click "Generate new private key" → download JSON',
    `5. Save it as:\n   ${defaultPath}`,
    '',
    'Alternative paths:',
    '   npm run upload -- --key=/path/to/your-key.json',
    '   GOOGLE_APPLICATION_CREDENTIALS=/path/to/key.json npm run upload',
    '',
    `Expected default file:\n   ${defaultPath}`,
  );

  return lines.join('\n');
}

function assertServiceAccountAvailable(argv = process.argv) {
  const keyPath = resolveServiceAccountPath(argv);
  if (!keyPath) {
    throw new Error(buildServiceAccountHelpMessage());
  }
  if (!fs.existsSync(keyPath)) {
    throw new Error(`Service account file not found:\n   ${keyPath}`);
  }
  return keyPath;
}

function initializeFirebase(argv = process.argv) {
  if (admin.apps.length > 0) {
    return {
      db: getFirestoreInstance(),
      serviceAccountPath: null,
      projectId: admin.app().options.projectId || getFirebaseProjectHint()?.project_id,
    };
  }

  const keyPath = assertServiceAccountAvailable(argv);
  const serviceAccount = JSON.parse(fs.readFileSync(keyPath, 'utf8'));

  admin.initializeApp({
    credential: admin.credential.cert(serviceAccount),
  });

  log(`🔐 Using service account: ${keyPath}`);
  log('🖼️  Images: static HTTPS URLs from CSV (no Firebase Storage)');

  const db = getFirestoreInstance();

  return {
    db,
    serviceAccountPath: keyPath,
    projectId: serviceAccount.project_id,
  };
}

function getFirestoreInstance() {
  const databaseId = process.env.FIRESTORE_DATABASE_ID;
  if (databaseId && databaseId !== '(default)') {
    const { getFirestore } = require('firebase-admin/firestore');
    return getFirestore(admin.app(), databaseId);
  }
  return admin.firestore();
}

function buildFirestoreNotFoundMessage(projectId) {
  return [
    `Firestore NOT_FOUND for project "${projectId}".`,
    '',
    'Diagnosis: the project has zero Firestore databases (confirmed via API).',
    'Your service account is valid — Firestore simply has not been created yet.',
    '',
    'Fix:',
    `1. Open https://console.firebase.google.com/project/${projectId}/firestore`,
    '2. Click "Create database"',
    '3. Start in production mode (deploy rules from firebase/firestore.rules)',
    '4. Choose a region (e.g. asia-south1)',
    '5. Click Enable, wait ~1 minute',
    '6. Run: npm run check   then  npm run upload',
    '',
    'Do NOT use Realtime Database — ElectroHub uses Cloud Firestore.',
  ].join('\n');
}

function buildStorageNotFoundMessage(bucketName, projectId) {
  return [
    `Storage bucket NOT_FOUND: ${bucketName}`,
    '',
    'ElectroHub bulk upload no longer uses Firebase Storage.',
    'Product images are static HTTPS URLs in products.csv.',
    'Only Firestore is required for catalog data.',
  ].join('\n');
}

function formatFirebaseError(error, projectId) {
  const code = error.code;
  const message = String(error.message || '');

  if (code === 5 || message.includes('NOT_FOUND')) {
    if (message.toLowerCase().includes('bucket') || message.includes('storage')) {
      return new Error(buildStorageNotFoundMessage('(see logs)', projectId));
    }
    return new Error(buildFirestoreNotFoundMessage(projectId));
  }

  if (code === 7 || message.includes('PERMISSION_DENIED')) {
    return new Error(
      [
        'Firebase PERMISSION_DENIED.',
        '',
        'Ensure the service account has these IAM roles in Google Cloud Console:',
        '- Cloud Datastore User (or Firebase Admin SDK Administrator Service Agent)',
        '',
        `Project: ${projectId}`,
      ].join('\n'),
    );
  }

  return error;
}

async function verifyFirebaseBackend(db, projectId) {
  const hint = getFirebaseProjectHint();
  if (hint?.project_id && hint.project_id !== projectId) {
    throw new Error(
      [
        `Project mismatch detected.`,
        `Service account project: ${projectId}`,
        `Android app project:       ${hint.project_id}`,
        '',
        'Download the Admin SDK key from the same Firebase project as app/google-services.json.',
      ].join('\n'),
    );
  }

  log('🔍 Verifying Firestore...');
  try {
    const probeRef = db.collection('_upload_preflight').doc('_probe');
    await probeRef.set({ checkedAt: Date.now(), probe: true }, { merge: true });
    await probeRef.delete();
    log('✅ Firestore is ready');
  } catch (error) {
    throw formatFirebaseError(error, projectId);
  }
}

function categoryToId(categoryName) {
  return categoryName.trim().toLowerCase().replace(/\s+/g, '_');
}

function parseBoolean(value) {
  if (typeof value === 'boolean') return value;
  return String(value).trim().toUpperCase() === 'TRUE';
}

function parseSpecifications(specString) {
  if (!specString || !String(specString).trim()) {
    return {};
  }

  const specs = {};
  String(specString)
    .split('|')
    .map((part) => part.trim())
    .filter(Boolean)
    .forEach((pair) => {
      const colonIndex = pair.indexOf(':');
      if (colonIndex === -1) {
        return;
      }
      const key = pair.slice(0, colonIndex).trim();
      const value = pair.slice(colonIndex + 1).trim();
      if (key) {
        specs[key] = value;
      }
    });

  return specs;
}

function parseTags(tagString) {
  if (!tagString || !String(tagString).trim()) {
    return [];
  }
  return String(tagString)
    .split(',')
    .map((tag) => tag.trim())
    .filter(Boolean);
}

function calculateDiscountPercent(price, originalPrice) {
  if (!originalPrice || originalPrice <= price) {
    return null;
  }
  return Math.round(((originalPrice - price) / originalPrice) * 100);
}

function parseImageUrls(row, rowNumber) {
  const thumbnailUrl = String(row.thumbnailUrl || '').trim();
  const imagesRaw = String(row.images || '').trim();

  let images = [];
  if (imagesRaw) {
    images = imagesRaw
      .split('|')
      .map((url) => url.trim())
      .filter(Boolean);
  }

  if (thumbnailUrl) {
    if (!images.includes(thumbnailUrl)) {
      images = [thumbnailUrl, ...images];
    }
  }

  const uniqueImages = [...new Set(images)];
  const thumb = thumbnailUrl || uniqueImages[0] || '';

  for (const url of uniqueImages) {
    if (!url.startsWith('https://')) {
      throw new Error(`Row ${rowNumber}: image URL must use HTTPS: ${url}`);
    }
  }

  if (uniqueImages.length === 0) {
    log(`⚠️ Row ${rowNumber}: no image URLs — product will upload without images`);
  }

  return {
    images: uniqueImages,
    thumbnailUrl: thumb,
  };
}

function parseProductRow(row, rowNumber) {
  const id = String(row.id || '').trim();
  const name = String(row.name || '').trim();
  const brand = String(row.brand || '').trim();
  const categoryName = String(row.category || '').trim();

  if (!id) throw new Error(`Row ${rowNumber}: missing id`);
  if (!name) throw new Error(`Row ${rowNumber}: missing name`);
  if (!brand) throw new Error(`Row ${rowNumber}: missing brand`);
  if (!categoryName) throw new Error(`Row ${rowNumber}: missing category`);

  const price = Number(row.price);
  const originalPriceRaw = row.originalPrice;
  const originalPrice =
    originalPriceRaw !== undefined &&
    originalPriceRaw !== null &&
    String(originalPriceRaw).trim() !== ''
      ? Number(originalPriceRaw)
      : null;

  if (Number.isNaN(price)) throw new Error(`Row ${rowNumber}: invalid price`);

  const rating = Number(row.rating || 0);
  const reviewCount = Number(row.reviewCount || 0);
  const stockStatus = String(row.stockStatus || 'IN_STOCK').trim().toUpperCase();
  const validStockStatuses = new Set([
    'IN_STOCK',
    'FEW_LEFT',
    'OUT_OF_STOCK',
    'COMING_SOON',
  ]);

  if (!validStockStatuses.has(stockStatus)) {
    throw new Error(`Row ${rowNumber}: invalid stockStatus "${stockStatus}"`);
  }

  const imageFields = parseImageUrls(row, rowNumber);

  return {
    id,
    name,
    brand,
    categoryId: categoryToId(categoryName),
    categoryName,
    price,
    originalPrice: Number.isNaN(originalPrice) ? null : originalPrice,
    discountPercent: calculateDiscountPercent(price, originalPrice),
    description: String(row.description || '').trim(),
    specifications: parseSpecifications(row.specifications),
    stockStatus,
    rating: Number.isNaN(rating) ? 0 : rating,
    reviewCount: Number.isNaN(reviewCount) ? 0 : reviewCount,
    isFeatured: parseBoolean(row.isFeatured),
    isNewArrival: parseBoolean(row.isNewArrival),
    tags: parseTags(row.tags),
    createdAt: Date.now(),
    updatedAt: Date.now(),
    images: imageFields.images,
    thumbnailUrl: imageFields.thumbnailUrl,
  };
}

function readCsvProducts() {
  return new Promise((resolve, reject) => {
    const products = [];
    const errors = [];

    if (!fs.existsSync(CSV_FILE)) {
      reject(new Error(`products.csv not found at ${CSV_FILE}`));
      return;
    }

    let rowNumber = 1;

    fs.createReadStream(CSV_FILE)
      .pipe(csv())
      .on('data', (row) => {
        rowNumber += 1;
        try {
          products.push(parseProductRow(row, rowNumber));
        } catch (error) {
          errors.push({ rowNumber, error: error.message, row });
          log(`⚠️ Skipping CSV row ${rowNumber}: ${error.message}`);
        }
      })
      .on('end', () => resolve({ products, errors }))
      .on('error', reject);
  });
}

function readCategories() {
  if (!fs.existsSync(CATEGORIES_FILE)) {
    throw new Error(`categories.json not found at ${CATEGORIES_FILE}`);
  }
  const categories = JSON.parse(fs.readFileSync(CATEGORIES_FILE, 'utf8'));
  if (!Array.isArray(categories)) {
    throw new Error('categories.json must contain an array');
  }
  return categories;
}

function readBanners() {
  if (!fs.existsSync(BANNERS_FILE)) {
    log('ℹ️ banners.json not found — skipping banner upload');
    return [];
  }
  const banners = JSON.parse(fs.readFileSync(BANNERS_FILE, 'utf8'));
  if (!Array.isArray(banners)) {
    throw new Error('banners.json must contain an array');
  }
  return banners;
}

async function uploadBanners(db, banners, dryRun, projectId = 'unknown') {
  if (banners.length === 0) {
    return;
  }

  log(`\n🖼️  Uploading ${banners.length} home banners...`);

  for (const banner of banners) {
    const doc = {
      id: banner.id,
      title: banner.title || '',
      imageUrl: banner.imageUrl || '',
      linkType: banner.linkType || 'none',
      linkId: banner.linkId || null,
      displayOrder: Number(banner.displayOrder || 0),
    };

    if (dryRun) {
      log(`[DRY RUN] Banner: ${doc.id} — ${doc.title}`);
      continue;
    }

    try {
      await db.collection('banners').doc(doc.id).set(doc, { merge: true });
      log(`✅ Banner saved: ${doc.id}`);
    } catch (error) {
      throw formatFirebaseError(error, projectId);
    }
  }
}

function resolveProductImages(product) {
  const images = product.images || [];
  const thumbnailUrl = product.thumbnailUrl || images[0] || '';

  if (images.length === 0) {
    log(`⚠️ ${product.id}: no image URLs in CSV`);
  } else {
    log(`🖼️  ${product.id}: ${images.length} static image URL(s)`);
  }

  return {
    images,
    thumbnailUrl,
    imageCount: images.length,
  };
}

async function uploadCategories(db, categories, dryRun, projectId = 'unknown') {
  log(`\n📁 Uploading ${categories.length} categories...`);

  for (const category of categories) {
    const doc = {
      id: category.id,
      name: category.name,
      iconUrl: category.iconUrl || '',
      bannerUrl: category.bannerUrl || null,
      displayOrder: Number(category.displayOrder || 0),
      productCount: 0,
    };

    if (dryRun) {
      log(`[DRY RUN] Category: ${doc.id} — ${doc.name}`);
      continue;
    }

    try {
      await db.collection('categories').doc(doc.id).set(doc, { merge: true });
      log(`✅ Category saved: ${doc.id}`);
    } catch (error) {
      throw formatFirebaseError(error, projectId);
    }
  }
}

async function writeProductsInBatches(db, products, dryRun) {
  if (products.length === 0) {
    return;
  }

  for (let i = 0; i < products.length; i += BATCH_SIZE) {
    const chunk = products.slice(i, i + BATCH_SIZE);

    if (dryRun) {
      chunk.forEach((product) => {
        log(`[DRY RUN] Product: ${product.id} — ${product.name}`);
      });
      continue;
    }

    const batch = db.batch();
    chunk.forEach((product) => {
      const ref = db.collection('products').doc(product.id);
      batch.set(ref, product, { merge: true });
    });
    await batch.commit();
    log(`✅ Committed product batch ${Math.floor(i / BATCH_SIZE) + 1} (${chunk.length} docs)`);
  }
}

async function updateCategoryProductCounts(db, products, dryRun) {
  const counts = {};

  products.forEach((product) => {
    counts[product.categoryId] = (counts[product.categoryId] || 0) + 1;
  });

  return applyCategoryProductCounts(db, counts, dryRun);
}

async function recalculateCategoryProductCountsFromFirestore(db, dryRun) {
  const counts = {};
  const snapshot = await db.collection('products').get();

  snapshot.forEach((doc) => {
    const categoryId = doc.data().categoryId;
    if (categoryId) {
      counts[categoryId] = (counts[categoryId] || 0) + 1;
    }
  });

  return applyCategoryProductCounts(db, counts, dryRun);
}

async function applyCategoryProductCounts(db, counts, dryRun) {
  for (const [categoryId, productCount] of Object.entries(counts)) {
    if (dryRun) {
      log(`[DRY RUN] Update category ${categoryId} → productCount: ${productCount}`);
      continue;
    }

    await db.collection('categories').doc(categoryId).set({ productCount }, { merge: true });
    log(`✅ Category ${categoryId} productCount = ${productCount}`);
  }

  return Object.keys(counts).length;
}

async function processSingleProduct(product, dryRun) {
  const imageResult = resolveProductImages(product);
  return {
    ...product,
    images: imageResult.images,
    thumbnailUrl: imageResult.thumbnailUrl,
    updatedAt: Date.now(),
    _imageCount: imageResult.imageCount,
  };
}

module.exports = {
  ROOT_DIR,
  CSV_FILE,
  CATEGORIES_FILE,
  initLogger,
  log,
  closeLogger,
  getFirebaseProjectHint,
  verifyFirebaseBackend,
  formatFirebaseError,
  buildFirestoreNotFoundMessage,
  buildServiceAccountHelpMessage,
  assertServiceAccountAvailable,
  resolveServiceAccountPath,
  initializeFirebase,
  readCsvProducts,
  readCategories,
  readBanners,
  parseProductRow,
  uploadCategories,
  uploadBanners,
  writeProductsInBatches,
  updateCategoryProductCounts,
  recalculateCategoryProductCountsFromFirestore,
  processSingleProduct,
  categoryToId,
};
