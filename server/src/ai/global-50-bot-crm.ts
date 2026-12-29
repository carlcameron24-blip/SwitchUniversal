/**
 * SWITCH UNIVERSAL GROUP — STOREFRONT 07: GLOBAL 5-SECTOR CRM & 50-BOT COMMAND SUITE
 *
 * Manages:
 * - 50 Autonomous Bots (BOT-01..BOT-50) across 6 Continents:
 *   AFRICA (10), EUROPE (9), NORTH_AMERICA (9), SOUTH_AMERICA (7), ASIA (9), OCEANIA (6)
 * - 5 Sectors:
 *   RESIDENTIAL, COMMERCIAL, INDUSTRIAL, PRIVATE_ENTERPRISE, GOVERNMENT_TENDER
 * - Curated public HTTPS corporate or government tender portals ONLY (zero scraped personal data)
 * - Strict PENDING_CONSENT (consentGiven = false), 64-char SHA-256 contact hashes
 * - 10-Jurisdiction localized AI disclosures (ZA, GB, EU, US, AE, NG, IN, AU, BR, GLOBAL)
 * - Immediate 7-word opt-out gate: stop, unsubscribe, opt out, opt-out, pare, arreter, stopp
 * - Mandatory human approval prior to outbound dispatch or contract execution
 * - Live settled baseline revenue: ACTUAL R0.00 • Funding: R2,500,000 TARGET_NOT_SECURED
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 * Tagline: CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.
 */

import crypto from 'node:crypto';
import { ALL_SECTOR_PORTALS, type SectorPortalSeed } from './group-lead-bots.js';

export const S7_COPYRIGHT = '© 2026 Switch Universal Connect Integrated (Pty) Ltd';
export const S7_TAGLINE = 'CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.';
export const S7_HQ = 'Mount Edgecombe / uMhlanga, KwaZulu-Natal, South Africa (af-south-1)';
export const S7_SUPPORT = '+27 73 377 7093';
export const S7_USSD = '*120*789#';

export const FIVE_OFFICIAL_OS = [
  'Own Our Technology',
  "Own Our Customers' Experience",
  'Own Our Partnership Network',
  'Own Our Revenue Opportunities',
  'Own Our Independence',
] as const;

export const CANONICAL_OPT_OUT_WORDS = [
  'stop',
  'unsubscribe',
  'opt out',
  'opt-out',
  'pare',
  'arreter',
  'stopp',
] as const;

export const CRM_CONTINENTS = [
  'AFRICA',
  'EUROPE',
  'NORTH_AMERICA',
  'SOUTH_AMERICA',
  'ASIA',
  'OCEANIA',
] as const;
export type CrmContinent = (typeof CRM_CONTINENTS)[number];

export const CRM_SECTORS = [
  'RESIDENTIAL',
  'COMMERCIAL',
  'INDUSTRIAL',
  'PRIVATE_ENTERPRISE',
  'GOVERNMENT_TENDER',
] as const;
export type CrmSector = (typeof CRM_SECTORS)[number];

export interface JurisdictionPolicy {
  code: string;
  law: string;
  aiDisclosure: string;
}

export const TEN_JURISDICTION_POLICIES: Record<string, JurisdictionPolicy> = {
  ZA: {
    code: 'ZA',
    law: 'POPIA Sec 69',
    aiDisclosure: 'AI-assisted outreach draft (POPIA Sec 69): Opt-in consent required before electronic direct marketing. Reply "stop" to opt out immediately.',
  },
  GB: {
    code: 'GB',
    law: 'UK GDPR / PECR',
    aiDisclosure: 'AI-assisted notice (UK GDPR / PECR): Corporate/tender enquiries only with prior consent check. Reply "unsubscribe" to opt out immediately.',
  },
  EU: {
    code: 'EU',
    law: 'EU GDPR + AI Act Art. 50',
    aiDisclosure: 'Transparency notice (EU GDPR + AI Act Art. 50): You are reviewing an AI-assisted communication. Reply "stop" or "arreter" or "stopp" to opt out.',
  },
  US: {
    code: 'US',
    law: 'TCPA / CCPA',
    aiDisclosure: 'AI-assisted disclosure (TCPA / CCPA): Prior express consent required; no automated cold dialing or SMS. Reply "opt out" or "stop" to opt out.',
  },
  AE: {
    code: 'AE',
    law: 'UAE PDPL',
    aiDisclosure: 'AI-assisted notice (UAE PDPL): Processed strictly via authorised corporate channels. Reply "stop" to withdraw consent immediately.',
  },
  NG: {
    code: 'NG',
    law: 'NDPA',
    aiDisclosure: 'AI-assisted notice (Nigeria NDPA): Lawful basis and explicit consent verification required. Reply "stop" to opt out immediately.',
  },
  IN: {
    code: 'IN',
    law: 'India DPDP Act',
    aiDisclosure: 'AI-assisted notice (India DPDP Act): Consent notice issued before processing corporate contact requests. Reply "stop" to opt out immediately.',
  },
  AU: {
    code: 'AU',
    law: 'AU Privacy Act',
    aiDisclosure: 'AI-assisted notice (Australia Privacy Act): Public portal onboarding & consent verification required. Reply "unsubscribe" to opt out immediately.',
  },
  BR: {
    code: 'BR',
    law: 'Brazil LGPD',
    aiDisclosure: 'Aviso de transparência IA (LGPD): Consentimento prévio obrigatório antes do envio. Responda "pare" para cancelar imediatamente.',
  },
  GLOBAL: {
    code: 'GLOBAL',
    law: 'GLOBAL Baseline',
    aiDisclosure: 'AI-assisted transparency notice (GLOBAL): Verified public corporate/tender portal only; explicit consent required. Reply "stop" to opt out immediately.',
  },
};

export interface AutonomousBot50 {
  botId: string;
  codename: string;
  continent: CrmContinent;
  sector: CrmSector;
  jurisdictionCode: string;
  status: 'STANDBY_HUMAN_GATED';
  scrapedPersonalData: false;
  autonomousDispatch: false;
  primarySourceType: 'PUBLIC_CORPORATE_PORTAL' | 'GOVERNMENT_TENDER_PORTAL';
}

const CONTINENT_BOT_QUOTA: Array<{ continent: CrmContinent; count: number; defaultJurisdiction: string; prefix: string }> = [
  { continent: 'AFRICA', count: 10, defaultJurisdiction: 'ZA', prefix: 'AF' },
  { continent: 'EUROPE', count: 9, defaultJurisdiction: 'EU', prefix: 'EU' },
  { continent: 'NORTH_AMERICA', count: 9, defaultJurisdiction: 'US', prefix: 'NA' },
  { continent: 'SOUTH_AMERICA', count: 7, defaultJurisdiction: 'BR', prefix: 'SA' },
  { continent: 'ASIA', count: 9, defaultJurisdiction: 'IN', prefix: 'AS' },
  { continent: 'OCEANIA', count: 6, defaultJurisdiction: 'AU', prefix: 'OC' },
];

export const FIFTY_AUTONOMOUS_BOTS: AutonomousBot50[] = (() => {
  const bots: AutonomousBot50[] = [];
  let seq = 1;
  for (const cfg of CONTINENT_BOT_QUOTA) {
    for (let i = 0; i < cfg.count; i++) {
      const sector = CRM_SECTORS[i % CRM_SECTORS.length];
      const num = String(seq).padStart(2, '0');
      const jur =
        cfg.continent === 'AFRICA' && i % 3 === 2
          ? 'NG'
          : cfg.continent === 'EUROPE' && i % 3 === 0
            ? 'GB'
            : cfg.continent === 'ASIA' && i % 3 === 0
              ? 'AE'
              : cfg.defaultJurisdiction;
      bots.push({
        botId: `BOT-${num}`,
        codename: `SWU-${cfg.prefix}-${sector.slice(0, 3)}-${num}`,
        continent: cfg.continent,
        sector,
        jurisdictionCode: jur,
        status: 'STANDBY_HUMAN_GATED',
        scrapedPersonalData: false,
        autonomousDispatch: false,
        primarySourceType: sector === 'GOVERNMENT_TENDER' ? 'GOVERNMENT_TENDER_PORTAL' : 'PUBLIC_CORPORATE_PORTAL',
      });
      seq++;
    }
  }
  return bots;
})();

export function sha256Hex(value: string): string {
  return crypto.createHash('sha256').update(value.trim().toLowerCase()).digest('hex');
}

export function getJurisdictionPolicy(code?: string): JurisdictionPolicy {
  const k = String(code || 'GLOBAL').trim().toUpperCase();
  return Object.prototype.hasOwnProperty.call(TEN_JURISDICTION_POLICIES, k)
    ? TEN_JURISDICTION_POLICIES[k]
    : TEN_JURISDICTION_POLICIES.GLOBAL;
}

export function detectOptOutWord(message: string): string | null {
  const normalized = String(message || '').trim().toLowerCase();
  if (!normalized) return null;
  for (const word of CANONICAL_OPT_OUT_WORDS) {
    if (
      normalized === word ||
      normalized.startsWith(`${word} `) ||
      normalized.endsWith(` ${word}`) ||
      normalized.includes(` ${word} `)
    ) {
      return word;
    }
  }
  return null;
}

export interface GlobalCrmLead {
  id: string;
  organization: string;
  country: string;
  continent: CrmContinent;
  sector: CrmSector;
  jurisdictionCode: string;
  lawFramework: string;
  aiDisclosure: string;
  portalUrl: string;
  sourceType: 'PUBLIC_CORPORATE_PORTAL' | 'GOVERNMENT_TENDER_PORTAL';
  contactHashSha256: string;
  assignedBotId: string;
  estimatedValueZar: number;
  metricType: 'ESTIMATE';
  consentGiven: boolean;
  consentStatus: 'PENDING_CONSENT' | 'OPTED_OUT';
  humanApproved: boolean;
  dispatchStatus: 'AWAITING_HUMAN_APPROVAL' | 'APPROVED_READY_FOR_MANUAL_DISPATCH' | 'SUPPRESSED_OPT_OUT';
  leadOrigin: 'GLOBAL_5SECTOR_PORTAL' | 'GROUP_9SECTOR_SWARM' | 'BULK_IMPORTED';
  sectorEntityCode?: string;
  website: string;
  publicEmail: string | null;
  publicPhone: string | null;
  contactSourceUrl: string | null;
  contactVerificationStatus: 'VERIFIED_CORPORATE_CHANNEL' | 'WEBSITE_ONLY_PENDING_ENRICHMENT';
  lookupLinks: {
    officialPortal: string;
    officialContactSearch: string;
  };
}

export interface LeadContactEnrichmentInput {
  website?: string | null;
  publicEmail?: string | null;
  publicPhone?: string | null;
  contactSourceUrl?: string | null;
}

export interface BulkImportLeadInput {
  organization?: string;
  country?: string;
  continent?: string;
  sector?: string;
  jurisdictionCode?: string;
  portalUrl?: string;
  estimatedValueZar?: number;
  assignedBotId?: string;
  sectorEntityCode?: string;
  publicEmail?: string | null;
  publicPhone?: string | null;
  contactSourceUrl?: string | null;
}

export const MAX_BULK_IMPORT_ROWS = 10_000;

// Curated public HTTPS corporate / government tender portal seeds across 6 continents x 5 sectors
const CURATED_SEEDS: Array<[string, string, CrmContinent, CrmSector, string, string, number]> = [
  // AFRICA
  ['ETG / Phoenix MDU Body Corporate Portal', 'South Africa', 'AFRICA', 'RESIDENTIAL', 'ZA', 'https://www.gov.za/', 18500],
  ['Vumatel Open-Access ISP Onboarding', 'South Africa', 'AFRICA', 'COMMERCIAL', 'ZA', 'https://www.vumatel.co.za/', 45000],
  ['Transnet National Ports Vendor Portal', 'South Africa', 'AFRICA', 'INDUSTRIAL', 'ZA', 'https://www.transnet.net/', 95000],
  ['BPESA GBS Enterprise Network', 'South Africa', 'AFRICA', 'PRIVATE_ENTERPRISE', 'ZA', 'https://www.bpesa.org.za/', 79999],
  ['SA National Treasury eTenders Portal', 'South Africa', 'AFRICA', 'GOVERNMENT_TENDER', 'ZA', 'https://www.etenders.gov.za/', 120000],
  ['NCC Nigeria Telecom Registry', 'Nigeria', 'AFRICA', 'GOVERNMENT_TENDER', 'NG', 'https://www.ncc.gov.ng/', 85000],
  // EUROPE
  ['Ofcom Telecom Operator Directory', 'United Kingdom', 'EUROPE', 'GOVERNMENT_TENDER', 'GB', 'https://www.ofcom.org.uk/', 90000],
  ['Openreach Wholesale Partner Portal', 'United Kingdom', 'EUROPE', 'COMMERCIAL', 'GB', 'https://www.openreach.com/', 65000],
  ['TED (EU Tenders Electronic Daily)', 'European Union', 'EUROPE', 'GOVERNMENT_TENDER', 'EU', 'https://ted.europa.eu/', 140000],
  ['Schneider Electric EcoXpert Hub', 'France', 'EUROPE', 'INDUSTRIAL', 'EU', 'https://www.se.com/ww/en/work/support/ecoxpert/', 70000],
  ['DE-CIX Peering Partner Portal', 'Germany', 'EUROPE', 'PRIVATE_ENTERPRISE', 'EU', 'https://www.de-cix.net/', 82000],
  ['Booking Affiliate Residential/Travel', 'Netherlands', 'EUROPE', 'RESIDENTIAL', 'EU', 'https://www.booking.com/affiliate-program/v2/index.html', 29999],
  // NORTH_AMERICA
  ['SAM.gov US Federal Tender Portal', 'United States', 'NORTH_AMERICA', 'GOVERNMENT_TENDER', 'US', 'https://sam.gov/', 150000],
  ['FCC Broadband Consumer & Partner Hub', 'United States', 'NORTH_AMERICA', 'RESIDENTIAL', 'US', 'https://www.fcc.gov/', 35000],
  ['Cambium Networks Partner Program', 'United States', 'NORTH_AMERICA', 'COMMERCIAL', 'US', 'https://www.cambiumnetworks.com/partners/', 54000],
  ['NVIDIA Enterprise Partner Network', 'United States', 'NORTH_AMERICA', 'PRIVATE_ENTERPRISE', 'US', 'https://www.nvidia.com/en-us/about-nvidia/partners/', 88000],
  ['Shopify Plus Logistics & Industrial', 'Canada', 'NORTH_AMERICA', 'INDUSTRIAL', 'US', 'https://www.shopify.com/partners', 48000],
  // SOUTH_AMERICA
  ['ANATEL Brazil Regulatory Portal', 'Brazil', 'SOUTH_AMERICA', 'GOVERNMENT_TENDER', 'BR', 'https://www.gov.br/anatel/', 92000],
  ['IX.br Peering Participant Portal', 'Brazil', 'SOUTH_AMERICA', 'PRIVATE_ENTERPRISE', 'BR', 'https://ix.br/', 61000],
  ['Mercado Pago Partner Hub', 'Brazil', 'SOUTH_AMERICA', 'COMMERCIAL', 'BR', 'https://www.mercadopago.com.br/', 42000],
  ['PIT Chile Regional Carrier Hub', 'Chile', 'SOUTH_AMERICA', 'INDUSTRIAL', 'GLOBAL', 'https://pit.cl/', 50000],
  ['SUBTEL Residential Inclusion Desk', 'Chile', 'SOUTH_AMERICA', 'RESIDENTIAL', 'GLOBAL', 'https://www.subtel.gob.cl/', 24000],
  // ASIA
  ['GeM Government e-Marketplace (India)', 'India', 'ASIA', 'GOVERNMENT_TENDER', 'IN', 'https://gem.gov.in/', 110000],
  ['TDRA UAE Telecom & Digital Portal', 'United Arab Emirates', 'ASIA', 'GOVERNMENT_TENDER', 'AE', 'https://tdra.gov.ae/', 98000],
  ['Equinix Asia-Pacific Carrier Hub', 'Singapore', 'ASIA', 'PRIVATE_ENTERPRISE', 'GLOBAL', 'https://www.equinix.com/', 86000],
  ['IMDA Smart Estate Residential Guide', 'Singapore', 'ASIA', 'RESIDENTIAL', 'GLOBAL', 'https://www.imda.gov.sg/', 33000],
  ['NTT Global Enterprise Partner Desk', 'Japan', 'ASIA', 'INDUSTRIAL', 'GLOBAL', 'https://services.global.ntt/', 78000],
  // OCEANIA
  ['AusTender Federal Procurement', 'Australia', 'OCEANIA', 'GOVERNMENT_TENDER', 'AU', 'https://www.tenders.gov.au/', 105000],
  ['ACMA Spectrum & Compliance Portal', 'Australia', 'OCEANIA', 'INDUSTRIAL', 'AU', 'https://www.acma.gov.au/', 64000],
  ['Cover Genius Commercial Partner Desk', 'Australia', 'OCEANIA', 'COMMERCIAL', 'AU', 'https://covergenius.com/', 45000],
];

// Mutable approval/opt-out/enrichment state overlays (in-memory, session-scoped)
const leadStateOverlay = new Map<
  string,
  {
    humanApproved?: boolean;
    optedOut?: boolean;
    website?: string;
    publicEmail?: string | null;
    publicPhone?: string | null;
    contactSourceUrl?: string | null;
  }
>();
// User-imported real B2B / public-portal leads (zero scraped personal PII, strictly PENDING_CONSENT)
const importedBulkLeads: Array<
  Omit<
    GlobalCrmLead,
    | 'contactHashSha256'
    | 'consentGiven'
    | 'consentStatus'
    | 'humanApproved'
    | 'dispatchStatus'
    | 'metricType'
    | 'website'
    | 'publicEmail'
    | 'publicPhone'
    | 'contactSourceUrl'
    | 'contactVerificationStatus'
    | 'lookupLinks'
  >
> = [];

function normalizeUrlKey(url: string): string {
  return url.trim().toLowerCase().replace(/^https?:\/\/(www\.)?/, '').replace(/\/+$/, '');
}

function mapRegionToContinent(region: string, country: string): CrmContinent {
  const r = region.trim().toLowerCase();
  const c = country.trim().toLowerCase();
  if (r.includes('africa') || c.includes('south africa') || c.includes('nigeria')) return 'AFRICA';
  if (r.includes('europe') || c.includes('united kingdom') || c.includes('france') || c.includes('germany') || c.includes('netherlands') || c.includes('spain') || c.includes('luxembourg') || c.includes('czech')) return 'EUROPE';
  if (r.includes('north america') || c.includes('united states') || c.includes('canada')) return 'NORTH_AMERICA';
  if (r.includes('south america') || c.includes('brazil') || c.includes('chile')) return 'SOUTH_AMERICA';
  if (r.includes('asia-pacific') || c.includes('australia')) return 'OCEANIA';
  if (r.includes('middle east') || r.includes('asia') || c.includes('india') || c.includes('uae') || c.includes('singapore')) return 'ASIA';
  return 'AFRICA';
}

function mapEntityToCrmSector(seed: SectorPortalSeed): CrmSector {
  switch (seed.sectorCode) {
    case 'SWITCH_CORE':
      return 'COMMERCIAL';
    case 'SWITCH_CARE_BPO':
    case 'SWITCH_GPT_MATRIX':
    case 'SWITCH_WEALTH':
      return 'PRIVATE_ENTERPRISE';
    case 'SWITCH_LIST':
    case 'SWITCH_VOYAGE_INSURE':
      return 'COMMERCIAL';
    case 'SWITCH_RESEARCH':
      return 'GOVERNMENT_TENDER';
    case 'AETHER_NET':
    case 'ILLUMINATED_CONNECT':
      return 'INDUSTRIAL';
    default:
      return 'COMMERCIAL';
  }
}

function inferJurisdictionCode(country: string, continent: CrmContinent): string {
  const c = country.toLowerCase();
  if (c.includes('south africa')) return 'ZA';
  if (c.includes('nigeria')) return 'NG';
  if (c.includes('united kingdom')) return 'GB';
  if (c.includes('united states') || c.includes('canada')) return 'US';
  if (c.includes('australia')) return 'AU';
  if (c.includes('brazil')) return 'BR';
  if (c.includes('india')) return 'IN';
  if (c.includes('uae') || c.includes('emirates')) return 'AE';
  if (continent === 'EUROPE') return 'EU';
  return 'GLOBAL';
}

export function buildGlobalCrmLeads(): GlobalCrmLead[] {
  const seenUrls = new Set<string>();
  const seenOrgs = new Set<string>();
  const results: GlobalCrmLead[] = [];

  const pushLead = (
    entry: Omit<
      GlobalCrmLead,
      | 'contactHashSha256'
      | 'consentGiven'
      | 'consentStatus'
      | 'humanApproved'
      | 'dispatchStatus'
      | 'metricType'
      | 'website'
      | 'publicEmail'
      | 'publicPhone'
      | 'contactSourceUrl'
      | 'contactVerificationStatus'
      | 'lookupLinks'
    >
  ) => {
    const urlKey = normalizeUrlKey(entry.portalUrl);
    const orgKey = entry.organization.trim().toLowerCase();
    if (seenUrls.has(urlKey) || seenOrgs.has(orgKey)) return;
    seenUrls.add(urlKey);
    seenOrgs.add(orgKey);

    const overlay = leadStateOverlay.get(entry.id);
    const optedOut = Boolean(overlay?.optedOut);
    const humanApproved = !optedOut && Boolean(overlay?.humanApproved);
    const website = overlay?.website || entry.portalUrl;
    const publicEmail = overlay?.publicEmail ?? null;
    const publicPhone = overlay?.publicPhone ?? null;
    const contactSourceUrl = overlay?.contactSourceUrl ?? null;
    const hasVerifiedContact = Boolean(publicEmail || publicPhone);
    const domain = (() => {
      try { return new URL(website).hostname.replace(/^www\./, ''); } catch { return ''; }
    })();
    const searchQuery = encodeURIComponent(`"${entry.organization}" ${domain ? `site:${domain}` : ''} contact`);

    results.push({
      ...entry,
      portalUrl: website,
      website,
      publicEmail,
      publicPhone,
      contactSourceUrl,
      contactVerificationStatus: hasVerifiedContact
        ? 'VERIFIED_CORPORATE_CHANNEL'
        : 'WEBSITE_ONLY_PENDING_ENRICHMENT',
      lookupLinks: {
        officialPortal: website,
        officialContactSearch: `https://www.google.com/search?q=${searchQuery}`,
      },
      contactHashSha256: sha256Hex(
        `${entry.id}|${website}|${entry.organization}|${publicEmail || ''}|${publicPhone || ''}`
      ),
      metricType: 'ESTIMATE',
      consentGiven: false,
      consentStatus: optedOut ? 'OPTED_OUT' : 'PENDING_CONSENT',
      humanApproved,
      dispatchStatus: optedOut
        ? 'SUPPRESSED_OPT_OUT'
        : humanApproved
          ? 'APPROVED_READY_FOR_MANUAL_DISPATCH'
          : 'AWAITING_HUMAN_APPROVAL',
    });
  };

  CURATED_SEEDS.forEach((s, idx) => {
    const [organization, country, continent, sector, jurisdictionCode, portalUrl, estimatedValueZar] = s;
    const id = `crm7-${String(idx + 1).padStart(3, '0')}`;
    const policy = getJurisdictionPolicy(jurisdictionCode);
    const bot =
      FIFTY_AUTONOMOUS_BOTS.find((b) => b.continent === continent && b.sector === sector) ||
      FIFTY_AUTONOMOUS_BOTS.find((b) => b.continent === continent) ||
      FIFTY_AUTONOMOUS_BOTS[0];
    pushLead({
      id,
      organization,
      country,
      continent,
      sector,
      jurisdictionCode: policy.code,
      lawFramework: policy.law,
      aiDisclosure: policy.aiDisclosure,
      portalUrl,
      sourceType: sector === 'GOVERNMENT_TENDER' ? 'GOVERNMENT_TENDER_PORTAL' : 'PUBLIC_CORPORATE_PORTAL',
      assignedBotId: bot.botId,
      estimatedValueZar,
      leadOrigin: 'GLOBAL_5SECTOR_PORTAL',
    });
  });

  ALL_SECTOR_PORTALS.forEach((seed) => {
    const continent = mapRegionToContinent(seed.region, seed.country);
    const sector = mapEntityToCrmSector(seed);
    const jurCode = inferJurisdictionCode(seed.country, continent);
    const policy = getJurisdictionPolicy(jurCode);
    const bot =
      FIFTY_AUTONOMOUS_BOTS.find((b) => b.continent === continent && b.sector === sector) ||
      FIFTY_AUTONOMOUS_BOTS.find((b) => b.continent === continent) ||
      FIFTY_AUTONOMOUS_BOTS[0];
    pushLead({
      id: `crm9-${seed.key}`,
      organization: seed.organization,
      country: seed.country,
      continent,
      sector,
      jurisdictionCode: policy.code,
      lawFramework: policy.law,
      aiDisclosure: policy.aiDisclosure,
      portalUrl: seed.officialWebsite,
      sourceType: sector === 'GOVERNMENT_TENDER' ? 'GOVERNMENT_TENDER_PORTAL' : 'PUBLIC_CORPORATE_PORTAL',
      assignedBotId: bot.botId,
      estimatedValueZar: seed.estimatedBudgetZar,
      leadOrigin: 'GROUP_9SECTOR_SWARM',
      sectorEntityCode: seed.sectorCode,
    });
  });

  importedBulkLeads.forEach((entry) => pushLead(entry));

  return results;
}

const VALID_CONTINENTS_SET = new Set<string>(CRM_CONTINENTS);
const VALID_SECTORS_SET = new Set<string>(CRM_SECTORS);

function isValidPublicHttpsUrl(raw: string): boolean {
  try {
    const parsed = new URL(raw.trim());
    if (parsed.protocol !== 'https:' || !parsed.hostname) return false;
    if (raw.includes('@')) return false;
    return true;
  } catch {
    return false;
  }
}

export function importBulkCrmLeads(rows: BulkImportLeadInput[]) {
  if (!Array.isArray(rows) || rows.length === 0) {
    return { ok: false as const, statusCode: 400, error: 'Provide a non-empty leads array.' };
  }
  if (rows.length > MAX_BULK_IMPORT_ROWS) {
    return {
      ok: false as const,
      statusCode: 413,
      error: `Batch exceeds maximum allowed size of ${MAX_BULK_IMPORT_ROWS} rows per import.`,
    };
  }
  if (importedBulkLeads.length + rows.length > MAX_BULK_IMPORT_ROWS) {
    return {
      ok: false as const,
      statusCode: 413,
      error: `Import would exceed the ${MAX_BULK_IMPORT_ROWS}-row CRM capacity (currently ${importedBulkLeads.length} imported).`,
    };
  }

  const existing = buildGlobalCrmLeads();
  const seenUrls = new Set(existing.map((l) => normalizeUrlKey(l.portalUrl)));
  const seenOrgs = new Set(existing.map((l) => l.organization.trim().toLowerCase()));

  let imported = 0;
  let skippedDuplicates = 0;
  let rejectedInvalid = 0;

  for (const raw of rows) {
    const org = String(raw?.organization || '').trim().slice(0, 140);
    const portalUrl = String(raw?.portalUrl || '').trim();
    if (!org || !isValidPublicHttpsUrl(portalUrl)) {
      rejectedInvalid++;
      continue;
    }
    const urlKey = normalizeUrlKey(portalUrl);
    const orgKey = org.toLowerCase();
    if (seenUrls.has(urlKey) || seenOrgs.has(orgKey)) {
      skippedDuplicates++;
      continue;
    }
    seenUrls.add(urlKey);
    seenOrgs.add(orgKey);

    const country = String(raw?.country || 'Global').trim().slice(0, 80) || 'Global';
    const rawCont = String(raw?.continent || '').trim().toUpperCase();
    const continent: CrmContinent = VALID_CONTINENTS_SET.has(rawCont)
      ? (rawCont as CrmContinent)
      : mapRegionToContinent(rawCont, country);

    const rawSec = String(raw?.sector || '').trim().toUpperCase();
    const sector: CrmSector = VALID_SECTORS_SET.has(rawSec)
      ? (rawSec as CrmSector)
      : 'COMMERCIAL';

    const jurCode = String(raw?.jurisdictionCode || inferJurisdictionCode(country, continent)).trim().toUpperCase();
    const policy = getJurisdictionPolicy(jurCode);
    const bot =
      FIFTY_AUTONOMOUS_BOTS.find((b) => b.botId === String(raw?.assignedBotId || '').trim().toUpperCase()) ||
      FIFTY_AUTONOMOUS_BOTS.find((b) => b.continent === continent && b.sector === sector) ||
      FIFTY_AUTONOMOUS_BOTS.find((b) => b.continent === continent) ||
      FIFTY_AUTONOMOUS_BOTS[0];

    const estVal = Number(raw?.estimatedValueZar);
    const safeVal = Number.isFinite(estVal) && estVal >= 0 ? Math.round(estVal * 100) / 100 : 0;
    const id = `imp-${String(importedBulkLeads.length + 1).padStart(5, '0')}`;

    const safeEmail = sanitizePublicEmail(raw?.publicEmail);
    const safePhone = sanitizePublicPhone(raw?.publicPhone);
    const safeSource =
      raw?.contactSourceUrl && isValidPublicHttpsUrl(String(raw.contactSourceUrl))
        ? String(raw.contactSourceUrl).trim()
        : null;
    if (safeEmail || safePhone || safeSource) {
      leadStateOverlay.set(id, {
        publicEmail: safeEmail,
        publicPhone: safePhone,
        contactSourceUrl: safeSource,
      });
    }

    importedBulkLeads.push({
      id,
      organization: org,
      country,
      continent,
      sector,
      jurisdictionCode: policy.code,
      lawFramework: policy.law,
      aiDisclosure: policy.aiDisclosure,
      portalUrl,
      sourceType: sector === 'GOVERNMENT_TENDER' ? 'GOVERNMENT_TENDER_PORTAL' : 'PUBLIC_CORPORATE_PORTAL',
      assignedBotId: bot.botId,
      estimatedValueZar: safeVal,
      leadOrigin: 'BULK_IMPORTED',
      sectorEntityCode: raw?.sectorEntityCode ? String(raw.sectorEntityCode).trim().toUpperCase().slice(0, 40) : undefined,
    });
    imported++;
  }

  return {
    ok: true as const,
    statusCode: 201,
    copyright: S7_COPYRIGHT,
    imported,
    skippedDuplicates,
    rejectedInvalid,
    totalImportedLeads: importedBulkLeads.length,
    totalCrmLeads: buildGlobalCrmLeads().length,
    consentDefault: 'PENDING_CONSENT' as const,
    scrapedPersonalData: false as const,
    settledRevenueBaseline: 'ACTUAL R0.00',
  };
}

export function setLeadHumanApproval(id: string, approved: boolean) {
  const lead = buildGlobalCrmLeads().find((l) => l.id === id);
  if (!lead) return { ok: false as const, statusCode: 404, error: `Lead '${id}' not found.` };
  if (lead.consentStatus === 'OPTED_OUT') {
    return { ok: false as const, statusCode: 409, error: `Lead '${id}' is opted out and permanently suppressed from dispatch.` };
  }
  const prev = leadStateOverlay.get(id) || {};
  leadStateOverlay.set(id, { ...prev, humanApproved: approved });
  return {
    ok: true as const,
    statusCode: 200,
    lead: buildGlobalCrmLeads().find((l) => l.id === id)!,
  };
}

const PUBLIC_EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/;
const PUBLIC_PHONE_REGEX = /^\+?[0-9][0-9\s\-().]{6,22}$/;

function sanitizePublicEmail(value?: string | null): string | null {
  if (typeof value !== 'string') return null;
  const trimmed = value.trim().toLowerCase();
  if (!trimmed || !PUBLIC_EMAIL_REGEX.test(trimmed)) return null;
  return trimmed.slice(0, 120);
}

function sanitizePublicPhone(value?: string | null): string | null {
  if (typeof value !== 'string') return null;
  const trimmed = value.trim();
  if (!trimmed || !PUBLIC_PHONE_REGEX.test(trimmed)) return null;
  return trimmed.slice(0, 32);
}

export function enrichLeadContact(id: string, input: LeadContactEnrichmentInput) {
  const existing = buildGlobalCrmLeads().find((l) => l.id === id);
  if (!existing) {
    return { ok: false as const, statusCode: 404, error: `Lead '${id}' not found.` };
  }
  const prev = leadStateOverlay.get(id) || {};
  let nextWebsite = prev.website ?? existing.website;
  if (input.website !== undefined && input.website !== null && String(input.website).trim() !== '') {
    const candidate = String(input.website).trim();
    if (!isValidPublicHttpsUrl(candidate)) {
      return { ok: false as const, statusCode: 400, error: 'website must be a valid public https:// URL.' };
    }
    nextWebsite = candidate;
  }

  let nextEmail = prev.publicEmail ?? null;
  if (input.publicEmail !== undefined) {
    if (input.publicEmail === null || String(input.publicEmail).trim() === '') {
      nextEmail = null;
    } else {
      const cleaned = sanitizePublicEmail(input.publicEmail);
      if (!cleaned) {
        return { ok: false as const, statusCode: 400, error: 'publicEmail must be a valid corporate email address.' };
      }
      nextEmail = cleaned;
    }
  }

  let nextPhone = prev.publicPhone ?? null;
  if (input.publicPhone !== undefined) {
    if (input.publicPhone === null || String(input.publicPhone).trim() === '') {
      nextPhone = null;
    } else {
      const cleaned = sanitizePublicPhone(input.publicPhone);
      if (!cleaned) {
        return { ok: false as const, statusCode: 400, error: 'publicPhone must be a valid corporate telephone number (7-23 digits/symbols).' };
      }
      nextPhone = cleaned;
    }
  }

  let nextSource = prev.contactSourceUrl ?? null;
  if (input.contactSourceUrl !== undefined) {
    if (input.contactSourceUrl === null || String(input.contactSourceUrl).trim() === '') {
      nextSource = null;
    } else {
      const candidate = String(input.contactSourceUrl).trim();
      if (!isValidPublicHttpsUrl(candidate)) {
        return { ok: false as const, statusCode: 400, error: 'contactSourceUrl must be a valid public https:// URL.' };
      }
      nextSource = candidate;
    }
  }

  leadStateOverlay.set(id, {
    ...prev,
    website: nextWebsite,
    publicEmail: nextEmail,
    publicPhone: nextPhone,
    contactSourceUrl: nextSource,
  });

  return {
    ok: true as const,
    statusCode: 200,
    copyright: S7_COPYRIGHT,
    lead: buildGlobalCrmLeads().find((l) => l.id === id)!,
    note: 'Contact enriched for operator review; consentStatus remains PENDING_CONSENT until verified opt-in.',
  };
}

export function getEnrichmentStatusSummary() {
  const leads = buildGlobalCrmLeads();
  const withWebsite = leads.filter((l) => Boolean(l.website)).length;
  const withPublicEmail = leads.filter((l) => Boolean(l.publicEmail)).length;
  const withPublicPhone = leads.filter((l) => Boolean(l.publicPhone)).length;
  const verifiedBoth = leads.filter((l) => Boolean(l.publicEmail && l.publicPhone)).length;
  return {
    copyright: S7_COPYRIGHT,
    tagline: S7_TAGLINE,
    totalLiveCrmLeads: leads.length,
    withWebsite,
    withPublicEmail,
    withPublicPhone,
    verifiedBoth,
    pendingContactEnrichment: leads.length - verifiedBoth,
    blueprintTargetCapacity: {
      commercialTargetSlots: 3000,
      funderAndPartnerTargetSlots: 6000,
      totalBlueprintTargetSlots: 9000,
      status: 'TARGET_CAPACITY_BLUEPRINT_NOT_LIVE_LEADS',
      honestyNotice:
        '3,000 and 6,000 represent target pipeline slot capacities. No fake companies, personal emails, or phone numbers are generated. Upload verified CSV/JSON files or enrich leads from official public corporate portals.',
    },
    enrichmentMethods: [
      'POST /api/v1/global-crm/leads/:id/enrich — single lead public corporate website, email & phone enrichment',
      'POST /api/v1/global-crm/leads/import — bulk CSV/JSON upload up to 10,000 leads with optional publicEmail/publicPhone/contactSourceUrl',
      'GET /api/v1/global-crm/leads/template.csv — downloadable enrichment template pre-populated with curated real portals',
      'Official Portal & Contact Lookup Links embedded on every CRM lead record',
    ],
  };
}

export function buildCrmTemplateCsv(): string {
  const esc = (v: string | number | null | undefined) => `"${String(v ?? '').replace(/"/g, '""')}"`;
  const headers = [
    'organization',
    'portalUrl',
    'country',
    'continent',
    'sector',
    'jurisdictionCode',
    'estimatedValueZar',
    'publicEmail',
    'publicPhone',
    'contactSourceUrl',
  ];
  const rows = buildGlobalCrmLeads().map((l) =>
    [
      l.organization,
      l.website,
      l.country,
      l.continent,
      l.sector,
      l.jurisdictionCode,
      l.estimatedValueZar,
      l.publicEmail || '',
      l.publicPhone || '',
      l.contactSourceUrl || '',
    ]
      .map(esc)
      .join(',')
  );
  return [headers.join(','), ...rows].join('\n');
}

export function suppressLeadByOptOut(id: string, message: string) {
  const matchedWord = detectOptOutWord(message);
  if (!matchedWord) {
    return { ok: true as const, statusCode: 200, optedOut: false, matchedWord: null };
  }
  const lead = buildGlobalCrmLeads().find((l) => l.id === id);
  if (lead) {
    leadStateOverlay.set(id, { humanApproved: false, optedOut: true });
  }
  return {
    ok: true as const,
    statusCode: 200,
    optedOut: true,
    matchedWord,
    leadId: lead ? id : null,
    message: `Opt-out keyword '${matchedWord}' honored immediately. Future outbound dispatch suppressed.`,
  };
}

export function evaluateOutboundDispatchGate(leadId: string) {
  const lead = buildGlobalCrmLeads().find((l) => l.id === leadId);
  if (!lead) return { ok: false as const, statusCode: 404, allowed: false, reason: 'LEAD_NOT_FOUND' };
  if (lead.consentStatus === 'OPTED_OUT') {
    return { ok: false as const, statusCode: 403, allowed: false, reason: 'SUPPRESSED_OPT_OUT', lead };
  }
  if (!lead.humanApproved) {
    return { ok: false as const, statusCode: 403, allowed: false, reason: 'HUMAN_APPROVAL_REQUIRED', lead };
  }
  if (!lead.consentGiven) {
    return { ok: false as const, statusCode: 403, allowed: false, reason: 'PENDING_CONSENT_GATE', lead };
  }
  return { ok: true as const, statusCode: 200, allowed: true, reason: 'PERMITTED', lead };
}

export function resetGlobalCrmOverlayForTests() {
  leadStateOverlay.clear();
  importedBulkLeads.length = 0;
}

export function getGlobalCrmSummary() {
  const leads = buildGlobalCrmLeads();
  const continentCounts = FIFTY_AUTONOMOUS_BOTS.reduce<Record<string, number>>((acc, b) => {
    acc[b.continent] = (acc[b.continent] || 0) + 1;
    return acc;
  }, {});
  const sectorCounts = FIFTY_AUTONOMOUS_BOTS.reduce<Record<string, number>>((acc, b) => {
    acc[b.sector] = (acc[b.sector] || 0) + 1;
    return acc;
  }, {});
  return {
    copyright: S7_COPYRIGHT,
    tagline: S7_TAGLINE,
    hq: S7_HQ,
    support: S7_SUPPORT,
    ussd: S7_USSD,
    storefront: 'Storefront 07 — Global 5-Sector CRM & 50-Bot Command Suite',
    pages: ['crm-global-leads.html', 'bots-command.html'],
    fiveOfficialOs: FIVE_OFFICIAL_OS,
    totalBots: FIFTY_AUTONOMOUS_BOTS.length,
    totalContinents: CRM_CONTINENTS.length,
    totalSectors: CRM_SECTORS.length,
    totalCuratedPortals: leads.length,
    leadsByOrigin: {
      GLOBAL_5SECTOR_PORTAL: leads.filter((l) => l.leadOrigin === 'GLOBAL_5SECTOR_PORTAL').length,
      GROUP_9SECTOR_SWARM: leads.filter((l) => l.leadOrigin === 'GROUP_9SECTOR_SWARM').length,
      BULK_IMPORTED: leads.filter((l) => l.leadOrigin === 'BULK_IMPORTED').length,
    },
    maxBulkImportRows: MAX_BULK_IMPORT_ROWS,
    fbotBlueprintTargetCapacity: 7500,
    fbotBlueprintTargetNote: 'TARGET_CAPACITY_BLUEPRINT — NOT live scraped leads',
    totalJurisdictions: Object.keys(TEN_JURISDICTION_POLICIES).length,
    optOutWords: [...CANONICAL_OPT_OUT_WORDS],
    botsByContinent: continentCounts,
    botsBySector: sectorCounts,
    estimatedPipelineZar: leads.reduce((a, l) => a + l.estimatedValueZar, 0),
    metricType: 'ESTIMATE' as const,
    settledRevenueBaseline: 'ACTUAL R0.00',
    fundingStatus: 'TARGET_NOT_SECURED',
    fundingTargetZar: 2_500_000,
    fundingBreakdownZar: {
      sedfaBlendedFinance: 2_000_000,
      privateInvestment: 300_000,
      equipmentTechSponsorship: 200_000,
    },
    compliance: {
      scrapedPersonalData: false,
      consentDefault: 'PENDING_CONSENT',
      sha256ContactHashes: true,
      humanApprovalRequired: true,
    },
  };
}
