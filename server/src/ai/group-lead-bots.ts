/**
 * SWITCH UNIVERSAL GROUP — ALL-9-SECTOR AI LEAD BOT SWARM ENGINE
 * Parity with GroupSectorLeadBotEngine.kt & public/lead-bots.html
 *
 * Governance:
 * - Official public corporate HTTPS partner portals ONLY (zero scraped personal emails or phones).
 * - Every draft enters strictly as PENDING_CONSENT (consentGiven = false).
 * - All opportunity budgets are strictly labeled ESTIMATE; live settled revenue remains ACTUAL R0.00.
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import crypto from 'node:crypto';

export const BOT_COPYRIGHT = '© 2026 Switch Universal Connect Integrated (Pty) Ltd';

export interface GroupSectorDef {
  code: string;
  displayName: string;
  defaultSquadNumber: number;
  primaryOffer: string;
}

export const GROUP_SECTORS: GroupSectorDef[] = [
  { code: 'SWITCH_CORE', displayName: 'Switch Universal CORE', defaultSquadNumber: 1, primaryOffer: 'True Fibre, SwitchWAN & Bulk MDU Partnership' },
  { code: 'SWITCH_CARE_BPO', displayName: 'SwitchCare Universal BPO', defaultSquadNumber: 5, primaryOffer: '24/7 Omnichannel AI + Human BPO Pod' },
  { code: 'SWITCH_GPT_MATRIX', displayName: 'SwitchGPT & Matrix GPT™', defaultSquadNumber: 3, primaryOffer: 'Enterprise Multi-Model AI Studio & API' },
  { code: 'SWITCH_LIST', displayName: 'SwitchList Universal', defaultSquadNumber: 2, primaryOffer: 'Non-Custodial Safe-Escrow 2.0 Integration' },
  { code: 'SWITCH_WEALTH', displayName: 'SwitchWealth Universal', defaultSquadNumber: 2, primaryOffer: 'Compliance-Gated FSP & Payment Rail Referral' },
  { code: 'SWITCH_VOYAGE_INSURE', displayName: 'SwitchVoyage & Insure', defaultSquadNumber: 4, primaryOffer: '195-Country eSIM & Authorised Broker Referral' },
  { code: 'SWITCH_RESEARCH', displayName: 'Switch Research', defaultSquadNumber: 6, primaryOffer: 'Optical, LiFi & Quantum Interop Collaboration' },
  { code: 'AETHER_NET', displayName: 'AETHER-NeT SUPER v8', defaultSquadNumber: 4, primaryOffer: 'Global VNO & Multi-Orbit Expedition Link' },
  { code: 'ILLUMINATED_CONNECT', displayName: 'Illuminated-Connect OS v6.0', defaultSquadNumber: 6, primaryOffer: 'B2B Microgrid, Smart Building & 60 GHz Pilot' },
];

const SQUAD_BOTS: Record<number, string[]> = {
  1: ['Apex-Carrier', 'Relay-Prime', 'Trunk-Core', 'Orbit-Link', 'Fiber-Vanguard'],
  2: ['Escrow-Scout', 'Merchant-Pulse', 'Rail-Sync', 'Trade-Guard', 'MDU-Bridge'],
  3: ['Matrix-Node', 'Model-Router', 'Edge-Synth', 'Cloud-Bridge', 'Prompt-Guard'],
  4: ['Voyage-Sync', 'ESIM-Pilot', 'Orbit-Scout', 'Aero-Link', 'Maritime-Hub'],
  5: ['Care-Sentinel', 'SLA-Pilot', 'CX-Vector', 'QA-Beacon', 'Desk-Prime'],
  6: ['Shield-Grid', 'Mesh-Architect', 'LiFi-Lab', 'Photon-Relay', 'Microgrid-Ops'],
};

export interface SectorPortalSeed {
  key: string;
  sectorCode: string;
  organization: string;
  country: string;
  region: string;
  officialWebsite: string;
  portalNote: string;
  suggestedOffer: string;
  estimatedBudgetZar: number;
}

export const ALL_SECTOR_PORTALS: SectorPortalSeed[] = [
  // SWITCH_CORE
  { key: 'sc-vumatel', sectorCode: 'SWITCH_CORE', organization: 'Vumatel', country: 'South Africa', region: 'Africa', officialWebsite: 'https://www.vumatel.co.za/', portalNote: 'Open-access FTTH network & ISP partner onboarding portal', suggestedOffer: 'Switch True Fibre 100M Promo Wholesale', estimatedBudgetZar: 45000 },
  { key: 'sc-openserve', sectorCode: 'SWITCH_CORE', organization: 'Openserve', country: 'South Africa', region: 'Africa', officialWebsite: 'https://openserve.co.za/', portalNote: 'Wholesale fibre & carrier interconnect portal', suggestedOffer: 'Dual-Bonded SwitchWAN & MDU Backhaul', estimatedBudgetZar: 55000 },
  { key: 'sc-frogfoot', sectorCode: 'SWITCH_CORE', organization: 'Frogfoot Networks', country: 'South Africa', region: 'Africa', officialWebsite: 'https://www.frogfoot.com/', portalNote: 'Fibre network operator ISP onboarding directory', suggestedOffer: 'Regional FTTH & SME Fibre Reseller', estimatedBudgetZar: 38000 },
  { key: 'sc-ubiquiti', sectorCode: 'SWITCH_CORE', organization: 'Ubiquiti Distributors', country: 'Global', region: 'Global', officialWebsite: 'https://www.ui.com/distributors/', portalNote: 'Official enterprise Wi-Fi, switching & PtP hardware channels', suggestedOffer: 'SwitchOS CPE & Bulk MDU Hardware Supply', estimatedBudgetZar: 28000 },
  // SWITCH_CARE_BPO
  { key: 'bpo-zendesk', sectorCode: 'SWITCH_CARE_BPO', organization: 'Zendesk Partner Program', country: 'Global', region: 'Global', officialWebsite: 'https://www.zendesk.com/partners/', portalNote: 'Enterprise customer support software & BPO partner portal', suggestedOffer: '24/7 AI + Human Support Pod Integration', estimatedBudgetZar: 34999 },
  { key: 'bpo-freshworks', sectorCode: 'SWITCH_CARE_BPO', organization: 'Freshworks Partners', country: 'Global', region: 'Global', officialWebsite: 'https://www.freshworks.com/company/partners/', portalNote: 'Omnichannel CX & ITSM channel partner ecosystem', suggestedOffer: 'SwitchCare SLA Escalation Pod (20 AI + 2 Humans)', estimatedBudgetZar: 24999 },
  { key: 'bpo-intercom', sectorCode: 'SWITCH_CARE_BPO', organization: 'Intercom Partner Network', country: 'United States / Global', region: 'North America', officialWebsite: 'https://www.intercom.com/partners', portalNote: 'Customer service automation & solution partner directory', suggestedOffer: 'Hybrid AI Triage + Live QA Desk', estimatedBudgetZar: 29999 },
  { key: 'bpo-bpesa', sectorCode: 'SWITCH_CARE_BPO', organization: 'BPESA (Business Process Enabling SA)', country: 'South Africa', region: 'Africa', officialWebsite: 'https://www.bpesa.org.za/', portalNote: 'National GBS/BPO industry association & ecosystem hub', suggestedOffer: 'KZN Sovereign AI-BPO Export Desk', estimatedBudgetZar: 79999 },
  // SWITCH_GPT_MATRIX
  { key: 'ai-googlecloud', sectorCode: 'SWITCH_GPT_MATRIX', organization: 'Google Cloud Partner Network', country: 'Global', region: 'Global', officialWebsite: 'https://cloud.google.com/partners', portalNote: 'Enterprise AI, Vertex/Gemini & ISV partner onboarding', suggestedOffer: 'Matrix GPT Enterprise AI Gateway Integration', estimatedBudgetZar: 49999 },
  { key: 'ai-nvidia', sectorCode: 'SWITCH_GPT_MATRIX', organization: 'NVIDIA Partner Network', country: 'United States / Global', region: 'North America', officialWebsite: 'https://www.nvidia.com/en-us/about-nvidia/partners/', portalNote: 'AI compute, inference & ecosystem partner portal', suggestedOffer: 'Accelerated Multi-Model Studio Blueprint', estimatedBudgetZar: 65000 },
  { key: 'ai-huggingface', sectorCode: 'SWITCH_GPT_MATRIX', organization: 'Hugging Face Enterprise', country: 'France / Global', region: 'Europe', officialWebsite: 'https://huggingface.co/enterprise', portalNote: 'Open-weight AI model hosting & enterprise partnership hub', suggestedOffer: 'Domain-Fine-Tuned Model Catalog Alliance', estimatedBudgetZar: 35000 },
  { key: 'ai-cloudflare-ai', sectorCode: 'SWITCH_GPT_MATRIX', organization: 'Cloudflare AI & Developers', country: 'Global', region: 'Global', officialWebsite: 'https://developers.cloudflare.com/', portalNote: 'Edge Workers AI, zero-trust & global developer platform', suggestedOffer: 'Low-Latency Edge AI Routing Blueprint', estimatedBudgetZar: 29999 },
  // SWITCH_LIST
  { key: 'sl-shopify', sectorCode: 'SWITCH_LIST', organization: 'Shopify Partner Program', country: 'Canada / Global', region: 'North America', officialWebsite: 'https://www.shopify.com/partners', portalNote: 'Commerce, checkout & app ecosystem partner onboarding', suggestedOffer: 'Safe-Escrow 2.0 Merchant Protection Plugin', estimatedBudgetZar: 19999 },
  { key: 'sl-bobgroup', sectorCode: 'SWITCH_LIST', organization: 'Bob Group (South Africa)', country: 'South Africa', region: 'Africa', officialWebsite: 'https://www.bobgroup.co.za/', portalNote: 'E-commerce marketplace & logistics platform hub', suggestedOffer: 'Local Delivery & Escrow Verification Pilot', estimatedBudgetZar: 24999 },
  { key: 'sl-dhl', sectorCode: 'SWITCH_LIST', organization: 'DHL Partner & API Portal', country: 'Germany / Global', region: 'Europe', officialWebsite: 'https://developer.dhl.com/', portalNote: 'Global shipping tracking & courier API developer portal', suggestedOffer: 'Proof-of-Delivery Escrow Release Hook', estimatedBudgetZar: 32000 },
  { key: 'sl-livekit', sectorCode: 'SWITCH_LIST', organization: 'LiveKit Cloud', country: 'United States / Global', region: 'North America', officialWebsite: 'https://livekit.io/', portalNote: 'Open-source WebRTC real-time video/audio infrastructure', suggestedOffer: 'Live WebRTC Buyer Inspection Rooms', estimatedBudgetZar: 18000 },
  // SWITCH_WEALTH
  { key: 'sw-paystack', sectorCode: 'SWITCH_WEALTH', organization: 'Paystack Partner Directory', country: 'Nigeria / South Africa / Pan-Africa', region: 'Africa', officialWebsite: 'https://paystack.com/', portalNote: 'Payment gateway & multi-currency collection portal', suggestedOffer: 'ZAR/NGN Instant Settlement Referral Rail', estimatedBudgetZar: 29999 },
  { key: 'sw-payfast', sectorCode: 'SWITCH_WEALTH', organization: 'Payfast by Network', country: 'South Africa', region: 'Africa', officialWebsite: 'https://payfast.io/', portalNote: 'South African payment processing & partner onboarding', suggestedOffer: 'HTTP 402 Escrow Settlement Adapter', estimatedBudgetZar: 24999 },
  { key: 'sw-ozow', sectorCode: 'SWITCH_WEALTH', organization: 'Ozow Instant EFT', country: 'South Africa', region: 'Africa', officialWebsite: 'https://ozow.com/', portalNote: 'Account-to-account Instant EFT payments platform', suggestedOffer: 'Zero-Chargeback EFT Checkout Rail', estimatedBudgetZar: 24999 },
  { key: 'sw-stripe', sectorCode: 'SWITCH_WEALTH', organization: 'Stripe Partner Ecosystem', country: 'United States / Global', region: 'Global', officialWebsite: 'https://stripe.com/partners', portalNote: 'Global multi-currency payment & platform partner portal', suggestedOffer: '45-Currency Checkout & Reconciliation API', estimatedBudgetZar: 45000 },
  // SWITCH_VOYAGE_INSURE
  { key: 'sv-amadeus', sectorCode: 'SWITCH_VOYAGE_INSURE', organization: 'Amadeus for Developers', country: 'Spain / Global', region: 'Europe', officialWebsite: 'https://developers.amadeus.com/', portalNote: 'Global travel, flight & hospitality API partner portal', suggestedOffer: 'SwitchVoyage Travel Discovery & eSIM Bundle', estimatedBudgetZar: 39999 },
  { key: 'sv-booking', sectorCode: 'SWITCH_VOYAGE_INSURE', organization: 'Booking.com Affiliate Partner', country: 'Netherlands / Global', region: 'Europe', officialWebsite: 'https://www.booking.com/affiliate-program/v2/index.html', portalNote: 'Global accommodation affiliate & partner portal', suggestedOffer: 'Traveller Connectivity + Stay Discovery Referral', estimatedBudgetZar: 29999 },
  { key: 'sv-covergenius', sectorCode: 'SWITCH_VOYAGE_INSURE', organization: 'Cover Genius', country: 'Australia / Global', region: 'Asia-Pacific', officialWebsite: 'https://covergenius.com/', portalNote: 'Embedded travel & device protection partner platform', suggestedOffer: 'Authorised Embedded Travel Insurance Referral', estimatedBudgetZar: 45000 },
  { key: 'sv-kiwi', sectorCode: 'SWITCH_VOYAGE_INSURE', organization: 'Kiwi.com Tequila Partners', country: 'Czech Republic / Global', region: 'Europe', officialWebsite: 'https://tequila.kiwi.com/', portalNote: 'B2B travel itinerary API & partner distribution hub', suggestedOffer: 'Cross-Border Flight + eSIM Pack Referral', estimatedBudgetZar: 28000 },
  // SWITCH_RESEARCH
  { key: 'sr-ieee', sectorCode: 'SWITCH_RESEARCH', organization: 'IEEE Standards Association', country: 'United States / Global', region: 'Global', officialWebsite: 'https://standards.ieee.org/', portalNote: 'Global standards body incl. IEEE 802.11bb LiFi specs', suggestedOffer: 'LiFi 802.11bb Interoperability Tracking', estimatedBudgetZar: 15000 },
  { key: 'sr-gsma', sectorCode: 'SWITCH_RESEARCH', organization: 'GSMA Industry Services', country: 'United Kingdom / Global', region: 'Europe', officialWebsite: 'https://www.gsma.com/', portalNote: 'Global mobile operator, SGP.22 eSIM & roaming standards', suggestedOffer: 'GSMA SGP.22 LPA Compliance Alignment', estimatedBudgetZar: 25000 },
  { key: 'sr-csir', sectorCode: 'SWITCH_RESEARCH', organization: 'CSIR', country: 'South Africa', region: 'Africa', officialWebsite: 'https://www.csir.co.za/', portalNote: 'South African national R&D & photonics/wireless research hub', suggestedOffer: 'Photonics, Optical Wireless & Mesh R&D Brief', estimatedBudgetZar: 35000 },
  { key: 'sr-sanren', sectorCode: 'SWITCH_RESEARCH', organization: 'SANReN', country: 'South Africa', region: 'Africa', officialWebsite: 'https://www.sanren.ac.za/', portalNote: 'High-capacity national research & education backbone', suggestedOffer: 'Academic Peering & Quantum Comms Blueprint', estimatedBudgetZar: 40000 },
  // AETHER_NET
  { key: 'ae-starlink', sectorCode: 'AETHER_NET', organization: 'Starlink Authorized Resellers', country: 'United States / Global', region: 'North America', officialWebsite: 'https://www.starlink.com/business', portalNote: 'LEO satellite business connectivity & enterprise portal', suggestedOffer: 'Multi-Orbit Enterprise Failover Integration', estimatedBudgetZar: 79999 },
  { key: 'ae-oneweb', sectorCode: 'AETHER_NET', organization: 'Eutelsat OneWeb Partners', country: 'United Kingdom / Global', region: 'Europe', officialWebsite: 'https://oneweb.net/partners', portalNote: 'Global LEO satellite enterprise & mobility partner portal', suggestedOffer: 'Expedition & Maritime LEO Backhaul Blueprint', estimatedBudgetZar: 85000 },
  { key: 'ae-ses', sectorCode: 'AETHER_NET', organization: 'SES Networks', country: 'Luxembourg / Global', region: 'Europe', officialWebsite: 'https://www.ses.com/', portalNote: 'Multi-orbit GEO/MEO satellite connectivity & carrier portal', suggestedOffer: 'African/Global Multi-Orbit Trunking Alliance', estimatedBudgetZar: 90000 },
  { key: 'ae-viasat', sectorCode: 'AETHER_NET', organization: 'Viasat Maritime & Aviation', country: 'United States / Global', region: 'North America', officialWebsite: 'https://www.viasat.com/', portalNote: 'Global aviation, maritime & remote enterprise satcom portal', suggestedOffer: 'AETHER-NeT Aero/Maritime Roaming Pack', estimatedBudgetZar: 75000 },
  // ILLUMINATED_CONNECT
  { key: 'ic-ceragon', sectorCode: 'ILLUMINATED_CONNECT', organization: 'Ceragon / Siklu mmWave', country: 'Global', region: 'Middle East', officialWebsite: 'https://www.ceragon.com/', portalNote: '60 GHz / E-band wireless backhaul & smart city partner portal', suggestedOffer: '60 GHz Rooftop & Smart Estate Relay Pilot', estimatedBudgetZar: 45000 },
  { key: 'ic-schneider', sectorCode: 'ILLUMINATED_CONNECT', organization: 'Schneider Electric EcoXpert', country: 'France / Global', region: 'Europe', officialWebsite: 'https://www.se.com/ww/en/work/support/ecoxpert/', portalNote: 'Smart building, solar microgrid & energy partner ecosystem', suggestedOffer: 'SIO-ENERGY-GRID Building Automation Pilot', estimatedBudgetZar: 55000 },
  { key: 'ic-victron', sectorCode: 'ILLUMINATED_CONNECT', organization: 'Victron Energy Distributors', country: 'Netherlands / Global', region: 'Europe', officialWebsite: 'https://www.victronenergy.com/', portalNote: 'Off-grid solar, inverter & hybrid telecom power portal', suggestedOffer: 'Solar-Backed Community Mesh & BPO Node Power', estimatedBudgetZar: 34999 },
  { key: 'ic-cambium', sectorCode: 'ILLUMINATED_CONNECT', organization: 'Cambium Networks Partners', country: 'United States / Global', region: 'North America', officialWebsite: 'https://www.cambiumnetworks.com/partners/', portalNote: 'Fixed wireless broadband, cnWave 60 GHz & Wi-Fi partner hub', suggestedOffer: 'Township Mesh & Industrial 10G Relay Pilot', estimatedBudgetZar: 39999 },
];

export const VALID_SECTOR_CODES = new Set(['ALL', ...GROUP_SECTORS.map((s) => s.code)]);

export function generateGroupLeadSwarm(params: {
  sector?: string;
  region?: string;
  maxLeads?: number;
  existingNames?: string[];
  existingWebsites?: string[];
}) {
  const sector = (params.sector || 'ALL').trim().toUpperCase();
  if (!VALID_SECTOR_CODES.has(sector)) {
    return { valid: false as const, error: `Unknown sector '${sector}'. Use ALL or one of: ${GROUP_SECTORS.map((s) => s.code).join(', ')}.` };
  }

  const region = (params.region || 'All').trim();
  const maxLeads = Math.min(36, Math.max(1, Math.floor(Number(params.maxLeads) || 18)));
  const normNames = new Set((params.existingNames || []).map((n) => n.trim().toLowerCase()));
  const normUrls = new Set((params.existingWebsites || []).map((u) => u.trim().toLowerCase().replace(/\/+$/, '')));

  const filtered = ALL_SECTOR_PORTALS.filter(
    (s) => (sector === 'ALL' || s.sectorCode === sector) && (region.toLowerCase() === 'all' || s.region.toLowerCase() === region.toLowerCase())
  );

  // Round-robin interleave across sectors when sector === 'ALL' so every division receives leads.
  let ordered: SectorPortalSeed[] = filtered;
  if (sector === 'ALL') {
    const bySector = new Map<string, SectorPortalSeed[]>();
    for (const item of filtered) {
      const list = bySector.get(item.sectorCode) || [];
      list.push(item);
      bySector.set(item.sectorCode, list);
    }
    const buckets = Array.from(bySector.values());
    const maxLen = Math.max(0, ...buckets.map((b) => b.length));
    ordered = [];
    for (let i = 0; i < maxLen; i++) {
      for (const b of buckets) {
        if (i < b.length) ordered.push(b[i]);
      }
    }
  }

  let skippedDuplicates = 0;
  const fresh: SectorPortalSeed[] = [];
  for (const seed of ordered) {
    const dupName = normNames.has(seed.organization.trim().toLowerCase());
    const dupUrl = normUrls.has(seed.officialWebsite.trim().toLowerCase().replace(/\/+$/, ''));
    if (dupName || dupUrl) {
      skippedDuplicates++;
    } else {
      fresh.push(seed);
    }
  }

  const sectorMeta = new Map(GROUP_SECTORS.map((s) => [s.code, s]));
  const chosen = fresh.slice(0, maxLeads);
  const leads = chosen.map((seed, idx) => {
    const meta = sectorMeta.get(seed.sectorCode)!;
    const squadBots = SQUAD_BOTS[meta.defaultSquadNumber] || SQUAD_BOTS[1];
    const assignedBot = squadBots[idx % squadBots.length];
    return {
      id: `swarm-${seed.key}-${crypto.randomBytes(3).toString('hex')}`,
      sectorCode: seed.sectorCode,
      sectorName: meta.displayName,
      organization: seed.organization,
      country: seed.country,
      region: seed.region,
      officialWebsite: seed.officialWebsite,
      portalNote: seed.portalNote,
      suggestedOffer: seed.suggestedOffer,
      estimatedBudgetZar: seed.estimatedBudgetZar,
      assignedBot,
      assignedSquadNumber: meta.defaultSquadNumber,
      email: '',
      phone: '',
      consentGiven: false,
      consentStatus: 'PENDING_CONSENT',
      metricType: 'ESTIMATE',
      sourceType: 'PUBLIC_CORPORATE_PORTAL',
      outreachAngle: `Submit ${seed.suggestedOffer} brief via ${seed.organization}'s official public corporate portal (${meta.displayName}).`,
    };
  });

  const sectorBreakdown: Record<string, number> = {};
  for (const l of leads) {
    sectorBreakdown[l.sectorCode] = (sectorBreakdown[l.sectorCode] || 0) + 1;
  }

  return {
    valid: true as const,
    schema: 'switch-universal-group-swarm/v1',
    copyright: BOT_COPYRIGHT,
    batchId: `swarm-${crypto.randomBytes(4).toString('hex')}`,
    selectedSector: sector,
    region,
    generatedAt: new Date().toISOString(),
    compliance: 'POPIA_GDPR_PUBLIC_PORTALS_ONLY_PENDING_CONSENT',
    baselineActualRevenue: 'ACTUAL R0.00',
    leadCount: leads.length,
    skippedDuplicates,
    sectorBreakdown,
    leads,
  };
}
