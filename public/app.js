(() => {
  const enquiryForm = document.getElementById("customerEnquiryForm");
  const enquiryStatus = document.getElementById("customerEnquiryStatus");
  const enquirySubmit = document.getElementById("customerEnquirySubmit");

  if (enquiryForm) {
    enquiryForm.addEventListener("submit", async (event) => {
      event.preventDefault();
      if (!enquiryForm.reportValidity()) return;

      const formData = new FormData(enquiryForm);
      const payload = {
        customerName: String(formData.get("customerName") || "").trim(),
        email: String(formData.get("email") || "").trim(),
        telephone: String(formData.get("telephone") || "").trim(),
        postalCode: String(formData.get("postalCode") || "").trim(),
        country: String(formData.get("country") || "South Africa").trim(),
        serviceCategory: String(formData.get("serviceCategory") || "Internet"),
        budgetMonthlyZar: Number(formData.get("budgetMonthlyZar") || 0),
        customerRequirements: String(formData.get("customerRequirements") || "").trim(),
        leadSource: "Switch Universal Public Portal",
        consentGiven: formData.get("consentGiven") === "on"
      };

      enquirySubmit.disabled = true;
      enquirySubmit.textContent = "Sending...";
      enquiryStatus.textContent = "";

      try {
        const response = await fetch("/api/v1/crm/enquiries", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(payload)
        });
        const result = await response.json();
        if (!response.ok) {
          throw new Error(result.message || "The enquiry could not be submitted.");
        }
        enquiryStatus.textContent = `Received — CRM reference ${result.data.enquiryId}.`;
        enquiryForm.reset();
      } catch (error) {
        enquiryStatus.textContent = error instanceof Error ? error.message : "The enquiry could not be submitted.";
      } finally {
        enquirySubmit.disabled = false;
        enquirySubmit.textContent = "Send enquiry";
      }
    });
  }

  fetch("/api/v1/webapp/status")
    .then((response) => response.ok ? response.json() : null)
    .then((status) => {
      if (!status) return;
      const portalCount = document.getElementById("portalCount");
      if (portalCount) portalCount.textContent = String(status.portalCount);
    })
    .catch(() => {});

  const entities = [
    { name: "Switch Universal CORE", role: "AS329000 BGP backbone, 195 countries, 45 currencies & SwitchID PQC-1024.", gold: false },
    { name: "SwitchCare Universal BPO", role: "24/7 omnichannel care, coaching & SLA escalation.", gold: false },
    { name: "SwitchGPT & The Matrix GPT™", role: "Live Gemini AI assistant + 75+ multi-model gateway via server-side env keys.", gold: false },
    { name: "SwitchList Universal", role: "Non-custodial Safe-Escrow 2.0 marketplace with live WebRTC & HTTP 402 locks.", gold: false },
    { name: "SwitchWealth Universal", role: "Consent-based FSP referrals only; strictly compliance-gated against deposit-taking, custody, or yield promises.", gold: false },
    { name: "SwitchVoyage & Insure", role: "195-country eSIM/travel discovery & authorised broker referrals (zero underwriting).", gold: false },
    { name: "Switch Research", role: "Market intelligence, LiFi mesh & Quantum QAOA R&D, POF-1 Omni-Fabric blueprints.", gold: true },
    { name: "AETHER-NeT SUPER (v8)", role: "Global VNO, AETHER-ORBIT-SDN, 18 streams, 9 playbooks & 15 AI specialists.", gold: true },
    { name: "Illuminated-Connect (v6.0)", role: "Sovereign Master OS, SIO-ENERGY-GRID, 17 paid SKUs, 60 bots, 42 portals & HTTP 402 escrow.", gold: false }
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
    entityGrid.textContent = "";
    entities.forEach((item) => {
      const card = document.createElement("article");
      card.className = item.gold ? "mini-card gold" : "mini-card";
      const h3 = document.createElement("h3");
      h3.textContent = item.name;
      const p = document.createElement("p");
      p.textContent = item.role;
      card.append(h3, p);
      entityGrid.appendChild(card);
    });
  }

  const artifactGrid = document.getElementById("artifactGrid");
  if (artifactGrid) {
    artifactGrid.textContent = "";
    artifacts.forEach((art) => {
      const card = document.createElement("article");
      card.className = "mini-card";
      const h3 = document.createElement("h3");
      h3.textContent = art.title;
      const p = document.createElement("p");
      p.textContent = art.desc;
      const actions = document.createElement("div");
      actions.className = "actions";
      const link = document.createElement("a");
      link.className = art.openInNewTab ? "btn btn-gold" : "btn btn-cyan";
      link.href = art.file;
      if (art.openInNewTab) {
        link.target = "_blank";
        link.rel = "noopener";
      } else {
        link.setAttribute("download", "");
      }
      link.textContent = art.actionLabel;
      actions.appendChild(link);
      card.append(h3, p, actions);
      artifactGrid.appendChild(card);
    });
  }

  const video = document.getElementById("brandFilm");
  const status = document.getElementById("filmStatus");
  if (video && status) {
    const syncState = () => {
      if (video.paused || video.ended) return;
      status.textContent = video.muted || video.volume === 0 ? "Playing • Muted" : "Playing • Audio ON";
    };
    video.addEventListener("loadedmetadata", () => {
      const total = Math.round(video.duration || 0);
      const mins = Math.floor(total / 60);
      const secs = String(total % 60).padStart(2, "0");
      status.textContent = `Loaded • ${mins}:${secs} • Audio ON`;
    });
    video.addEventListener("play", syncState);
    video.addEventListener("volumechange", syncState);
    video.addEventListener("pause", () => {
      status.textContent = "Paused";
    });
    video.addEventListener("ended", () => {
      status.textContent = "Finished";
    });
    video.addEventListener("error", () => {
      status.textContent = "Open Cinema Studio";
    });
  }
})();
