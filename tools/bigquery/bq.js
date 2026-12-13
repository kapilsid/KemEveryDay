#!/usr/bin/env node
/**
 * Run SQL against the Kemistri Everyday (uk.edbetter.kemdaily) GA4 export in BigQuery.
 *
 * Project: kemistri-everyday. The GA4 dataset is named analytics_<propertyId>; this tool finds
 * it automatically (or use BQ_DATASET=analytics_123 to pin it). The dataset only exists after
 * the first export, up to ~24h after linking BigQuery in Firebase (Project settings >
 * Integrations > BigQuery). Streaming is on, so today's data is in events_intraday_YYYYMMDD
 * and finished days are in events_YYYYMMDD. There is no backfill before the link date.
 *
 * Auth: reuses the Firebase CLI login (~/.config/configstore/firebase-tools.json),
 * refreshing the access token with firebase-tools' own OAuth client. No secrets are stored here.
 * If it says the token expired, run: firebase login --reauth
 *
 * Usage:
 *   node tools/bigquery/bq.js --datasets      # list datasets in the project
 *   node tools/bigquery/bq.js --tables        # list the GA4 export tables
 *   node tools/bigquery/bq.js "SELECT ... FROM `kemistri-everyday.analytics_123.events_*` ..."
 *   node tools/bigquery/bq.js -f query.sql    # use {DATASET} in the SQL for the dataset name
 *   add --json for raw JSON output
 */
const fs = require('fs');
const os = require('os');
const path = require('path');

const PROJECT = 'kemistri-everyday';
const CONFIGSTORE = path.join(os.homedir(), '.config/configstore/firebase-tools.json');
const FIREBASE_API = '/opt/homebrew/lib/node_modules/firebase-tools/lib/api.js';

async function accessToken() {
  const store = JSON.parse(fs.readFileSync(CONFIGSTORE, 'utf8'));
  const t = store.tokens || {};
  if (t.access_token && t.expires_at && t.expires_at - Date.now() > 60_000) return t.access_token;

  const api = require(FIREBASE_API);
  const res = await fetch('https://oauth2.googleapis.com/token', {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body: new URLSearchParams({
      grant_type: 'refresh_token',
      refresh_token: t.refresh_token,
      client_id: api.clientId(),
      client_secret: api.clientSecret(),
    }),
  });
  const body = await res.json();
  if (!res.ok) throw new Error(`Token refresh failed: ${body.error} ${body.error_description || ''}. Run: firebase login --reauth`);

  // Persist so firebase-tools and later runs reuse it.
  store.tokens = { ...t, access_token: body.access_token, expires_in: body.expires_in, expires_at: Date.now() + body.expires_in * 1000 };
  fs.writeFileSync(CONFIGSTORE, JSON.stringify(store, null, 2));
  return body.access_token;
}

async function bq(method, urlPath, payload) {
  const res = await fetch(`https://bigquery.googleapis.com/bigquery/v2/projects/${PROJECT}${urlPath}`, {
    method,
    headers: { Authorization: `Bearer ${await accessToken()}`, 'Content-Type': 'application/json' },
    body: payload ? JSON.stringify(payload) : undefined,
  });
  const body = await res.json();
  if (!res.ok) throw new Error(`BigQuery ${res.status}: ${body.error?.message}`);
  return body;
}

async function listDatasets() {
  const r = await bq('GET', '/datasets?all=true&maxResults=1000');
  return (r.datasets || []).map((d) => d.datasetReference.datasetId).sort();
}

let cachedDataset;
async function resolveDataset() {
  if (cachedDataset) return cachedDataset;
  if (process.env.BQ_DATASET) return (cachedDataset = process.env.BQ_DATASET);
  const found = (await listDatasets()).filter((d) => d.startsWith('analytics_'));
  if (found.length === 0) {
    throw new Error('No analytics_* dataset in ' + PROJECT + ' yet. The GA4 export creates it after the first export (up to ~24h after linking BigQuery in Firebase).');
  }
  return (cachedDataset = found[0]);
}

function convert(field, v) {
  if (v == null) return null;
  if (field.mode === 'REPEATED') return v.map((x) => convert({ ...field, mode: 'NULLABLE' }, x.v));
  if (field.type === 'RECORD' || field.type === 'STRUCT') return Object.fromEntries(field.fields.map((f, i) => [f.name, convert(f, v.f[i].v)]));
  if (['INTEGER', 'INT64', 'FLOAT', 'FLOAT64', 'NUMERIC'].includes(field.type)) return Number(v);
  if (field.type === 'BOOLEAN') return v === 'true';
  return v;
}

async function query(sql) {
  let r = await bq('POST', '/queries', { query: sql, useLegacySql: false, timeoutMs: 60000, maxResults: 10000 });
  const jobId = r.jobReference.jobId;
  const location = r.jobReference.location;
  while (!r.jobComplete) r = await bq('GET', `/queries/${jobId}?location=${location}&timeoutMs=60000&maxResults=10000`);
  let rows = r.rows || [];
  while (r.pageToken) {
    r = await bq('GET', `/queries/${jobId}?location=${location}&pageToken=${r.pageToken}&maxResults=10000`);
    rows = rows.concat(r.rows || []);
  }
  const fields = r.schema.fields;
  return {
    rows: rows.map((row) => Object.fromEntries(fields.map((f, i) => [f.name, convert(f, row.f[i].v)]))),
    bytes: Number(r.totalBytesProcessed || 0),
  };
}

async function main() {
  const args = process.argv.slice(2);
  const json = args.includes('--json');
  const rest = args.filter((a) => a !== '--json');

  if (rest[0] === '--datasets') {
    for (const d of await listDatasets()) console.log(d);
    return;
  }

  if (rest[0] === '--tables') {
    const DATASET = await resolveDataset();
    let tables = [], token;
    do {
      const r = await bq('GET', `/datasets/${DATASET}/tables?maxResults=1000${token ? `&pageToken=${token}` : ''}`);
      tables = tables.concat((r.tables || []).map((t) => t.tableReference.tableId));
      token = r.nextPageToken;
    } while (token);
    tables.sort();
    console.log(`${tables.length} tables in ${DATASET}: ${tables[0]} … ${tables[tables.length - 1]}`);
    return;
  }

  let sql = rest[0] === '-f' ? fs.readFileSync(rest[1], 'utf8') : rest.join(' ');
  if (sql.includes('{DATASET}')) sql = sql.split('{DATASET}').join(await resolveDataset());
  if (!sql.trim()) return console.error('Usage: node tools/bigquery/bq.js "<SQL>" | -f file.sql | --datasets | --tables [--json]');

  const { rows, bytes } = await query(sql);
  if (json) console.log(JSON.stringify(rows, null, 2));
  else console.table(rows);
  console.error(`${rows.length} rows · ${(bytes / 1e6).toFixed(1)} MB processed`);
}

module.exports = { query, PROJECT, listDatasets, resolveDataset };
if (require.main === module) main().catch((e) => { console.error(e.message); process.exit(1); });
