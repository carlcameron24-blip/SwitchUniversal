# Switch Universal Group — Complete Grok Code Review & Test Pack

> **Attribution:** © 2026 Switch Universal Connect Integrated (Pty) Ltd  
> **Tagline:** CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.  
> **HQ:** Mount Edgecombe / uMhlanga, KwaZulu-Natal, South Africa (`af-south-1`)  
> **Support:** `+27 73 377 7093` • **USSD:** `*120*789#`

---

## 1. Repository Size & Verified Inventory

Total core source & test files: **172 files / 63,310 lines of code** (excludes `node_modules`, `build`, `.gradle`, `dist`, binary MP4/images, and caches).

| Layer | Files | Lines | Primary Stack | Verified Test Status |
| :--- | ---: | ---: | :--- | :--- |
| Android Main (`app/src/main/**/*.kt`) | 69 | 33,106 | Kotlin + Jetpack Compose + M3 + Room + CameraX + ML Kit + Credential Manager | `compile_applet` PASS |
| Android Tests (`app/src/test/**/*.kt`) | 21 | 1,968 | JUnit 4 + Robolectric + Coroutines Test | **89 / 89 PASS (21 suites)** |
| Backend Source (`server/src/**/*.ts`) | 45 | 17,216 | TypeScript + Fastify + OpenAPI/Swagger + `@google/genai` | `tsc` build PASS |
| Backend Tests (`server/test/*.js`) | 17 | 3,686 | Node.js Test Runner (`node --test`) | **146 / 146 PASS (17 suites)** |
| Web Storefronts (`public/**/*.html`) | 15 | 6,431 | Static HTML5 / CSS3 / Vanilla JS (`wrangler.jsonc`) | `CINEMA_WEB_OK` (`innerHTML=0` in `videos.html`) |
| Web JS (`public/app.js`) | 1 | 113 | Vanilla JS | `vm.Script` syntax PASS |
| Python Companions (`./*.py`) | 4 | 790 | Python 3 + optional `google-genai` | `PY_V50_OK` (`py_compile` + smoke assertions) |

### Media Assets (Verified Universal Encoding)
- `app/src/main/res/raw/switch_universal_group_film.mp4` — 7.96 MB, 105s, 1280×720, H.264 Constrained Baseline (`level 3.1`, `bf=0`, `yuv420p`, `+faststart`), AAC-LC 44.1 kHz stereo (`-14.2 dB` mean)
- `public/switch_universal_group_film.mp4` — 20.53 MB, 240s (4:00, 24 chapters), 1280×720, H.264 Constrained Baseline (`level 3.1`, `bf=0`, `yuv420p`, `+faststart`), AAC-LC 44.1 kHz stereo (`-15.2 dB` mean)

---

## 2. How to Run Every Test Suite Locally (After ZIP Export / GitHub Push)

```bash
# 1) Android JVM & Robolectric unit tests (no emulator required)
./gradlew :app:testDebugUnitTest

# 2) Fastify Backend TypeScript build & all 17 test suites (146 tests)
npm --prefix ./server install --no-audit --no-fund
npm --prefix ./server run build
npm --prefix ./server test

# 3) Python V50 companion syntax & offline compliance smoke test
python3 -m py_compile switch_gemini_v50.py
python3 switch_gemini_v50.py

# 4) Web JavaScript syntax verification
node -e "
const fs = require('fs'), vm = require('vm');
new vm.Script(fs.readFileSync('public/app.js', 'utf8'));
for (const f of ['videos.html','worldwide-isp.html','lead-bots.html','crm-global-leads.html','bots-command.html']) {
  const html = fs.readFileSync('public/' + f, 'utf8');
  [...html.matchAll(/<script>([\s\S]*?)<\/script>/g)].forEach((m,i) => new vm.Script(m[1], {filename: f+'#'+i}));
  console.log(f, 'innerHTML=', (html.match(/innerHTML/g)||[]).length);
}
"
```

---

## 3. Complete File Tree of Core Modules

### A. Standalone Web Storefronts (`public/`)
- `index.html` (+ `app.js`) — Storefront 01: Switch Universal CORE
- `illuminated-connect.html` — Storefront 02: Illuminated-Connect (Sovereign Master OS v6.0, 17 Paid SKUs, 60 AI Specialists, 42 HTTPS Portals)
- `aether-net.html` — Storefront 03: AETHER-NeT SUPER v8 (Global VNO, GSMA SGP.22 LPA, 18 streams, 9 playbooks, 15 AI specialists)
- `matrix-gpt.html` — Storefront 04: The Matrix GPT™ (Division 08)
- `pof1-fabric.html` — Storefront 05: POF-1 Omni-Fabric v2.0 / Omni-Bond v3.0 (GPS RF Link Planner, 195-country geofencer, ODM pre-orders)
- `worldwide-isp.html` — Worldwide ISP Grid (195 sovereign countries + Antarctica = 196 nodes, 7 continents)
- `videos.html` — Storefront 06: Switch Cinema Studio (24-chapter 4:00 HD MP4 + Interactive Cinema + Web Audio/Speech fallback)
- `cinema-v46.html` — V46 Cinema & HTTP 402 Escrow Console
- `crm-global-leads.html` & `bots-command.html` — Storefront 07: Global 5-Sector CRM & 50-Bot Command Suite
- `lead-bots.html` — Global Omni-Industry Revenue Bot Engine v4.0 (42/9-sector directory)
- `funding.html` — Funding Command Centre (`R2,500,000 TARGET_NOT_SECURED`)
- `v47-sovereign.html` — V47 Sovereign Shield & Hardening
- `v48-sovereign-os.html` — V48 Sovereign Platform OS
- `illuminated_connect/KZN_Sales_Flyers_EN_zu.html` — EN/isiZulu KZN sales flyers

### B. Fastify Backend (`server/src/`)
- Entry: `server.ts`
- Middleware: `middleware/auth.ts`, `middleware/rateLimit.ts`
- Store/Types: `db/inMemoryStore.ts`, `types/index.ts`
- Data Engines: `data/aetherAutopilotEngine.ts`, `data/aetherNetSeed.ts`, `data/aetherPnlEngine.ts`, `data/globalProspectDirectory.ts`, `data/worldwideIspDirectory.ts`
- AI & Core Engines: `ai/funding-command-centre.ts`, `ai/global-50-bot-crm.ts`, `ai/global-revenue-bots.ts`, `ai/google-ai-studio-sio-v2.ts`, `ai/group-lead-bots.ts`, `ai/pof1-fabric.ts`, `ai/switch-gemini-pof1-v47.ts`, `ai/switch-gemini-v46.ts`, `ai/switch-gemini-v50.ts`, `ai/switch-v47-blueprint.ts`, `ai/v48-sovereign-platform.ts`
- Routes (24 modules): `health`, `auth`, `providers`, `crm`, `partners`, `commercial`, `audit`, `ai`, `orders`, `bpo`, `switchgpt`, `switchlist`, `wealth`, `voyage`, `group`, `aetherNet`, `sovereignV6`, `v46`, `v47`, `leadBots`, `v48`, `funding`, `pof1`, `globalCrm50`

### C. Android Kotlin / Jetpack Compose (`app/src/main/java/com/example/`)
- App Shell: `SwitchApplication.kt`, `AppCheckHelper.kt`, `MainActivity.kt`, `CustomerPortalActivity.kt`
- Cinema Player: `ui/screens/BrandFilmScreen.kt`, `ui/screens/GroupFilmMp4Player.kt` (`TextureView` + `MediaPlayer` + `AudioAttributes`/`AudioFocus` + multi-locale TTS), `data/repository/BrandFilmRepository.kt`
- Core Screens: `NocDashboardScreen`, `ProviderManagementScreen`, `CrmPipelineScreen`, `PartnerCommercialScreen`, `OperationalLogsScreen`, `CatalogScreen`, `ActivationScreen`, `SwitchGptScreen`, `EntertainmentScreen`, `GroupAdminControlScreen`, `AetherNetSuperScreen`, `AetherAutopilotScreen`, `IlluminatedConnectScreen`, `Pof1AndFundingScreen`, `V47SovereignShieldScreen`, `CustomerPortalScreen`
- Data / AI Engines: `FundingCommandCentre`, `GeminiAiService`, `Global50BotCrmEngine`, `GlobalRevenueBotEngine`, `Pof1FabricEngine`, `V46CommandEngine`, `V47SovereignEngine`, `V48SovereignPlatform`, `WorldwideIspDirectory`
- Local Persistence: `SwitchDatabase`, `OperationalLogDao`, `Phase2Daos` (Room)

### D. Python Companion Scripts (Repo Root)
- `switch_google_ai_studio_sio_v2.py`
- `switch_gemini_v46.py`
- `switch_gemini_pof1_v47.py`
- `switch_gemini_v50.py`

---

## 4. Suggested Audit Prompt to Paste Into Grok

```text
You are reviewing the Switch Universal Group repository (Android Kotlin/Compose, Fastify TypeScript API, static HTML/JS storefronts, and Python Gemini gateway companions).
Audit the uploaded codebase and verify:
1. Security: Zero hardcoded API keys (GEMINI_API_KEY read strictly from env / HTTP 503 when unset), zero innerHTML in public/*.html storefront tools, safe parameterized/validated inputs, strict https:// portal URL checks, auth hardening outside NODE_ENV=test, rate limits & security headers.
2. Compliance & Honesty: Exclusive attribution "© 2026 Switch Universal Connect Integrated (Pty) Ltd", live settled revenue strictly ACTUAL R0.00, funding R2,500,000 TARGET_NOT_SECURED, HTTP 402 ESCROW_HOLD gates, HTTP 409 double-funding blocker, preLicensedClaim=false & typeApprovalRequired=true, zero scraped PII, PENDING_CONSENT (consentGiven=false) + 64-char SHA-256 contact hashes, and immediate suppression of all 7 opt-out words (stop, unsubscribe, opt out, opt-out, pare, arreter, stopp).
3. Media & UX: Android GroupFilmMp4Player uses TextureView + MediaPlayer + AudioAttributes/AudioFocus + openRawResourceFd with Baseline H.264 + 44.1 kHz AAC MP4; public/videos.html supports play/mute/volume/sound-test and Interactive 24-Chapter fallback.
4. Tests & Bugs: Report any real bugs, broken links, malformed URLs, race conditions, Compose hoisting errors, missing validations, or test gaps. Give concrete minimal fixes with file paths and line numbers.
```
