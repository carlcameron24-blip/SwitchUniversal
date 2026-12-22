(() => {
  const entities = [
    { name: "Switch Universal CORE", role: "Identity, provider discovery, comparisons & AS329000 BGP backbone.", gold: false },
    { name: "Switch Care Universal BPO", role: "AI-assisted customer service, contact-centre workflows & escalation.", gold: false },
    { name: "SwitchGPT", role: "Gemini-powered AI assistant ecosystem with App Check protection.", gold: false },
    { name: "SwitchList Universal", role: "Non-custodial digital marketplace connecting buyers & sellers.", gold: false },
    { name: "SwitchWealth Universal", role: "Consent-based referrals to authorised financial partners.", gold: false },
    { name: "SwitchVoyage & Insure", role: "Travel discovery & authorised insurance broker referrals.", gold: false },
    { name: "Switch Research", role: "Market intelligence, LiFi mesh R&D & commercial analytics.", gold: true },
    { name: "AETHER-NeT SUPER (v8)", role: "Global VNO, net P&L engine, playbooks & 15 AI specialists.", gold: true },
    { name: "Illuminated-Connect (v6.0)", role: "Core Sovereign AI-BPO, Zero-R0 17 SKUs, 60 bots, 10-region policy & HTTP 402 escrow.", gold: false }
  ];

  const artifacts = [
    {
      title: "n8n 60-Bot Orchestrator Workflow",
      file: "./illuminated_connect/IlluminatedConnect_60Bot_Orchestrator.json",
      desc: "All 60 exact named bots across 6 squads, keyword routing, Zero-Cost Budget Guard, Gemini Flash Free Tier, Chatwoot webhooks & optional Qdrant hook.",
      actionLabel: "Download JSON",
      openInNewTab: false
    },
    {
      title: "IlluminatedMasterProtocol.sol",
      file: "./illuminated_connect/IlluminatedMasterProtocol.sol",
      desc: "Conceptual Solidity reference contract implementing the 55% / 15% / 10% / 20% split and 5 Treasury streams (audit required before deployment).",
      actionLabel: "Download .sol",
      openInNewTab: false
    },
    {
      title: "TIA / SEDFA Grant Proposal Draft",
      file: "./illuminated_connect/TIA_SEDFA_Grant_Application.md",
      desc: "Draft South African innovation & youth-employment grant proposal for Mount Edgecombe / Blackburn / Durban with compliance checklist.",
      actionLabel: "Download Draft (.md)",
      openInNewTab: false
    },
    {
      title: "KZN Print-Ready Sales Flyers (EN / isiZulu)",
      file: "./illuminated_connect/KZN_Sales_Flyers_EN_zu.html",
      desc: "3 print-ready A4/A5 dual-language flyers for local shops, homeowners, and youth job seekers / certified installers.",
      actionLabel: "Open / Print Flyers",
      openInNewTab: true
    }
  ];

  const entityGrid = document.getElementById("entityGrid");
  if (entityGrid) {
    entityGrid.innerHTML = entities
      .map(
        (item) => `
        <article class="mini-card${item.gold ? " gold" : ""}">
          <h3>${item.name}</h3>
          <p>${item.role}</p>
        </article>`
      )
      .join("");
  }

  const artifactGrid = document.getElementById("artifactGrid");
  if (artifactGrid) {
    artifactGrid.innerHTML = artifacts
      .map(
        (art) => `
        <article class="mini-card">
          <h3>${art.title}</h3>
          <p>${art.desc}</p>
          <div class="actions">
            <a class="btn ${art.openInNewTab ? "btn-gold" : "btn-cyan"}"
               href="${art.file}"
               ${art.openInNewTab ? 'target="_blank" rel="noopener"' : "download"}>
              ${art.actionLabel}
            </a>
          </div>
        </article>`
      )
      .join("");
  }

  const video = document.getElementById("brandFilm");
  const status = document.getElementById("filmStatus");
  if (video && status) {
    video.addEventListener("loadedmetadata", () => {
      const total = Math.round(video.duration || 0);
      const mins = Math.floor(total / 60);
      const secs = String(total % 60).padStart(2, "0");
      status.textContent = `Loaded • ${mins}:${secs}`;
    });
    video.addEventListener("play", () => {
      status.textContent = "Playing";
    });
    video.addEventListener("pause", () => {
      status.textContent = "Paused";
    });
    video.addEventListener("ended", () => {
      status.textContent = "Finished";
    });
    video.addEventListener("error", () => {
      status.textContent = "Use Download MP4";
    });
  }
})();
