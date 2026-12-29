/**
 * SWITCH UNIVERSAL GROUP — UNIVERSAL PC & DEVICE DOWNLOAD ROUTES
 * Serves real downloadable launchers, shortcuts, legacy offline HTML, and
 * SHA-256 integrity manifests for Windows, macOS, Linux, ChromeOS, iOS, Android & legacy devices.
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import crypto from 'node:crypto';
import fs from 'node:fs';
import path from 'node:path';
import type { FastifyInstance } from 'fastify';
import { authenticate } from '../middleware/auth.js';
import {
  buildDownloadPackage,
  getDownloadsManifest,
  sanitizeLauncherOrigin,
} from '../ai/universal-downloads.js';
import { V60_COPYRIGHT } from '../ai/v60-master-engine.js';

const SOURCE_ARCHIVE_FILENAME = 'switch_universal_chatgpt_source.zip';

function resolveSourceArchivePath(): string | null {
  const candidates = [
    path.resolve(process.cwd(), SOURCE_ARCHIVE_FILENAME),
    path.resolve(process.cwd(), '..', SOURCE_ARCHIVE_FILENAME),
  ];
  for (const p of candidates) {
    if (fs.existsSync(p) && fs.statSync(p).isFile()) return p;
  }
  return null;
}

function resolveRequestOrigin(host?: string, proto?: string): string {
  if (!host) return sanitizeLauncherOrigin(undefined);
  const scheme = proto === 'http' && /^(localhost|127\.0\.0\.1)(:\d+)?$/.test(host) ? 'http' : 'https';
  return sanitizeLauncherOrigin(`${scheme}://${host}`);
}

export async function downloadsRoutes(server: FastifyInstance) {
  server.get('/api/v1/downloads/manifest', async (request) => {
    const query = request.query as { origin?: string };
    const fallbackOrigin = resolveRequestOrigin(request.headers.host, request.protocol);
    return getDownloadsManifest(query.origin || fallbackOrigin);
  });

  server.get<{ Params: { id: string }; Querystring: { origin?: string } }>(
    '/api/v1/downloads/package/:id',
    async (request, reply) => {
      const fallbackOrigin = resolveRequestOrigin(request.headers.host, request.protocol);
      const built = buildDownloadPackage(request.params.id, request.query.origin || fallbackOrigin);
      if (!built) {
        return reply.status(404).send({
          copyright: V60_COPYRIGHT,
          error: `Unknown download package '${request.params.id}'.`,
        });
      }

      return reply
        .header('Content-Type', built.meta.mimeType)
        .header('Content-Disposition', `attachment; filename="${built.meta.filename}"`)
        .header('X-Content-Type-Options', 'nosniff')
        .header('X-Switch-SHA256', built.sha256)
        .header('Cache-Control', 'no-store')
        .send(built.buffer);
    }
  );

  // Authenticated source ZIP download (never exposed unauthenticated)
  server.get(
    '/api/v1/downloads/source-archive',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (_request, reply) => {
      const archivePath = resolveSourceArchivePath();
      if (!archivePath) {
        return reply.status(404).send({
          copyright: V60_COPYRIGHT,
          error: `${SOURCE_ARCHIVE_FILENAME} not found on server.`,
        });
      }
      const buffer = fs.readFileSync(archivePath);
      const sha256 = crypto.createHash('sha256').update(buffer).digest('hex');
      return reply
        .header('Content-Type', 'application/zip')
        .header('Content-Disposition', `attachment; filename="${SOURCE_ARCHIVE_FILENAME}"`)
        .header('X-Content-Type-Options', 'nosniff')
        .header('X-Switch-SHA256', sha256)
        .header('Cache-Control', 'no-store')
        .send(buffer);
    }
  );
}
