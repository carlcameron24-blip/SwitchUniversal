# Switch Universal Group — Cross-Platform Web App Guide

© 2026 Switch Universal Connect Integrated (Pty) Ltd

The Switch Universal Group web platform is an **installable Progressive Web App (PWA)** backed by a Fastify 5 API server (`server/`) and static assets (`public/`). It runs directly in modern browsers with **no app-store lock-in** on:

- **Windows 10 / 11 PC & Laptop** — Chrome, Microsoft Edge, Brave (installs to Start Menu & Taskbar)
- **Apple macOS (MacBook / iMac)** — Safari 17+ (`File → Add to Dock`), Chrome, Edge, Firefox
- **Linux Desktop & Laptop** — Chrome, Chromium, Brave, Edge, Firefox
- **Chromebook (ChromeOS)** — Full PWA install from browser to Shelf & App Launcher
- **Apple iPhone & iPad (iOS / iPadOS)** — Safari (`Share → Add to Home Screen`)
- **Android Phones & Tablets** — Chrome, Edge, or the companion Android APK (`com.aistudio.switchuniversal.ops`)

## Key Capabilities
- **18 upgraded web portals** with `manifest.webmanifest`, Apple Touch icons (`180×180`), standard & maskable PNG icons (`192×192`, `512×512`), safe-area insets (`viewport-fit=cover`), dark color scheme, and keyboard focus styling.
- **Offline-ready shell** (`public/sw.js` + `public/offline.html`) — caches core UI shell while strictly bypassing `/api/*` calls and `.mp4` video byte-range requests.
- **Universal Portal Switcher & Dock** (`public/pwa.js` + `public/pwa.css`) — quick jump across all 18 portals (`Ctrl/Cmd+K` or `Alt+K`, `Alt+H` home, `Esc` close), device-aware install guide, online/offline indicator, share/copy link button, and zero `innerHTML`.
- **Single-server hosting & HTTP 206 video streaming** (`server/src/routes/webApp.ts`) — Fastify serves the entire web app on `/` alongside `/api/*`, blocks dotfiles and path traversal, and streams `.mp4` files with byte-range (`206 Partial Content`) support for Safari, Chrome, Edge, and Firefox.
- **Phase-1 Storefront Separation & Honesty** — `Switch Universal CORE`, `Illuminated-Connect v6.0`, `AETHER-NeT SUPER v8`, and `The Matrix GPT™` remain distinct storefronts; live settled revenue baseline stays `ACTUAL R0.00`.

## Running Locally or Self-Hosting (Windows / macOS / Linux / Docker)

```bash
cd server
npm install
npm run build
npm start
```

Then open `http://localhost:8080` on your PC, laptop, Mac, or Linux machine (or your LAN/HTTPS domain on iPhone, iPad, or Android). Static hosting is also configured via `wrangler.jsonc` (`./public`).

> Note: Service Workers and one-click PWA install require **HTTPS** (or `localhost` / `127.0.0.1`).
