/**
 * SWITCH UNIVERSAL GROUP — CROSS-PLATFORM WEB APP & PWA STATIC SERVER
 * Serves all 18 HTML storefronts, PWA manifest, service worker, icons, and
 * byte-range MP4 streams (HTTP 206) directly from Fastify with zero extra deps.
 * Works on Windows, macOS, Linux, ChromeOS, iOS, iPadOS & Android browsers.
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import type { FastifyPluginAsync, FastifyReply, FastifyRequest } from 'fastify';

const COPYRIGHT = '© 2026 Switch Universal Connect Integrated (Pty) Ltd';

const MIME_TYPES: Record<string, string> = {
  '.html': 'text/html; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.js': 'application/javascript; charset=utf-8',
  '.mjs': 'application/javascript; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.webmanifest': 'application/manifest+json; charset=utf-8',
  '.png': 'image/png',
  '.jpg': 'image/jpeg',
  '.jpeg': 'image/jpeg',
  '.webp': 'image/webp',
  '.svg': 'image/svg+xml',
  '.ico': 'image/x-icon',
  '.mp4': 'video/mp4',
  '.webm': 'video/webm',
  '.woff2': 'font/woff2',
  '.sol': 'text/plain; charset=utf-8',
  '.md': 'text/markdown; charset=utf-8',
  '.txt': 'text/plain; charset=utf-8',
  '.xml': 'application/xml; charset=utf-8',
};

function resolvePublicDir(): string {
  const __filename = fileURLToPath(import.meta.url);
  const __dirname = path.dirname(__filename);
  const candidates = [
    path.resolve(process.cwd(), 'public'),
    path.resolve(process.cwd(), '..', 'public'),
    path.resolve(__dirname, '..', '..', '..', 'public'),
    path.resolve(__dirname, '..', '..', 'public'),
  ];
  for (const dir of candidates) {
    if (fs.existsSync(path.join(dir, 'index.html'))) {
      return dir;
    }
  }
  return candidates[0];
}

function cacheHeaderFor(fileName: string, ext: string): string {
  if (fileName === 'sw.js') return 'no-cache, no-store, must-revalidate';
  if (ext === '.html') return 'no-cache';
  if (ext === '.webmanifest') return 'public, max-age=3600';
  if (ext === '.css' || ext === '.js' || ext === '.mjs') return 'public, max-age=3600';
  if (ext === '.png' || ext === '.jpg' || ext === '.jpeg' || ext === '.webp' || ext === '.svg' || ext === '.ico' || ext === '.mp4' || ext === '.woff2') {
    return 'public, max-age=86400';
  }
  return 'public, max-age=600';
}

function isBlockedSegment(relativePath: string): boolean {
  const segments = relativePath.split(/[\\/]+/).filter(Boolean);
  for (const seg of segments) {
    if (seg === '..' || seg.startsWith('.') || seg === '_headers') return true;
  }
  return false;
}

function sendStaticFile(
  publicDir: string,
  rawPathname: string,
  request: FastifyRequest,
  reply: FastifyReply
) {
  let decoded: string;
  try {
    decoded = decodeURIComponent(rawPathname);
  } catch {
    return reply.status(400).send({ error: 'Bad Request', message: 'Malformed URL path.', statusCode: 400 });
  }

  if (decoded.includes('\0') || decoded.includes('\\')) {
    return reply.status(400).send({ error: 'Bad Request', message: 'Invalid path characters.', statusCode: 400 });
  }

  if (decoded === '/' || decoded === '') {
    decoded = '/index.html';
  }

  if (isBlockedSegment(decoded)) {
    return reply.status(404).send({ error: 'Not Found', message: 'Resource not found.', statusCode: 404 });
  }

  const candidate = path.resolve(publicDir, '.' + (decoded.startsWith('/') ? decoded : '/' + decoded));
  const rootPrefix = publicDir.endsWith(path.sep) ? publicDir : publicDir + path.sep;
  if (candidate !== publicDir && !candidate.startsWith(rootPrefix)) {
    return reply.status(403).send({ error: 'Forbidden', message: 'Access denied.', statusCode: 403 });
  }

  let targetPath = candidate;
  let stat: fs.Stats;
  try {
    stat = fs.statSync(targetPath);
    if (stat.isDirectory()) {
      targetPath = path.join(targetPath, 'index.html');
      stat = fs.statSync(targetPath);
    }
  } catch {
    return reply.status(404).send({ error: 'Not Found', message: 'Resource not found.', statusCode: 404 });
  }

  if (!stat.isFile()) {
    return reply.status(404).send({ error: 'Not Found', message: 'Resource not found.', statusCode: 404 });
  }

  const fileName = path.basename(targetPath);
  const ext = path.extname(targetPath).toLowerCase();
  const contentType = MIME_TYPES[ext] || 'application/octet-stream';

  reply.header('Content-Type', contentType);
  reply.header('Cache-Control', cacheHeaderFor(fileName, ext));
  reply.header('Accept-Ranges', 'bytes');
  if (fileName === 'sw.js') {
    reply.header('Service-Worker-Allowed', '/');
  }

  const totalSize = stat.size;
  const rangeHeader = request.headers.range;

  if (rangeHeader && /^bytes=/i.test(rangeHeader)) {
    const match = rangeHeader.match(/^bytes=(\d*)-(\d*)$/i);
    if (!match) {
      reply.header('Content-Range', `bytes */${totalSize}`);
      return reply.status(416).send();
    }
    const start = match[1] ? parseInt(match[1], 10) : 0;
    const end = match[2] ? Math.min(parseInt(match[2], 10), totalSize - 1) : totalSize - 1;
    if (Number.isNaN(start) || Number.isNaN(end) || start > end || start >= totalSize) {
      reply.header('Content-Range', `bytes */${totalSize}`);
      return reply.status(416).send();
    }
    const chunkSize = end - start + 1;
    reply.status(206);
    reply.header('Content-Range', `bytes ${start}-${end}/${totalSize}`);
    reply.header('Content-Length', chunkSize);
    if (request.method === 'HEAD') {
      return reply.send();
    }
    return reply.send(fs.createReadStream(targetPath, { start, end }));
  }

  reply.header('Content-Length', totalSize);
  if (request.method === 'HEAD') {
    return reply.send();
  }
  return reply.send(fs.createReadStream(targetPath));
}

export const webAppRoutes: FastifyPluginAsync = async (fastify) => {
  const publicDir = resolvePublicDir();

  fastify.get('/api/v1/webapp/status', async (_request, reply) => {
    const htmlPages = fs.existsSync(publicDir)
      ? fs.readdirSync(publicDir).filter((f) => f.endsWith('.html') && f !== 'offline.html').sort()
      : [];
    return reply.send({
      status: 'READY',
      appType: 'CROSS_PLATFORM_PROGRESSIVE_WEB_APP',
      installable: true,
      offlineShell: fs.existsSync(path.join(publicDir, 'sw.js')) && fs.existsSync(path.join(publicDir, 'offline.html')),
      manifestPath: '/manifest.webmanifest',
      serviceWorkerPath: '/sw.js',
      byteRangeStreaming: true,
      portalCount: htmlPages.length,
      portals: htmlPages,
      supportedPlatforms: [
        'Windows 10/11 (Chrome, Edge, Brave, Firefox)',
        'macOS (Safari 17+ Add to Dock, Chrome, Edge, Firefox)',
        'Linux Desktop & Laptop (Chrome, Chromium, Brave, Edge, Firefox)',
        'ChromeOS (Chromebook App Launcher)',
        'Apple iOS & iPadOS (Safari Add to Home Screen)',
        'Android Phones & Tablets (Chrome, Edge, Companion APK)',
      ],
      settledRevenueBaseline: 'ACTUAL R0.00',
      governance: COPYRIGHT,
    });
  });

  fastify.get('/', async (request, reply) => {
    return sendStaticFile(publicDir, '/index.html', request, reply);
  });

  fastify.setNotFoundHandler((request, reply) => {
    const urlPath = (request.url || '/').split('?')[0];
    const isRead = request.method === 'GET' || request.method === 'HEAD';
    if (
      !isRead ||
      urlPath.startsWith('/api/') ||
      urlPath === '/api' ||
      urlPath.startsWith('/documentation') ||
      urlPath === '/health'
    ) {
      return reply.status(404).send({
        error: 'Not Found',
        message: `Route ${request.method}:${request.url} not found`,
        statusCode: 404,
      });
    }
    return sendStaticFile(publicDir, urlPath, request, reply);
  });
};
