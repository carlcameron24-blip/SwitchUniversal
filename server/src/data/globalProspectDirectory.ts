/**
 * AETHER-NeT SUPER — Verified Global Public Corporate Partner Portals
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 *
 * COMPLIANCE & GOVERNANCE NOTICE:
 * - Contains ONLY publicly published official corporate websites & partner portals.
 * - Zero scraped personal emails, zero fabricated phone numbers, zero fake buyer intent.
 * - Every record starts RESEARCHED_UNCONTACTED with OUTREACH_NOT_SENT until a human submits
 *   an official portal application or obtains affirmative B2B consent (POPIA / GDPR).
 */

export type GlobalProspectRegion =
  | 'Africa'
  | 'Europe'
  | 'North America'
  | 'Latin America'
  | 'Middle East'
  | 'Asia-Pacific'
  | 'Global';

export type GlobalProspectCategory =
  | 'WHOLESALE_FIBRE_ISP'
  | 'GLOBAL_ESIM_MVNO'
  | 'STS_UTILITY_AGGREGATOR'
  | 'TIER1_CARRIER';

export type GlobalProspectStage =
  | 'RESEARCHED_UNCONTACTED'
  | 'PORTAL_APPLICATION_SUBMITTED'
  | 'ENGAGED_OPTED_IN'
  | 'PARTNER_VERIFIED';

export interface GlobalCorporateProspect {
  id: string;
  organization: string;
  country: string;
  region: GlobalProspectRegion;
  category: GlobalProspectCategory;
  officialWebsite: string;
  partnerPortalNote: string;
  revenueStreamFit: string;
  sourceType: 'PUBLIC_CORPORATE_PORTAL';
  contactChannel: 'OFFICIAL_PORTAL_APPLICATION';
  consentStatus: 'PENDING_PORTAL_OR_OPT_IN';
  outreachStatus: 'OUTREACH_NOT_SENT' | 'APPLICATION_LOGGED' | 'OPTED_IN';
  stage: GlobalProspectStage;
  verifiedDate: string;
}

export function createInitialGlobalProspects(): GlobalCorporateProspect[] {
  const verifiedDate = '2026-12-20';
  return [
    {
      id: 'gp-liquid-za',
      organization: 'Liquid Intelligent Technologies',
      country: 'South Africa / Pan-Africa',
      region: 'Africa',
      category: 'WHOLESALE_FIBRE_ISP',
      officialWebsite: 'https://za.liquid.tech/',
      partnerPortalNote: 'Wholesale fibre backbone, cloud connectivity & marketplace portal (portal.liquid.tech)',
      revenueStreamFit: 'QUAD_PLAY_SUBS, EDGE_CDN_COMPUTE',
      sourceType: 'PUBLIC_CORPORATE_PORTAL',
      contactChannel: 'OFFICIAL_PORTAL_APPLICATION',
      consentStatus: 'PENDING_PORTAL_OR_OPT_IN',
      outreachStatus: 'OUTREACH_NOT_SENT',
      stage: 'RESEARCHED_UNCONTACTED',
      verifiedDate,
    },
    {
      id: 'gp-wiocc-af',
      organization: 'WIOCC (Carriers\' Carrier)',
      country: 'South Africa / Nigeria / Kenya',
      region: 'Africa',
      category: 'WHOLESALE_FIBRE_ISP',
      officialWebsite: 'https://www.wiocc.net/',
      partnerPortalNote: 'Open-access wholesale subsea & metro fibre (Equiano, 2Africa, EASSy, WACS)',
      revenueStreamFit: 'MESH_BANDWIDTH_ARB, VNO_WHITE_LABEL_LIC',
      sourceType: 'PUBLIC_CORPORATE_PORTAL',
      contactChannel: 'OFFICIAL_PORTAL_APPLICATION',
      consentStatus: 'PENDING_PORTAL_OR_OPT_IN',
      outreachStatus: 'OUTREACH_NOT_SENT',
      stage: 'RESEARCHED_UNCONTACTED',
      verifiedDate,
    },
    {
      id: 'gp-openserve-za',
      organization: 'Openserve Wholesale',
      country: 'South Africa',
      region: 'Africa',
      category: 'WHOLESALE_FIBRE_ISP',
      officialWebsite: 'https://www.openserve.co.za/',
      partnerPortalNote: 'Layer 2 wholesale fibre access & ISP partner login portal',
      revenueStreamFit: 'QUAD_PLAY_SUBS',
      sourceType: 'PUBLIC_CORPORATE_PORTAL',
      contactChannel: 'OFFICIAL_PORTAL_APPLICATION',
      consentStatus: 'PENDING_PORTAL_OR_OPT_IN',
      outreachStatus: 'OUTREACH_NOT_SENT',
      stage: 'RESEARCHED_UNCONTACTED',
      verifiedDate,
    },
    {
      id: 'gp-simcloud-za',
      organization: 'SIMcloud / Freepaid',
      country: 'South Africa',
      region: 'Africa',
      category: 'STS_UTILITY_AGGREGATOR',
      officialWebsite: 'https://simcloud.co.za/',
      partnerPortalNote: 'Prepaid electricity STS vending & meter validation API aggregator',
      revenueStreamFit: 'STS_UTILITY_REBATE',
      sourceType: 'PUBLIC_CORPORATE_PORTAL',
      contactChannel: 'OFFICIAL_PORTAL_APPLICATION',
      consentStatus: 'PENDING_PORTAL_OR_OPT_IN',
      outreachStatus: 'OUTREACH_NOT_SENT',
      stage: 'RESEARCHED_UNCONTACTED',
      verifiedDate,
    },
    {
      id: 'gp-stsa-za',
      organization: 'STS Association (STSA)',
      country: 'South Africa / Global Standard',
      region: 'Africa',
      category: 'STS_UTILITY_AGGREGATOR',
      officialWebsite: 'https://www.sts.org.za/',
      partnerPortalNote: 'Official IEC 62055 STS prepayment standard & Key Management Centre governance',
      revenueStreamFit: 'STS_UTILITY_REBATE',
      sourceType: 'PUBLIC_CORPORATE_PORTAL',
      contactChannel: 'OFFICIAL_PORTAL_APPLICATION',
      consentStatus: 'PENDING_PORTAL_OR_OPT_IN',
      outreachStatus: 'OUTREACH_NOT_SENT',
      stage: 'RESEARCHED_UNCONTACTED',
      verifiedDate,
    },
    {
      id: 'gp-neos-uk',
      organization: 'Neos Networks',
      country: 'United Kingdom',
      region: 'Europe',
      category: 'WHOLESALE_FIBRE_ISP',
      officialWebsite: 'https://neosnetworks.com/',
      partnerPortalNote: 'B2B-only wholesale connectivity, Ethernet, Dark Fibre & DIA for altnets/ISPs',
      revenueStreamFit: 'ANYCAST_IP_DDOS, EDGE_CDN_COMPUTE',
      sourceType: 'PUBLIC_CORPORATE_PORTAL',
      contactChannel: 'OFFICIAL_PORTAL_APPLICATION',
      consentStatus: 'PENDING_PORTAL_OR_OPT_IN',
      outreachStatus: 'OUTREACH_NOT_SENT',
      stage: 'RESEARCHED_UNCONTACTED',
      verifiedDate,
    },
    {
      id: 'gp-wbuk-uk',
      organization: 'Wholesale Broadband UK (WBUK)',
      country: 'United Kingdom',
      region: 'Europe',
      category: 'WHOLESALE_FIBRE_ISP',
      officialWebsite: 'https://wholesalebroadband.uk/',
      partnerPortalNote: 'FTTP, SoGEA, leased lines & L2TP partner portal for MSPs & ISPs',
      revenueStreamFit: 'QUAD_PLAY_SUBS, VNO_WHITE_LABEL_LIC',
      sourceType: 'PUBLIC_CORPORATE_PORTAL',
      contactChannel: 'OFFICIAL_PORTAL_APPLICATION',
      consentStatus: 'PENDING_PORTAL_OR_OPT_IN',
      outreachStatus: 'OUTREACH_NOT_SENT',
      stage: 'RESEARCHED_UNCONTACTED',
      verifiedDate,
    },
    {
      id: 'gp-fidelity-uk',
      organization: 'Fidelity Group',
      country: 'United Kingdom',
      region: 'Europe',
      category: 'WHOLESALE_FIBRE_ISP',
      officialWebsite: 'https://fidelity-group.co.uk/',
      partnerPortalNote: 'White-label, dealer & referral partner programs (broadband, VoIP, mobile, IoT)',
      revenueStreamFit: 'GLOBAL_VOICE_DID, IOT_MULTI_IMSI_POOL',
      sourceType: 'PUBLIC_CORPORATE_PORTAL',
      contactChannel: 'OFFICIAL_PORTAL_APPLICATION',
      consentStatus: 'PENDING_PORTAL_OR_OPT_IN',
      outreachStatus: 'OUTREACH_NOT_SENT',
      stage: 'RESEARCHED_UNCONTACTED',
      verifiedDate,
    },
    {
      id: 'gp-dt-de',
      organization: 'Deutsche Telekom (T Wholesale)',
      country: 'Germany',
      region: 'Europe',
      category: 'TIER1_CARRIER',
      officialWebsite: 'https://wholesale.telekom.com/',
      partnerPortalNote: 'Global & domestic wholesale voice, roaming & SD-WAN carrier solutions',
      revenueStreamFit: 'GLOBAL_VOICE_DID, ANYCAST_IP_DDOS',
      sourceType: 'PUBLIC_CORPORATE_PORTAL',
      contactChannel: 'OFFICIAL_PORTAL_APPLICATION',
      consentStatus: 'PENDING_PORTAL_OR_OPT_IN',
      outreachStatus: 'OUTREACH_NOT_SENT',
      stage: 'RESEARCHED_UNCONTACTED',
      verifiedDate,
    },
    {
      id: 'gp-eunetworks-eu',
      organization: 'euNetworks',
      country: 'Germany / UK / Europe',
      region: 'Europe',
      category: 'WHOLESALE_FIBRE_ISP',
      officialWebsite: 'https://eunetworks.com/',
      partnerPortalNote: 'High-capacity data centre interconnect, dark fibre & wholesale Ethernet',
      revenueStreamFit: 'EDGE_CDN_COMPUTE, ANYCAST_IP_DDOS',
      sourceType: 'PUBLIC_CORPORATE_PORTAL',
      contactChannel: 'OFFICIAL_PORTAL_APPLICATION',
      consentStatus: 'PENDING_PORTAL_OR_OPT_IN',
      outreachStatus: 'OUTREACH_NOT_SENT',
      stage: 'RESEARCHED_UNCONTACTED',
      verifiedDate,
    },
    {
      id: 'gp-lumen-us',
      organization: 'Lumen Technologies',
      country: 'United States',
      region: 'North America',
      category: 'TIER1_CARRIER',
      officialWebsite: 'https://www.lumen.com/',
      partnerPortalNote: 'Lumen Partner & Channel Portal (DIA, IP transit, global SD-WAN fabric)',
      revenueStreamFit: 'ANYCAST_IP_DDOS, VNO_WHITE_LABEL_LIC',
      sourceType: 'PUBLIC_CORPORATE_PORTAL',
      contactChannel: 'OFFICIAL_PORTAL_APPLICATION',
      consentStatus: 'PENDING_PORTAL_OR_OPT_IN',
      outreachStatus: 'OUTREACH_NOT_SENT',
      stage: 'RESEARCHED_UNCONTACTED',
      verifiedDate,
    },
    {
      id: 'gp-verizon-us',
      organization: 'Verizon Partner Solutions (VPS)',
      country: 'United States',
      region: 'North America',
      category: 'TIER1_CARRIER',
      officialWebsite: 'https://www.verizon.com/business/products/partner-solutions/',
      partnerPortalNote: 'Carrier wholesale solutions & Wholesale Resource Center exchange',
      revenueStreamFit: 'GLOBAL_VOICE_DID, IOT_MULTI_IMSI_POOL',
      sourceType: 'PUBLIC_CORPORATE_PORTAL',
      contactChannel: 'OFFICIAL_PORTAL_APPLICATION',
      consentStatus: 'PENDING_PORTAL_OR_OPT_IN',
      outreachStatus: 'OUTREACH_NOT_SENT',
      stage: 'RESEARCHED_UNCONTACTED',
      verifiedDate,
    },
    {
      id: 'gp-claro-br',
      organization: 'Claro Empresas / Embratel',
      country: 'Brazil',
      region: 'Latin America',
      category: 'TIER1_CARRIER',
      officialWebsite: 'https://www.claro.com.br/empresas',
      partnerPortalNote: 'Corporate & wholesale connectivity partner portal (Portal de Vendas)',
      revenueStreamFit: 'VNO_WHITE_LABEL_LIC, QUAD_PLAY_SUBS',
      sourceType: 'PUBLIC_CORPORATE_PORTAL',
      contactChannel: 'OFFICIAL_PORTAL_APPLICATION',
      consentStatus: 'PENDING_PORTAL_OR_OPT_IN',
      outreachStatus: 'OUTREACH_NOT_SENT',
      stage: 'RESEARCHED_UNCONTACTED',
      verifiedDate,
    },
    {
      id: 'gp-eand-ae',
      organization: 'e& Carrier & Wholesale (Etisalat)',
      country: 'United Arab Emirates',
      region: 'Middle East',
      category: 'TIER1_CARRIER',
      officialWebsite: 'https://www.eand.com/',
      partnerPortalNote: 'Middle East / Singapore international carrier hub (roaming, voice, transit)',
      revenueStreamFit: 'GLOBAL_VOICE_DID, TRAVEL_ESIM_AFFILIATE',
      sourceType: 'PUBLIC_CORPORATE_PORTAL',
      contactChannel: 'OFFICIAL_PORTAL_APPLICATION',
      consentStatus: 'PENDING_PORTAL_OR_OPT_IN',
      outreachStatus: 'OUTREACH_NOT_SENT',
      stage: 'RESEARCHED_UNCONTACTED',
      verifiedDate,
    },
    {
      id: 'gp-tata-in',
      organization: 'Tata Communications',
      country: 'India / Singapore / Global',
      region: 'Asia-Pacific',
      category: 'TIER1_CARRIER',
      officialWebsite: 'https://www.tatacommunications.com/',
      partnerPortalNote: 'Global wholesale voice, IP transit & subsea connectivity partnerships',
      revenueStreamFit: 'ANYCAST_IP_DDOS, EDGE_CDN_COMPUTE',
      sourceType: 'PUBLIC_CORPORATE_PORTAL',
      contactChannel: 'OFFICIAL_PORTAL_APPLICATION',
      consentStatus: 'PENDING_PORTAL_OR_OPT_IN',
      outreachStatus: 'OUTREACH_NOT_SENT',
      stage: 'RESEARCHED_UNCONTACTED',
      verifiedDate,
    },
    {
      id: 'gp-airtel-in',
      organization: 'Airtel Business',
      country: 'India',
      region: 'Asia-Pacific',
      category: 'TIER1_CARRIER',
      officialWebsite: 'https://www.airtel.in/business',
      partnerPortalNote: 'Enterprise connectivity & global submarine cable wholesale partnerships',
      revenueStreamFit: 'VNO_WHITE_LABEL_LIC, IOT_MULTI_IMSI_POOL',
      sourceType: 'PUBLIC_CORPORATE_PORTAL',
      contactChannel: 'OFFICIAL_PORTAL_APPLICATION',
      consentStatus: 'PENDING_PORTAL_OR_OPT_IN',
      outreachStatus: 'OUTREACH_NOT_SENT',
      stage: 'RESEARCHED_UNCONTACTED',
      verifiedDate,
    },
    {
      id: 'gp-nbn-au',
      organization: 'NBN Co',
      country: 'Australia',
      region: 'Asia-Pacific',
      category: 'WHOLESALE_FIBRE_ISP',
      officialWebsite: 'https://www.nbnco.com.au/rsps/become-an-nbn-provider',
      partnerPortalNote: 'Official Retail Service Provider (RSP) wholesale onboarding page',
      revenueStreamFit: 'QUAD_PLAY_SUBS, VNO_WHITE_LABEL_LIC',
      sourceType: 'PUBLIC_CORPORATE_PORTAL',
      contactChannel: 'OFFICIAL_PORTAL_APPLICATION',
      consentStatus: 'PENDING_PORTAL_OR_OPT_IN',
      outreachStatus: 'OUTREACH_NOT_SENT',
      stage: 'RESEARCHED_UNCONTACTED',
      verifiedDate,
    },
    {
      id: 'gp-1global',
      organization: '1GLOBAL',
      country: '190+ Countries (Global)',
      region: 'Global',
      category: 'GLOBAL_ESIM_MVNO',
      officialWebsite: 'https://www.1global.com/',
      partnerPortalNote: 'Unified global eSIM, SIM & MVNO core network partnership framework',
      revenueStreamFit: 'TRAVEL_ESIM_AFFILIATE, IOT_MULTI_IMSI_POOL',
      sourceType: 'PUBLIC_CORPORATE_PORTAL',
      contactChannel: 'OFFICIAL_PORTAL_APPLICATION',
      consentStatus: 'PENDING_PORTAL_OR_OPT_IN',
      outreachStatus: 'OUTREACH_NOT_SENT',
      stage: 'RESEARCHED_UNCONTACTED',
      verifiedDate,
    },
  ];
}

export function exportProspectsCsv(prospects: GlobalCorporateProspect[]): string {
  const header = [
    'id',
    'organization',
    'country',
    'region',
    'category',
    'official_website',
    'revenue_stream_fit',
    'source_type',
    'consent_status',
    'outreach_status',
    'stage',
    'verified_date',
  ].join(',');

  const rows = prospects.map((p) => {
    const esc = (v: string) => `"${v.replace(/"/g, '""')}"`;
    return [
      p.id,
      esc(p.organization),
      esc(p.country),
      p.region,
      p.category,
      p.officialWebsite,
      esc(p.revenueStreamFit),
      p.sourceType,
      p.consentStatus,
      p.outreachStatus,
      p.stage,
      p.verifiedDate,
    ].join(',');
  });

  return [header, ...rows].join('\n');
}
