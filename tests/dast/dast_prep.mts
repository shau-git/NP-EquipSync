// @ts-nocheck

// dast/prep.mts
// Runs once at the start of the DAST stage (inside a node:22 container that shares the
// e2e-pod network, so 127.0.0.1:8081 is the backend). It prepares two files for the scanners:
//   token.txt - the JWT from the saved login cookie (ZAP and SQLMap send it as a cookie)
//   urls.txt  - API endpoints that take input, for SQLMap to attack
// Needs no package.json or node_modules: it only uses Node built-ins (node:fs and fetch).
// The editor may show red lines for node:fs (no @types/node here); Node ignores that,
// because it strips the types and does not type-check.

import fs from 'node:fs';

const api = 'http://127.0.0.1:8081';

// Minimal types for the parts of the JSON we read.
interface Cookie { name: string; value: string }
interface Param { name: string; in: string; schema?: { type?: string } }
interface Operation { parameters?: Param[] }
interface OpenApi { paths: Record<string, { get?: Operation }> }

// 1) Read the saved login (copied from the Jenkins secret file as auth.json) and keep only
//    the JWT. This is the same value the browser sends as the HttpOnly "equipsync_cookie".
const auth = JSON.parse(fs.readFileSync('auth.json', 'utf8')) as { cookies: Cookie[] };
fs.writeFileSync('token.txt', auth.cookies[0].value);

// 2) Download the API description that springdoc publishes. It lists every endpoint.
const spec = (await (await fetch(`${api}/v3/api-docs`)).json()) as OpenApi;
console.log('API paths:\n' + Object.entries(spec.paths).map(([p, o]) => `${Object.keys(o).join(',').toUpperCase()} ${p}`).join('\n'));

const urls: string[] = [];

// 3) Build one test URL per GET endpoint that takes input.
for (const [path, ops] of Object.entries(spec.paths)) {
  const get = ops.get;
  if (!get) continue; // POST/PUT/DELETE need a request body; add those to SQLMap by hand if needed

  // Query parameters such as ?search=... (skip object-typed ones like Spring's Pageable)
  const query = (get.parameters ?? []).filter(p => p.in === 'query' && p.schema?.type !== 'object');

  // No query parameters and no {id} in the path means there is nothing to inject into.
  if (query.length === 0 && !path.includes('{')) continue;

  // Replace path variables like /team/{id} with a sample value: /team/1
  let url = path.replace(/\{[^}]+\}/g, '1');

  // Add each query parameter with a sample value (1 for numbers, "test" for text).
  if (query.length) {
    url += '?' + query.map(p => `${p.name}=${p.schema?.type === 'integer' ? 1 : 'test'}`).join('&');
  }
  urls.push(api + url);
}


// 4) Save the list for SQLMap (-m urls.txt). An empty file makes the DAST stage skip SQLMap.
fs.writeFileSync('urls.txt', urls.join('\n'));

if (urls.length === 0) {
  // SQLMap only attacks URLs that already have a query string or path variable to inject into
  console.log('SQLMap targets: none (no GET endpoint has query parameters), SQLMap will be skipped');
} else {
  console.log('SQLMap targets:\n' + urls.join('\n'));
}