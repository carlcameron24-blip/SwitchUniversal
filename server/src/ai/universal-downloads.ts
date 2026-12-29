/**
 * SWITCH UNIVERSAL GROUP — UNIVERSAL PC & DEVICE DOWNLOADS ENGINE
 * Generates real, safe, zero-dependency downloadable launchers for modern,
 * upcoming (ARM64 / Apple Silicon / AI PCs), AND older/legacy operating systems.
 *
 * Security & Honesty Guarantees:
 *  - Strict origin URL sanitization (prevents shell/batch/desktop command injection)
 *  - Real SHA-256 integrity checksums computed over exact emitted bytes
 *  - Explicitly discloses signed native .exe/.msi/.dmg/.AppImage CI requirements
 *  - Exclusive attribution: © 2026 Switch Universal Connect Integrated (Pty) Ltd
 *  - Baseline: ACTUAL R0.00 | R2,500,000 TARGET_NOT_SECURED | DRY_RUN_ONLY
 */

import crypto from 'node:crypto';
import { V60_BASELINE_REVENUE, V60_COPYRIGHT, V60_FUNDING_TARGET, V60_TAGLINE, V60_USSD } from './v60-master-engine.js';

export type DownloadPackageId =
  | 'windows-app-launcher'
  | 'windows-legacy-url'
  | 'macos-app-launcher'
  | 'linux-app-launcher'
  | 'linux-desktop-entry'
  | 'universal-legacy-html';

export interface DownloadPackageMeta {
  id: DownloadPackageId;
  filename: string;
  title: string;
  platformFamily: string;
  osVersionsSupported: string;
  architecture: string;
  mimeType: string;
  deliveryType: 'DOWNLOADABLE_LAUNCHER_SCRIPT' | 'DOWNLOADABLE_SHORTCUT' | 'DOWNLOADABLE_OFFLINE_HTML';
  nativeSignedBinaryRequired: boolean;
  instructions: string;
}

export const DOWNLOAD_PACKAGES: ReadonlyArray<DownloadPackageMeta> = [
  {
    id: 'windows-app-launcher',
    filename: 'switch-universal-windows.bat',
    title: 'Windows PC App Launcher (Standalone Window)',
    platformFamily: 'Windows',
    osVersionsSupported: 'Windows 11, 10, 8.1, 8, 7 (64-bit, 32-bit & ARM64)',
    architecture: 'x64 / x86 / ARM64',
    mimeType: 'application/x-bat; charset=utf-8',
    deliveryType: 'DOWNLOADABLE_LAUNCHER_SCRIPT',
    nativeSignedBinaryRequired: false,
    instructions: 'Double-click the downloaded .bat file to launch Switch Universal in a standalone PC window (Edge/Chrome/Brave) or default browser on older Windows.',
  },
  {
    id: 'windows-legacy-url',
    filename: 'Switch-Universal.url',
    title: 'Windows Universal Desktop Shortcut (Modern & Legacy)',
    platformFamily: 'Windows',
    osVersionsSupported: 'Windows 11 down to Windows XP / 2000',
    architecture: 'Any Windows PC',
    mimeType: 'text/plain; charset=utf-8',
    deliveryType: 'DOWNLOADABLE_SHORTCUT',
    nativeSignedBinaryRequired: false,
    instructions: 'Move to your Desktop or Start Menu folder and double-click to open Switch Universal in any installed browser.',
  },
  {
    id: 'macos-app-launcher',
    filename: 'switch-universal-macos.command',
    title: 'Apple macOS App Launcher (Intel & Apple Silicon)',
    platformFamily: 'macOS',
    osVersionsSupported: 'macOS 15 Sequoia, 14, 13, 12, 11 down to OS X 10.11 El Capitan',
    architecture: 'arm64 (M1–M4+) / x86_64',
    mimeType: 'application/x-sh; charset=utf-8',
    deliveryType: 'DOWNLOADABLE_LAUNCHER_SCRIPT',
    nativeSignedBinaryRequired: false,
    instructions: 'Run chmod +x switch-universal-macos.command in Terminal once, then double-click to open as a standalone Mac window (Safari fallback supported).',
  },
  {
    id: 'linux-app-launcher',
    filename: 'switch-universal-linux.sh',
    title: 'Linux & Raspberry Pi App Launcher (POSIX)',
    platformFamily: 'Linux / BSD',
    osVersionsSupported: 'Ubuntu, Debian, Fedora, Arch, Mint, Pop!_OS, Raspberry Pi OS (Modern & Legacy)',
    architecture: 'x86_64 / i686 / ARM64 / ARMv7',
    mimeType: 'application/x-sh; charset=utf-8',
    deliveryType: 'DOWNLOADABLE_LAUNCHER_SCRIPT',
    nativeSignedBinaryRequired: false,
    instructions: 'Run chmod +x switch-universal-linux.sh && ./switch-universal-linux.sh to launch in standalone app mode or default browser via xdg-open.',
  },
  {
    id: 'linux-desktop-entry',
    filename: 'switch-universal.desktop',
    title: 'Linux Desktop Menu Entry (GNOME / KDE / XFCE / LXDE)',
    platformFamily: 'Linux / BSD',
    osVersionsSupported: 'All freedesktop.org desktops (modern and older low-RAM hardware)',
    architecture: 'Any Linux / BSD',
    mimeType: 'application/x-desktop; charset=utf-8',
    deliveryType: 'DOWNLOADABLE_SHORTCUT',
    nativeSignedBinaryRequired: false,
    instructions: 'Place in ~/.local/share/applications/ to pin Switch Universal in your desktop application menu.',
  },
  {
    id: 'universal-legacy-html',
    filename: 'switch-universal-legacy.html',
    title: 'Universal Zero-Dependency Legacy Portal (Offline HTML)',
    platformFamily: 'All Devices (Legacy & Future)',
    osVersionsSupported: 'Older PCs, IE11, old Safari/Android 4+, KaiOS, e-readers, low-RAM devices, future browsers',
    architecture: 'CPU & OS Independent',
    mimeType: 'text/html; charset=utf-8',
    deliveryType: 'DOWNLOADABLE_OFFLINE_HTML',
    nativeSignedBinaryRequired: false,
    instructions: 'Save anywhere and open directly in any web browser — works offline with zero modern JavaScript requirements and full USSD fallback.',
  },
];

export const COMPATIBILITY_MATRIX = [
  { platform: 'Windows PC & Laptop', modern: 'Windows 11 / 10 (Edge, Chrome, Brave PWA + Electron CI)', legacy: 'Windows 8.1 / 7 / XP (Batch Launcher + .url + Legacy HTML)', upcoming: 'Windows on ARM64 / Copilot+ PCs', status: 'SUPPORTED_WEB_AND_LAUNCHER' },
  { platform: 'Apple macOS (MacBook / iMac / Mac Studio)', modern: 'macOS 14–15+ (Safari Add to Dock, Chrome PWA)', legacy: 'OS X 10.11–13 (macOS .command launcher + Legacy HTML)', upcoming: 'Apple Silicon M4+ & Future macOS', status: 'SUPPORTED_WEB_AND_LAUNCHER' },
  { platform: 'Linux & Raspberry Pi / BSD', modern: 'Ubuntu, Debian, Fedora, Arch, Mint (PWA + .desktop)', legacy: 'Older distros, XFCE/LXDE, 32-bit i686 (POSIX .sh + Legacy HTML)', upcoming: 'ARM64 / RISC-V Linux desktops', status: 'SUPPORTED_WEB_AND_LAUNCHER' },
  { platform: 'Chromebook (ChromeOS)', modern: 'Full Installable PWA on Shelf & Launcher', legacy: 'Chrome legacy tab + offline shell', upcoming: 'ChromeOS Plus / Android-unified desktop', status: 'SUPPORTED_PWA' },
  { platform: 'Apple iPhone & iPad (iOS / iPadOS)', modern: 'iOS 16–18+ Safari Add to Home Screen (standalone)', legacy: 'iOS 12–15 Safari web app / Legacy HTML', upcoming: 'Foldable / future iOS & visionOS web', status: 'SUPPORTED_PWA' },
  { platform: 'Android Phone, Tablet & Foldable', modern: 'Android 10–16+ Native Kotlin App + Installable PWA', legacy: 'Android 5–9 Chrome/WebView + Legacy HTML', upcoming: 'Android XR, Desktop Mode & future foldables', status: 'SUPPORTED_NATIVE_AND_PWA' },
  { platform: 'Smart TVs, Game Consoles & Spatial/XR', modern: 'Full-width responsive HTML5 browser view', legacy: 'Legacy HTML portal for constrained TV browsers', upcoming: 'visionOS / Android XR / WebXR-ready shell', status: 'SUPPORTED_BROWSER' },
  { platform: 'Feature Phones & Zero-Data Access', modern: `Offline USSD ${V60_USSD} blueprint`, legacy: 'Zero-JS HTML file & SMS/USSD fallback', upcoming: 'Universal satellite/eSIM zero-data signaling', status: 'BLUEPRINT_USSD' },
] as const;

export const DEFAULT_SAFE_ORIGIN = 'https://switchuniversal.com';

const SAFE_ORIGIN_RE = /^https?:\/\/[a-zA-Z0-9.-]+(:\d{1,5})?$/;

/**
 * Strictly validates the target base URL so emitted shell/batch/desktop
 * launcher files cannot contain command injection characters.
 */
export function sanitizeLauncherOrigin(raw?: string): string {
  const candidate = String(raw || '').trim().replace(/\/+$/, '');
  if (!candidate || candidate.length > 180) return DEFAULT_SAFE_ORIGIN;
  if (!SAFE_ORIGIN_RE.test(candidate)) return DEFAULT_SAFE_ORIGIN;
  try {
    const u = new URL(candidate);
    if (u.protocol !== 'https:' && !(u.protocol === 'http:' && (u.hostname === 'localhost' || u.hostname === '127.0.0.1'))) {
      return DEFAULT_SAFE_ORIGIN;
    }
    return `${u.protocol}//${u.host}`;
  } catch {
    return DEFAULT_SAFE_ORIGIN;
  }
}

function escapeHtml(value: string): string {
  return value
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;');
}

function renderPackageContent(id: DownloadPackageId, origin: string): string {
  const safeOrigin = sanitizeLauncherOrigin(origin);
  const homeUrl = `${safeOrigin}/index.html`;
  const v70Url = `${safeOrigin}/super-maximum-v70.html`;
  const ccUrl = `${safeOrigin}/control-centre.html`;
  const filmUrl = `${safeOrigin}/videos.html`;
  const safeHomeHtml = escapeHtml(homeUrl);
  const safeV70Html = escapeHtml(v70Url);
  const safeCcHtml = escapeHtml(ccUrl);
  const safeFilmHtml = escapeHtml(filmUrl);

  switch (id) {
    case 'windows-app-launcher':
      return [
        '@echo off',
        'REM ===========================================================================',
        'REM Switch Universal Group - Windows PC App Launcher (Windows 7 through 11+)',
        `REM ${V60_COPYRIGHT}`,
        'REM ===========================================================================',
        'setlocal',
        `set "TARGET_URL=${homeUrl}"`,
        'if exist "%ProgramFiles(x86)%\\Microsoft\\Edge\\Application\\msedge.exe" (',
        '  start "" "%ProgramFiles(x86)%\\Microsoft\\Edge\\Application\\msedge.exe" --app=%TARGET_URL%',
        '  exit /b 0',
        ')',
        'if exist "%ProgramFiles%\\Microsoft\\Edge\\Application\\msedge.exe" (',
        '  start "" "%ProgramFiles%\\Microsoft\\Edge\\Application\\msedge.exe" --app=%TARGET_URL%',
        '  exit /b 0',
        ')',
        'if exist "%ProgramFiles%\\Google\\Chrome\\Application\\chrome.exe" (',
        '  start "" "%ProgramFiles%\\Google\\Chrome\\Application\\chrome.exe" --app=%TARGET_URL%',
        '  exit /b 0',
        ')',
        'if exist "%ProgramFiles(x86)%\\Google\\Chrome\\Application\\chrome.exe" (',
        '  start "" "%ProgramFiles(x86)%\\Google\\Chrome\\Application\\chrome.exe" --app=%TARGET_URL%',
        '  exit /b 0',
        ')',
        'if exist "%ProgramFiles%\\BraveSoftware\\Brave-Browser\\Application\\brave.exe" (',
        '  start "" "%ProgramFiles%\\BraveSoftware\\Brave-Browser\\Application\\brave.exe" --app=%TARGET_URL%',
        '  exit /b 0',
        ')',
        'start "" "%TARGET_URL%"',
        'endlocal',
        '',
      ].join('\r\n');

    case 'windows-legacy-url':
      return [
        '[InternetShortcut]',
        `URL=${homeUrl}`,
        'IconIndex=0',
        'HotKey=0',
        'IDList=',
        '',
      ].join('\r\n');

    case 'macos-app-launcher':
      return [
        '#!/bin/sh',
        '# =============================================================================',
        '# Switch Universal Group — Apple macOS App Launcher (Intel & Apple Silicon)',
        '# Supports OS X 10.11 El Capitan through macOS 15 Sequoia & future versions.',
        `# ${V60_COPYRIGHT}`,
        '# =============================================================================',
        `TARGET_URL="${homeUrl}"`,
        'if [ -x "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome" ]; then',
        '  "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome" --app="$TARGET_URL" >/dev/null 2>&1 &',
        '  exit 0',
        'fi',
        'if [ -x "/Applications/Microsoft Edge.app/Contents/MacOS/Microsoft Edge" ]; then',
        '  "/Applications/Microsoft Edge.app/Contents/MacOS/Microsoft Edge" --app="$TARGET_URL" >/dev/null 2>&1 &',
        '  exit 0',
        'fi',
        'if [ -x "/Applications/Brave Browser.app/Contents/MacOS/Brave Browser" ]; then',
        '  "/Applications/Brave Browser.app/Contents/MacOS/Brave Browser" --app="$TARGET_URL" >/dev/null 2>&1 &',
        '  exit 0',
        'fi',
        'open "$TARGET_URL"',
        '',
      ].join('\n');

    case 'linux-app-launcher':
      return [
        '#!/bin/sh',
        '# =============================================================================',
        '# Switch Universal Group — Linux / BSD / Raspberry Pi App Launcher (POSIX)',
        '# Works on x86_64, i686, ARM64, ARMv7 — modern & legacy desktop environments.',
        `# ${V60_COPYRIGHT}`,
        '# =============================================================================',
        `TARGET_URL="${homeUrl}"`,
        'for bin in google-chrome chromium chromium-browser microsoft-edge brave-browser; do',
        '  if command -v "$bin" >/dev/null 2>&1; then',
        '    "$bin" --app="$TARGET_URL" >/dev/null 2>&1 &',
        '    exit 0',
        '  fi',
        'done',
        'if command -v xdg-open >/dev/null 2>&1; then',
        '  xdg-open "$TARGET_URL" >/dev/null 2>&1 &',
        '  exit 0',
        'fi',
        'echo "Open this URL in your browser: $TARGET_URL"',
        '',
      ].join('\n');

    case 'linux-desktop-entry':
      return [
        '[Desktop Entry]',
        'Version=1.0',
        'Type=Application',
        'Name=Switch Universal Group',
        `Comment=${V60_TAGLINE}`,
        `Exec=xdg-open ${homeUrl}`,
        'Terminal=false',
        'Categories=Network;Utility;',
        'StartupNotify=true',
        '',
      ].join('\n');

    case 'universal-legacy-html':
      return [
        '<!DOCTYPE html>',
        '<html lang="en">',
        '<head>',
        '  <meta charset="UTF-8" />',
        '  <meta name="viewport" content="width=device-width, initial-scale=1.0" />',
        '  <title>Switch Universal Group — Universal Legacy Launcher</title>',
        '  <style>',
        '    body { background:#050a18; color:#f8fafc; font-family:Arial,Helvetica,sans-serif; margin:0; padding:24px; line-height:1.5; }',
        '    .box { max-width:720px; margin:0 auto; border:1px solid #22d3ee; background:#0b142c; padding:20px; }',
        '    h1 { color:#f8fafc; margin-top:0; font-size:22px; }',
        '    .tag { color:#fbbf24; font-size:12px; font-weight:bold; }',
        '    a.btn { display:inline-block; margin:6px 8px 6px 0; padding:10px 14px; background:#22d3ee; color:#050a18; text-decoration:none; font-weight:bold; }',
        '    a.gold { background:#fbbf24; }',
        '    p.note { font-size:12px; color:#cbd5e1; margin-top:16px; }',
        '  </style>',
        '</head>',
        '<body>',
        '  <div class="box">',
        `    <div class="tag">${escapeHtml(V60_TAGLINE)}</div>`,
        '    <h1>Switch Universal Group — Legacy &amp; Universal Portal</h1>',
        '    <p>Zero-JavaScript launcher compatible with older PCs, legacy browsers (Windows XP–11, macOS 10.11+, Linux, Android 4+, iOS 12+, KaiOS), and future web-standards devices.</p>',
        '    <div>',
        `      <a class="btn gold" href="${safeHomeHtml}">Open Core Hub</a>`,
        `      <a class="btn" href="${safeV70Html}">V70 Super-Maximum Architecture</a>`,
        `      <a class="btn" href="${safeCcHtml}">Enterprise Control Centre</a>`,
        `      <a class="btn" href="${safeFilmHtml}">Global Showcase Film</a>`,
        '    </div>',
        `    <p class="note">Offline USSD Fallback: <strong>${escapeHtml(V60_USSD)}</strong> &bull; Support: +27 73 377 7093<br />Baseline: ${escapeHtml(V60_BASELINE_REVENUE)} &bull; Funding: ${escapeHtml(V60_FUNDING_TARGET)} &bull; DRY_RUN_ONLY (Non-Custodial)<br />${escapeHtml(V60_COPYRIGHT)}</p>`,
        '  </div>',
        '</body>',
        '</html>',
        '',
      ].join('\n');
  }
}

export function buildDownloadPackage(id: string, rawOrigin?: string) {
  const meta = DOWNLOAD_PACKAGES.find((p) => p.id === id);
  if (!meta) return null;
  const content = renderPackageContent(meta.id, sanitizeLauncherOrigin(rawOrigin));
  const buffer = Buffer.from(content, 'utf8');
  const sha256 = crypto.createHash('sha256').update(buffer).digest('hex');
  return { meta, buffer, sha256, sizeBytes: buffer.byteLength };
}

export function getDownloadsManifest(rawOrigin?: string) {
  const safeOrigin = sanitizeLauncherOrigin(rawOrigin);
  const packages = DOWNLOAD_PACKAGES.map((meta) => {
    const built = buildDownloadPackage(meta.id, safeOrigin)!;
    return {
      ...meta,
      downloadUrl: `/api/v1/downloads/package/${meta.id}`,
      sizeBytes: built.sizeBytes,
      sha256: built.sha256,
    };
  });

  return {
    copyright: V60_COPYRIGHT,
    tagline: V60_TAGLINE,
    settledRevenueBaseline: V60_BASELINE_REVENUE,
    fundingTarget: V60_FUNDING_TARGET,
    executionMode: 'DRY_RUN_ONLY',
    targetOrigin: safeOrigin,
    nativeBinaryStatus: 'BLUEPRINT_REQUIRES_CODE_SIGNING_CI',
    nativeBinaryNotice:
      'Signed compiled installers (.exe/.msi/.dmg/.AppImage) are configured in desktop/electron-builder.yml and require Windows/macOS/Linux CI build runners with EV code-signing certificates. Zero unsigned or simulated executables are served.',
    packageCount: packages.length,
    packages,
    compatibilityMatrix: COMPATIBILITY_MATRIX,
  };
}
