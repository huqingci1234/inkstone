const DEFAULT_API_ORIGIN = 'https://youhuyan-cloud-docs.89181207.workers.dev'

function shouldProxy(pathname) {
  return (
    pathname === '/api' || pathname.startsWith('/api/') ||
    pathname === '/s' || pathname.startsWith('/s/') ||
    pathname === '/authorize' || pathname.startsWith('/authorize/') ||
    pathname.startsWith('/oauth/') ||
    pathname === '/mcp' || pathname.startsWith('/mcp/') ||
    pathname.startsWith('/.well-known/')
  )
}

export async function onRequest({ request, env, next }) {
  const incoming = new URL(request.url)
  if (!shouldProxy(incoming.pathname)) return next()

  let apiOrigin = env.API_ORIGIN || DEFAULT_API_ORIGIN
  while (apiOrigin.endsWith('/')) apiOrigin = apiOrigin.slice(0, -1)
  const upstreamUrl = new URL(incoming.pathname + incoming.search, apiOrigin)
  const headers = new Headers(request.headers)
  headers.delete('host')
  headers.set('X-Forwarded-Host', incoming.host)
  headers.set('X-Forwarded-Proto', incoming.protocol.slice(0, -1))

  const init = {
    method: request.method,
    headers,
    redirect: 'manual',
  }
  if (request.method !== 'GET' && request.method !== 'HEAD') {
    init.body = request.body
  }

  const upstreamResponse = await fetch(new Request(upstreamUrl, init))
  const responseHeaders = new Headers(upstreamResponse.headers)
  const location = responseHeaders.get('Location')
  if (location) {
    try {
      const redirectUrl = new URL(location, apiOrigin)
      if (redirectUrl.origin === apiOrigin) {
        responseHeaders.set(
          'Location',
          incoming.origin + redirectUrl.pathname + redirectUrl.search + redirectUrl.hash,
        )
      }
    } catch {
      // Preserve non-URL Location values unchanged.
    }
  }

  return new Response(upstreamResponse.body, {
    status: upstreamResponse.status,
    statusText: upstreamResponse.statusText,
    headers: responseHeaders,
  })
}
