/**
 * SWITCH SIGNATURE INTERNET™ — WORLDWIDE ISP GRID (195 COUNTRIES • 7 CONTINENTS)
 * Canonical directory of all 195 UN-recognized sovereign countries (193 Member States
 * + 2 Observer States: VA, PS) plus Antarctica (AQ, Antarctic Treaty System).
 *
 * Every country node is strictly labeled BLUEPRINT_PENDING_LOCAL_APPROVAL with
 * typeApprovalRequired: true and preLicensedClaim: false. No live global PoP or
 * commercial telecom license claim is made prior to verified local authorisation.
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 * Tagline: CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.
 */

import crypto from 'node:crypto';
import {
  computeSignatureOmniBond,
  POF1_COPYRIGHT,
  POF1_TAGLINE,
  type SignatureBearerId,
  type SignatureBondMode,
  type SignatureOutageScenario,
} from '../ai/pof1-fabric.js';

export type ContinentCode = 'AF' | 'AS' | 'EU' | 'NA' | 'OC' | 'SA' | 'AQ';

export type IspLaunchWave =
  | 'WAVE_1_PILOT'
  | 'WAVE_2_EXPANSION'
  | 'WAVE_3_GLOBAL'
  | 'WAVE_4_TREATY_RESEARCH';

export type GeographyProfile =
  | 'COASTAL_HUB'
  | 'URBAN_FIBRE'
  | 'INLAND_MESH'
  | 'ISLAND_ARCHIPELAGO'
  | 'POLAR_RESEARCH';

export interface ContinentHub {
  code: ContinentCode;
  name: string;
  sovereignCountries: number;
  specialZones: number;
  anchorIxp: string;
  subseaCorridors: string[];
  defaultBondMode: SignatureBondMode;
  defaultScenario: SignatureOutageScenario;
  primaryWave: IspLaunchWave;
  mapX: number;
  mapY: number;
  status: 'BLUEPRINT_PENDING_LOCAL_APPROVAL';
}

export interface WorldwideIspNode {
  iso2: string;
  name: string;
  continentCode: ContinentCode;
  continentName: string;
  currency: string;
  regulator: string;
  geography: GeographyProfile;
  wave: IspLaunchWave;
  sovereign: boolean;
  recommendedBearers: SignatureBearerId[];
  defaultBondMode: SignatureBondMode;
  defaultScenario: SignatureOutageScenario;
  anchorIxp: string;
  status: 'BLUEPRINT_PENDING_LOCAL_APPROVAL' | 'TREATY_RESEARCH_BLUEPRINT';
  typeApprovalRequired: true;
  preLicensedClaim: false;
  metricType: 'BLUEPRINT';
}

export const CONTINENT_HUBS: ContinentHub[] = [
  {
    code: 'AF',
    name: 'Africa',
    sovereignCountries: 54,
    specialZones: 0,
    anchorIxp: 'NAPAfrica / JINX (Johannesburg & Durban) • KIXP • IXPN',
    subseaCorridors: ['2Africa', 'Equiano', 'EASSy', 'SEACOM', 'WACS'],
    defaultBondMode: 'OFF_GRID_SOLAR',
    defaultScenario: 'POWER_OUTAGE',
    primaryWave: 'WAVE_1_PILOT',
    mapX: 525,
    mapY: 270,
    status: 'BLUEPRINT_PENDING_LOCAL_APPROVAL',
  },
  {
    code: 'EU',
    name: 'Europe',
    sovereignCountries: 44,
    specialZones: 0,
    anchorIxp: 'LINX (London) • DE-CIX (Frankfurt) • AMS-IX (Amsterdam)',
    subseaCorridors: ['MAREA', 'Grace Hopper', 'Dunant', 'TAT-14', 'ELLA-LINK'],
    defaultBondMode: 'LOW_LATENCY',
    defaultScenario: 'FIBRE_CUT',
    primaryWave: 'WAVE_1_PILOT',
    mapX: 515,
    mapY: 130,
    status: 'BLUEPRINT_PENDING_LOCAL_APPROVAL',
  },
  {
    code: 'NA',
    name: 'North America',
    sovereignCountries: 23,
    specialZones: 0,
    anchorIxp: 'Equinix Ashburn • NAP of the Americas (Miami) • TorIX',
    subseaCorridors: ['MAREA', 'Grace Hopper', 'Curie', 'AMX-1', 'TGN-Atlantic'],
    defaultBondMode: 'ZERO_DOWNTIME_BPO',
    defaultScenario: 'MOBILE_CONGESTION',
    primaryWave: 'WAVE_1_PILOT',
    mapX: 215,
    mapY: 145,
    status: 'BLUEPRINT_PENDING_LOCAL_APPROVAL',
  },
  {
    code: 'SA',
    name: 'South America',
    sovereignCountries: 12,
    specialZones: 0,
    anchorIxp: 'IX.br (São Paulo) • PIT Chile • CABASE',
    subseaCorridors: ['SACS', 'Monet', 'Firmina', 'Humboldt (Planned)', 'EllaLink'],
    defaultBondMode: 'STORM_RESILIENCE',
    defaultScenario: 'HEAVY_RAIN_60GHZ',
    primaryWave: 'WAVE_2_EXPANSION',
    mapX: 300,
    mapY: 315,
    status: 'BLUEPRINT_PENDING_LOCAL_APPROVAL',
  },
  {
    code: 'AS',
    name: 'Asia',
    sovereignCountries: 48,
    specialZones: 0,
    anchorIxp: 'Equinix SG1 (Singapore) • UAE-IX (Dubai) • HKIX • JPIX',
    subseaCorridors: ['SEA-ME-WE 6', '2Africa PEARLS', 'APG', 'PLCN', 'SJC2'],
    defaultBondMode: 'ZERO_DOWNTIME_BPO',
    defaultScenario: 'HEAVY_RAIN_60GHZ',
    primaryWave: 'WAVE_2_EXPANSION',
    mapX: 720,
    mapY: 165,
    status: 'BLUEPRINT_PENDING_LOCAL_APPROVAL',
  },
  {
    code: 'OC',
    name: 'Oceania',
    sovereignCountries: 14,
    specialZones: 0,
    anchorIxp: 'Megaport / Equinix SY3 (Sydney) • NZIX (Auckland)',
    subseaCorridors: ['Southern Cross NEXT', 'Hawaiki', 'INDIGO', 'JGA-South'],
    defaultBondMode: 'OFF_GRID_SOLAR',
    defaultScenario: 'HEAVY_RAIN_60GHZ',
    primaryWave: 'WAVE_1_PILOT',
    mapX: 830,
    mapY: 330,
    status: 'BLUEPRINT_PENDING_LOCAL_APPROVAL',
  },
  {
    code: 'AQ',
    name: 'Antarctica',
    sovereignCountries: 0,
    specialZones: 1,
    anchorIxp: 'Polar-Orbit LEO Ground Gateways (Treaty Research Stations)',
    subseaCorridors: ['Polar LEO Inter-Sat Laser Mesh (No Subsea Fibre)'],
    defaultBondMode: 'OFF_GRID_SOLAR',
    defaultScenario: 'POWER_OUTAGE',
    primaryWave: 'WAVE_4_TREATY_RESEARCH',
    mapX: 500,
    mapY: 438,
    status: 'BLUEPRINT_PENDING_LOCAL_APPROVAL',
  },
];

// Tuple: [iso2, name, continent, currency, regulator, geography, wave]
type RawCountryTuple = [
  string,
  string,
  ContinentCode,
  string,
  string,
  GeographyProfile,
  IspLaunchWave,
];

const RAW_COUNTRIES: RawCountryTuple[] = [
  // AFRICA (54 sovereign countries)
  ['DZ', 'Algeria', 'AF', 'DZD', 'ARPCE', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['AO', 'Angola', 'AF', 'AOA', 'INACOM', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['BJ', 'Benin', 'AF', 'XOF', 'ARCEP-BJ', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['BW', 'Botswana', 'AF', 'BWP', 'BOCRA', 'INLAND_MESH', 'WAVE_2_EXPANSION'],
  ['BF', 'Burkina Faso', 'AF', 'XOF', 'ARCEP-BF', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['BI', 'Burundi', 'AF', 'BIF', 'ARCT', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['CV', 'Cabo Verde', 'AF', 'CVE', 'ARME', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['CM', 'Cameroon', 'AF', 'XAF', 'ART', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['CF', 'Central African Republic', 'AF', 'XAF', 'ARCEP-CF', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['TD', 'Chad', 'AF', 'XAF', 'ARCEP-TD', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['KM', 'Comoros', 'AF', 'KMF', 'ANRTIC', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['CG', 'Congo', 'AF', 'XAF', 'ARPCE-CG', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['CD', 'DR Congo', 'AF', 'CDF', 'ARPTC', 'INLAND_MESH', 'WAVE_2_EXPANSION'],
  ['CI', 'Côte d’Ivoire', 'AF', 'XOF', 'ARTCI', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['DJ', 'Djibouti', 'AF', 'DJF', 'ARMD', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['EG', 'Egypt', 'AF', 'EGP', 'NTRA', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['GQ', 'Equatorial Guinea', 'AF', 'XAF', 'ORTEL', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['ER', 'Eritrea', 'AF', 'ERN', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['SZ', 'Eswatini', 'AF', 'SZL', 'ESCCOM', 'INLAND_MESH', 'WAVE_2_EXPANSION'],
  ['ET', 'Ethiopia', 'AF', 'ETB', 'ECA', 'INLAND_MESH', 'WAVE_2_EXPANSION'],
  ['GA', 'Gabon', 'AF', 'XAF', 'ARCEP-GA', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['GM', 'Gambia', 'AF', 'GMD', 'PURA', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['GH', 'Ghana', 'AF', 'GHS', 'NCA-GH', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['GN', 'Guinea', 'AF', 'GNF', 'ARPT', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['GW', 'Guinea-Bissau', 'AF', 'XOF', 'ARN', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['KE', 'Kenya', 'AF', 'KES', 'CAK', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['LS', 'Lesotho', 'AF', 'LSL', 'LCA', 'INLAND_MESH', 'WAVE_2_EXPANSION'],
  ['LR', 'Liberia', 'AF', 'LRD', 'LTA', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['LY', 'Libya', 'AF', 'LYD', 'CIM', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['MG', 'Madagascar', 'AF', 'MGA', 'ARTEC', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['MW', 'Malawi', 'AF', 'MWK', 'MACRA', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['ML', 'Mali', 'AF', 'XOF', 'AMRTP', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['MR', 'Mauritania', 'AF', 'MRU', 'ARE', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['MU', 'Mauritius', 'AF', 'MUR', 'ICTA', 'ISLAND_ARCHIPELAGO', 'WAVE_2_EXPANSION'],
  ['MA', 'Morocco', 'AF', 'MAD', 'ANRT', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['MZ', 'Mozambique', 'AF', 'MZN', 'INCM', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['NA', 'Namibia', 'AF', 'NAD', 'CRAN', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['NE', 'Niger', 'AF', 'XOF', 'ARCEP-NE', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['NG', 'Nigeria', 'AF', 'NGN', 'NCC', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['RW', 'Rwanda', 'AF', 'RWF', 'RURA', 'INLAND_MESH', 'WAVE_2_EXPANSION'],
  ['ST', 'São Tomé and Príncipe', 'AF', 'STN', 'AGER', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['SN', 'Senegal', 'AF', 'XOF', 'ARTP', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['SC', 'Seychelles', 'AF', 'SCR', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['SL', 'Sierra Leone', 'AF', 'SLE', 'NatCA', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['SO', 'Somalia', 'AF', 'SOS', 'NCA-SO', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['ZA', 'South Africa', 'AF', 'ZAR', 'ICASA', 'COASTAL_HUB', 'WAVE_1_PILOT'],
  ['SS', 'South Sudan', 'AF', 'SSP', 'NCA-SS', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['SD', 'Sudan', 'AF', 'SDG', 'TPRA', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['TZ', 'Tanzania', 'AF', 'TZS', 'TCRA', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['TG', 'Togo', 'AF', 'XOF', 'ARCEP-TG', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['TN', 'Tunisia', 'AF', 'TND', 'INT', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['UG', 'Uganda', 'AF', 'UGX', 'UCC', 'INLAND_MESH', 'WAVE_2_EXPANSION'],
  ['ZM', 'Zambia', 'AF', 'ZMW', 'ZICTA', 'INLAND_MESH', 'WAVE_2_EXPANSION'],
  ['ZW', 'Zimbabwe', 'AF', 'ZWL', 'POTRAZ', 'INLAND_MESH', 'WAVE_2_EXPANSION'],

  // ASIA (48 sovereign countries)
  ['AF', 'Afghanistan', 'AS', 'AFN', 'ATRA', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['AM', 'Armenia', 'AS', 'AMD', 'PSRC', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['AZ', 'Azerbaijan', 'AS', 'AZN', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['BH', 'Bahrain', 'AS', 'BHD', 'TRA-BH', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['BD', 'Bangladesh', 'AS', 'BDT', 'BTRC', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['BT', 'Bhutan', 'AS', 'BTN', 'BICMA', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['BN', 'Brunei', 'AS', 'BND', 'AITI', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['KH', 'Cambodia', 'AS', 'KHR', 'TRC-KH', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['CN', 'China', 'AS', 'CNY', 'MIIT', 'URBAN_FIBRE', 'WAVE_3_GLOBAL'],
  ['CY', 'Cyprus', 'AS', 'EUR', 'OCECPR', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['GE', 'Georgia', 'AS', 'GEL', 'ComCom', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['IN', 'India', 'AS', 'INR', 'TRAI', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['ID', 'Indonesia', 'AS', 'IDR', 'KOMDIGI', 'ISLAND_ARCHIPELAGO', 'WAVE_2_EXPANSION'],
  ['IR', 'Iran', 'AS', 'IRR', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['IQ', 'Iraq', 'AS', 'IQD', 'CMC', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['IL', 'Israel', 'AS', 'ILS', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['JP', 'Japan', 'AS', 'JPY', 'MIC', 'URBAN_FIBRE', 'WAVE_2_EXPANSION'],
  ['JO', 'Jordan', 'AS', 'JOD', 'TRC-JO', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['KZ', 'Kazakhstan', 'AS', 'KZT', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['KW', 'Kuwait', 'AS', 'KWD', 'CITRA', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['KG', 'Kyrgyzstan', 'AS', 'KGS', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['LA', 'Laos', 'AS', 'LAK', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['LB', 'Lebanon', 'AS', 'LBP', 'TRA-LB', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['MY', 'Malaysia', 'AS', 'MYR', 'MCMC', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['MV', 'Maldives', 'AS', 'MVR', 'CAM', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['MN', 'Mongolia', 'AS', 'MNT', 'CRC-MN', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['MM', 'Myanmar', 'AS', 'MMK', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['NP', 'Nepal', 'AS', 'NPR', 'NTA', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['KP', 'North Korea', 'AS', 'KPW', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['OM', 'Oman', 'AS', 'OMR', 'TRA-OM', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['PK', 'Pakistan', 'AS', 'PKR', 'PTA', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['PS', 'Palestine', 'AS', 'ILS', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['PH', 'Philippines', 'AS', 'PHP', 'NTC-PH', 'ISLAND_ARCHIPELAGO', 'WAVE_2_EXPANSION'],
  ['QA', 'Qatar', 'AS', 'QAR', 'CRA-QA', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['SA', 'Saudi Arabia', 'AS', 'SAR', 'CST', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['SG', 'Singapore', 'AS', 'SGD', 'IMDA', 'URBAN_FIBRE', 'WAVE_2_EXPANSION'],
  ['KR', 'South Korea', 'AS', 'KRW', 'MSIT', 'URBAN_FIBRE', 'WAVE_2_EXPANSION'],
  ['LK', 'Sri Lanka', 'AS', 'LKR', 'TRCSL', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['SY', 'Syria', 'AS', 'SYP', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['TJ', 'Tajikistan', 'AS', 'TJS', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['TH', 'Thailand', 'AS', 'THB', 'NBTC', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['TL', 'Timor-Leste', 'AS', 'USD', 'ANC', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['TR', 'Türkiye', 'AS', 'TRY', 'BTK', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['TM', 'Turkmenistan', 'AS', 'TMT', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['AE', 'United Arab Emirates', 'AS', 'AED', 'TDRA', 'URBAN_FIBRE', 'WAVE_2_EXPANSION'],
  ['UZ', 'Uzbekistan', 'AS', 'UZS', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['VN', 'Vietnam', 'AS', 'VND', 'MIC-VN', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['YE', 'Yemen', 'AS', 'YER', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],

  // EUROPE (44 sovereign countries)
  ['AL', 'Albania', 'EU', 'ALL', 'AKEP', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['AD', 'Andorra', 'EU', 'EUR', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['AT', 'Austria', 'EU', 'EUR', 'RTR / ETSI', 'URBAN_FIBRE', 'WAVE_2_EXPANSION'],
  ['BY', 'Belarus', 'EU', 'BYN', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['BE', 'Belgium', 'EU', 'EUR', 'BIPT / ETSI', 'URBAN_FIBRE', 'WAVE_2_EXPANSION'],
  ['BA', 'Bosnia and Herzegovina', 'EU', 'BAM', 'RAK', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['BG', 'Bulgaria', 'EU', 'BGN', 'CRC-BG / ETSI', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['HR', 'Croatia', 'EU', 'EUR', 'HAKOM / ETSI', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['CZ', 'Czechia', 'EU', 'CZK', 'CTU / ETSI', 'URBAN_FIBRE', 'WAVE_3_GLOBAL'],
  ['DK', 'Denmark', 'EU', 'DKK', 'ETSI', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['EE', 'Estonia', 'EU', 'EUR', 'TTJA / ETSI', 'URBAN_FIBRE', 'WAVE_3_GLOBAL'],
  ['FI', 'Finland', 'EU', 'EUR', 'Traficom / ETSI', 'URBAN_FIBRE', 'WAVE_2_EXPANSION'],
  ['FR', 'France', 'EU', 'EUR', 'ARCEP / ETSI', 'URBAN_FIBRE', 'WAVE_2_EXPANSION'],
  ['DE', 'Germany', 'EU', 'EUR', 'BNetzA / ETSI', 'URBAN_FIBRE', 'WAVE_2_EXPANSION'],
  ['GR', 'Greece', 'EU', 'EUR', 'EETT / ETSI', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['VA', 'Holy See (Vatican City)', 'EU', 'EUR', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'URBAN_FIBRE', 'WAVE_3_GLOBAL'],
  ['HU', 'Hungary', 'EU', 'HUF', 'NMHH / ETSI', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['IS', 'Iceland', 'EU', 'ISK', 'ECOI', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['IE', 'Ireland', 'EU', 'EUR', 'ComReg / ETSI', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['IT', 'Italy', 'EU', 'EUR', 'AGCOM / ETSI', 'URBAN_FIBRE', 'WAVE_2_EXPANSION'],
  ['LV', 'Latvia', 'EU', 'EUR', 'SPRK / ETSI', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['LI', 'Liechtenstein', 'EU', 'CHF', 'AK', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['LT', 'Lithuania', 'EU', 'EUR', 'RRT / ETSI', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['LU', 'Luxembourg', 'EU', 'EUR', 'ILR / ETSI', 'URBAN_FIBRE', 'WAVE_3_GLOBAL'],
  ['MT', 'Malta', 'EU', 'EUR', 'MCA / ETSI', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['MD', 'Moldova', 'EU', 'MDL', 'ANRCETI', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['MC', 'Monaco', 'EU', 'EUR', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'URBAN_FIBRE', 'WAVE_3_GLOBAL'],
  ['ME', 'Montenegro', 'EU', 'EUR', 'EKIP', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['NL', 'Netherlands', 'EU', 'EUR', 'ACM / ETSI', 'URBAN_FIBRE', 'WAVE_2_EXPANSION'],
  ['MK', 'North Macedonia', 'EU', 'MKD', 'AEK', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['NO', 'Norway', 'EU', 'NOK', 'Nkom', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['PL', 'Poland', 'EU', 'PLN', 'UKE / ETSI', 'URBAN_FIBRE', 'WAVE_2_EXPANSION'],
  ['PT', 'Portugal', 'EU', 'EUR', 'ANACOM / ETSI', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['RO', 'Romania', 'EU', 'RON', 'ANCOM / ETSI', 'URBAN_FIBRE', 'WAVE_3_GLOBAL'],
  ['RU', 'Russia', 'EU', 'RUB', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['SM', 'San Marino', 'EU', 'EUR', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['RS', 'Serbia', 'EU', 'RSD', 'RATEL', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['SK', 'Slovakia', 'EU', 'EUR', 'RU / ETSI', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['SI', 'Slovenia', 'EU', 'EUR', 'AKOS / ETSI', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['ES', 'Spain', 'EU', 'EUR', 'CNMC / ETSI', 'URBAN_FIBRE', 'WAVE_2_EXPANSION'],
  ['SE', 'Sweden', 'EU', 'SEK', 'PTS / ETSI', 'URBAN_FIBRE', 'WAVE_2_EXPANSION'],
  ['CH', 'Switzerland', 'EU', 'CHF', 'OFCOM-CH', 'URBAN_FIBRE', 'WAVE_2_EXPANSION'],
  ['UA', 'Ukraine', 'EU', 'UAH', 'NCEC', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['GB', 'United Kingdom', 'EU', 'GBP', 'Ofcom', 'URBAN_FIBRE', 'WAVE_1_PILOT'],

  // NORTH AMERICA (23 sovereign countries)
  ['AG', 'Antigua and Barbuda', 'NA', 'XCD', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['BS', 'Bahamas', 'NA', 'BSD', 'URCA', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['BB', 'Barbados', 'NA', 'BBD', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['BZ', 'Belize', 'NA', 'BZD', 'PUC-BZ', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['CA', 'Canada', 'NA', 'CAD', 'ISED', 'URBAN_FIBRE', 'WAVE_1_PILOT'],
  ['CR', 'Costa Rica', 'NA', 'CRC', 'SUTEL', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['CU', 'Cuba', 'NA', 'CUP', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['DM', 'Dominica', 'NA', 'XCD', 'ECTEL', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['DO', 'Dominican Republic', 'NA', 'DOP', 'INDOTEL', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['SV', 'El Salvador', 'NA', 'USD', 'SIGET', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['GD', 'Grenada', 'NA', 'XCD', 'ECTEL', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['GT', 'Guatemala', 'NA', 'GTQ', 'SIT', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['HT', 'Haiti', 'NA', 'HTG', 'CONATEL-HT', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['HN', 'Honduras', 'NA', 'HNL', 'CONATEL-HN', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['JM', 'Jamaica', 'NA', 'JMD', 'OUR', 'ISLAND_ARCHIPELAGO', 'WAVE_2_EXPANSION'],
  ['MX', 'Mexico', 'NA', 'MXN', 'IFT', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['NI', 'Nicaragua', 'NA', 'NIO', 'TELCOR', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['PA', 'Panama', 'NA', 'PAB', 'ASEP', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['KN', 'Saint Kitts and Nevis', 'NA', 'XCD', 'ECTEL', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['LC', 'Saint Lucia', 'NA', 'XCD', 'ECTEL', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['VC', 'Saint Vincent and the Grenadines', 'NA', 'XCD', 'ECTEL', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['TT', 'Trinidad and Tobago', 'NA', 'TTD', 'TATT', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['US', 'United States', 'NA', 'USD', 'FCC', 'URBAN_FIBRE', 'WAVE_1_PILOT'],

  // OCEANIA (14 sovereign countries)
  ['AU', 'Australia', 'OC', 'AUD', 'ACMA', 'URBAN_FIBRE', 'WAVE_1_PILOT'],
  ['FJ', 'Fiji', 'OC', 'FJD', 'TAF', 'ISLAND_ARCHIPELAGO', 'WAVE_2_EXPANSION'],
  ['KI', 'Kiribati', 'OC', 'AUD', 'CCK', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['MH', 'Marshall Islands', 'OC', 'USD', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['FM', 'Micronesia', 'OC', 'USD', 'TRA-FM', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['NR', 'Nauru', 'OC', 'AUD', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['NZ', 'New Zealand', 'OC', 'NZD', 'RSM / MBIE', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['PW', 'Palau', 'OC', 'USD', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['PG', 'Papua New Guinea', 'OC', 'PGK', 'NICTA', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['WS', 'Samoa', 'OC', 'WST', 'OOTR', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['SB', 'Solomon Islands', 'OC', 'SBD', 'TCSI', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['TO', 'Tonga', 'OC', 'TOP', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['TV', 'Tuvalu', 'OC', 'AUD', 'REQUIRES_LOCAL_TYPE_APPROVAL', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],
  ['VU', 'Vanuatu', 'OC', 'VUV', 'TRBR', 'ISLAND_ARCHIPELAGO', 'WAVE_3_GLOBAL'],

  // SOUTH AMERICA (12 sovereign countries)
  ['AR', 'Argentina', 'SA', 'ARS', 'ENACOM', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['BO', 'Bolivia', 'SA', 'BOB', 'ATT', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['BR', 'Brazil', 'SA', 'BRL', 'ANATEL', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['CL', 'Chile', 'SA', 'CLP', 'SUBTEL', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['CO', 'Colombia', 'SA', 'COP', 'CRC-CO', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['EC', 'Ecuador', 'SA', 'USD', 'ARCOTEL', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['GY', 'Guyana', 'SA', 'GYD', 'PUC-GY', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['PY', 'Paraguay', 'SA', 'PYG', 'CONATEL-PY', 'INLAND_MESH', 'WAVE_3_GLOBAL'],
  ['PE', 'Peru', 'SA', 'PEN', 'OSIPTEL', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['SR', 'Suriname', 'SA', 'SRD', 'TAS', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],
  ['UY', 'Uruguay', 'SA', 'UYU', 'URSEC', 'COASTAL_HUB', 'WAVE_2_EXPANSION'],
  ['VE', 'Venezuela', 'SA', 'VES', 'CONATEL-VE', 'COASTAL_HUB', 'WAVE_3_GLOBAL'],

  // ANTARCTICA (1 non-sovereign Treaty research zone — 7th continent)
  ['AQ', 'Antarctica (Treaty Research Zone)', 'AQ', 'USD', 'ANTARCTIC_TREATY_SYSTEM', 'POLAR_RESEARCH', 'WAVE_4_TREATY_RESEARCH'],
];

const BEARERS_BY_GEOGRAPHY: Record<GeographyProfile, SignatureBearerId[]> = {
  URBAN_FIBRE: ['FIBRE', 'MMWAVE_60GHZ', 'SOLAR_MESH_5_8', 'SWITCHWAN_5G', 'AETHER_SAT_ESIM', 'SWITCH_LIFI', 'USSD_CONTROL'],
  COASTAL_HUB: ['FIBRE', 'MMWAVE_60GHZ', 'SOLAR_MESH_5_8', 'SWITCHWAN_5G', 'AETHER_SAT_ESIM', 'SWITCH_LIFI', 'USSD_CONTROL'],
  INLAND_MESH: ['SOLAR_MESH_5_8', 'MMWAVE_60GHZ', 'SWITCHWAN_5G', 'AETHER_SAT_ESIM', 'SWITCH_LIFI', 'USSD_CONTROL'],
  ISLAND_ARCHIPELAGO: ['AETHER_SAT_ESIM', 'SOLAR_MESH_5_8', 'MMWAVE_60GHZ', 'SWITCHWAN_5G', 'SWITCH_LIFI', 'USSD_CONTROL'],
  POLAR_RESEARCH: ['AETHER_SAT_ESIM', 'SOLAR_MESH_5_8', 'USSD_CONTROL'],
};

const HUB_MAP = new Map<ContinentCode, ContinentHub>(CONTINENT_HUBS.map((h) => [h.code, h]));

export const WORLDWIDE_ISP_NODES: WorldwideIspNode[] = RAW_COUNTRIES.map(
  ([iso2, name, continentCode, currency, regulator, geography, wave]) => {
    const hub = HUB_MAP.get(continentCode)!;
    const isPolar = continentCode === 'AQ';
    return {
      iso2,
      name,
      continentCode,
      continentName: hub.name,
      currency,
      regulator,
      geography,
      wave,
      sovereign: !isPolar,
      recommendedBearers: [...BEARERS_BY_GEOGRAPHY[geography]],
      defaultBondMode: hub.defaultBondMode,
      defaultScenario: hub.defaultScenario,
      anchorIxp: hub.anchorIxp,
      status: isPolar ? 'TREATY_RESEARCH_BLUEPRINT' : 'BLUEPRINT_PENDING_LOCAL_APPROVAL',
      typeApprovalRequired: true,
      preLicensedClaim: false,
      metricType: 'BLUEPRINT',
    };
  }
);

const NODE_BY_ISO = new Map<string, WorldwideIspNode>(WORLDWIDE_ISP_NODES.map((n) => [n.iso2, n]));

export function getWorldwideIspSummary() {
  const sovereignCount = WORLDWIDE_ISP_NODES.filter((n) => n.sovereign).length;
  const specialZoneCount = WORLDWIDE_ISP_NODES.filter((n) => !n.sovereign).length;
  const byWave = WORLDWIDE_ISP_NODES.reduce<Record<string, number>>((acc, n) => {
    acc[n.wave] = (acc[n.wave] || 0) + 1;
    return acc;
  }, {});
  const byCurrency = new Set(WORLDWIDE_ISP_NODES.map((n) => n.currency)).size;
  const namedRegulators = WORLDWIDE_ISP_NODES.filter((n) => n.regulator !== 'REQUIRES_LOCAL_TYPE_APPROVAL').length;

  return {
    copyright: POF1_COPYRIGHT,
    tagline: POF1_TAGLINE,
    serviceName: 'Switch Signature Internet™ — Worldwide ISP Grid',
    architecture: 'POF-1 Omni-Bond v3.0 • 7-Bearer Multi-Path • AS329000 Roaming Blueprint',
    metricType: 'BLUEPRINT' as const,
    classification: 'CONCEPTUAL R&D' as const,
    settledRevenueBaseline: 'ACTUAL R0.00',
    fundingStatus: 'TARGET_NOT_SECURED',
    fundingTargetZar: 2_500_000,
    totalContinents: CONTINENT_HUBS.length,
    sovereignCountries: sovereignCount,
    specialTreatyZones: specialZoneCount,
    totalRegionalNodes: WORLDWIDE_ISP_NODES.length,
    uniqueCurrencies: byCurrency,
    namedRegulatorsMapped: namedRegulators,
    typeApprovalRequired: true,
    preLicensedClaim: false,
    waves: byWave,
    continents: CONTINENT_HUBS,
    disclaimer:
      'Worldwide ISP architecture blueprint only. Switch Universal Connect Integrated (Pty) Ltd does NOT claim pre-licensed telecom spectrum or live PoP ownership in any country until authorised by the local regulator and partner interconnects.',
  };
}

export function filterWorldwideIspNodes(filters: {
  continent?: string;
  wave?: string;
  q?: string;
}) {
  const c = (filters.continent || '').trim().toUpperCase();
  const w = (filters.wave || '').trim().toUpperCase();
  const q = (filters.q || '').trim().toLowerCase();

  return WORLDWIDE_ISP_NODES.filter((n) => {
    if (c && c !== 'ALL' && n.continentCode !== c) return false;
    if (w && w !== 'ALL' && n.wave !== w) return false;
    if (q) {
      const hay = `${n.iso2} ${n.name} ${n.continentName} ${n.regulator} ${n.currency}`.toLowerCase();
      if (!hay.includes(q)) return false;
    }
    return true;
  });
}

export function getWorldwideIspCountryBlueprint(
  iso2: string,
  options?: { mode?: string; scenario?: string }
) {
  const key = (iso2 || '').trim().toUpperCase();
  const node = NODE_BY_ISO.get(key);
  if (!node) return null;

  const hub = HUB_MAP.get(node.continentCode)!;
  const bond = computeSignatureOmniBond({
    bearerIds: node.recommendedBearers,
    mode: options?.mode || node.defaultBondMode,
    scenario: options?.scenario || node.defaultScenario,
    countryCode: node.iso2,
  });

  return {
    copyright: POF1_COPYRIGHT,
    tagline: POF1_TAGLINE,
    node,
    continentHub: hub,
    signatureOmniBond: bond,
    commercialModel: {
      deploymentPath: node.sovereign
        ? 'PARTNER_FUNDED_WHOLESALE_MVNO_AND_LOCAL_ISP_INTERCONNECT'
        : 'TREATY_COMPLIANT_RESEARCH_STATION_SAT_SOLAR_PILOT',
      currency: node.currency,
      settledRevenueBaseline: 'ACTUAL R0.00',
      escrowRequiredForBuildout: true,
    },
    compliance: {
      regulator: node.regulator,
      typeApprovalRequired: true,
      preLicensedClaim: false,
      localDataResidencyCheck: true,
      ussdControlChannel: '*120*789#',
    },
  };
}

export function stageWorldwideIspProvisionBlueprint(input: {
  iso2: string;
  partnerName?: string;
  targetSites?: number;
}) {
  const node = NODE_BY_ISO.get((input.iso2 || '').trim().toUpperCase());
  if (!node) {
    return { valid: false as const, statusCode: 404, error: `Unknown ISO-2 country/zone code: ${input.iso2}` };
  }
  const sites = Number(input.targetSites ?? 1);
  if (!Number.isInteger(sites) || sites < 1 || sites > 10000) {
    return { valid: false as const, statusCode: 400, error: 'targetSites must be an integer between 1 and 10000.' };
  }

  const ref = String(input.partnerName || 'PROSPECTIVE_LOCAL_ISP_PARTNER').trim().slice(0, 120);
  const perSiteStageZar = node.sovereign ? 6_499 : 14_999; // POF-1 Omni Pro / Carrier 10G blueprint unit
  const totalZar = perSiteStageZar * sites;

  const auditHashSha256 = crypto
    .createHash('sha256')
    .update(`${node.iso2}|${node.regulator}|${sites}|${totalZar}|${ref}|BLUEPRINT`)
    .digest('hex')
    .slice(0, 32);

  return {
    valid: true as const,
    statusCode: 402,
    ticket: {
      copyright: POF1_COPYRIGHT,
      tagline: POF1_TAGLINE,
      ticketId: `WISP-${node.iso2}-${auditHashSha256.slice(0, 8).toUpperCase()}`,
      gateState: 'ESCROW_HOLD' as const,
      metricType: 'ESTIMATE' as const,
      classification: 'CONCEPTUAL R&D' as const,
      country: node,
      targetSites: sites,
      unitBlueprintSku: node.sovereign ? 'POF1-OMNI-PRO' : 'POF1-CARRIER-10G',
      estimatedEquipmentEscrowZar: totalZar,
      settledRevenueBaseline: 'ACTUAL R0.00',
      typeApprovalRequired: true,
      preLicensedClaim: false,
      partnerRefHashSha256: crypto.createHash('sha256').update(ref).digest('hex'),
      auditHashSha256,
      nextSteps: [
        `Confirm local ${node.regulator} licensing & equipment type approval prior to RF transmission`,
        `Execute wholesale interconnect / MVNO SLA at ${node.anchorIxp}`,
        'Release client-funded ODM hardware escrow only after signed compliance checklist',
      ],
    },
  };
}
