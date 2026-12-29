/**
 * SWITCH UNIVERSAL GROUP — GOOGLE AI EDGE GALLERY & EMBEDDINGGEMMA 2 HUB
 *
 * Unifies all 8 Google AI Edge Gallery capabilities + 3 Edge Model Adapters
 * across all 9 operating entities of Switch Universal Group:
 *  - Video Moment Finder (EmbeddingGemma 2 MRL timeline search across real 10-scene film)
 *  - Instant Media Search (semantic + MRL vector index)
 *  - AI Chat with Thinking Mode & Voice (LiteRT-LM Gemma 4 E2B / E4B adapter)
 *  - Agent Skills (allowlisted local tool runner across Revenue, CRM, Compliance & Edge)
 *  - Ask Image / Multimodal Vision (on-device camera/gallery inspection adapter)
 *  - Decision Lab (Boolean / Choice / Score schema evaluator)
 *  - Audio Scribe (local ASR/translation adapter)
 *  - XR Language Teacher (multimodal camera + audio coaching adapter)
 *
 * Honesty & Runtime Integrity:
 *  - Neural model weights (~567MB–2GB .litertlm) are NOT bundled in the repo:
 *    flagged explicitly as `WEIGHTS_NOT_BUNDLED`.
 *  - Vector search runs a real deterministic hashed token/bigram cosine engine
 *    with Matryoshka (MRL) dimension truncation (128 / 256 / 512 / 768),
 *    honestly tagged `LEXICAL_FALLBACK_NO_WEIGHTS` until real EmbeddingGemma 2
 *    weights are side-loaded on device.
 *  - Exclusive attribution: © 2026 Switch Universal Connect Integrated (Pty) Ltd
 *  - Baseline revenue: ACTUAL R0.00 | Funding: R2,500,000 TARGET_NOT_SECURED
 */

import crypto from 'node:crypto';
import {
  V60_BASELINE_REVENUE,
  V60_COPYRIGHT,
  V60_FUNDING_TARGET,
  V60_TAGLINE,
} from './v60-master-engine.js';
import {
  detectOptOutWord,
  getEnrichmentStatusSummary,
  getJurisdictionPolicy,
} from './global-50-bot-crm.js';
import { getRankedRevenueSummary } from './revenue-accelerator.js';

export type MrlDimension = 128 | 256 | 512 | 768;
export const ALLOWED_MRL_DIMS: readonly MrlDimension[] = [128, 256, 512, 768];

export type EdgeRuntimeState =
  | 'LOCAL_INDEX_ACTIVE_WEIGHTS_PENDING'
  | 'LOCAL_SKILL_ROUTER_ACTIVE'
  | 'RULE_SCORED_BASELINE_ACTIVE'
  | 'WEIGHTS_NOT_BUNDLED';

export interface EdgeModelSpec {
  id: string;
  name: string;
  runtime: 'LiteRT' | 'LiteRT-LM' | 'MediaPipe / LiteRT';
  approxParams: string;
  approxFootprintMb: number;
  modalities: string[];
  mrlDimensions?: readonly MrlDimension[];
  contextWindow?: string;
  weightsStatus: 'WEIGHTS_NOT_BUNDLED';
  downloadSource: string;
}

export interface EdgeGalleryTool {
  id: string;
  title: string;
  poweredBy: string;
  runtimeState: EdgeRuntimeState;
  offlineCapable: boolean;
  zeroCloudCost: boolean;
  primaryEntities: string[];
  groupImpact: string;
  revenueLink: string;
}

export interface VideoMoment {
  id: string;
  videoId: string;
  videoTitle: string;
  chapterLabel: string;
  headline: string;
  summary: string;
  entityTags: string[];
  startSec: number;
  endSec: number;
  durationSec: number;
  source: 'BRAND_FILM_105S' | 'CUSTOM_INDEXED';
}

export interface EntityImpactRow {
  entity: string;
  cylinder: string;
  primaryTools: string[];
  operationalGain: string;
  privacyGuarantee: string;
}

export const EDGE_MODEL_SPECS: EdgeModelSpec[] = [
  {
    id: 'embeddinggemma-2-740m',
    name: 'EmbeddingGemma 2',
    runtime: 'MediaPipe / LiteRT',
    approxParams: '~740M',
    approxFootprintMb: 567,
    modalities: ['text', 'image', 'video', 'audio'],
    mrlDimensions: ALLOWED_MRL_DIMS,
    weightsStatus: 'WEIGHTS_NOT_BUNDLED',
    downloadSource: 'https://huggingface.co/collections/google/embeddinggemma',
  },
  {
    id: 'embeddinggemma-biomed-270m',
    name: 'EmbeddingGemma for Biomedicine (270M / 440M)',
    runtime: 'MediaPipe / LiteRT',
    approxParams: '270M text / 440M w/ vision',
    approxFootprintMb: 340,
    modalities: ['text', 'image', 'biomed-rag'],
    mrlDimensions: ALLOWED_MRL_DIMS,
    weightsStatus: 'WEIGHTS_NOT_BUNDLED',
    downloadSource: 'https://developers.google.com/health-ai-developer-foundations',
  },
  {
    id: 'gemma-3-270m-litertlm',
    name: 'Gemma 3 270M (.litertlm)',
    runtime: 'LiteRT-LM',
    approxParams: '270M',
    approxFootprintMb: 280,
    modalities: ['text'],
    contextWindow: 'Up to 32K tokens',
    weightsStatus: 'WEIGHTS_NOT_BUNDLED',
    downloadSource: 'https://huggingface.co/google/gemma-3-270m',
  },
  {
    id: 'functiongemma-270m-litertlm',
    name: 'FunctionGemma 270M (.litertlm)',
    runtime: 'LiteRT-LM',
    approxParams: '270M (tool-calling)',
    approxFootprintMb: 285,
    modalities: ['text', 'tool-calling'],
    contextWindow: 'Up to 32K tokens',
    weightsStatus: 'WEIGHTS_NOT_BUNDLED',
    downloadSource: 'https://github.com/google-ai-edge/gallery',
  },
  {
    id: 'gemma-4-e2b-litertlm',
    name: 'Gemma 4 E2B (.litertlm)',
    runtime: 'LiteRT-LM',
    approxParams: 'Effective 2B',
    approxFootprintMb: 1400,
    modalities: ['text', 'image', 'audio'],
    contextWindow: 'Up to 128K tokens',
    weightsStatus: 'WEIGHTS_NOT_BUNDLED',
    downloadSource: 'https://github.com/google-ai-edge/gallery',
  },
  {
    id: 'gemma-4-e4b-litertlm',
    name: 'Gemma 4 E4B (.litertlm)',
    runtime: 'LiteRT-LM',
    approxParams: 'Effective 4B',
    approxFootprintMb: 2600,
    modalities: ['text', 'image', 'audio'],
    contextWindow: 'Up to 128K tokens',
    weightsStatus: 'WEIGHTS_NOT_BUNDLED',
    downloadSource: 'https://github.com/google-ai-edge/gallery',
  },
];

export const EDGE_GALLERY_TOOLS: EdgeGalleryTool[] = [
  {
    id: 'video_moment_finder',
    title: 'Video Moment Finder',
    poweredBy: 'EmbeddingGemma 2 (768→128 MRL)',
    runtimeState: 'LOCAL_INDEX_ACTIVE_WEIGHTS_PENDING',
    offlineCapable: true,
    zeroCloudCost: true,
    primaryEntities: ['Switch Universal Cinema', 'SwitchTV™', 'SwitchStage™', 'SwitchCare BPO'],
    groupImpact: 'Instant natural-language jump-to-scene search across brand films, BPO call recordings & creator libraries.',
    revenueLink: 'STR-05 / STR-06 / STR-16',
  },
  {
    id: 'instant_media_search',
    title: 'Instant Media Search',
    poweredBy: 'EmbeddingGemma 2 Unified Vector Space',
    runtimeState: 'LOCAL_INDEX_ACTIVE_WEIGHTS_PENDING',
    offlineCapable: true,
    zeroCloudCost: true,
    primaryEntities: ['SwitchList Universal', 'Switch Research', 'Switch Universal CORE'],
    groupImpact: 'Search-as-you-type marketplace inventory, field install photos & RF site surveys with zero cloud roundtrips.',
    revenueLink: 'STR-21 / STR-22 / STR-26',
  },
  {
    id: 'ai_chat_thinking_voice',
    title: 'AI Chat (Thinking Mode + Voice)',
    poweredBy: 'Gemma 4 E2B / E4B (LiteRT-LM)',
    runtimeState: 'WEIGHTS_NOT_BUNDLED',
    offlineCapable: true,
    zeroCloudCost: true,
    primaryEntities: ['SwitchGPT & Matrix GPT™', 'SwitchCare BPO', 'Switch Universal CORE'],
    groupImpact: 'Offline reasoning + voice agent mode for low-data townships & remote field technicians.',
    revenueLink: 'STR-18 / STR-19 / STR-07',
  },
  {
    id: 'agent_skills',
    title: 'Agent Skills (Modular Tool Execution)',
    poweredBy: 'LiteRT-LM + Safe Local Allowlist',
    runtimeState: 'LOCAL_SKILL_ROUTER_ACTIVE',
    offlineCapable: true,
    zeroCloudCost: true,
    primaryEntities: ['All 9 Operating Entities'],
    groupImpact: 'Executes read-only revenue, CRM, opt-out & compliance skills locally with human approval gating.',
    revenueLink: 'STR-01..STR-36',
  },
  {
    id: 'ask_image_vision',
    title: 'Ask Image / Multimodal Vision',
    poweredBy: 'Gemma 4 E2B / E4B Multimodal',
    runtimeState: 'WEIGHTS_NOT_BUNDLED',
    offlineCapable: true,
    zeroCloudCost: true,
    primaryEntities: ['Illuminated-Connect', 'POF-1 Fabric v3.0', 'SwitchCare BPO'],
    groupImpact: 'Inspect fibre splice closures, CPE LEDs, QR eSIM screens & solar inverters privately on-device.',
    revenueLink: 'STR-09 / STR-11 / STR-32',
  },
  {
    id: 'decision_lab',
    title: 'Decision Lab (Single-Pass Schema)',
    poweredBy: 'EmbeddingGemma 2 / MediaPipe',
    runtimeState: 'RULE_SCORED_BASELINE_ACTIVE',
    offlineCapable: true,
    zeroCloudCost: true,
    primaryEntities: ['Global 5-Sector CRM', 'SwitchWealth', 'SwitchList Universal'],
    groupImpact: 'Instant Boolean / Choice / Score evaluation for lead gating, HTTP 402 readiness & POPIA consent.',
    revenueLink: 'STR-03 / STR-14 / STR-21',
  },
  {
    id: 'audio_scribe',
    title: 'Audio Scribe (Local ASR & Translate)',
    poweredBy: 'On-Device ASR / LiteRT',
    runtimeState: 'WEIGHTS_NOT_BUNDLED',
    offlineCapable: true,
    zeroCloudCost: true,
    primaryEntities: ['SwitchCare BPO', 'SwitchVoyage & Insure', 'AETHER-NeT SUPER v8'],
    groupImpact: 'On-device multilingual customer call transcription & translation without leaking PII to third parties.',
    revenueLink: 'STR-15 / STR-16 / STR-24',
  },
  {
    id: 'xr_language_teacher',
    title: 'XR Language Teacher',
    poweredBy: 'Gemma 4 + Camera + Audio',
    runtimeState: 'WEIGHTS_NOT_BUNDLED',
    offlineCapable: true,
    zeroCloudCost: true,
    primaryEntities: ['Switch Academy (BPO)', 'SwitchVoyage & Insure'],
    groupImpact: 'Interactive multilingual onboarding for BPO agents & travelling eSIM subscribers.',
    revenueLink: 'STR-17 / STR-24',
  },
];

export const ENTITY_EDGE_IMPACT_MATRIX: EntityImpactRow[] = [
  {
    entity: 'Switch Universal CORE',
    cylinder: 'Consumer & SME Comparison',
    primaryTools: ['instant_media_search', 'decision_lab', 'ai_chat_thinking_voice'],
    operationalGain: 'Offline plan discovery, faster quote triage & zero-data township support readiness.',
    privacyGuarantee: 'User photos/queries stay on device unless explicitly submitted.',
  },
  {
    entity: 'Illuminated-Connect (OS v6.0)',
    cylinder: 'B2B / Enterprise / BPO',
    primaryTools: ['ask_image_vision', 'decision_lab', 'agent_skills'],
    operationalGain: 'Field CPE visual checks & automated HTTP 402 pilot-deposit scoring.',
    privacyGuarantee: 'Zero customer-site imagery uploaded to external clouds.',
  },
  {
    entity: 'AETHER-NeT SUPER v8',
    cylinder: 'Global VNO & Multi-Orbit',
    primaryTools: ['ai_chat_thinking_voice', 'audio_scribe', 'agent_skills'],
    operationalGain: 'Offline maritime/expedition assistant & multilingual roaming support.',
    privacyGuarantee: 'Local execution even with zero satellite backhaul.',
  },
  {
    entity: 'SwitchGPT & The Matrix GPT™',
    cylinder: 'AI Studio (Division 08)',
    primaryTools: ['ai_chat_thinking_voice', 'agent_skills', 'decision_lab'],
    operationalGain: 'Hybrid Edge+Cloud routing: simple queries stay local (R0 token cost); deep reasoning escalates.',
    privacyGuarantee: 'API keys never embedded in client apps.',
  },
  {
    entity: 'SwitchCare Universal BPO',
    cylinder: '24/7 Care & Academy',
    primaryTools: ['audio_scribe', 'video_moment_finder', 'xr_language_teacher'],
    operationalGain: 'Faster QA reviews, training-clip lookup & multilingual agent coaching.',
    privacyGuarantee: 'Redacted local transcripts before QA approval.',
  },
  {
    entity: 'SwitchList Universal',
    cylinder: 'Safe-Escrow Marketplace',
    primaryTools: ['instant_media_search', 'ask_image_vision', 'decision_lab'],
    operationalGain: 'Visual item search, listing completeness checks & dispute evidence indexing.',
    privacyGuarantee: 'Non-custodial escrow rules remain server-verified.',
  },
  {
    entity: 'SwitchWealth Universal',
    cylinder: 'Authorised FSP Referrals',
    primaryTools: ['decision_lab', 'agent_skills'],
    operationalGain: 'POPIA consent-gate verification & structured referral readiness checks.',
    privacyGuarantee: 'Zero automated financial advice; referral-only.',
  },
  {
    entity: 'SwitchVoyage & Insure',
    cylinder: 'Travel & Broker Referrals',
    primaryTools: ['xr_language_teacher', 'audio_scribe', 'instant_media_search'],
    operationalGain: 'On-device travel phrase coaching & offline policy-doc lookup.',
    privacyGuarantee: 'Zero personal passport/ID uploads required.',
  },
  {
    entity: 'Switch Research & POF-1 Fabric',
    cylinder: 'R&D / Optical / 10-Jurisdiction Shield',
    primaryTools: ['video_moment_finder', 'ask_image_vision', 'decision_lab'],
    operationalGain: 'Field-video moment indexing & MRL-compressed edge telemetry indexes.',
    privacyGuarantee: 'SHA-256 provenance & type-approval flags enforced.',
  },
];

// Grounded in v5 Vivid Whole Brand Film (134.0s / 2:14 HD • 16 Ch) & Maximum v7 Global Showcase (345.2s / 5:45 HD • 29 Ch)
const SEED_VIDEO_MOMENTS: VideoMoment[] = [
  { id: 'VM-01', videoId: 'switch_universal_group_film', videoTitle: 'Vivid Brand Film (2:14 HD • 16 Ch)', chapterLabel: '01 • Launch', headline: 'One Group. One Connected World.', summary: 'Vivid rocket-globe brand film opening.', entityTags: ['GLOBAL', 'OPENING', 'LAUNCH'], startSec: 0, endSec: 10, durationSec: 10, source: 'BRAND_FILM_105S' },
  { id: 'VM-02', videoId: 'switch_universal_group_film', videoTitle: 'Vivid Brand Film (2:14 HD • 16 Ch)', chapterLabel: '02 • Nine Divisions', headline: 'One Seamless Architecture', summary: 'Modular innovation built for global scale.', entityTags: ['REEL', 'ECOSYSTEM', 'GROUP'], startSec: 10, endSec: 18, durationSec: 8, source: 'BRAND_FILM_105S' },
  { id: 'VM-03', videoId: 'switch_universal_group_film', videoTitle: 'Vivid Brand Film (2:14 HD • 16 Ch)', chapterLabel: '03 • Switch Core', headline: 'Discover. Compare. Switch.', summary: 'Unified entry point into digital services.', entityTags: ['CORE', 'GATEWAY'], startSec: 18, endSec: 26, durationSec: 8, source: 'BRAND_FILM_105S' },
  { id: 'VM-04', videoId: 'switch_universal_group_film', videoTitle: 'Vivid Brand Film (2:14 HD • 16 Ch)', chapterLabel: '04 • AETHER-NeT SUPER', headline: 'Resilient Connectivity Vision', summary: 'Homes, founders, and enterprise corridors.', entityTags: ['AETHER_NET', 'CONNECTIVITY'], startSec: 26, endSec: 34, durationSec: 8, source: 'BRAND_FILM_105S' },
  { id: 'VM-05', videoId: 'switch_universal_group_film', videoTitle: 'Vivid Brand Film (2:14 HD • 16 Ch)', chapterLabel: '05 • Smart Living', headline: 'Quiet Smart-Home Harmony', summary: 'Keeping families effortlessly close.', entityTags: ['HOME', 'FAMILY', 'SMART'], startSec: 34, endSec: 41, durationSec: 7, source: 'BRAND_FILM_105S' },
  { id: 'VM-06', videoId: 'switch_universal_group_film', videoTitle: 'Vivid Brand Film (2:14 HD • 16 Ch)', chapterLabel: '06 • Global eSIM', headline: 'Freedom Across Borders', summary: 'Digital roaming concepts without friction.', entityTags: ['ESIM', 'TRAVEL'], startSec: 41, endSec: 49, durationSec: 8, source: 'BRAND_FILM_105S' },
  { id: 'VM-07', videoId: 'switch_universal_group_film', videoTitle: 'Vivid Brand Film (2:14 HD • 16 Ch)', chapterLabel: '07 • Illuminated', headline: 'Light and Fibre Reimagined', summary: 'Smart ambient infrastructure for future spaces.', entityTags: ['LIFI', 'OPTICAL', 'ILLUMINATED_CONNECT'], startSec: 49, endSec: 56, durationSec: 7, source: 'BRAND_FILM_105S' },
  { id: 'VM-08', videoId: 'switch_universal_group_film', videoTitle: 'Vivid Brand Film (2:14 HD • 16 Ch)', chapterLabel: '08 • Matrix GPT', headline: 'Serene, Responsible AI', summary: 'Adaptive intelligence built beside humans.', entityTags: ['AI', 'MATRIX', 'GPT'], startSec: 56, endSec: 64, durationSec: 8, source: 'BRAND_FILM_105S' },
  { id: 'VM-09', videoId: 'switch_universal_group_film', videoTitle: 'Vivid Brand Film (2:14 HD • 16 Ch)', chapterLabel: '09 • Operations', headline: 'People and AI in Rhythm', summary: 'Clarity across every connected workflow.', entityTags: ['AI', 'OPERATIONS', 'COMMAND'], startSec: 64, endSec: 72, durationSec: 8, source: 'BRAND_FILM_105S' },
  { id: 'VM-10', videoId: 'switch_universal_group_film', videoTitle: 'Vivid Brand Film (2:14 HD • 16 Ch)', chapterLabel: '10 • Switch Care BPO', headline: 'Support That Connects', summary: 'Human empathy enhanced by voice intelligence.', entityTags: ['BPO', 'VOICE', 'SUPPORT'], startSec: 72, endSec: 80, durationSec: 8, source: 'BRAND_FILM_105S' },
  { id: 'VM-11', videoId: 'switch_universal_group_film', videoTitle: 'Vivid Brand Film (2:14 HD • 16 Ch)', chapterLabel: '11 • SwitchList', headline: 'Commerce Without Borders', summary: 'Marketplace concept uniting trade and routes.', entityTags: ['SWITCHLIST', 'MARKETPLACE'], startSec: 80, endSec: 89, durationSec: 9, source: 'BRAND_FILM_105S' },
  { id: 'VM-12', videoId: 'switch_universal_group_film', videoTitle: 'Vivid Brand Film (2:14 HD • 16 Ch)', chapterLabel: '12 • SwitchWealth', headline: 'Non-Custodial Fintech Vision', summary: 'Transparent, consent-led referral pathways.', entityTags: ['SWITCHWEALTH', 'FINTECH'], startSec: 89, endSec: 98, durationSec: 9, source: 'BRAND_FILM_105S' },
  { id: 'VM-13', videoId: 'switch_universal_group_film', videoTitle: 'Vivid Brand Film (2:14 HD • 16 Ch)', chapterLabel: '13 • Switch Research', headline: 'Innovating Tomorrow', summary: 'Thoughtful science and software R&D.', entityTags: ['RESEARCH', 'INNOVATION'], startSec: 98, endSec: 106, durationSec: 8, source: 'BRAND_FILM_105S' },
  { id: 'VM-14', videoId: 'switch_universal_group_film', videoTitle: 'Vivid Brand Film (2:14 HD • 16 Ch)', chapterLabel: '14 • SwitchVoyage', headline: 'Calm Connected Journeys', summary: 'Travel and protection concepts worldwide.', entityTags: ['SWITCHVOYAGE', 'TRAVEL'], startSec: 106, endSec: 113, durationSec: 7, source: 'BRAND_FILM_105S' },
  { id: 'VM-15', videoId: 'switch_universal_group_film', videoTitle: 'Vivid Brand Film (2:14 HD • 16 Ch)', chapterLabel: '15 • Governance', headline: 'Strictly Auditable Architecture', summary: 'ACTUAL R0.00 • DRY_RUN_ONLY • Non-custodial.', entityTags: ['GOVERNANCE', 'ACTUAL', 'BRAND'], startSec: 113, endSec: 122, durationSec: 9, source: 'BRAND_FILM_105S' },
  { id: 'VM-16', videoId: 'switch_universal_group_film', videoTitle: 'Vivid Brand Film (2:14 HD • 16 Ch)', chapterLabel: '16 • Five Official O\'s', headline: 'Innovate. Connect. Empower. • Five Official O\'s', summary: '© 2026 Switch Universal Connect Integrated (Pty) Ltd.', entityTags: ['FINALE', 'FIVE', 'OFFICIAL', 'OS'], startSec: 122, endSec: 134, durationSec: 12, source: 'BRAND_FILM_105S' },
  // Maximum v7 29-Chapter Global Showcase Master Cut (345.2s / 5:45 HD — 3 Acts)
  // Act I: 10-Chapter Executive Studio Opening Reel (0:00–0:57)
  { id: 'VM-E01', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'EX 01 • Launch', headline: 'One Group. One Connected World.', summary: 'Metallic S orbiting Earth with solar-flare rocket launch.', entityTags: ['SHOWCASE', 'V7', 'EXECUTIVE', 'LAUNCH'], startSec: 0, endSec: 6, durationSec: 6, source: 'BRAND_FILM_105S' },
  { id: 'VM-E02', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'EX 02 • Challenge', headline: 'Fragmented Digital Services', summary: 'Illustrating fragmented digital platforms needing unification.', entityTags: ['SHOWCASE', 'V7', 'CHALLENGE', 'FRAGMENTED'], startSec: 6, endSec: 11, durationSec: 6, source: 'BRAND_FILM_105S' },
  { id: 'VM-E03', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'EX 03 • Solution', headline: 'One Group. Nine Focused Divisions.', summary: 'Infinity architecture uniting all nine independent divisions.', entityTags: ['SHOWCASE', 'V7', 'SOLUTION', 'DIVISIONS'], startSec: 11, endSec: 17, durationSec: 6, source: 'BRAND_FILM_105S' },
  { id: 'VM-E04', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'EX 04 • Opportunity', headline: 'A Connected Ecosystem', summary: 'Expanding digital connectivity across Africa and emerging markets.', entityTags: ['SHOWCASE', 'V7', 'AFRICA', 'OPPORTUNITY'], startSec: 17, endSec: 23, durationSec: 6, source: 'BRAND_FILM_105S' },
  { id: 'VM-E05', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'EX 05 • SwitchWealth', headline: 'SwitchWealth Universal Fintech', summary: 'Non-custodial intelligent fintech & authorised FSP referrals.', entityTags: ['SHOWCASE', 'V7', 'SWITCHWEALTH', 'FINTECH'], startSec: 23, endSec: 28, durationSec: 6, source: 'BRAND_FILM_105S' },
  { id: 'VM-E06', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'EX 06 • Market', headline: '195+ Countries. 45 Currencies.', summary: 'Multi-currency blueprint grid connecting global markets.', entityTags: ['SHOWCASE', 'V7', 'MARKET', 'CURRENCIES'], startSec: 28, endSec: 34, durationSec: 6, source: 'BRAND_FILM_105S' },
  { id: 'VM-E07', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'EX 07 • Global Gateway', headline: 'International Vision', summary: 'Global digital gateway linking Africa to the world.', entityTags: ['SHOWCASE', 'V7', 'GLOBAL', 'GATEWAY'], startSec: 34, endSec: 40, durationSec: 6, source: 'BRAND_FILM_105S' },
  { id: 'VM-E08', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'EX 08 • Partnerships', headline: 'Together We Go Further', summary: 'Strategic commercial partnerships creating shared value.', entityTags: ['SHOWCASE', 'V7', 'PARTNERSHIPS', 'ALLIANCES'], startSec: 40, endSec: 45, durationSec: 6, source: 'BRAND_FILM_105S' },
  { id: 'VM-E09', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'EX 09 • Funding Proposal', headline: 'R2.5M Target (NOT SECURED)', summary: 'Conceptual R2.5M proposal — baseline ACTUAL R0.00.', entityTags: ['SHOWCASE', 'V7', 'FUNDING', 'ACTUAL'], startSec: 45, endSec: 51, durationSec: 6, source: 'BRAND_FILM_105S' },
  { id: 'VM-E10', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'EX 10 • Mission', headline: 'Innovate. Connect. Empower.', summary: 'Leadership mission closing the executive studio sequence.', entityTags: ['SHOWCASE', 'V7', 'MISSION', 'EXECUTIVE'], startSec: 51, endSec: 57, durationSec: 6, source: 'BRAND_FILM_105S' },
  // Act II: 11-Chapter Live-Action 1080p Documentary Film (0:57–3:53)
  { id: 'VM-D01', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'Ch 11 • Doc Opening', headline: 'A World of Possibilities', summary: 'Orbital Earth opening of the live-action Switch Universal documentary.', entityTags: ['SHOWCASE', 'DOC', 'EARTH', 'VISION'], startSec: 57, endSec: 68, durationSec: 11, source: 'BRAND_FILM_105S' },
  { id: 'VM-D02', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'Ch 12 • South Africa', headline: 'Born in South Africa. Built Global.', summary: 'Cape Town Table Mountain and Johannesburg/Durban skyline.', entityTags: ['SHOWCASE', 'DOC', 'SOUTH', 'AFRICA', 'CAPE'], startSec: 68, endSec: 93, durationSec: 25, source: 'BRAND_FILM_105S' },
  { id: 'VM-D03', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'Ch 13 • Switch CORE', headline: 'Connectivity, Discovery & Distribution', summary: 'Fibre server bays and patch infrastructure powering Switch CORE.', entityTags: ['SHOWCASE', 'DOC', 'CORE', 'FIBRE'], startSec: 93, endSec: 112, durationSec: 19, source: 'BRAND_FILM_105S' },
  { id: 'VM-D04', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'Ch 14 • SwitchCare BPO', headline: 'Customer Experience Reimagined', summary: 'Human-first business process outsourcing and AI-assisted service.', entityTags: ['SHOWCASE', 'DOC', 'BPO', 'SUPPORT'], startSec: 112, endSec: 127, durationSec: 15, source: 'BRAND_FILM_105S' },
  { id: 'VM-D05', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'Ch 15 • SwitchGPT', headline: 'SwitchGPT & The Matrix GPT', summary: 'Practical enterprise AI, automation, and knowledge systems.', entityTags: ['SHOWCASE', 'DOC', 'SWITCHGPT', 'MATRIX', 'AI'], startSec: 127, endSec: 145, durationSec: 18, source: 'BRAND_FILM_105S' },
  { id: 'VM-D06', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'Ch 16 • SwitchList', headline: 'SwitchList Universal Marketplace', summary: 'Discover businesses, products, and merchant partner networks.', entityTags: ['SHOWCASE', 'DOC', 'SWITCHLIST', 'MARKETPLACE'], startSec: 145, endSec: 156, durationSec: 11, source: 'BRAND_FILM_105S' },
  { id: 'VM-D07', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'Ch 17 • SwitchVoyage', headline: 'SwitchVoyage & Insure Universal', summary: 'Travel discovery and authorised insurance broker referrals.', entityTags: ['SHOWCASE', 'DOC', 'SWITCHVOYAGE', 'INSURE', 'TRAVEL'], startSec: 156, endSec: 165, durationSec: 9, source: 'BRAND_FILM_105S' },
  { id: 'VM-D08', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'Ch 18 • SwitchWealth', headline: 'Informed Financial Discovery', summary: 'Accessible financial discovery & authorised FSP connections.', entityTags: ['SHOWCASE', 'DOC', 'SWITCHWEALTH', 'FINTECH'], startSec: 165, endSec: 175, durationSec: 10, source: 'BRAND_FILM_105S' },
  { id: 'VM-D09', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'Ch 19 • Switch Research', headline: 'Insight That Creates Opportunity', summary: 'Market intelligence, competitive research, and business insights.', entityTags: ['SHOWCASE', 'DOC', 'RESEARCH', 'INSIGHTS'], startSec: 175, endSec: 184, durationSec: 9, source: 'BRAND_FILM_105S' },
  { id: 'VM-D10', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'Ch 20 • Five Official O\'s', headline: 'The Five Official O\'s', summary: 'Own technology, experience, partner network, revenue & independence.', entityTags: ['SHOWCASE', 'DOC', 'FIVE', 'OFFICIAL', 'OS'], startSec: 184, endSec: 198, durationSec: 14, source: 'BRAND_FILM_105S' },
  { id: 'VM-D11', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'Ch 21 • Doc Finale', headline: 'Step-by-Step Orbital Finale', summary: '© 2026 Switch Universal Connect Integrated (Pty) Ltd.', entityTags: ['SHOWCASE', 'DOC', 'ORBIT', 'FINALE'], startSec: 198, endSec: 233, durationSec: 35, source: 'BRAND_FILM_105S' },
  // Act III: 8-Chapter Technical Blueprint & Official Crest Finale (3:53–5:45)
  { id: 'VM-T01', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'Ch 22 • AETHER-NeT v8', headline: 'AETHER-NeT SUPER v8 — Built for Reach', summary: '195 countries + Antarctica, multi-orbit bonding, HTTP 402 escrow.', entityTags: ['SHOWCASE', 'AETHER', 'ORBIT', 'ISP'], startSec: 233, endSec: 248, durationSec: 15, source: 'BRAND_FILM_105S' },
  { id: 'VM-T02', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'Ch 23 • Illuminated Connect', headline: 'Light. Technology. Connection.', summary: 'Illuminated Connect optical wireless innovation showcase.', entityTags: ['SHOWCASE', 'ILLUMINATED', 'LIFI', 'OPTICAL'], startSec: 248, endSec: 263, durationSec: 15, source: 'BRAND_FILM_105S' },
  { id: 'VM-T03', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'Ch 24 • SwitchGPT Holo', headline: 'Intelligence That Connects', summary: 'Holographic neural interface for SwitchGPT enterprise AI.', entityTags: ['SHOWCASE', 'GPT', 'AI', 'HOLOGRAM'], startSec: 263, endSec: 278, durationSec: 15, source: 'BRAND_FILM_105S' },
  { id: 'VM-T04', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'Ch 25 • Edge AI Suite', headline: 'SwitchGPT, Matrix GPT & 270M Edge AI', summary: 'EmbeddingGemma 2, Biomed 270M, FunctionGemma & Decision Lab v2.', entityTags: ['SHOWCASE', 'EDGE', 'GEMMA', 'DECISION_LAB'], startSec: 278, endSec: 293, durationSec: 15, source: 'BRAND_FILM_105S' },
  { id: 'VM-T05', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'Ch 26 • Ecosystem Services', headline: 'SwitchList, SwitchWealth & SwitchVoyage', summary: 'Unified non-custodial marketplace, FSP referral & eSIM travel hub.', entityTags: ['SHOWCASE', 'SWITCHLIST', 'SWITCHWEALTH', 'SWITCHVOYAGE'], startSec: 293, endSec: 308, durationSec: 15, source: 'BRAND_FILM_105S' },
  { id: 'VM-T06', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'Ch 27 • 36 Revenue Streams', headline: '36 Revenue Streams & 115 AI Specialists', summary: '6 continents, 5 sectors, 9,000-slot blueprint capacity.', entityTags: ['SHOWCASE', 'REVENUE', 'BOTS', 'CRM'], startSec: 308, endSec: 323, durationSec: 15, source: 'BRAND_FILM_105S' },
  { id: 'VM-T07', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'Ch 28 • Security & Trust', headline: 'Security, Compliance & Honest Reporting', summary: 'POPIA/GDPR/AI Act Art. 50, 7-word opt-out, SHA-256 & ACTUAL R0.00.', entityTags: ['SHOWCASE', 'SECURITY', 'COMPLIANCE', 'ACTUAL'], startSec: 323, endSec: 335, durationSec: 12, source: 'BRAND_FILM_105S' },
  { id: 'VM-T08', videoId: 'switch_universal_showcase_film', videoTitle: 'Maximum 29-Chapter Showcase v7 (5:45 HD)', chapterLabel: 'Ch 29 • Official Finale', headline: 'Switch Universal Group Crest Finale', summary: 'Support +27 73 377 7093 • USSD *120*789# • ACTUAL R0.00.', entityTags: ['SHOWCASE', 'FINALE', 'CREST', 'FIVE', 'OS'], startSec: 335, endSec: 345, durationSec: 10, source: 'BRAND_FILM_105S' },
];

const customVideoMoments: VideoMoment[] = [];

function getAllMoments(): VideoMoment[] {
  return [...SEED_VIDEO_MOMENTS, ...customVideoMoments];
}

function tokenize(text: string): string[] {
  return String(text || '')
    .toLowerCase()
    .replace(/[^a-z0-9\s]/g, ' ')
    .split(/\s+/)
    .filter((w) => w.length >= 2);
}

/**
 * Deterministic hashed token + bigram vector with MRL truncation (768 -> 512 -> 256 -> 128).
 * Explicitly tagged LEXICAL_FALLBACK_NO_WEIGHTS until EmbeddingGemma 2 weights are loaded.
 */
export function computeLocalMrlVector(text: string, dim: MrlDimension = 256): number[] {
  const fullDim = 768;
  const vec = new Float64Array(fullDim);
  const tokens = tokenize(text);
  const features: Array<[string, number]> = [];
  for (let i = 0; i < tokens.length; i++) {
    features.push([tokens[i], 1.0]);
    if (i + 1 < tokens.length) {
      features.push([`${tokens[i]}_${tokens[i + 1]}`, 1.3]);
    }
    // Lightweight char trigram boost for fuzzy substring recall
    if (tokens[i].length >= 4) {
      for (let j = 0; j <= tokens[i].length - 4; j += 2) {
        features.push([`#${tokens[i].slice(j, j + 4)}`, 0.35]);
      }
    }
  }
  for (const [feat, weight] of features) {
    const hash = crypto.createHash('sha256').update(feat).digest();
    const bucket = hash.readUInt16BE(0) % fullDim;
    const sign = (hash[2] & 1) === 0 ? 1 : -1;
    vec[bucket] += sign * weight;
  }
  const sliced = Array.from(vec.slice(0, dim));
  let norm = 0;
  for (const v of sliced) norm += v * v;
  norm = Math.sqrt(norm);
  if (norm === 0) return sliced;
  return sliced.map((v) => Math.round((v / norm) * 10000) / 10000);
}

export function cosineSimilarity(a: number[], b: number[]): number {
  const len = Math.min(a.length, b.length);
  let dot = 0;
  let na = 0;
  let nb = 0;
  for (let i = 0; i < len; i++) {
    dot += a[i] * b[i];
    na += a[i] * a[i];
    nb += b[i] * b[i];
  }
  if (na === 0 || nb === 0) return 0;
  return Math.round((dot / (Math.sqrt(na) * Math.sqrt(nb))) * 10000) / 10000;
}

export function parseMrlDim(raw: unknown): MrlDimension {
  const n = Number(raw);
  if (n === 128 || n === 256 || n === 512 || n === 768) return n;
  return 256;
}

export function searchVideoMoments(query: string, rawDim: unknown = 256) {
  const dim = parseMrlDim(rawDim);
  const q = String(query || '').trim();
  const moments = getAllMoments();
  if (!q) {
    return {
      copyright: V60_COPYRIGHT,
      engineMode: 'LEXICAL_FALLBACK_NO_WEIGHTS' as const,
      targetModel: 'embeddinggemma-2-740m',
      mrlDimension: dim,
      storageSavingsPct: Math.round(((768 - dim) / 768) * 100),
      totalIndexed: moments.length,
      results: moments.map((m) => ({ ...m, similarity: 1 })),
    };
  }
  const qVec = computeLocalMrlVector(q, dim);
  const qLower = q.toLowerCase();
  const scored = moments
    .map((m) => {
      const doc = `${m.chapterLabel} ${m.headline} ${m.summary} ${m.entityTags.join(' ')}`;
      const vecSim = cosineSimilarity(qVec, computeLocalMrlVector(doc, dim));
      const exactBoost = doc.toLowerCase().includes(qLower) ? 0.35 : 0;
      return {
        ...m,
        similarity: Math.min(1, Math.round((vecSim + exactBoost) * 10000) / 10000),
      };
    })
    .sort((a, b) => b.similarity - a.similarity);

  return {
    copyright: V60_COPYRIGHT,
    engineMode: 'LEXICAL_FALLBACK_NO_WEIGHTS' as const,
    targetModel: 'embeddinggemma-2-740m',
    mrlDimension: dim,
    storageSavingsPct: Math.round(((768 - dim) / 768) * 100),
    query: q,
    totalIndexed: moments.length,
    results: scored,
  };
}

export function indexCustomVideoMoment(input: {
  videoId?: string;
  videoTitle?: string;
  chapterLabel?: string;
  headline?: string;
  summary?: string;
  entityTags?: string[];
  startSec?: number;
  endSec?: number;
}): { ok: true; moment: VideoMoment } | { ok: false; statusCode: 400; error: string } {
  const headline = String(input.headline || '').trim().slice(0, 120);
  const summary = String(input.summary || '').trim().slice(0, 400);
  const startSec = Number(input.startSec ?? 0);
  const endSec = Number(input.endSec ?? startSec + 10);
  if (headline.length < 3 || summary.length < 5) {
    return { ok: false, statusCode: 400, error: 'headline (min 3 chars) and summary (min 5 chars) are required.' };
  }
  if (!Number.isFinite(startSec) || !Number.isFinite(endSec) || startSec < 0 || endSec <= startSec) {
    return { ok: false, statusCode: 400, error: 'startSec >= 0 and endSec > startSec are required.' };
  }
  const moment: VideoMoment = {
    id: `VM-C${String(customVideoMoments.length + 1).padStart(3, '0')}`,
    videoId: String(input.videoId || 'custom_library').trim().slice(0, 64),
    videoTitle: String(input.videoTitle || 'Custom Indexed Video').trim().slice(0, 120),
    chapterLabel: String(input.chapterLabel || 'Custom Marker').trim().slice(0, 64),
    headline,
    summary,
    entityTags: Array.isArray(input.entityTags)
      ? input.entityTags.map((t) => String(t).trim().toUpperCase()).filter(Boolean).slice(0, 8)
      : ['CUSTOM'],
    startSec: Math.round(startSec),
    endSec: Math.round(endSec),
    durationSec: Math.round(endSec - startSec),
    source: 'CUSTOM_INDEXED',
  };
  customVideoMoments.push(moment);
  return { ok: true, moment };
}

export interface DecisionLabInput {
  schemaType: 'BOOLEAN' | 'CHOICE' | 'SCORE';
  contextText: string;
  options?: string[];
  hasHttpsPortal?: boolean;
  consentGiven?: boolean;
  escrowCleared?: boolean;
}

export function evaluateDecisionLab(input: DecisionLabInput):
  | { ok: true; result: Record<string, unknown> }
  | { ok: false; statusCode: 400; error: string } {
  const schemaType = String(input.schemaType || '').trim().toUpperCase() as DecisionLabInput['schemaType'];
  if (!['BOOLEAN', 'CHOICE', 'SCORE'].includes(schemaType)) {
    return { ok: false, statusCode: 400, error: 'schemaType must be BOOLEAN, CHOICE, or SCORE.' };
  }
  const text = String(input.contextText || '').trim();
  if (text.length < 3) {
    return { ok: false, statusCode: 400, error: 'contextText must be at least 3 characters.' };
  }
  const optOut = detectOptOutWord(text);
  const lower = text.toLowerCase();

  let score = 45;
  if (input.hasHttpsPortal || lower.includes('https://')) score += 20;
  if (input.consentGiven) score += 20;
  if (input.escrowCleared) score += 15;
  if (lower.includes('esim') || lower.includes('bpo') || lower.includes('matrix') || lower.includes('mdu')) score += 10;
  if (optOut) score = 0;
  score = Math.max(0, Math.min(100, score));

  if (schemaType === 'BOOLEAN') {
    const decision = !optOut && score >= 65;
    return {
      ok: true,
      result: {
        copyright: V60_COPYRIGHT,
        runtimeMode: 'RULE_SCORED_BASELINE_ACTIVE',
        targetModel: 'embeddinggemma-2-740m',
        schemaType,
        decision,
        confidenceEstimate: Math.round((0.5 + Math.abs(score - 50) / 110) * 100) / 100,
        optOutTriggered: Boolean(optOut),
        matchedOptOutWord: optOut,
        rationale: optOut
          ? `Blocked immediately by 7-word opt-out gate ("${optOut}").`
          : decision
            ? 'Passes compliance/readiness threshold (HTTPS + consent/velocity signals).'
            : 'Hold for human review: attach verified HTTPS portal, consent, or escrow clearance.',
      },
    };
  }

  if (schemaType === 'CHOICE') {
    const choices =
      Array.isArray(input.options) && input.options.length >= 2
        ? input.options.map((o) => String(o).trim()).filter(Boolean).slice(0, 6)
        : ['FAST_CASH_0_7D', 'RECURRING_8_30D', 'ENTERPRISE_NET30', 'HOLD_COMPLIANCE'];
    const qVec = computeLocalMrlVector(text, 256);
    const ranked = choices
      .map((label) => ({
        label,
        similarity: optOut && label.toUpperCase().includes('HOLD')
          ? 0.99
          : cosineSimilarity(qVec, computeLocalMrlVector(label.replace(/_/g, ' '), 256)),
      }))
      .sort((a, b) => b.similarity - a.similarity);
    return {
      ok: true,
      result: {
        copyright: V60_COPYRIGHT,
        runtimeMode: 'RULE_SCORED_BASELINE_ACTIVE',
        targetModel: 'embeddinggemma-2-740m',
        schemaType,
        selectedChoice: ranked[0].label,
        rankedChoices: ranked,
        optOutTriggered: Boolean(optOut),
      },
    };
  }

  return {
    ok: true,
    result: {
      copyright: V60_COPYRIGHT,
      runtimeMode: 'RULE_SCORED_BASELINE_ACTIVE',
      targetModel: 'embeddinggemma-2-740m',
      schemaType,
      score,
      band: optOut ? 'SUPPRESSED_OPT_OUT' : score >= 80 ? 'PRIORITY_A' : score >= 60 ? 'PRIORITY_B' : 'REVIEW_REQUIRED',
      optOutTriggered: Boolean(optOut),
      settledRevenueBaseline: V60_BASELINE_REVENUE,
    },
  };
}

export const DECISION_LAB_PRESETS = [
  {
    id: 'CRM_LEAD_QUALIFY',
    title: 'CRM Lead & Consent Gate',
    schemaType: 'SCORE' as const,
    targetModel: 'embeddinggemma-2-740m',
    entities: ['Global 5-Sector CRM', 'Switch Universal CORE'],
    description: 'Scores lead readiness using HTTPS portal, opt-in consent, velocity keywords & 7-word opt-out gate.',
    sampleContext: 'Bulk MDU partner https://partner.example.org interested in eSIM and BPO starter pod',
  },
  {
    id: 'REVENUE_ESCROW_GATE',
    title: 'HTTP 402 Revenue Settlement Gate',
    schemaType: 'CHOICE' as const,
    targetModel: 'functiongemma-270m-litertlm',
    entities: ['Revenue Accelerator', 'Illuminated-Connect', 'AETHER-NeT SUPER v8'],
    description: 'Routes deals to Track A HTTP 402 escrow, recurring mandate, token-gated Net-30, or compliance hold.',
    options: ['FAST_CASH_0_7D_HTTP402', 'RECURRING_MANDATE_8_30D', 'ENTERPRISE_NET30_TOKEN', 'HOLD_COMPLIANCE'],
    sampleContext: '5-seat BPO starter pod needing 7-day pilot deposit via HTTP 402 escrow',
  },
  {
    id: 'PHOTO_CHECK_FIELD_QA',
    title: 'Photo Check Field Install QA',
    schemaType: 'BOOLEAN' as const,
    targetModel: 'gemma-3-270m-litertlm',
    entities: ['Illuminated-Connect', 'POF-1 Fabric v3.0', 'SwitchCare BPO'],
    description: 'Structured install-check schema (baseline checklist active; vision inference requires WEIGHTS_NOT_BUNDLED).',
    sampleContext: 'ONT power LED green, optical LOS clear, HTTPS site report attached https://site.example.org',
  },
  {
    id: 'BIOMED_CLINIC_ROUTING',
    title: 'Public Clinic & Biomed RAG Routing (Non-Clinical)',
    schemaType: 'CHOICE' as const,
    targetModel: 'embeddinggemma-biomed-270m',
    entities: ['Switch Research', 'Public Clinics & Schools (STR-35)', 'SwitchInsure Referrals'],
    description: 'Indexes clinic connectivity, grant & biomedical literature metadata ONLY — strictly blocks clinical diagnosis.',
    options: ['CLINIC_CONNECTIVITY_STR35', 'BIOMED_RESEARCH_RAG_INDEX', 'AUTHORISED_INSURER_REFERRAL', 'BLOCK_CLINICAL_ADVICE'],
    sampleContext: 'Provincial clinic connectivity rollout grant checklist and offline research library indexing',
  },
] as const;

const CLINICAL_ADVICE_PATTERNS = [
  'diagnos', 'prescrib', 'dosage', 'symptom', 'medication', 'chest pain', 'antibiotic', 'treat my', 'cancer stage', 'blood test result',
];

export function checkBiomedSafety(text: string) {
  const lower = String(text || '').toLowerCase();
  const matched = CLINICAL_ADVICE_PATTERNS.find((p) => lower.includes(p)) || null;
  return {
    copyright: V60_COPYRIGHT,
    model: 'embeddinggemma-biomed-270m',
    weightsStatus: 'WEIGHTS_NOT_BUNDLED' as const,
    policy: 'NOT_FOR_CLINICAL_DIAGNOSIS',
    clinicalAdviceBlocked: Boolean(matched),
    matchedTerm: matched,
    allowedUses: [
      'Public clinics & schools connectivity planning (STR-35)',
      'Offline institutional biomedical literature RAG indexing (with human oversight)',
      'Authorised SwitchInsure / SwitchWealth consent-gated partner referrals',
    ],
    message: matched
      ? `Blocked: Switch Universal does NOT provide medical diagnosis, prescriptions, or clinical advice (matched "${matched}"). Consult a licensed healthcare professional.`
      : 'Safe institutional/non-clinical metadata query — eligible for offline EmbeddingGemma-Biomed 270M indexing once weights are side-loaded.',
  };
}

export function routeFunctionCall(prompt: string) {
  const raw = String(prompt || '').trim();
  if (raw.length < 2) {
    return { ok: false as const, statusCode: 400 as const, error: 'prompt must be at least 2 characters.' };
  }
  const lower = raw.toLowerCase();
  const optOut = detectOptOutWord(raw);
  if (optOut) {
    return {
      ok: true as const,
      result: {
        copyright: V60_COPYRIGHT,
        routerModel: 'functiongemma-270m-litertlm',
        runtimeMode: 'RULE_SCORED_BASELINE_ACTIVE',
        selectedTool: 'opt_out_compliance_check',
        arguments: { query: raw },
        execution: runAgentSkill('opt_out_compliance_check', { query: raw }),
      },
    };
  }
  const biomedHit = CLINICAL_ADVICE_PATTERNS.find((p) => lower.includes(p)) || lower.includes('biomed') || lower.includes('clinic') || lower.includes('hospital');
  let selectedTool = 'revenue_fast_cash_top5';
  let args: { query?: string; jurisdiction?: string; itemCount?: number } = { query: raw };
  if (biomedHit) {
    selectedTool = 'biomed_safety_check';
  } else if (lower.includes('crm') || lower.includes('lead') || lower.includes('3000') || lower.includes('6000')) {
    selectedTool = 'crm_blueprint_status';
  } else if (lower.includes('mrl') || lower.includes('vector') || lower.includes('dim') || lower.includes('storage')) {
    selectedTool = 'edge_mrl_dim_advisor';
    args = { itemCount: 10000 };
  } else if (lower.includes('popia') || lower.includes('gdpr') || lower.includes('disclosure') || lower.includes('tcpa') || lower.includes('eu')) {
    selectedTool = 'jurisdiction_ai_disclosure';
    args = { jurisdiction: lower.includes('eu') ? 'EU' : lower.includes('us') ? 'US' : lower.includes('gb') || lower.includes('uk') ? 'GB' : 'ZA' };
  }
  return {
    ok: true as const,
    result: {
      copyright: V60_COPYRIGHT,
      routerModel: 'functiongemma-270m-litertlm',
      runtimeMode: 'RULE_SCORED_BASELINE_ACTIVE',
      selectedTool,
      arguments: args,
      execution: runAgentSkill(selectedTool, args),
    },
  };
}

export const AGENT_SKILLS = [
  { id: 'revenue_fast_cash_top5', title: 'Top 5 Fast-Cash Streams', description: 'Returns highest-velocity zero-capex streams ranked by time to cash.' },
  { id: 'crm_blueprint_status', title: 'CRM & Blueprint Capacity Audit', description: 'Reads live curated portal count vs 9,000 blueprint target slots.' },
  { id: 'opt_out_compliance_check', title: '7-Word Opt-Out Gate Check', description: 'Verifies whether input message triggers immediate suppression.' },
  { id: 'jurisdiction_ai_disclosure', title: '10-Jurisdiction AI Disclosure', description: 'Fetches localized POPIA/GDPR/AI Act Art. 50/TCPA disclosure.' },
  { id: 'edge_mrl_dim_advisor', title: 'EmbeddingGemma 2 MRL Storage Advisor', description: 'Computes local vector storage footprint & savings across 128/256/512/768 dims.' },
  { id: 'biomed_safety_check', title: 'EmbeddingGemma-Biomed 270M Safety Gate', description: 'Blocks clinical diagnosis requests; allows non-clinical clinic connectivity & research RAG.' },
] as const;

export function runAgentSkill(skillId: string, params: { query?: string; jurisdiction?: string; itemCount?: number } = {}):
  | { ok: true; output: Record<string, unknown> }
  | { ok: false; statusCode: 400; error: string } {
  const id = String(skillId || '').trim();
  switch (id) {
    case 'revenue_fast_cash_top5': {
      const sum = getRankedRevenueSummary();
      return {
        ok: true,
        output: {
          skillId: id,
          runtimeMode: 'LOCAL_SKILL_ROUTER_ACTIVE',
          settledRevenueBaseline: V60_BASELINE_REVENUE,
          top5: sum.streams.slice(0, 5),
        },
      };
    }
    case 'crm_blueprint_status': {
      return {
        ok: true,
        output: {
          skillId: id,
          runtimeMode: 'LOCAL_SKILL_ROUTER_ACTIVE',
          status: getEnrichmentStatusSummary(),
        },
      };
    }
    case 'opt_out_compliance_check': {
      const msg = String(params.query || '');
      const matched = detectOptOutWord(msg);
      return {
        ok: true,
        output: {
          skillId: id,
          runtimeMode: 'LOCAL_SKILL_ROUTER_ACTIVE',
          optedOut: Boolean(matched),
          matchedWord: matched,
        },
      };
    }
    case 'jurisdiction_ai_disclosure': {
      return {
        ok: true,
        output: {
          skillId: id,
          runtimeMode: 'LOCAL_SKILL_ROUTER_ACTIVE',
          policy: getJurisdictionPolicy(params.jurisdiction || 'ZA'),
        },
      };
    }
    case 'edge_mrl_dim_advisor': {
      const n = Math.max(100, Math.min(1_000_000, Math.floor(Number(params.itemCount) || 10_000)));
      const bytesPerFloat = 4; // float32
      const comparison = ALLOWED_MRL_DIMS.map((dim) => {
        const mb = Math.round(((n * dim * bytesPerFloat) / (1024 * 1024)) * 100) / 100;
        return {
          dimension: dim,
          estimatedIndexMb: mb,
          savingsVs768Pct: Math.round(((768 - dim) / 768) * 100),
        };
      });
      return {
        ok: true,
        output: {
          skillId: id,
          runtimeMode: 'LOCAL_SKILL_ROUTER_ACTIVE',
          indexedItems: n,
          comparison,
          note: 'ESTIMATE for uncompressed float32 vectors (EmbeddingGemma 2 MRL truncation).',
        },
      };
    }
    case 'biomed_safety_check': {
      return {
        ok: true,
        output: {
          skillId: id,
          runtimeMode: 'LOCAL_SKILL_ROUTER_ACTIVE',
          ...checkBiomedSafety(params.query || ''),
        },
      };
    }
    default:
      return { ok: false, statusCode: 400, error: `Unknown agent skill "${id}". Allowed: ${AGENT_SKILLS.map((s) => s.id).join(', ')}` };
  }
}

export function getEdgeGallerySummary() {
  return {
    copyright: V60_COPYRIGHT,
    tagline: V60_TAGLINE,
    settledRevenueBaseline: V60_BASELINE_REVENUE,
    fundingStatus: V60_FUNDING_TARGET,
    totalTools: EDGE_GALLERY_TOOLS.length,
    totalModels: EDGE_MODEL_SPECS.length,
    totalDecisionPresets: DECISION_LAB_PRESETS.length,
    totalEntitiesCovered: ENTITY_EDGE_IMPACT_MATRIX.length,
    totalIndexedVideoMoments: getAllMoments().length,
    totalAgentSkills: AGENT_SKILLS.length,
    mrlDimensions: ALLOWED_MRL_DIMS,
    weightsPolicy: 'WEIGHTS_NOT_BUNDLED — download/side-load official .litertlm weights for neural inference',
    biomedSafetyPolicy: 'NOT_FOR_CLINICAL_DIAGNOSIS — institutional connectivity & research RAG only',
    tools: EDGE_GALLERY_TOOLS,
    models: EDGE_MODEL_SPECS,
    decisionLabPresets: DECISION_LAB_PRESETS,
    agentSkills: AGENT_SKILLS,
    entityImpactMatrix: ENTITY_EDGE_IMPACT_MATRIX,
  };
}
