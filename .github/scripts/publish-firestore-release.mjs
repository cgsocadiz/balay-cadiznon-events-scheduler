import crypto from 'node:crypto';

function parseServiceAccount(raw) {
  const trimmed = (raw || '').trim();
  if (!trimmed) {
    throw new Error('FIREBASE_SERVICE_ACCOUNT_JSON secret is empty.');
  }
  const jsonText = trimmed.startsWith('{')
    ? trimmed
    : Buffer.from(trimmed, 'base64').toString('utf8');
  const parsed = JSON.parse(jsonText);
  if (!parsed.client_email || !parsed.private_key || !parsed.project_id) {
    throw new Error('Service account JSON must contain client_email, private_key, and project_id.');
  }
  return parsed;
}

function base64UrlEncode(input) {
  const buf = Buffer.isBuffer(input) ? input : Buffer.from(input, 'utf8');
  return buf.toString('base64').replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/g, '');
}

async function getAccessToken(sa) {
  const now = Math.floor(Date.now() / 1000);
  const header = base64UrlEncode(JSON.stringify({ alg: 'RS256', typ: 'JWT' }));
  const payload = base64UrlEncode(
    JSON.stringify({
      iss: sa.client_email,
      scope: 'https://www.googleapis.com/auth/datastore',
      aud: 'https://oauth2.googleapis.com/token',
      iat: now,
      exp: now + 3600,
    })
  );
  const unsignedJwt = `${header}.${payload}`;
  const signer = crypto.createSign('RSA-SHA256');
  signer.update(unsignedJwt);
  signer.end();
  const signature = base64UrlEncode(signer.sign(sa.private_key));
  const assertion = `${unsignedJwt}.${signature}`;

  const tokenRes = await fetch('https://oauth2.googleapis.com/token', {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body: new URLSearchParams({
      grant_type: 'urn:ietf:params:oauth:grant-type:jwt-bearer',
      assertion,
    }),
  });

  if (!tokenRes.ok) {
    const errBody = await tokenRes.text();
    throw new Error(`Failed to obtain Google OAuth2 token (HTTP ${tokenRes.status}): ${errBody}`);
  }
  const tokenJson = await tokenRes.json();
  return tokenJson.access_token;
}

async function main() {
  const sa = parseServiceAccount(process.env.FIREBASE_SERVICE_ACCOUNT_JSON);
  const versionCode = Number.parseInt(process.env.VERSION_CODE || '', 10);
  const versionName = (process.env.VERSION_NAME || '').trim();
  const apkUrl = (process.env.APK_URL || '').trim();
  const fallbackApkUrl = (process.env.FALLBACK_APK_URL || '').trim();
  const releaseNotes = (process.env.RELEASE_NOTES || 'Latest improvements and bug fixes.')
    .trim()
    .slice(0, 1500);
  const forceUpdate = (process.env.FORCE_UPDATE || 'true').toLowerCase() !== 'false';

  if (!Number.isInteger(versionCode) || versionCode < 1) {
    throw new Error(`Invalid VERSION_CODE: ${process.env.VERSION_CODE}`);
  }
  if (!versionName) {
    throw new Error('VERSION_NAME is required.');
  }
  if (!apkUrl.startsWith('https://')) {
    throw new Error(`APK_URL must start with https:// (got: ${apkUrl})`);
  }

  const accessToken = await getAccessToken(sa);
  const docUrl = `https://firestore.googleapis.com/v1/projects/${encodeURIComponent(
    sa.project_id
  )}/databases/(default)/documents/app_config/android_release`;

  const fields = {
    latestVersionCode: { integerValue: String(versionCode) },
    latestVersionName: { stringValue: versionName },
    apkUrl: { stringValue: apkUrl },
    releaseNotes: { stringValue: releaseNotes },
    forceUpdate: { booleanValue: forceUpdate },
    updatedAt: { timestampValue: new Date().toISOString() },
  };
  if (fallbackApkUrl.startsWith('https://')) {
    fields.fallbackApkUrl = { stringValue: fallbackApkUrl };
  }

  const firestoreBody = { fields };

  const res = await fetch(docUrl, {
    method: 'PATCH',
    headers: {
      Authorization: `Bearer ${accessToken}`,
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(firestoreBody),
  });

  if (!res.ok) {
    const errText = await res.text();
    throw new Error(`Failed to update Firestore app_config/android_release (HTTP ${res.status}): ${errText}`);
  }

  console.log(
    `Published required in-app update to Firestore: v${versionName} (build ${versionCode}), forceUpdate=${forceUpdate}`
  );
  console.log(`APK URL: ${apkUrl}`);
}

main().catch((err) => {
  console.error(err.message || err);
  process.exit(1);
});
