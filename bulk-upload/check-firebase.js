#!/usr/bin/env node
/**
 * Diagnose Firebase backend readiness before bulk upload.
 * Run: npm run check
 */

const { GoogleAuth } = require('google-auth-library');
const {
  assertServiceAccountAvailable,
  getFirebaseProjectHint,
} = require('./utils');

async function listFirestoreDatabases(projectId, serviceAccount) {
  const auth = new GoogleAuth({
    credentials: serviceAccount,
    scopes: ['https://www.googleapis.com/auth/cloud-platform'],
  });
  const client = await auth.getClient();
  const token = await client.getAccessToken();
  const url = `https://firestore.googleapis.com/v1/projects/${projectId}/databases`;
  const res = await fetch(url, {
    headers: { Authorization: `Bearer ${token.token}` },
  });
  const body = await res.json().catch(() => ({}));
  if (!res.ok) {
    const message = body.error?.message || res.statusText;
    return { ok: false, status: res.status, message, databases: [] };
  }
  return { ok: true, databases: body.databases || [] };
}

async function main() {
  console.log('\n🔎 ElectroHub Firebase readiness check (Firestore only)\n');

  const keyPath = assertServiceAccountAvailable();
  const serviceAccount = require(keyPath);
  const projectId = serviceAccount.project_id;
  const hint = getFirebaseProjectHint();

  console.log(`Project ID (service account): ${projectId}`);
  console.log(`Service account email:      ${serviceAccount.client_email}`);
  if (hint?.project_id) {
    const match = hint.project_id === projectId;
    console.log(`Project ID (Android app):     ${hint.project_id} ${match ? '✅' : '❌ MISMATCH'}`);
    if (!match) {
      console.log('\n❌ Download serviceAccountKey.json from the same project as app/google-services.json.\n');
      process.exit(1);
    }
  }

  console.log('\n--- Firestore (required) ---');
  const firestore = await listFirestoreDatabases(projectId, serviceAccount);
  if (!firestore.ok) {
    console.log(`❌ Could not list databases (HTTP ${firestore.status}): ${firestore.message}`);
    console.log('   Enable Cloud Firestore API:');
    console.log(`   https://console.cloud.google.com/apis/library/firestore.googleapis.com?project=${projectId}`);
  } else if (firestore.databases.length === 0) {
    console.log('❌ No Firestore databases exist for this project (0 databases).');
    console.log('\n   Fix:');
    console.log(`   1. https://console.firebase.google.com/project/${projectId}/firestore`);
    console.log('   2. Click "Create database" → production mode → pick region');
    console.log('   3. Wait ~1 minute, then: npm run check');
  } else {
    for (const db of firestore.databases) {
      const name = db.name?.split('/').pop() || '(unknown)';
      const state = db.createTime ? 'ready' : db.state || 'unknown';
      console.log(`✅ Database: ${name} (${db.type || 'FIRESTORE_NATIVE'}, ${db.locationId || 'unknown region'}, ${state})`);
    }
  }

  console.log('\n--- Images (static URLs) ---');
  console.log('✅ Product images use HTTPS URLs from products.csv — Firebase Storage not required.');
  console.log('   Host images on Unsplash, your website, GitHub raw, Cloudinary free tier, etc.');

  console.log('\n--- Next steps ---');
  if (firestore.ok && firestore.databases.length > 0) {
    console.log('Backend looks ready. Run: npm run upload:dry  then  npm run upload');
  } else {
    console.log('Create Firestore in Firebase Console, then re-run: npm run check');
  }
  console.log('');
}

main().catch((error) => {
  console.error('Fatal:', error.message);
  process.exit(1);
});
