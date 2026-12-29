/**
 * SWITCH UNIVERSAL GROUP — INTERNATIONAL FUNDING & INVESTMENT COMMAND CENTRE ROUTES
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyPluginAsync } from 'fastify';
import {
  addInvestorLead,
  allocateExpenseLine,
  build18MonthModel,
  buildMonth1SimultaneousPlan,
  FUNDING_TARGET_SUMMARY,
  getTotalAllocatedZar,
  INVESTOR_PIPELINE_STAGES,
  listExpenseAllocations,
  listInvestorLeads,
  listReadinessItems,
  READINESS_STATES,
  updateReadinessItem,
  type ForecastScenario,
  type FundingReadinessState,
  type InvestorPipelineStage,
} from '../ai/funding-command-centre.js';

export const fundingRoutes: FastifyPluginAsync = async (fastify) => {
  fastify.get('/api/v1/funding/summary', async (_req, reply) => {
    return reply.send({
      ...FUNDING_TARGET_SUMMARY,
      totalAllocatedZar: getTotalAllocatedZar(),
      readinessStates: READINESS_STATES,
      readinessItems: listReadinessItems(),
      investorPipelineStages: INVESTOR_PIPELINE_STAGES,
      investorLeads: listInvestorLeads(),
      allocations: listExpenseAllocations(),
    });
  });

  fastify.patch<{
    Params: { itemId: string };
    Body: { state: FundingReadinessState; evidenceRef?: string };
  }>('/api/v1/funding/readiness/:itemId', async (req, reply) => {
    const result = updateReadinessItem(req.params.itemId, req.body?.state, req.body?.evidenceRef);
    return reply.status(result.statusCode).send(result);
  });

  fastify.post<{
    Body: {
      expenseLineId: string;
      description: string;
      sourceTranche: 'SEDFA_BLENDED' | 'PRIVATE_INVESTMENT' | 'EQUIPMENT_SPONSORSHIP';
      amountZar: number;
    };
  }>('/api/v1/funding/allocations', async (req, reply) => {
    const result = allocateExpenseLine(req.body);
    return reply.status(result.statusCode).send(result);
  });

  fastify.post<{
    Body: {
      organization: string;
      stage?: InvestorPipelineStage;
      targetTranche?: 'SEDFA_BLENDED' | 'PRIVATE_INVESTMENT' | 'EQUIPMENT_SPONSORSHIP';
      verbalInterestOnly?: boolean;
      committedZar?: number;
      notes?: string;
    };
  }>('/api/v1/funding/investors', async (req, reply) => {
    const result = addInvestorLead(req.body);
    return reply.status(result.statusCode).send(result);
  });

  fastify.get<{
    Querystring: { scenario?: string; burn?: string; adds?: string; arpu?: string };
  }>('/api/v1/funding/model-18m', async (req, reply) => {
    const rawSc = (req.query?.scenario || 'BASE').trim().toUpperCase();
    const scenario: ForecastScenario =
      rawSc === 'CONSERVATIVE' || rawSc === 'UPSIDE' ? rawSc : 'BASE';
    return reply.send(
      build18MonthModel({
        scenario,
        startingMonthlyBurnZar: req.query?.burn ? Number(req.query.burn) : undefined,
        monthlyNewCustomers: req.query?.adds ? Number(req.query.adds) : undefined,
        arpuZar: req.query?.arpu ? Number(req.query.arpu) : undefined,
      })
    );
  });

  fastify.get<{
    Querystring: { scenario?: string; burn?: string; tracks?: string };
  }>('/api/v1/funding/month1-simultaneous', async (req, reply) => {
    const rawSc = (req.query?.scenario || 'BASE').trim().toUpperCase();
    const scenario: ForecastScenario =
      rawSc === 'CONSERVATIVE' || rawSc === 'UPSIDE' ? rawSc : 'BASE';
    const enabledTrackIds = req.query?.tracks
      ? req.query.tracks
          .split(',')
          .map((s) => s.trim())
          .filter(Boolean)
      : undefined;
    return reply.send(
      buildMonth1SimultaneousPlan({
        scenario,
        monthlyBurnZar: req.query?.burn ? Number(req.query.burn) : undefined,
        enabledTrackIds,
      })
    );
  });
};
