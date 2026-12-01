# Free Cloudflare Pages API proxy test

This is an optional, non-destructive test deployment. It does not replace the existing Worker, D1 database, R2 bucket, or GitHub Pages site.

## Cloudflare Pages project

Create a **separate** Pages project from this repository; do not change the existing production Worker.

- Framework preset: None
- Build command: `npm ci && CLOUDFLARE_PAGES=true npm run build`
- Build output directory: `dist/client`
- Root directory: repository root

No environment variable is required for the first test. The Pages Function uses the existing Worker URL as its default upstream. If the upstream URL ever changes, you may optionally set `API_ORIGIN` to override it.

Cloudflare Pages Functions are discovered from the repository's `functions/` directory. The generated `public/_routes.json` limits function execution to API/auth/share/OAuth paths; static files are served directly.

Use the free `*.pages.dev` hostname for the first test. No custom domain or paid server is required.

## What the proxy does

The Pages Function forwards API requests server-to-server to the existing Worker and returns its response to the browser on the Pages hostname. This makes browser API calls same-origin and avoids changing the existing D1/R2 data or password/session implementation.

The proxy forwards request methods, query strings, headers, request bodies, and response headers (including session cookies). It rewrites redirects that point back to the upstream Worker.

## Verification before switching the app

1. Open the Pages hostname and check that the app shell and static assets load.
2. Check `/api/health` through the Pages hostname; it should return the existing Worker health response.
3. Test login with an existing account, refresh, logout, and login again.
4. Test note read/write, attachments, public shares, and sync.
5. Repeat the checks from a mainland network with VPN disabled.

Do not change the Android app or the existing GitHub Pages API URL until all checks pass. A `pages.dev` hostname is a free test endpoint, not a guarantee of mainland reachability or production uptime.
