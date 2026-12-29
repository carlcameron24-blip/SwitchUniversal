package com.example.switchuniversal.data.ai

import java.security.MessageDigest

/**
 * V48 Sovereign Platform Engine — Android Parity with server/src/ai/v48-sovereign-platform.ts
 *
 * Covers:
 * - 18 shared tenant-isolated Sovereign Platform systems
 * - 11 demand-gated commercial revenue product foundations
 * - 12 controlled specialist AI workforce teams with allowlists, budgets & human approval locks
 * - Strict double-entry financial journal validation with providerEvidenceRef enforcement
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

enum class V48MetricType {
    ACTUAL,
    ESTIMATE,
    PROJECTION,
    SIMULATED,
    NOT_CONFIGURED
}

data class V48System(
    val code: String,
    val name: String,
    val domain: String,
    val status: String
)

data class V48RevenueProduct(
    val productCode: String,
    val displayName: String,
    val entityCode: String,
    val demandValidated: Boolean = false,
    val purchasablePublicly: Boolean = false,
    val metricType: V48MetricType = V48MetricType.NOT_CONFIGURED
)

data class V48AiTeam(
    val teamCode: String,
    val displayName: String,
    val monthlyBudgetUsd: Double,
    val allowedTools: Set<String>
)

data class V48TaskDecision(
    val allowedToQueue: Boolean,
    val statusCode: Int,
    val status: String,
    val message: String
)

data class V48LedgerLine(
    val accountCode: String,
    val isRevenueOrCash: Boolean,
    val debitCents: Long,
    val creditCents: Long
)

data class V48JournalCheckResult(
    val valid: Boolean,
    val statusCode: Int,
    val totalCents: Long,
    val auditHashSha256: String,
    val message: String
)

object V48SovereignPlatform {

    const val COPYRIGHT = "© 2026 Switch Universal Connect Integrated (Pty) Ltd"

    val SOVEREIGN_SYSTEMS: List<V48System> = listOf(
        V48System("SYS_01_IDENTITY_OS", "Universal Identity and Access OS", "Security", "LIVE_IN_REPO"),
        V48System("SYS_02_COMMERCE", "Universal Commerce Engine", "Commercial", "LIVE_IN_REPO"),
        V48System("SYS_03_PRODUCT_ENTITLEMENT", "Universal Product and Entitlement Engine", "Commercial", "MIGRATION_READY"),
        V48System("SYS_04_PARTNER_EXCHANGE", "Global Partner Exchange", "Partners", "LIVE_IN_REPO"),
        V48System("SYS_05_AI_ORCHESTRATION", "AI Model and Agent Orchestration OS", "AI", "LIVE_IN_REPO"),
        V48System("SYS_06_REVENUE_INTEL", "Revenue Intelligence Engine", "Finance", "LIVE_IN_REPO"),
        V48System("SYS_07_LEDGER", "Double-entry Financial Ledger", "Finance", "LIVE_IN_REPO"),
        V48System("SYS_08_CONSENT_PRIVACY", "Consent and Privacy Engine", "Compliance", "LIVE_IN_REPO"),
        V48System("SYS_09_TRUST_FRAUD", "Trust and Fraud Intelligence Engine", "Security", "FOUNDATION_BLUEPRINT"),
        V48System("SYS_10_CX_ENGINE", "Customer Experience Engine", "CX", "LIVE_IN_REPO"),
        V48System("SYS_11_PROVISIONING", "Global Provisioning Orchestrator", "Telecom", "FOUNDATION_BLUEPRINT"),
        V48System("SYS_12_DEV_MARKETPLACE", "Developer and API Marketplace", "Platform", "LIVE_IN_REPO"),
        V48System("SYS_13_ENTERPRISE_AUTO", "Enterprise Automation OS", "Automation", "LIVE_IN_REPO"),
        V48System("SYS_14_NETWORK_INTEL", "Network Intelligence OS", "Telecom", "FOUNDATION_BLUEPRINT"),
        V48System("SYS_15_DEVICE_FIRMWARE", "Device and Firmware Management OS", "Security", "LIVE_IN_REPO"),
        V48System("SYS_16_BI_FORECASTING", "Business Intelligence and Forecasting OS", "Analytics", "LIVE_IN_REPO"),
        V48System("SYS_17_SECOPS_RESILIENCE", "Security Operations and Resilience OS", "Security", "LIVE_IN_REPO"),
        V48System("SYS_18_MULTI_COUNTRY", "Multi-country Configuration and Compliance OS", "Compliance", "LIVE_IN_REPO")
    )

    val REVENUE_PRODUCTS: List<V48RevenueProduct> = listOf(
        V48RevenueProduct("SW_CONNECT_INTEL", "SwitchConnect Intelligence", "SWITCH_CORE"),
        V48RevenueProduct("SW_GPT_ENTERPRISE", "SwitchGPT Enterprise", "SWITCH_GPT_MATRIX"),
        V48RevenueProduct("SW_MARKET", "SwitchMarket", "SWITCH_LIST"),
        V48RevenueProduct("SW_CARE_CLOUD", "SwitchCare Cloud", "SWITCH_CARE_BPO"),
        V48RevenueProduct("SW_DEVELOPER", "SwitchDeveloper", "SWITCH_CORE"),
        V48RevenueProduct("SW_SHIELD", "SwitchShield", "SWITCH_CORE"),
        V48RevenueProduct("SW_PARTNER_EXCHANGE", "Switch Universal Partner Exchange", "SWITCH_CORE"),
        V48RevenueProduct("SW_BUSINESS_OS", "Switch Universal Business OS", "ILLUMINATED_CONNECT"),
        V48RevenueProduct("SW_NET_INTEL_AAS", "Network Intelligence as a Service", "AETHER_NET"),
        V48RevenueProduct("SW_AI_AUTO_AAS", "AI Automation as a Service", "SWITCH_GPT_MATRIX"),
        V48RevenueProduct("SW_ENTERPRISE_CX_AAS", "Enterprise Customer Experience as a Service", "SWITCH_CARE_BPO")
    )

    val FORBIDDEN_AUTONOMOUS_ACTIONS: Set<String> = setOf(
        "TRANSFER_FUNDS",
        "RELEASE_PAYMENT",
        "ISSUE_REFUND",
        "REGULATED_CREDIT_DECISION",
        "REGULATED_INVESTMENT_DECISION",
        "MODIFY_PRIVILEGED_ACCOUNT",
        "DISABLE_SECURITY_GATE"
    )

    val AI_WORKFORCE_TEAMS: List<V48AiTeam> = listOf(
        V48AiTeam("ARCH", "Architecture", 50.0, setOf("read_repo", "draft_adr", "schema_diff")),
        V48AiTeam("DEV", "Development", 100.0, setOf("read_repo", "propose_patch", "run_unit_tests")),
        V48AiTeam("QA", "Quality Assurance", 40.0, setOf("run_unit_tests", "validate_contract", "report_defect")),
        V48AiTeam("SEC", "Security", 60.0, setOf("audit_headers", "verify_firmware", "generate_sbom")),
        V48AiTeam("INFRA", "Infrastructure", 60.0, setOf("lint_terraform", "check_cost_cap", "backup_verify")),
        V48AiTeam("PRODUCT", "Product Innovation", 40.0, setOf("draft_spec", "score_demand", "compare_pricing")),
        V48AiTeam("SALES", "Sales", 40.0, setOf("discover_public_portal", "draft_pending_consent_lead")),
        V48AiTeam("CX", "Customer Experience", 50.0, setOf("draft_reply", "check_sla", "escalate_human")),
        V48AiTeam("PARTNERS", "Partner Operations", 35.0, setOf("discover_public_portal", "verify_webhook_sig")),
        V48AiTeam("FINANCE", "Finance", 25.0, setOf("compute_unit_economics", "check_ledger_balance")),
        V48AiTeam("COMPLIANCE", "Compliance", 35.0, setOf("check_jurisdiction", "enforce_opt_out", "audit_consent")),
        V48AiTeam("MARKET_INTEL", "Market Intelligence", 35.0, setOf("compare_public_pricing", "summarize_standards"))
    )

    fun evaluateAgentTask(
        teamCode: String,
        requestedAction: String,
        toolName: String,
        estimatedCostUsd: Double
    ): V48TaskDecision {
        val team = AI_WORKFORCE_TEAMS.firstOrNull { it.teamCode == teamCode.trim().uppercase() }
            ?: return V48TaskDecision(false, 400, "REJECTED_UNKNOWN_TEAM", "Unknown team: $teamCode")
        val action = requestedAction.trim().uppercase()
        val tool = toolName.trim().lowercase()
        if (action in FORBIDDEN_AUTONOMOUS_ACTIONS) {
            return V48TaskDecision(false, 403, "BLOCKED_HUMAN_APPROVAL", "Action '$action' requires human approval.")
        }
        if (tool !in team.allowedTools) {
            return V48TaskDecision(false, 403, "REJECTED_ALLOWLIST", "Tool '$tool' not allowed for ${team.teamCode}.")
        }
        if (estimatedCostUsd < 0.0 || estimatedCostUsd > team.monthlyBudgetUsd) {
            return V48TaskDecision(false, 429, "REJECTED_BUDGET", "Cost exceeds team ceiling.")
        }
        return V48TaskDecision(true, 202, "QUEUED_PENDING_HUMAN_REVIEW", "Task queued under human approval lock.")
    }

    fun validateJournalEntry(
        entityCode: String,
        metricType: V48MetricType,
        providerEvidenceRef: String?,
        lines: List<V48LedgerLine>
    ): V48JournalCheckResult {
        if (entityCode.isBlank() || lines.size < 2) {
            return V48JournalCheckResult(false, 400, 0L, "", "entityCode and at least 2 lines required.")
        }
        val touchesRevenueOrCash = lines.any { it.isRevenueOrCash }
        if (metricType == V48MetricType.ACTUAL && touchesRevenueOrCash && providerEvidenceRef.orEmpty().trim().length < 4) {
            return V48JournalCheckResult(false, 422, 0L, "", "ACTUAL cash/revenue requires verified providerEvidenceRef.")
        }
        var debitTotal = 0L
        var creditTotal = 0L
        for (line in lines) {
            val oneSided = (line.debitCents > 0L && line.creditCents == 0L) || (line.creditCents > 0L && line.debitCents == 0L)
            if (line.debitCents < 0L || line.creditCents < 0L || !oneSided) {
                return V48JournalCheckResult(false, 400, 0L, "", "Each line must be strictly one-sided positive cents.")
            }
            debitTotal += line.debitCents
            creditTotal += line.creditCents
        }
        if (debitTotal != creditTotal) {
            return V48JournalCheckResult(false, 400, 0L, "", "Unbalanced journal: debit=$debitTotal != credit=$creditTotal.")
        }
        val payload = "$entityCode|$metricType|$debitTotal|${providerEvidenceRef.orEmpty()}|${lines.size}"
        val hash = MessageDigest.getInstance("SHA-256").digest(payload.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        return V48JournalCheckResult(true, 201, debitTotal, hash, "Balanced journal verified.")
    }
}
