/**
 * SWITCH UNIVERSAL GROUP — HARDENED DESKTOP SHELL (ELECTRON BLUEPRINT)
 * Targets Windows (7–11+, x64/ia32/arm64), macOS (Intel & Apple Silicon),
 * and Linux (x64/arm64/armv7l).
 *
 * Security baseline:
 *  - contextIsolation: true | nodeIntegration: false | sandbox: true
 *  - Strict HTTPS origin allowlist (blocks arbitrary navigation & popups)
 *  - Zero hardcoded API keys or customer secrets
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

'use strict';

const { app, BrowserWindow, shell } = require('electron');
const path = require('node:path');

const DEFAULT_URL = process.env.SWITCH_DESKTOP_URL || 'https://switchuniversal.com/index.html';
const ALLOWED_ORIGINS = new Set([
  new URL(DEFAULT_URL).origin,
  'https://switchuniversal.com',
  'https://api.switchuniversal.com',
  'http://localhost:8080',
  'http://127.0.0.1:8080',
]);

function isAllowedUrl(rawUrl) {
  try {
    const parsed = new URL(rawUrl);
    return ALLOWED_ORIGINS.has(parsed.origin);
  } catch {
    return false;
  }
}

function createMainWindow() {
  const win = new BrowserWindow({
    width: 1280,
    height: 820,
    minWidth: 360,
    minHeight: 540,
    backgroundColor: '#050a18',
    title: 'Switch Universal Group',
    icon: path.join(__dirname, '..', 'public', 'logo.png'),
    webPreferences: {
      contextIsolation: true,
      nodeIntegration: false,
      sandbox: true,
      webSecurity: true,
      allowRunningInsecureContent: false,
    },
  });

  win.setMenuBarVisibility(false);

  // Restrict in-app navigation strictly to trusted Switch Universal origins
  win.webContents.on('will-navigate', (event, targetUrl) => {
    if (!isAllowedUrl(targetUrl)) {
      event.preventDefault();
      if (/^https:\/\//i.test(targetUrl)) shell.openExternal(targetUrl);
    }
  });

  win.webContents.setWindowOpenHandler(({ url }) => {
    if (isAllowedUrl(url)) return { action: 'allow' };
    if (/^https:\/\//i.test(url)) shell.openExternal(url);
    return { action: 'deny' };
  });

  // Load remote app when online, else fall back cleanly to bundled offline shell
  win.loadURL(isAllowedUrl(DEFAULT_URL) ? DEFAULT_URL : 'https://switchuniversal.com/index.html').catch(() => {
    win.loadFile(path.join(__dirname, '..', 'public', 'offline.html'));
  });
}

app.whenReady().then(() => {
  createMainWindow();
  app.on('activate', () => {
    if (BrowserWindow.getAllWindows().length === 0) createMainWindow();
  });
});

app.on('window-all-closed', () => {
  if (process.platform !== 'darwin') app.quit();
});
