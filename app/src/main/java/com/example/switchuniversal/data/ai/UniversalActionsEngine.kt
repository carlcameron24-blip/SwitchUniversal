package com.example.switchuniversal.data.ai

/**
 * Switch Universal Group — Universal Actions Engine (Android Mirror)
 * Part 6 of Enterprise Blueprint.
 *
 * - Strictly enforces 10-role RBAC, approval gates, idempotency keys,
 *   DRY_RUN_ONLY defaults, and honest hardware capability boundaries.
 * - Never simulates successful execution for disconnected adapters/hardware.
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */
object UniversalActionsEngine {

    const val COPYRIGHT = "© 2026 Switch Universal Connect Integrated (Pty) Ltd"
    const val ACTUAL_SETTLED_BASELINE = "ACTUAL R0.00"
    const val WEIGHTS_STATUS = "WEIGHTS_NOT_BUNDLED"

    enum class EnterpriseRole {
        GROUP_SUPER_ADMIN,
        GROUP_ADMIN,
        SUBSIDIARY_ADMIN,
        OPERATIONS_MANAGER,
        FINANCE_MANAGER,
        SUPPORT_AGENT,
        PARTNER_ADMIN,
        PROVIDER_USER,
        CUSTOMER,
        READ_ONLY_AUDITOR
    }

    enum class ExecutionTarget {
        BACKEND_API,
        ANDROID_LOCAL_API,
        EXTERNAL_ADAPTER
    }

    enum class ExecutionStatus {
        AWAITING_APPROVAL,
        EXECUTED,
        DRY_RUN_COMPLETED,
        BLOCKED_UNCONNECTED,
        REJECTED_PERMISSION,
        INVALID_REQUEST
    }

    data class ActionSpec(
        val actionCode: String,
        val domain: String,
        val target: ExecutionTarget,
        val requiredRoles: Set<EnterpriseRole>,
        val requiresApproval: Boolean,
        val dryRunOnlyDefault: Boolean,
        val requiredParams: List<String> = emptyList()
    )

    data class ExecutionResult(
        val actionCode: String,
        val status: ExecutionStatus,
        val idempotencyKey: String,
        val replayed: Boolean,
        val dryRunOnly: Boolean,
        val message: String
    )

    private val allRoles = EnterpriseRole.entries.toSet()
    private val staffRoles = setOf(
        EnterpriseRole.GROUP_SUPER_ADMIN,
        EnterpriseRole.GROUP_ADMIN,
        EnterpriseRole.SUBSIDIARY_ADMIN,
        EnterpriseRole.OPERATIONS_MANAGER,
        EnterpriseRole.FINANCE_MANAGER,
        EnterpriseRole.SUPPORT_AGENT
    )
    private val opsRoles = setOf(
        EnterpriseRole.GROUP_SUPER_ADMIN,
        EnterpriseRole.GROUP_ADMIN,
        EnterpriseRole.SUBSIDIARY_ADMIN,
        EnterpriseRole.OPERATIONS_MANAGER
    )

    val actionRegistry: List<ActionSpec> = listOf(
        ActionSpec("device.flashlight.enable", "DEVICE", ExecutionTarget.ANDROID_LOCAL_API, allRoles, false, false),
        ActionSpec("device.flashlight.disable", "DEVICE", ExecutionTarget.ANDROID_LOCAL_API, allRoles, false, false),
        ActionSpec("device.volume.set", "DEVICE", ExecutionTarget.ANDROID_LOCAL_API, allRoles, false, false, listOf("levelPct")),
        ActionSpec("device.calendar.create", "DEVICE", ExecutionTarget.ANDROID_LOCAL_API, allRoles, true, true, listOf("title", "startIso")),
        ActionSpec("device.contacts.create", "DEVICE", ExecutionTarget.ANDROID_LOCAL_API, allRoles, true, true, listOf("displayName")),
        ActionSpec("app.dashboard.open", "APP", ExecutionTarget.BACKEND_API, allRoles, false, false, listOf("route")),
        ActionSpec("app.customer.search", "CRM", ExecutionTarget.BACKEND_API, staffRoles, false, false, listOf("query")),
        ActionSpec(
            "app.support.ticket.create",
            "SUPPORT",
            ExecutionTarget.BACKEND_API,
            setOf(EnterpriseRole.GROUP_SUPER_ADMIN, EnterpriseRole.GROUP_ADMIN, EnterpriseRole.SUBSIDIARY_ADMIN, EnterpriseRole.OPERATIONS_MANAGER, EnterpriseRole.SUPPORT_AGENT, EnterpriseRole.CUSTOMER),
            false,
            true,
            listOf("subject")
        ),
        ActionSpec(
            "app.report.create",
            "REPORTING",
            ExecutionTarget.BACKEND_API,
            setOf(EnterpriseRole.GROUP_SUPER_ADMIN, EnterpriseRole.GROUP_ADMIN, EnterpriseRole.SUBSIDIARY_ADMIN, EnterpriseRole.OPERATIONS_MANAGER, EnterpriseRole.FINANCE_MANAGER, EnterpriseRole.READ_ONLY_AUDITOR),
            true,
            true,
            listOf("reportType")
        ),
        ActionSpec("network.status.check", "NETWORK", ExecutionTarget.BACKEND_API, opsRoles + EnterpriseRole.PROVIDER_USER + EnterpriseRole.READ_ONLY_AUDITOR, false, false),
        ActionSpec("network.diagnostics.run", "NETWORK", ExecutionTarget.EXTERNAL_ADAPTER, opsRoles, true, true, listOf("targetNode")),
        ActionSpec("network.incident.create", "NETWORK", ExecutionTarget.BACKEND_API, opsRoles + EnterpriseRole.SUPPORT_AGENT, true, true, listOf("title", "severity")),
        ActionSpec("marketplace.listings.search", "MARKETPLACE", ExecutionTarget.BACKEND_API, allRoles, false, false, listOf("query")),
        ActionSpec("wealth.dashboard.open", "WEALTH", ExecutionTarget.BACKEND_API, allRoles, false, false),
        ActionSpec("voyage.destination.search", "VOYAGE", ExecutionTarget.BACKEND_API, allRoles, false, false, listOf("query")),
        ActionSpec(
            "research.search",
            "RESEARCH",
            ExecutionTarget.BACKEND_API,
            opsRoles + EnterpriseRole.READ_ONLY_AUDITOR,
            false,
            false,
            listOf("query")
        ),
        ActionSpec("media.video.moment.search", "MEDIA", ExecutionTarget.BACKEND_API, allRoles, false, false, listOf("query"))
    )

    private val registryMap = actionRegistry.associateBy { it.actionCode }
    private val seenIdempotencyKeys = mutableMapOf<String, ExecutionResult>()

    fun interpretPrompt(prompt: String): ActionSpec? {
        val lower = prompt.trim().lowercase()
        if (lower.length < 2) return null
        val code = when {
            lower.contains("flashlight") || lower.contains("torch") ->
                if (lower.contains("off") || lower.contains("disable")) "device.flashlight.disable" else "device.flashlight.enable"
            lower.contains("volume") -> "device.volume.set"
            lower.contains("calendar") -> "device.calendar.create"
            lower.contains("contact") -> "device.contacts.create"
            lower.contains("video") || lower.contains("moment") || lower.contains("film") -> "media.video.moment.search"
            lower.contains("incident") || lower.contains("outage") -> "network.incident.create"
            lower.contains("diagnostic") -> "network.diagnostics.run"
            lower.contains("network") || lower.contains("status") -> "network.status.check"
            lower.contains("ticket") || lower.contains("support") -> "app.support.ticket.create"
            lower.contains("customer") || lower.contains("lead") -> "app.customer.search"
            lower.contains("report") -> "app.report.create"
            lower.contains("market") -> "marketplace.listings.search"
            lower.contains("wealth") -> "wealth.dashboard.open"
            lower.contains("travel") || lower.contains("voyage") -> "voyage.destination.search"
            lower.contains("research") || lower.contains("lifi") -> "research.search"
            else -> "app.dashboard.open"
        }
        return registryMap[code]
    }

    fun evaluateExecution(
        actionCode: String,
        role: EnterpriseRole,
        params: Map<String, String>,
        idempotencyKey: String,
        hardwareAvailable: Boolean = false
    ): ExecutionResult {
        val spec = registryMap[actionCode]
            ?: return ExecutionResult(actionCode, ExecutionStatus.INVALID_REQUEST, idempotencyKey, false, true, "Unknown actionCode.")

        if (!spec.requiredRoles.contains(role)) {
            return ExecutionResult(actionCode, ExecutionStatus.REJECTED_PERMISSION, idempotencyKey, false, true, "Role $role is not authorised for $actionCode.")
        }

        val missing = spec.requiredParams.filter { params[it].isNullOrBlank() }
        if (missing.isNotEmpty()) {
            return ExecutionResult(actionCode, ExecutionStatus.INVALID_REQUEST, idempotencyKey, false, true, "Missing required params: ${missing.joinToString(", ")}")
        }

        if (actionCode == "device.volume.set") {
            val pct = params["levelPct"]?.toIntOrNull()
            if (pct == null || pct !in 0..100) {
                return ExecutionResult(actionCode, ExecutionStatus.INVALID_REQUEST, idempotencyKey, false, true, "levelPct must be between 0 and 100.")
            }
        }

        seenIdempotencyKeys[idempotencyKey]?.let {
            return it.copy(replayed = true)
        }

        val result = when {
            spec.requiresApproval -> ExecutionResult(
                actionCode, ExecutionStatus.AWAITING_APPROVAL, idempotencyKey, false, true,
                "Action staged and awaiting explicit human approval."
            )
            spec.target == ExecutionTarget.EXTERNAL_ADAPTER -> ExecutionResult(
                actionCode, ExecutionStatus.BLOCKED_UNCONNECTED, idempotencyKey, false, true,
                "External adapter not connected (no simulated success)."
            )
            spec.target == ExecutionTarget.ANDROID_LOCAL_API && !hardwareAvailable -> ExecutionResult(
                actionCode, ExecutionStatus.BLOCKED_UNCONNECTED, idempotencyKey, false, true,
                "Android hardware/permission not active in this runtime context."
            )
            spec.dryRunOnlyDefault -> ExecutionResult(
                actionCode, ExecutionStatus.DRY_RUN_COMPLETED, idempotencyKey, false, true,
                "Completed in DRY_RUN_ONLY mode pending live backend verification."
            )
            else -> ExecutionResult(
                actionCode, ExecutionStatus.EXECUTED, idempotencyKey, false, false,
                "Validated and dispatched safely."
            )
        }

        seenIdempotencyKeys[idempotencyKey] = result
        return result
    }

    fun clearIdempotencyCacheForTests() {
        seenIdempotencyKeys.clear()
    }
}
