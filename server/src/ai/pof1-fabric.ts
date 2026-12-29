/**
 * POF-1 PLANETARY OMNI-FABRIC v2.0 ENGINE
 * - GPS RF Link Alignment Planner (Haversine distance, azimuth, k=4/3 elevation, F1 Fresnel, FSPL)
 * - 195-Country Regulatory Geofencer (ICASA / FCC / Ofcom / ETSI / ACMA / ISED / GLOBAL)
 * - Client-Funded White-Label ODM Hardware Pre-Order Storefront (HTTP 402 ESCROW_HOLD)
 * - OpenWrt/Linux MPTCP + CAKE QoS, C/eBPF Packet Steerer, 250ms RF Telemetry, 0ms XOR FEC Blueprints
 *
 * Parity with Pof1FabricEngine.kt & public/pof1-fabric.html
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 * Tagline: CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.
 */

import crypto from 'node:crypto';

export const POF1_COPYRIGHT = '© 2026 Switch Universal Connect Integrated (Pty) Ltd';
export const POF1_TAGLINE = 'CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.';

export interface Pof1HardwareSku {
  sku: 'POF1-EDGE-MINI' | 'POF1-OMNI-PRO' | 'POF1-CARRIER-10G';
  name: string;
  priceZar: number;
  fulfillmentModel: 'CLIENT_FUNDED_WHITE_LABEL_ODM_PREORDER';
  stockStatus: 'PRE_ORDER_NOT_IN_STOCK';
  metricType: 'BLUEPRINT';
  targetUseCase: string;
  specHighlights: string[];
}

export const POF1_ODM_CATALOG: Pof1HardwareSku[] = [
  {
    sku: 'POF1-EDGE-MINI',
    name: 'POF-1 Edge Mini',
    priceZar: 2_999,
    fulfillmentModel: 'CLIENT_FUNDED_WHITE_LABEL_ODM_PREORDER',
    stockStatus: 'PRE_ORDER_NOT_IN_STOCK',
    metricType: 'BLUEPRINT',
    targetUseCase: 'Residential, micro-SME & Phoenix 4068 / Newlands East pilot nodes',
    specHighlights: [
      'OpenWrt/Linux MPTCP + CAKE QoS blueprint profile',
      'Dual-WAN failover target + 0ms XOR FEC parity framing',
      'Local 250ms RF telemetry daemon stub',
    ],
  },
  {
    sku: 'POF1-OMNI-PRO',
    name: 'POF-1 Omni Pro',
    priceZar: 6_499,
    fulfillmentModel: 'CLIENT_FUNDED_WHITE_LABEL_ODM_PREORDER',
    stockStatus: 'PRE_ORDER_NOT_IN_STOCK',
    metricType: 'BLUEPRINT',
    targetUseCase: 'Multi-tenant MDU, BPO pods & regional PtP aggregation',
    specHighlights: [
      'C/eBPF kernel packet steerer blueprint',
      'MPTCP multi-path bonding + CAKE per-host fairness',
      '60 GHz / 5 GHz RF alignment readiness (subject to local type approval)',
    ],
  },
  {
    sku: 'POF1-CARRIER-10G',
    name: 'POF-1 Carrier 10G',
    priceZar: 14_999,
    fulfillmentModel: 'CLIENT_FUNDED_WHITE_LABEL_ODM_PREORDER',
    stockStatus: 'PRE_ORDER_NOT_IN_STOCK',
    metricType: 'BLUEPRINT',
    targetUseCase: 'Enterprise core, wholesale POP & conceptual 10G FSO/mmWave backhaul',
    specHighlights: [
      '10G XDP/eBPF fast-path steering architecture spec',
      'Multi-uplink MPTCP + 0ms XOR FEC bonding spec',
      'Redundant 250ms telemetry collector & signed manifest boot check',
    ],
  },
];

export interface Pof1RegulatoryProfile {
  jurisdictionCode: string;
  regulator: string;
  regionLabel: string;
  band60GhzGuidance: string;
  band5GhzGuidance: string;
  maxEirpDbm60Ghz: number | null;
  typeApprovalRequired: boolean;
  preLicensedClaim: false;
  notes: string;
}

export const POF1_REGULATORY_PROFILES: Record<string, Pof1RegulatoryProfile> = {
  ZA: {
    jurisdictionCode: 'ZA',
    regulator: 'ICASA',
    regionLabel: 'South Africa (Launch Pilot Priority)',
    band60GhzGuidance: '57–66 GHz subject to ICASA V-band regulations & equipment type approval',
    band5GhzGuidance: '5.15–5.85 GHz licence-exempt limits apply; DFS/TPC mandatory where specified',
    maxEirpDbm60Ghz: 40,
    typeApprovalRequired: true,
    preLicensedClaim: false,
    notes: 'Confirm current ICASA Radio Frequency Spectrum Regulations and type-approval certificate before deployment.',
  },
  US: {
    jurisdictionCode: 'US',
    regulator: 'FCC',
    regionLabel: 'United States',
    band60GhzGuidance: '57–71 GHz governed by FCC Part 15.255 unlicensed rules',
    band5GhzGuidance: 'UNII-1/2/3/4 rules with DFS/TPC as applicable under Part 15.407',
    maxEirpDbm60Ghz: 40,
    typeApprovalRequired: true,
    preLicensedClaim: false,
    notes: 'Requires FCC ID equipment authorization prior to marketing or operation.',
  },
  GB: {
    jurisdictionCode: 'GB',
    regulator: 'Ofcom',
    regionLabel: 'United Kingdom',
    band60GhzGuidance: '57–71 GHz under Ofcom IR 2030 / licence-exempt interface requirements',
    band5GhzGuidance: 'Band A/B/C rules with DFS/TPC; outdoor restrictions may apply',
    maxEirpDbm60Ghz: 40,
    typeApprovalRequired: true,
    preLicensedClaim: false,
    notes: 'Verify UKCA compliance and current Ofcom interface requirements before commercial rollout.',
  },
  EU: {
    jurisdictionCode: 'EU',
    regulator: 'ETSI',
    regionLabel: 'European Union / EEA',
    band60GhzGuidance: '57–71 GHz harmonized guidance via ETSI EN 302 567 / EN 303 722',
    band5GhzGuidance: 'ETSI EN 301 893 / EN 302 502 with mandatory DFS/TPC',
    maxEirpDbm60Ghz: 40,
    typeApprovalRequired: true,
    preLicensedClaim: false,
    notes: 'CE RED conformity assessment and national member-state check required prior to import.',
  },
  AU: {
    jurisdictionCode: 'AU',
    regulator: 'ACMA',
    regionLabel: 'Australia',
    band60GhzGuidance: '57–71 GHz under ACMA Radiocommunications (LIPD) Class Licence',
    band5GhzGuidance: 'LIPD Class Licence indoor/outdoor EIRP and DFS conditions apply',
    maxEirpDbm60Ghz: 40,
    typeApprovalRequired: true,
    preLicensedClaim: false,
    notes: 'RCM compliance marking and ACMA LIPD check required prior to operation.',
  },
  CA: {
    jurisdictionCode: 'CA',
    regulator: 'ISED',
    regionLabel: 'Canada',
    band60GhzGuidance: '57–71 GHz governed by ISED RSS-210 Annex J',
    band5GhzGuidance: 'ISED RSS-247 requirements with DFS/TPC controls',
    maxEirpDbm60Ghz: 40,
    typeApprovalRequired: true,
    preLicensedClaim: false,
    notes: 'Requires ISED certification and Canadian representative before commercial sales.',
  },
  GLOBAL: {
    jurisdictionCode: 'GLOBAL',
    regulator: 'REQUIRES_LOCAL_TYPE_APPROVAL',
    regionLabel: '195-Country Architecture Default (Unverified Jurisdiction)',
    band60GhzGuidance: 'Unverified jurisdiction — do not transmit until local national telecom authority rules are confirmed',
    band5GhzGuidance: 'Confirm national EIRP, DFS, and outdoor PtP licensing with local regulator',
    maxEirpDbm60Ghz: null,
    typeApprovalRequired: true,
    preLicensedClaim: false,
    notes: 'Default fail-safe geofence profile for countries without an explicit pre-loaded rule set.',
  },
};

export const POF1_ARCHITECTURE_BLUEPRINTS = [
  {
    id: 'OPENWRT_MPTCP_CAKE',
    name: 'OpenWrt/Linux MPTCP + CAKE QoS Stack',
    status: 'CONCEPTUAL R&D' as const,
    summary: 'Multi-path TCP subflow aggregation paired with CAKE queue management to reduce bufferbloat across heterogeneous fibre, LTE/5G, satellite, and PtP uplinks.',
    disclaimer: 'Reference architecture specification only — not yet certified on production carrier hardware.',
  },
  {
    id: 'C_EBPF_STEERER',
    name: 'C/eBPF Kernel Packet Steerer',
    status: 'CONCEPTUAL R&D' as const,
    summary: 'Per-flow packet classification and failover steering blueprint designed for Linux XDP/TC hooks to switch traffic when uplink health degrades.',
    disclaimer: 'Blueprint spec; production kernel binaries require lab benchmarking and signed firmware manifests.',
  },
  {
    id: 'RF_TELEMETRY_250MS',
    name: '250ms RF Telemetry Daemon',
    status: 'BLUEPRINT' as const,
    summary: '4 Hz polling specification collecting RSSI, SNR, MCS, packet loss, and link-flap counters for automated diagnostics and alignment feedback.',
    disclaimer: 'Simulated telemetry rate target; actual sampling cadence depends on radio driver exposure.',
  },
  {
    id: 'XOR_FEC_0MS',
    name: '0ms XOR Forward Error Correction (FEC)',
    status: 'CONCEPTUAL R&D' as const,
    summary: 'Inline XOR parity packet recovery designed to reconstruct isolated packet drops immediately without waiting for ARQ retransmission round-trips.',
    disclaimer: '0ms refers to avoiding retransmission wait cycles for single-packet parity recovery; physical propagation delay still obeys physics.',
  },
];

const EARTH_RADIUS_KM = 6371.0;
const EFFECTIVE_EARTH_RADIUS_KM = EARTH_RADIUS_KM * (4 / 3); // Standard k=4/3 atmospheric refraction

function toRad(deg: number): number {
  return (deg * Math.PI) / 180;
}

function toDeg(rad: number): number {
  return (rad * 180) / Math.PI;
}

export function planRfLink(input: {
  latA: number;
  lonA: number;
  elevAMeters?: number;
  latB: number;
  lonB: number;
  elevBMeters?: number;
  frequencyGhz?: number;
}) {
  const latA = Number(input.latA);
  const lonA = Number(input.lonA);
  const latB = Number(input.latB);
  const lonB = Number(input.lonB);
  const elevA = Number.isFinite(input.elevAMeters) ? Number(input.elevAMeters) : 15;
  const elevB = Number.isFinite(input.elevBMeters) ? Number(input.elevBMeters) : 15;
  const freqGhz = Number.isFinite(input.frequencyGhz) && Number(input.frequencyGhz) > 0 ? Number(input.frequencyGhz) : 60.0;

  if (
    !Number.isFinite(latA) || !Number.isFinite(lonA) ||
    !Number.isFinite(latB) || !Number.isFinite(lonB) ||
    latA < -90 || latA > 90 || latB < -90 || latB > 90 ||
    lonA < -180 || lonA > 180 || lonB < -180 || lonB > 180
  ) {
    return { valid: false as const, statusCode: 400, error: 'Valid WGS84 lat (-90..90) and lon (-180..180) coordinates are required for Site A and Site B.' };
  }

  const phi1 = toRad(latA);
  const phi2 = toRad(latB);
  const dPhi = toRad(latB - latA);
  const dLam = toRad(lonB - lonA);

  // Haversine great-circle distance
  const a =
    Math.sin(dPhi / 2) ** 2 +
    Math.cos(phi1) * Math.cos(phi2) * Math.sin(dLam / 2) ** 2;
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(Math.max(0, 1 - a)));
  const distanceKm = Math.max(0.001, EARTH_RADIUS_KM * c);

  // Forward azimuth A -> B and reverse azimuth B -> A
  const y = Math.sin(dLam) * Math.cos(phi2);
  const x = Math.cos(phi1) * Math.sin(phi2) - Math.sin(phi1) * Math.cos(phi2) * Math.cos(dLam);
  const azimuthAToBDeg = (toDeg(Math.atan2(y, x)) + 360) % 360;
  const azimuthBToADeg = (azimuthAToBDeg + 180) % 360;

  // Elevation angle accounting for Earth curvature bulge (k=4/3)
  const earthBulgeDropMeters = ((distanceKm * distanceKm) / (2 * EFFECTIVE_EARTH_RADIUS_KM)) * 1000;
  const heightDeltaMeters = elevB - elevA - earthBulgeDropMeters;
  const elevationDeg = toDeg(Math.atan2(heightDeltaMeters, distanceKm * 1000));

  // First Fresnel zone radius at midpoint (m)
  const fresnelF1Meters = 8.657 * Math.sqrt(distanceKm / freqGhz);

  // Free-space path loss (dB)
  const fsplDb = 92.45 + 20 * Math.log10(distanceKm) + 20 * Math.log10(freqGhz);

  return {
    valid: true as const,
    statusCode: 200,
    copyright: POF1_COPYRIGHT,
    metricType: 'ESTIMATE' as const,
    classification: 'CONCEPTUAL R&D' as const,
    inputs: { latA, lonA, elevAMeters: elevA, latB, lonB, elevBMeters: elevB, frequencyGhz: freqGhz },
    metrics: {
      distanceKm: Math.round(distanceKm * 1000) / 1000,
      azimuthAToBDeg: Math.round(azimuthAToBDeg * 100) / 100,
      azimuthBToADeg: Math.round(azimuthBToADeg * 100) / 100,
      elevationAToBDeg: Math.round(elevationDeg * 100) / 100,
      earthBulgeMidpointMeters: Math.round((earthBulgeDropMeters / 4) * 100) / 100,
      fresnelF1MidpointMeters: Math.round(fresnelF1Meters * 100) / 100,
      fsplDb: Math.round(fsplDb * 100) / 100,
    },
    disclaimer: 'Geometric RF alignment ESTIMATE only. Physical line-of-sight survey, rain-fade margin, clutter/tree clearance, and authorised regulatory type approval are required before deployment.',
  };
}

export function lookupRegulatoryGeofence(countryCode?: string): Pof1RegulatoryProfile & {
  copyright: string;
  coverageArchitectureCountries: number;
  matchedExplicitly: boolean;
} {
  const code = (countryCode || 'GLOBAL').trim().toUpperCase();
  const explicit = Object.prototype.hasOwnProperty.call(POF1_REGULATORY_PROFILES, code) && code !== 'GLOBAL';
  const profile = explicit ? POF1_REGULATORY_PROFILES[code] : POF1_REGULATORY_PROFILES.GLOBAL;
  return {
    copyright: POF1_COPYRIGHT,
    coverageArchitectureCountries: 195,
    matchedExplicitly: explicit,
    ...profile,
  };
}

export function createOdmPreOrderEscrow(input: {
  sku: string;
  quantity?: number;
  countryCode?: string;
  customerRef?: string;
}) {
  const skuCode = (input.sku || '').trim().toUpperCase();
  const item = POF1_ODM_CATALOG.find((s) => s.sku === skuCode);
  if (!item) {
    return {
      valid: false as const,
      statusCode: 400,
      error: `Unknown POF-1 ODM SKU '${skuCode}'. Valid SKUs: ${POF1_ODM_CATALOG.map((s) => s.sku).join(', ')}.`,
    };
  }
  const qty = Math.floor(Number(input.quantity ?? 1));
  if (!Number.isFinite(qty) || qty < 1 || qty > 500) {
    return {
      valid: false as const,
      statusCode: 400,
      error: 'quantity must be an integer between 1 and 500.',
    };
  }

  const regulatory = lookupRegulatoryGeofence(input.countryCode);
  const orderId = `POF1-${crypto.randomInt(100000, 999999)}`;
  const totalZar = item.priceZar * qty;
  const auditHash = crypto
    .createHash('sha3-512')
    .update(JSON.stringify({ orderId, sku: item.sku, qty, totalZar, country: regulatory.jurisdictionCode }))
    .digest('hex')
    .slice(0, 32);

  return {
    valid: true as const,
    statusCode: 402, // Strictly gated behind HTTP 402 ESCROW_HOLD
    order: {
      copyright: POF1_COPYRIGHT,
      tagline: POF1_TAGLINE,
      orderId,
      storefront: 'POF1_OMNI_FABRIC',
      sku: item.sku,
      name: item.name,
      quantity: qty,
      unitPriceZar: item.priceZar,
      totalZar,
      currency: 'ZAR',
      httpStatus: 402,
      gateState: 'ESCROW_HOLD' as const,
      fulfillmentModel: item.fulfillmentModel,
      stockStatus: item.stockStatus,
      settledRevenueBaseline: 'ACTUAL R0.00',
      regulatoryCheck: {
        jurisdictionCode: regulatory.jurisdictionCode,
        regulator: regulatory.regulator,
        typeApprovalRequired: regulatory.typeApprovalRequired,
        preLicensedClaim: false,
      },
      customerRefHashSha256: input.customerRef
        ? crypto.createHash('sha256').update(input.customerRef.trim().toLowerCase()).digest('hex')
        : null,
      offlineUssdFallback: `*120*789*${crypto.randomInt(100000, 999999)}#`,
      auditHash,
    },
  };
}

// ---------------------------------------------------------------------------
// SWITCH SIGNATURE INTERNET™ — POF-1 OMNI-BOND v3.0 ENGINE
// Combines all 7 connection bearers + all built-in Switch Universal tools
// into a single conceptual multi-path resilience & steering blueprint.
// Every metric is explicitly classified as ESTIMATE / CONCEPTUAL R&D.
// ---------------------------------------------------------------------------

export type SignatureBearerId =
  | 'FIBRE'
  | 'MMWAVE_60GHZ'
  | 'SOLAR_MESH_5_8'
  | 'SWITCHWAN_5G'
  | 'AETHER_SAT_ESIM'
  | 'SWITCH_LIFI'
  | 'USSD_CONTROL';

export type SignatureBondMode =
  | 'BALANCED'
  | 'LOW_LATENCY'
  | 'STORM_RESILIENCE'
  | 'ZERO_DOWNTIME_BPO'
  | 'OFF_GRID_SOLAR';

export type SignatureOutageScenario =
  | 'CLEAR_SKY'
  | 'HEAVY_RAIN_60GHZ'
  | 'FIBRE_CUT'
  | 'POWER_OUTAGE'
  | 'MOBILE_CONGESTION';

export interface SignatureBearerSpec {
  id: SignatureBearerId;
  name: string;
  layer: string;
  storefront: string;
  nominalMbps: number;
  nominalRttMs: number;
  nominalAvailability: number;
  solarBacked: boolean;
  isControlPlane: boolean;
  metricType: 'BLUEPRINT' | 'CONCEPTUAL R&D';
}

export const SIGNATURE_BEARERS: SignatureBearerSpec[] = [
  {
    id: 'FIBRE',
    name: 'Switch True Fibre™',
    layer: 'Fibre Optic (50M–10G blueprint)',
    storefront: 'CORE (01)',
    nominalMbps: 500,
    nominalRttMs: 4,
    nominalAvailability: 0.995,
    solarBacked: false,
    isControlPlane: false,
    metricType: 'BLUEPRINT',
  },
  {
    id: 'MMWAVE_60GHZ',
    name: '60 GHz mmWave / FSO PtP',
    layer: 'Directional V-Band / Optical (type approval required)',
    storefront: 'POF-1 (05)',
    nominalMbps: 1000,
    nominalRttMs: 2,
    nominalAvailability: 0.985,
    solarBacked: false,
    isControlPlane: false,
    metricType: 'CONCEPTUAL R&D',
  },
  {
    id: 'SOLAR_MESH_5_8',
    name: '5.8 GHz Solar Community Mesh',
    layer: 'Solar-Backed PtP / Mesh (KZN resilience)',
    storefront: 'Illuminated-Connect (02)',
    nominalMbps: 250,
    nominalRttMs: 8,
    nominalAvailability: 0.992,
    solarBacked: true,
    isControlPlane: false,
    metricType: 'BLUEPRINT',
  },
  {
    id: 'SWITCHWAN_5G',
    name: 'SwitchWAN™ LTE / 5G Multi-SIM',
    layer: 'Mobile Carrier Diversity (independent tower path)',
    storefront: 'CORE (01)',
    nominalMbps: 300,
    nominalRttMs: 22,
    nominalAvailability: 0.990,
    solarBacked: false,
    isControlPlane: false,
    metricType: 'BLUEPRINT',
  },
  {
    id: 'AETHER_SAT_ESIM',
    name: 'AETHER-NeT Multi-Orbit LEO eSIM',
    layer: 'GSMA SGP.22 LPA (rsp.aether-net.super)',
    storefront: 'AETHER-NeT (03)',
    nominalMbps: 150,
    nominalRttMs: 38,
    nominalAvailability: 0.993,
    solarBacked: true,
    isControlPlane: false,
    metricType: 'CONCEPTUAL R&D',
  },
  {
    id: 'SWITCH_LIFI',
    name: 'SwitchLiFi™ Indoor Optical',
    layer: 'RF-Quiet Optical Offload (line-of-sight indoor)',
    storefront: 'Illuminated-Connect (02)',
    nominalMbps: 200,
    nominalRttMs: 3,
    nominalAvailability: 0.988,
    solarBacked: false,
    isControlPlane: false,
    metricType: 'CONCEPTUAL R&D',
  },
  {
    id: 'USSD_CONTROL',
    name: 'Offline USSD Control Channel (*120*789#)',
    layer: 'Zero-Data Signaling Plane (PIN, diagnostics, opt-out)',
    storefront: 'CORE / AETHER-NeT',
    nominalMbps: 0,
    nominalRttMs: 1200,
    nominalAvailability: 0.997,
    solarBacked: true,
    isControlPlane: true,
    metricType: 'BLUEPRINT',
  },
];

const MODE_CONFIG: Record<
  SignatureBondMode,
  { xorFecOverhead: number; mptcpEfficiency: number; label: string; latencyBias: number }
> = {
  BALANCED: { xorFecOverhead: 0.08, mptcpEfficiency: 0.86, label: 'Balanced Omni-Bond', latencyBias: 1.0 },
  LOW_LATENCY: { xorFecOverhead: 0.05, mptcpEfficiency: 0.82, label: 'Ultra-Low-Latency Steering', latencyBias: 2.2 },
  STORM_RESILIENCE: { xorFecOverhead: 0.16, mptcpEfficiency: 0.80, label: 'Storm & Rain-Fade Hardened', latencyBias: 0.7 },
  ZERO_DOWNTIME_BPO: { xorFecOverhead: 0.14, mptcpEfficiency: 0.84, label: 'Zero-Downtime BPO Floor', latencyBias: 1.3 },
  OFF_GRID_SOLAR: { xorFecOverhead: 0.12, mptcpEfficiency: 0.82, label: 'Off-Grid Solar Autonomy', latencyBias: 0.8 },
};

export const SIGNATURE_BUILT_IN_TOOLS = [
  'POF-1 GPS RF Link Planner (Haversine, k=4/3 bulge, F1 Fresnel, FSPL, rain-fade)',
  '195-Country Regulatory Geofencer (ICASA, FCC, Ofcom, ETSI, ACMA, ISED)',
  'OpenWrt/Linux MPTCP + CAKE QoS + C/eBPF XDP Packet Steerer',
  '250ms RF Telemetry Daemon + Inline 0ms XOR FEC Parity Framing',
  'Zero-Trust Shield (SHA-256/SHA3-512 Anti-Rollback + 7-Lang Opt-Out + 10 Laws)',
  'GSMA SGP.22 Digital QR eSIM + Offline USSD (*120*789#) + HTTP 402 Escrow',
];

export function computeSignatureOmniBond(input: {
  bearerIds?: string[];
  mode?: string;
  scenario?: string;
  countryCode?: string;
}) {
  const validIds = new Set(SIGNATURE_BEARERS.map((b) => b.id));
  const requested = Array.isArray(input.bearerIds)
    ? Array.from(new Set(input.bearerIds.map((id) => String(id).trim().toUpperCase()).filter((id) => validIds.has(id as SignatureBearerId))))
    : [];

  if (requested.length === 0) {
    return {
      valid: false as const,
      statusCode: 400,
      error: `Select at least one valid bearer ID. Valid IDs: ${SIGNATURE_BEARERS.map((b) => b.id).join(', ')}.`,
    };
  }

  const modeKey = (String(input.mode || 'BALANCED').trim().toUpperCase() as SignatureBondMode);
  const mode: SignatureBondMode = Object.prototype.hasOwnProperty.call(MODE_CONFIG, modeKey) ? modeKey : 'BALANCED';
  const cfg = MODE_CONFIG[mode];

  const validScenarios: SignatureOutageScenario[] = [
    'CLEAR_SKY', 'HEAVY_RAIN_60GHZ', 'FIBRE_CUT', 'POWER_OUTAGE', 'MOBILE_CONGESTION',
  ];
  const rawScen = String(input.scenario || 'CLEAR_SKY').trim().toUpperCase() as SignatureOutageScenario;
  const scenario: SignatureOutageScenario = validScenarios.includes(rawScen) ? rawScen : 'CLEAR_SKY';

  const regulatory = lookupRegulatoryGeofence(input.countryCode);

  const bearerStates = requested.map((id) => {
    const spec = SIGNATURE_BEARERS.find((b) => b.id === id)!;
    let status: 'ACTIVE' | 'DEGRADED' | 'OFFLINE' | 'CONTROL_PLANE' = spec.isControlPlane ? 'CONTROL_PLANE' : 'ACTIVE';
    let effectiveMbps = spec.nominalMbps;
    let effectiveRttMs = spec.nominalRttMs;
    let effectiveAvail = spec.nominalAvailability;

    if (!spec.isControlPlane) {
      if (scenario === 'HEAVY_RAIN_60GHZ' && spec.id === 'MMWAVE_60GHZ') {
        status = 'DEGRADED';
        effectiveMbps = Math.round(spec.nominalMbps * 0.2);
        effectiveRttMs = spec.nominalRttMs + 9;
        effectiveAvail = 0.90;
      } else if (scenario === 'FIBRE_CUT' && spec.id === 'FIBRE') {
        status = 'OFFLINE';
        effectiveMbps = 0;
        effectiveAvail = 0;
      } else if (scenario === 'POWER_OUTAGE' && !spec.solarBacked) {
        if (spec.id === 'FIBRE' || spec.id === 'MMWAVE_60GHZ' || spec.id === 'SWITCH_LIFI') {
          status = 'OFFLINE';
          effectiveMbps = 0;
          effectiveAvail = 0;
        } else {
          status = 'DEGRADED';
          effectiveMbps = Math.round(spec.nominalMbps * 0.65);
          effectiveRttMs = Math.round(spec.nominalRttMs * 1.35);
          effectiveAvail = 0.95;
        }
      } else if (scenario === 'MOBILE_CONGESTION' && spec.id === 'SWITCHWAN_5G') {
        status = 'DEGRADED';
        effectiveMbps = Math.round(spec.nominalMbps * 0.35);
        effectiveRttMs = 68;
        effectiveAvail = 0.94;
      }
    }

    const rawScore =
      !spec.isControlPlane && effectiveMbps > 0
        ? effectiveMbps * (mode === 'OFF_GRID_SOLAR' && spec.solarBacked ? 1.8 : 1.0) / Math.pow(Math.max(effectiveRttMs, 1), cfg.latencyBias * 0.35)
        : 0;

    return {
      ...spec,
      status,
      effectiveMbps,
      effectiveRttMs,
      effectiveAvail,
      rawScore,
      steeringWeightPct: 0,
    };
  });

  const totalScore = bearerStates.reduce((acc, b) => acc + b.rawScore, 0);
  const healthyData = bearerStates.filter((b) => !b.isControlPlane && b.effectiveMbps > 0);
  let assignedPct = 0;
  healthyData.forEach((b, idx) => {
    const pct = idx === healthyData.length - 1
      ? Math.max(0, 100 - assignedPct)
      : Math.round((b.rawScore / Math.max(totalScore, 1)) * 100);
    b.steeringWeightPct = pct;
    assignedPct += pct;
  });

  const rawSumMbps = healthyData.reduce((acc, b) => acc + b.effectiveMbps, 0);
  const effectiveBondedMbps = Math.round(rawSumMbps * (1 - cfg.xorFecOverhead) * cfg.mptcpEfficiency * 10) / 10;

  const failProb = healthyData.reduce((acc, b) => acc * (1 - b.effectiveAvail), 1);
  const parallelAvailabilityPct = healthyData.length > 0
    ? Math.min(99.999, Math.round((1 - failProb) * 100000) / 1000)
    : 0;

  const fastestHealthyRttMs = healthyData.length > 0
    ? Math.min(...healthyData.map((b) => b.effectiveRttMs))
    : null;

  const hasControlPlane = bearerStates.some((b) => b.id === 'USSD_CONTROL');

  const profileDigestSha256 = crypto
    .createHash('sha256')
    .update(JSON.stringify({ requested, mode, scenario, jurisdiction: regulatory.jurisdictionCode, effectiveBondedMbps }))
    .digest('hex')
    .slice(0, 32);

  return {
    valid: true as const,
    statusCode: 200,
    copyright: POF1_COPYRIGHT,
    tagline: POF1_TAGLINE,
    signatureName: 'Switch Signature Internet™ — POF-1 Omni-Bond v3.0',
    metricType: 'ESTIMATE' as const,
    classification: 'CONCEPTUAL R&D' as const,
    settledRevenueBaseline: 'ACTUAL R0.00',
    mode,
    modeLabel: cfg.label,
    scenario,
    metrics: {
      selectedBearers: bearerStates.length,
      healthyDataBearers: healthyData.length,
      rawSumMbps,
      effectiveBondedMbps,
      xorFecOverheadPct: Math.round(cfg.xorFecOverhead * 100),
      mptcpEfficiencyPct: Math.round(cfg.mptcpEfficiency * 100),
      parallelAvailabilityPct,
      fastestHealthyRttMs,
      telemetryCadenceMs: 250,
      offlineUssdControl: hasControlPlane ? '*120*789# REACHABLE' : 'NOT_SELECTED',
    },
    bearers: bearerStates.map(({ rawScore: _r, ...rest }) => rest),
    builtInTools: SIGNATURE_BUILT_IN_TOOLS,
    regulatoryCheck: {
      jurisdictionCode: regulatory.jurisdictionCode,
      regulator: regulatory.regulator,
      typeApprovalRequired: true,
      preLicensedClaim: false,
    },
    blueprintProfile: {
      stack: 'OpenWrt/Linux MPTCP + CAKE QoS + C/eBPF XDP + 0ms XOR FEC + 250ms RF Daemon',
      firmwareGuard: 'SHA-256 / SHA3-512 Anti-Rollback Manifest Required',
      lpaEndpoint: 'rsp.aether-net.super',
      ussdFallback: '*120*789#',
      profileDigestSha256,
    },
    disclaimer:
      'Conceptual multi-path ESTIMATE only. Real throughput obeys link physics, ISP peering, RF conditions, and authorised local spectrum/type approvals.',
  };
}

