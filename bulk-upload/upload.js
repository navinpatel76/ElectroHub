#!/usr/bin/env node

const readlineSync = require('readline-sync');
const {
  initLogger,
  log,
  closeLogger,
  assertServiceAccountAvailable,
  initializeFirebase,
  readCsvProducts,
  readCategories,
  readBanners,
  uploadCategories,
  uploadBanners,
  writeProductsInBatches,
  recalculateCategoryProductCountsFromFirestore,
  processSingleProduct,
  getFirebaseProjectHint,
  verifyFirebaseBackend,
  formatFirebaseError,
} = require('./utils');

async function main() {
  const dryRun = process.argv.includes('--dry-run');

  initLogger();

  try {
    log(dryRun ? '\n🔍 DRY RUN MODE — no data will be written to Firebase\n' : '\n🚀 ElectroHub Bulk Upload\n');

    const categories = readCategories();
    const banners = readBanners();
    const { products: parsedProducts, errors: csvErrors } = await readCsvProducts();

    if (parsedProducts.length === 0) {
      throw new Error('No valid products found in products.csv');
    }

    log(`Parsed ${parsedProducts.length} valid product(s) from CSV`);
    if (csvErrors.length > 0) {
      log(`⚠️ ${csvErrors.length} CSV row(s) skipped due to parse errors`);
    }

    if (!dryRun) {
      assertServiceAccountAvailable();
      const projectHint = getFirebaseProjectHint();
      if (projectHint?.project_id) {
        log(`Target Firebase project: ${projectHint.project_id}`);
      }

      const answer = readlineSync.question(
        `\nThis will upload ${parsedProducts.length} product(s) to PRODUCTION Firestore (static image URLs, no Storage).\nContinue? (yes/no): `,
      );

      if (answer.trim().toLowerCase() !== 'yes') {
        log('Upload cancelled by user.');
        return;
      }
    }

    let db = null;
    let projectId = getFirebaseProjectHint()?.project_id || 'unknown';

    if (!dryRun) {
      ({ db, projectId } = initializeFirebase());
      await verifyFirebaseBackend(db, projectId);
    } else {
      log('ℹ️ Dry run: skipping Firebase initialization (no credentials required)');
    }

    await uploadCategories(db, categories, dryRun, projectId);
    await uploadBanners(db, banners, dryRun, projectId);

    const preparedProducts = [];
    let totalImagesLinked = 0;
    let productSuccessCount = 0;
    let productSkippedCount = 0;
    const productErrors = [];

    for (let index = 0; index < parsedProducts.length; index += 1) {
      const product = parsedProducts[index];
      const progress = `[${index + 1}/${parsedProducts.length}]`;

      try {
        log(`${progress} Preparing: ${product.name} (${product.id})...`);

        const prepared = await processSingleProduct(product, dryRun);
        preparedProducts.push(prepared);
        totalImagesLinked += prepared._imageCount || 0;
        productSuccessCount += 1;

        log(
          `${progress} ✅ ${product.id} — ${prepared.images.length} image URL(s)` +
            (dryRun ? ' [dry run]' : ''),
        );
      } catch (error) {
        productSkippedCount += 1;
        productErrors.push({ id: product.id, error: error.message });
        log(`${progress} ❌ Failed ${product.id}: ${error.message}`);
      }
    }

    const firestoreProducts = preparedProducts.map((product) => {
      const { _imageCount, ...doc } = product;
      return doc;
    });

    await writeProductsInBatches(db, firestoreProducts, dryRun);

    const categoriesUpdated = dryRun
      ? new Set(firestoreProducts.map((product) => product.categoryId)).size
      : await recalculateCategoryProductCountsFromFirestore(db, dryRun);

    log('\n══════════════ SUMMARY ══════════════');
    log(`✅ Uploaded ${productSuccessCount}/${parsedProducts.length} products successfully`);
    if (productSkippedCount > 0) {
      log(`⚠️ ${productSkippedCount} product(s) skipped (see errors above)`);
    }
    if (csvErrors.length > 0) {
      log(`⚠️ ${csvErrors.length} CSV row(s) skipped during parsing`);
    }
    log(`✅ ${categories.length} categories created/updated`);
    log(`✅ ${banners.length} banners created/updated`);
    log(`✅ ${categoriesUpdated} category product counts updated`);
    log(`✅ Total image URLs linked: ${totalImagesLinked}`);
    if (dryRun) {
      log('ℹ️ Dry run complete — no changes were written to Firebase');
    }
    log('════════════════════════════════════\n');
  } catch (error) {
    const projectId = getFirebaseProjectHint()?.project_id || 'electrohub-43264';
    const friendly = formatFirebaseError(error, projectId);
    log(`❌ Fatal error: ${friendly.message}`);
    if (friendly.message === error.message) {
      console.error(error);
    }
    process.exitCode = 1;
  } finally {
    closeLogger();
  }
}

main();
