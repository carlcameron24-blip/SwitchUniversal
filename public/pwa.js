/*
 * Switch Universal Group — Universal Cross-Platform Web App Shell
 * Upgrades every storefront to an installable, offline-capable Web App across:
 * Windows PC, Laptop, macOS, Linux, ChromeOS, iPhone/iPad (iOS/iPadOS) & Android.
 * Strictly zero innerHTML; uses DOM createElement/textContent exclusively.
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

(() => {
  if (window.__suPwaInitialized) return;
  window.__suPwaInitialized = true;

  const PORTALS = [
    { group: "Separate Phase-1 Storefronts", name: "Switch Universal CORE", href: "./index.html", desc: "Residential & SME fibre, eSIM, WAN, TV & Stage" },
    { group: "Separate Phase-1 Storefronts", name: "Illuminated-Connect v6.0", href: "./illuminated-connect.html", desc: "B2B/BPO omni-medium, 17 paid SKUs & HTTP 402 escrow" },
    { group: "Separate Phase-1 Storefronts", name: "AETHER-NeT SUPER v8", href: "./aether-net.html", desc: "Global VNO, GSMA SGP.22 LPA & 18 streams" },
    { group: "Separate Phase-1 Storefronts", name: "The Matrix GPT™", href: "./matrix-gpt.html", desc: "75+ AI model gateway & 6 access tiers" },

    { group: "Enterprise & Operations", name: "Enterprise Control Centre", href: "./control-centre.html", desc: "9 subsidiaries, 10 RBAC roles, RAG & kill switches" },
    { group: "Enterprise & Operations", name: "V70 Super-Maximum Architecture", href: "./super-maximum-v70.html", desc: "Firmware, software, 1G–400G hardware & 150-bot specs" },
    { group: "Enterprise & Operations", name: "PC & Universal Downloads", href: "./downloads.html", desc: "Windows, macOS, Linux, Legacy HTML & SHA-256 launchers" },
    { group: "Enterprise & Operations", name: "Global CRM (50-Bot Suite)", href: "./crm-global-leads.html", desc: "10 jurisdictions, CSV import & SHA-256 hashes" },
    { group: "Enterprise & Operations", name: "50-Bot Command", href: "./bots-command.html", desc: "6 continents, 5 sectors & consent-gated workflows" },
    { group: "Enterprise & Operations", name: "9-Sector Lead Bots", href: "./lead-bots.html", desc: "Sector lead routing & compliance gates" },
    { group: "Enterprise & Operations", name: "Omni-Supply Command", href: "./omni-supply-command.html", desc: "6 V55 programs, 115 super-bots & 1G–100G tiers" },
    { group: "Enterprise & Operations", name: "36 Revenue Streams", href: "./revenue-streams-36.html", desc: "Dual-Track settlement & DRY_RUN_ONLY register" },
    { group: "Enterprise & Operations", name: "Funding Centre", href: "./funding.html", desc: "R2.5M TARGET_NOT_SECURED & ACTUAL R0.00 baseline" },

    { group: "AI, Media & Global Connectivity", name: "Global Showcase Cinema", href: "./videos.html", desc: "UK-narrated showcase film & 24-chapter library" },
    { group: "AI, Media & Global Connectivity", name: "V46 Cinema & Escrow", href: "./cinema-v46.html", desc: "Cinema preview & HTTP 402 escrow console" },
    { group: "AI, Media & Global Connectivity", name: "Edge AI & Moment Finder", href: "./edge-gallery.html", desc: "EmbeddingGemma 2 moment search & Decision Lab" },
    { group: "AI, Media & Global Connectivity", name: "POF-1 Omni-Fabric", href: "./pof1-fabric.html", desc: "7-bearer Omni-Bond v3.0 & RF planner" },
    { group: "AI, Media & Global Connectivity", name: "Worldwide ISP Directory", href: "./worldwide-isp.html", desc: "195 countries + Antarctica blueprints" },
    { group: "AI, Media & Global Connectivity", name: "V47 Sovereign Shield", href: "./v47-sovereign.html", desc: "Zero-trust headers, audit scoring & firmware check" },
    { group: "AI, Media & Global Connectivity", name: "V48 Sovereign OS", href: "./v48-sovereign-os.html", desc: "Double-entry ledger, AI workforce & SBOM" }
  ];

  const DEVICE_GUIDES = [
    {
      id: "windows",
      title: "Windows 10 / 11 PC & Laptop",
      badge: "CHROME / EDGE / BRAVE",
      desc: "Open in Edge, Chrome, or Brave and click Install App (or the monitor-plus icon in the address bar) to pin Switch Universal to the Start Menu & Taskbar."
    },
    {
      id: "macos",
      title: "Apple macOS (MacBook / iMac)",
      badge: "SAFARI / CHROME / EDGE",
      desc: "In Safari 17+: choose File → Add to Dock. In Chrome/Edge: click Install App to run as a standalone macOS window with full keyboard shortcuts."
    },
    {
      id: "linux",
      title: "Linux Desktop & Laptop",
      badge: "CHROME / EDGE / FIREFOX",
      desc: "In Chrome, Chromium, Brave, or Edge: click Install App to add a native desktop launcher. In Firefox: bookmark or create a desktop shortcut to the URL."
    },
    {
      id: "chromeos",
      title: "Chromebook (ChromeOS)",
      badge: "FULL PWA SUPPORT",
      desc: "Click Install App to launch Switch Universal from your ChromeOS Shelf and App Launcher with offline shell access."
    },
    {
      id: "ios",
      title: "iPhone & iPad (iOS / iPadOS)",
      badge: "SAFARI ADD TO HOME",
      desc: "Tap the Share icon (square with upward arrow) in Safari, then scroll and tap 'Add to Home Screen' to open full-screen like a native app."
    },
    {
      id: "android",
      title: "Android Phone & Tablet",
      badge: "CHROME / EDGE / APK",
      desc: "Tap Install App to add the Web App to your home screen, or use the companion Android app. Both share the exact same backend governance & APIs."
    }
  ];

  function detectPlatform() {
    const ua = navigator.userAgent || "";
    const platform = (navigator.userAgentData && navigator.userAgentData.platform) || navigator.platform || "";
    const isIpadTouch = /Macintosh/i.test(ua) && navigator.maxTouchPoints > 1;
    const isIos = /iPhone|iPad|iPod/i.test(ua) || isIpadTouch;
    const isAndroid = /Android/i.test(ua);
    const isChromeOs = /CrOS/i.test(ua);
    const isWindows = /Win/i.test(platform) || /Windows/i.test(ua);
    const isMac = !isIpadTouch && (/Mac/i.test(platform) || /Macintosh/i.test(ua));
    const isLinux = !isAndroid && !isChromeOs && (/Linux|X11/i.test(platform) || /Linux/i.test(ua));
    const isStandalone =
      (window.matchMedia && window.matchMedia("(display-mode: standalone)").matches) ||
      window.navigator.standalone === true;

    let id = "windows";
    let label = "Web Browser";
    if (isIos) {
      id = "ios";
      label = isIpadTouch || /iPad/i.test(ua) ? "iPadOS (Apple)" : "iOS (iPhone)";
    } else if (isAndroid) {
      id = "android";
      label = "Android";
    } else if (isChromeOs) {
      id = "chromeos";
      label = "ChromeOS";
    } else if (isWindows) {
      id = "windows";
      label = "Windows PC / Laptop";
    } else if (isMac) {
      id = "macos";
      label = "macOS (Apple)";
    } else if (isLinux) {
      id = "linux";
      label = "Linux Desktop / Laptop";
    }

    return { id, label, isStandalone, isIos, isMac };
  }

  const deviceInfo = detectPlatform();
  let deferredInstallPrompt = null;
  let waitingWorker = null;
  let activeModal = null;

  function el(tag, attrs, text) {
    const node = document.createElement(tag);
    if (attrs) {
      Object.entries(attrs).forEach(([k, v]) => {
        if (v === null || v === undefined || v === false) return;
        if (k === "className") node.className = String(v);
        else node.setAttribute(k, String(v));
      });
    }
    if (text !== undefined && text !== null) node.textContent = String(text);
    return node;
  }

  function showToast(message, actionLabel, onAction) {
    const existing = document.getElementById("suToast");
    if (existing) existing.remove();
    const toast = el("div", { id: "suToast", className: "su-toast", role: "status", "aria-live": "polite" });
    toast.appendChild(el("span", null, message));
    if (actionLabel && typeof onAction === "function") {
      const btn = el("button", { type: "button" }, actionLabel);
      btn.addEventListener("click", () => {
        toast.remove();
        onAction();
      });
      toast.appendChild(btn);
    }
    const dismiss = el("button", { type: "button", "aria-label": "Dismiss notification", style: "background:transparent;color:#94a3b8;padding:0 6px;" }, "✕");
    dismiss.addEventListener("click", () => toast.remove());
    toast.appendChild(dismiss);
    document.body.appendChild(toast);
    if (!actionLabel) {
      setTimeout(() => {
        if (toast.parentNode) toast.remove();
      }, 3600);
    }
  }

  function closeModal() {
    if (activeModal) {
      activeModal.remove();
      activeModal = null;
    }
  }

  function openModal(dialogNode) {
    closeModal();
    const backdrop = el("div", { className: "su-modal-backdrop", role: "dialog", "aria-modal": "true" });
    backdrop.addEventListener("click", (e) => {
      if (e.target === backdrop) closeModal();
    });
    backdrop.appendChild(dialogNode);
    document.body.appendChild(backdrop);
    activeModal = backdrop;
  }

  function currentFileName() {
    const parts = (window.location.pathname || "/").split("/");
    const last = parts[parts.length - 1];
    return last && last.endsWith(".html") ? last : "index.html";
  }

  function openPortalSwitcher() {
    const modal = el("div", { className: "su-modal", "aria-label": "Switch Universal Group Portal Switcher" });
    const head = el("div", { className: "su-modal-head" });
    const headCopy = el("div");
    headCopy.appendChild(el("h2", { className: "su-modal-title" }, "All Switch Universal Web Portals"));
    headCopy.appendChild(
      el(
        "p",
        { className: "su-modal-sub" },
        `Running on ${deviceInfo.label}${deviceInfo.isStandalone ? " (Installed App)" : ""} • Phase-1 storefronts remain independent • Ctrl/Cmd+K shortcut`
      )
    );
    const closeBtn = el("button", { type: "button", className: "su-close-btn", "aria-label": "Close portal switcher" }, "✕");
    closeBtn.addEventListener("click", closeModal);
    head.append(headCopy, closeBtn);

    const search = el("input", {
      type: "search",
      className: "su-search-input",
      placeholder: "Filter portals (e.g. control, cinema, edge, isp, crm, funding)...",
      "aria-label": "Filter portals"
    });
    const listWrap = el("div");
    const activeFile = currentFileName();

    function renderList(term) {
      listWrap.textContent = "";
      const q = (term || "").trim().toLowerCase();
      const filtered = PORTALS.filter(
        (p) => !q || p.name.toLowerCase().includes(q) || p.desc.toLowerCase().includes(q) || p.group.toLowerCase().includes(q)
      );
      if (!filtered.length) {
        listWrap.appendChild(el("p", { className: "su-modal-sub" }, "No portals matched your filter."));
        return;
      }
      const groups = [];
      filtered.forEach((p) => {
        if (!groups.includes(p.group)) groups.push(p.group);
      });
      groups.forEach((groupName) => {
        listWrap.appendChild(el("div", { className: "su-group-label" }, groupName));
        const grid = el("div", { className: "su-portal-grid" });
        filtered
          .filter((p) => p.group === groupName)
          .forEach((p) => {
            const isCurrent = p.href === `./${activeFile}`;
            const item = el("a", {
              className: isCurrent ? "su-portal-item is-current" : "su-portal-item",
              href: p.href
            });
            item.appendChild(el("strong", null, isCurrent ? `${p.name} (Active)` : p.name));
            item.appendChild(el("span", null, p.desc));
            grid.appendChild(item);
          });
        listWrap.appendChild(grid);
      });
    }

    search.addEventListener("input", () => renderList(search.value));
    renderList("");
    modal.append(head, search, listWrap);
    openModal(modal);
    setTimeout(() => search.focus(), 40);
  }

  function openInstallGuide() {
    const modal = el("div", { className: "su-modal", "aria-label": "Install Switch Universal Web App" });
    const head = el("div", { className: "su-modal-head" });
    const headCopy = el("div");
    headCopy.appendChild(el("h2", { className: "su-modal-title" }, "Install on Any Device"));
    headCopy.appendChild(
      el(
        "p",
        { className: "su-modal-sub" },
        `Detected device: ${deviceInfo.label}${deviceInfo.isStandalone ? " • Already running as an installed Web App!" : ""}`
      )
    );
    const closeBtn = el("button", { type: "button", className: "su-close-btn", "aria-label": "Close install guide" }, "✕");
    closeBtn.addEventListener("click", closeModal);
    head.append(headCopy, closeBtn);
    modal.appendChild(head);

    if (deferredInstallPrompt && !deviceInfo.isStandalone) {
      const quickBtn = el(
        "button",
        { type: "button", className: "su-dock-btn is-primary", style: "width:100%;min-height:46px;margin-bottom:12px;" },
        `Install App Now on ${deviceInfo.label}`
      );
      quickBtn.addEventListener("click", () => {
        triggerInstall();
      });
      modal.appendChild(quickBtn);
    }

    const guide = DEVICE_GUIDES.find((g) => g.id === deviceInfo.id) || DEVICE_GUIDES[0];
    const activeCard = el("div", { className: "su-device-card is-detected" });
    activeCard.appendChild(el("span", { className: "su-device-badge" }, "RECOMMENDED FOR THIS DEVICE"));
    activeCard.appendChild(el("h3", null, guide.title));
    activeCard.appendChild(el("p", null, guide.desc));
    modal.appendChild(activeCard);

    modal.appendChild(el("div", { className: "su-group-label" }, "All Supported Operating Systems & Browsers"));
    const grid = el("div", { className: "su-device-grid" });
    DEVICE_GUIDES.forEach((g) => {
      const card = el("div", { className: g.id === deviceInfo.id ? "su-device-card is-detected" : "su-device-card" });
      card.appendChild(el("span", { className: "su-device-badge" }, g.badge));
      card.appendChild(el("h3", null, g.title));
      card.appendChild(el("p", null, g.desc));
      grid.appendChild(card);
    });
    modal.appendChild(grid);

    const footerActions = el("div", { style: "display:flex;gap:8px;flex-wrap:wrap;margin-top:14px;" });
    const copyBtn = el("button", { type: "button", className: "su-dock-btn is-cyan" }, "Copy App Link");
    copyBtn.addEventListener("click", copyCurrentUrl);
    const shareBtn = el("button", { type: "button", className: "su-dock-btn" }, "Share Link");
    shareBtn.addEventListener("click", shareCurrentUrl);
    footerActions.append(copyBtn, shareBtn);
    modal.appendChild(footerActions);

    openModal(modal);
  }

  async function triggerInstall() {
    if (deviceInfo.isStandalone) {
      showToast("Switch Universal is already installed on this device.");
      return;
    }
    if (deferredInstallPrompt) {
      deferredInstallPrompt.prompt();
      try {
        const choice = await deferredInstallPrompt.userChoice;
        if (choice && choice.outcome === "accepted") {
          showToast("Switch Universal Web App installed.");
        }
      } catch {
        // Ignore cancellation
      }
      deferredInstallPrompt = null;
      syncInstallButtons();
      return;
    }
    openInstallGuide();
  }

  async function copyCurrentUrl() {
    const shareUrl = `${window.location.origin}${window.location.pathname}`;
    try {
      if (navigator.clipboard && navigator.clipboard.writeText) {
        await navigator.clipboard.writeText(shareUrl);
        showToast("Web App link copied — open on any PC, laptop, Apple, Linux, or Android device.");
        return;
      }
    } catch {
      // Fallback below
    }
    const ta = el("textarea", { style: "position:fixed;opacity:0;" });
    ta.value = shareUrl;
    document.body.appendChild(ta);
    ta.select();
    try {
      document.execCommand("copy");
      showToast("Web App link copied to clipboard.");
    } catch {
      showToast(shareUrl);
    }
    ta.remove();
  }

  async function shareCurrentUrl() {
    const shareUrl = `${window.location.origin}${window.location.pathname}`;
    if (navigator.share) {
      try {
        await navigator.share({
          title: "Switch Universal Group Web App",
          text: "Open Switch Universal Group on any PC, laptop, macOS, Linux, Apple, or Android device.",
          url: shareUrl
        });
        return;
      } catch {
        // User dismissed or unsupported payload — fall back to copy
      }
    }
    copyCurrentUrl();
  }

  let dockInstallBtn = null;
  let dockStatusDot = null;
  let dockStatusText = null;

  function syncInstallButtons() {
    if (dockInstallBtn) {
      if (deviceInfo.isStandalone) {
        dockInstallBtn.style.display = "none";
      } else {
        dockInstallBtn.style.display = "inline-flex";
        dockInstallBtn.textContent = deferredInstallPrompt ? "Install App" : "Get App";
      }
    }
    const pageInstallBtn = document.getElementById("suInstallNowBtn");
    if (pageInstallBtn) {
      pageInstallBtn.textContent = deviceInfo.isStandalone
        ? "Installed on This Device"
        : deferredInstallPrompt
          ? `Install App (${deviceInfo.label})`
          : `How to Install on ${deviceInfo.label}`;
    }
  }

  function syncOnlineStatus() {
    const online = navigator.onLine !== false;
    if (dockStatusDot) {
      dockStatusDot.className = online ? "su-status-dot" : "su-status-dot is-offline";
    }
    if (dockStatusText) {
      dockStatusText.textContent = online ? "Online" : "Offline";
    }
  }

  function mountUniversalDock() {
    if (document.getElementById("suUniversalDock")) return;
    const dock = el("nav", { id: "suUniversalDock", className: "su-dock", "aria-label": "Universal Web App Navigation" });

    const homeLink = el("a", { className: "su-dock-btn", href: "./index.html", title: "Home (Alt+H)" }, "Home");
    const portalsBtn = el("button", { type: "button", className: "su-dock-btn is-cyan", title: "All Portals (Ctrl/Cmd+K)" }, "Portals");
    portalsBtn.addEventListener("click", openPortalSwitcher);

    dockInstallBtn = el("button", { type: "button", className: "su-dock-btn is-primary", id: "suDockInstallBtn" }, "Get App");
    dockInstallBtn.addEventListener("click", triggerInstall);

    const shareBtn = el("button", { type: "button", className: "su-dock-btn", title: "Share / Copy link for another device" }, "Share");
    shareBtn.addEventListener("click", shareCurrentUrl);

    const statusPill = el("span", {
      className: "su-dock-btn",
      style: "cursor:default;pointer-events:none;padding:0 10px;",
      "aria-live": "polite"
    });
    dockStatusDot = el("span", { className: "su-status-dot", "aria-hidden": "true" });
    dockStatusText = el("span", null, "Online");
    statusPill.append(dockStatusDot, dockStatusText);

    dock.append(homeLink, portalsBtn, dockInstallBtn, shareBtn, statusPill);
    document.body.appendChild(dock);
    syncInstallButtons();
    syncOnlineStatus();
  }

  function hydrateAnyDeviceSection() {
    const detectedEl = document.getElementById("suDetectedDevice");
    if (detectedEl) {
      detectedEl.textContent = `Detected: ${deviceInfo.label}${deviceInfo.isStandalone ? " • Installed Standalone Web App" : " • Browser Mode (Installable)"}`;
    }
    const grid = document.getElementById("anyDeviceGrid");
    if (grid) {
      grid.textContent = "";
      DEVICE_GUIDES.forEach((g) => {
        const card = el("article", { className: g.id === deviceInfo.id ? "su-device-card is-detected" : "su-device-card" });
        card.appendChild(el("span", { className: "su-device-badge" }, g.id === deviceInfo.id ? `THIS DEVICE • ${g.badge}` : g.badge));
        card.appendChild(el("h3", null, g.title));
        card.appendChild(el("p", null, g.desc));
        grid.appendChild(card);
      });
    }
    const installBtn = document.getElementById("suInstallNowBtn");
    if (installBtn) installBtn.addEventListener("click", triggerInstall);
    const copyBtn = document.getElementById("suCopyLinkBtn");
    if (copyBtn) copyBtn.addEventListener("click", copyCurrentUrl);
    const shareBtn = document.getElementById("suShareLinkBtn");
    if (shareBtn) shareBtn.addEventListener("click", shareCurrentUrl);
    const openPortalsBtn = document.getElementById("suOpenPortalsBtn");
    if (openPortalsBtn) openPortalsBtn.addEventListener("click", openPortalSwitcher);
    syncInstallButtons();
  }

  function registerServiceWorker() {
    if (!("serviceWorker" in navigator)) return;
    const isSecure = window.location.protocol === "https:" || window.location.hostname === "localhost" || window.location.hostname === "127.0.0.1";
    if (!isSecure) return;
    navigator.serviceWorker
      .register("./sw.js", { scope: "./" })
      .then((reg) => {
        if (reg.waiting) {
          waitingWorker = reg.waiting;
          showToast("A newer version of Switch Universal Web App is ready.", "Update", () => {
            if (waitingWorker) waitingWorker.postMessage({ type: "SKIP_WAITING" });
          });
        }
        reg.addEventListener("updatefound", () => {
          const worker = reg.installing;
          if (!worker) return;
          worker.addEventListener("statechange", () => {
            if (worker.state === "installed" && navigator.serviceWorker.controller) {
              waitingWorker = worker;
              showToast("A newer version of Switch Universal Web App is ready.", "Update", () => {
                if (waitingWorker) waitingWorker.postMessage({ type: "SKIP_WAITING" });
              });
            }
          });
        });
      })
      .catch(() => {
        // Non-fatal in preview or restricted frames
      });

    let refreshing = false;
    navigator.serviceWorker.addEventListener("controllerchange", () => {
      if (refreshing) return;
      refreshing = true;
      window.location.reload();
    });
  }

  // Global keyboard shortcuts for PC, laptop, Mac & Linux users
  window.addEventListener("keydown", (e) => {
    const key = (e.key || "").toLowerCase();
    if (key === "escape" && activeModal) {
      closeModal();
      return;
    }
    if ((e.ctrlKey || e.metaKey) && key === "k") {
      e.preventDefault();
      openPortalSwitcher();
      return;
    }
    if (e.altKey && key === "k") {
      e.preventDefault();
      openPortalSwitcher();
      return;
    }
    if (e.altKey && key === "h") {
      e.preventDefault();
      window.location.href = "./index.html";
    }
  });

  window.addEventListener("beforeinstallprompt", (e) => {
    e.preventDefault();
    deferredInstallPrompt = e;
    syncInstallButtons();
  });

  window.addEventListener("appinstalled", () => {
    deferredInstallPrompt = null;
    deviceInfo.isStandalone = true;
    syncInstallButtons();
    showToast("Switch Universal Web App is now installed on this device.");
  });

  window.addEventListener("online", () => {
    syncOnlineStatus();
    showToast("Connection restored — live features available.");
  });

  window.addEventListener("offline", () => {
    syncOnlineStatus();
    showToast("Offline mode — cached shell stays available.");
  });

  function init() {
    mountUniversalDock();
    hydrateAnyDeviceSection();
    registerServiceWorker();
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", init);
  } else {
    init();
  }
})();
