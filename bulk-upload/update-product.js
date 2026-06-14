#!/usr/bin/env node

const fs = require('fs');
const csv = require('csv-parser');
const {
  CSV_FILE,
  initLogger,
  log,
  closeLogger,
  assertServiceAccountAvailable,
  initializeFirebase,
  parseProductRow,
  processSingleProduct,
  recalculateCategoryProductCountsFromFirestore,
} = require('./utils');

function readProductFromCsv(productId) {
  return new Promise((resolve, reject) => {
    if (!fs.existsSync(CSV_FILE)) {
      reject(new Error(`products.csv not found at ${CSV_FILE}`));
      return;
    }

    let found = null;
    let rowNumber = 1;

    fs.createReadStream(CSV_FILE)
      .pipe(csv())
      .on('data', (row) => {
        rowNumber += 1;
        if (String(row.id || '').trim() === productId) {
          try {
            found = parseProductRow(row, rowNumber);
          } catch (error) {
            reject(error);
          }
        }
      })
      .on('end', () => {
        if (!found) {
          reject(new Error(`Product ID "${productId}" not found in products.csv`));
          return;
        }
        resolve(found);
      })
      .on('error', reject);
  });
}

async function main() {
  const productId = process.argv[2];
  const dryRun = process.argv.includes('--dry-run');

  if (!productId) {
    console.error('Usage: node update-product.js <PRODUCT_ID> [--dry-run]');
    console.error('Example: node update-product.js P001');
    process.exit(1);
  }

  initLogger();

  try {
    log(dryRun ? `\n🔍 DRY RUN — update ${productId}\n` : `\n🔄 Updating product ${productId}\n`);

    const product = await readProductFromCsv(productId);

    if (!dryRun) {
      assertServiceAccountAvailable();
    }

    let db = null;

    if (!dryRun) {
      ({ db } = initializeFirebase());
    } else {
      log('ℹ️ Dry run: skipping Firebase initialization');
    }

    log(`Found product: ${product.name}`);

    const prepared = await processSingleProduct(product, dryRun);
    const { _imageCount, ...doc } = prepared;

    if (dryRun) {
      log('[DRY RUN] Would write product document:');
      log(JSON.stringify(doc, null, 2));
    } else {
      await db.collection('products').doc(doc.id).set(doc, { merge: true });
      log(`✅ Product ${doc.id} updated in Firestore`);
    }

    if (dryRun) {
      log(`[DRY RUN] Would recalculate category productCount for category: ${doc.categoryId}`);
    } else {
      await recalculateCategoryProductCountsFromFirestore(db, dryRun);
    }

    log(`✅ Image URLs linked: ${_imageCount || 0}`);
    log(dryRun ? 'ℹ️ Dry run complete — no changes written' : '✅ Update complete');
  } catch (error) {
    log(`❌ Error: ${error.message}`);
    console.error(error);
    process.exitCode = 1;
  } finally {
    closeLogger();
  }
}

main();
