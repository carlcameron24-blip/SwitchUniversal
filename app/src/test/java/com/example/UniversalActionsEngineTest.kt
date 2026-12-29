package com.example

import com.example.switchuniversal.data.ai.UniversalActionsEngine
import com.example.switchuniversal.data.ai.UniversalActionsEngine.EnterpriseRole
import com.example.switchuniversal.data.ai.UniversalActionsEngine.ExecutionStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class UniversalActionsEngineTest {

    @Before
    fun setUp() {
        UniversalActionsEngine.clearIdempotencyCacheForTests()
    }

    @Test
    fun `exposes 17 typed actions, 10 enterprise roles and governance baseline`() {
        assertEquals(17, UniversalActionsEngine.actionRegistry.size)
        assertEquals(10, EnterpriseRole.entries.size)
        assertEquals("ACTUAL R0.00", UniversalActionsEngine.ACTUAL_SETTLED_BASELINE)
        assertEquals("WEIGHTS_NOT_BUNDLED", UniversalActionsEngine.WEIGHTS_STATUS)
        assertEquals(
            "© 2026 Switch Universal Connect Integrated (Pty) Ltd",
            UniversalActionsEngine.COPYRIGHT
        )
    }

    @Test
    fun `interpretPrompt maps natural language phrases to exact action codes`() {
        assertNull(UniversalActionsEngine.interpretPrompt("a"))
        assertEquals("device.flashlight.disable", UniversalActionsEngine.interpretPrompt("turn torch off")?.actionCode)
        assertEquals("device.flashlight.enable", UniversalActionsEngine.interpretPrompt("enable flashlight")?.actionCode)
        assertEquals("media.video.moment.search", UniversalActionsEngine.interpretPrompt("search video moments")?.actionCode)
        assertEquals("network.incident.create", UniversalActionsEngine.interpretPrompt("create outage incident")?.actionCode)
        assertEquals("research.search", UniversalActionsEngine.interpretPrompt("LiFi IEEE research")?.actionCode)
        assertEquals("device.volume.set", UniversalActionsEngine.interpretPrompt("adjust volume")?.actionCode)
        assertEquals("app.support.ticket.create", UniversalActionsEngine.interpretPrompt("open support ticket")?.actionCode)
    }

    @Test
    fun `enforces RBAC denial for unauthorised roles`() {
        val result = UniversalActionsEngine.evaluateExecution(
            actionCode = "research.search",
            role = EnterpriseRole.PARTNER_ADMIN,
            params = mapOf("query" to "802.11bb"),
            idempotencyKey = "idem-partner-denied-1"
        )
        assertEquals(ExecutionStatus.REJECTED_PERMISSION, result.status)
        assertTrue(result.dryRunOnly)
        assertFalse(result.replayed)
    }

    @Test
    fun `validates required params and device volume bounds`() {
        val missing = UniversalActionsEngine.evaluateExecution(
            actionCode = "device.volume.set",
            role = EnterpriseRole.CUSTOMER,
            params = emptyMap(),
            idempotencyKey = "idem-vol-missing"
        )
        assertEquals(ExecutionStatus.INVALID_REQUEST, missing.status)

        val outOfRange = UniversalActionsEngine.evaluateExecution(
            actionCode = "device.volume.set",
            role = EnterpriseRole.CUSTOMER,
            params = mapOf("levelPct" to "150"),
            idempotencyKey = "idem-vol-bounds"
        )
        assertEquals(ExecutionStatus.INVALID_REQUEST, outOfRange.status)

        val unknown = UniversalActionsEngine.evaluateExecution(
            actionCode = "unknown.action",
            role = EnterpriseRole.GROUP_SUPER_ADMIN,
            params = emptyMap(),
            idempotencyKey = "idem-unknown"
        )
        assertEquals(ExecutionStatus.INVALID_REQUEST, unknown.status)
    }

    @Test
    fun `blocks disconnected hardware and external adapters honestly`() {
        val blockedHw = UniversalActionsEngine.evaluateExecution(
            actionCode = "device.flashlight.enable",
            role = EnterpriseRole.CUSTOMER,
            params = emptyMap(),
            idempotencyKey = "idem-hw-blocked",
            hardwareAvailable = false
        )
        assertEquals(ExecutionStatus.BLOCKED_UNCONNECTED, blockedHw.status)

        val allowedHw = UniversalActionsEngine.evaluateExecution(
            actionCode = "device.flashlight.enable",
            role = EnterpriseRole.CUSTOMER,
            params = emptyMap(),
            idempotencyKey = "idem-hw-active",
            hardwareAvailable = true
        )
        assertEquals(ExecutionStatus.EXECUTED, allowedHw.status)
    }

    @Test
    fun `enforces human approval gate and replays idempotent requests`() {
        val first = UniversalActionsEngine.evaluateExecution(
            actionCode = "network.incident.create",
            role = EnterpriseRole.OPERATIONS_MANAGER,
            params = mapOf("title" to "Backhaul check", "severity" to "P2"),
            idempotencyKey = "idem-incident-001"
        )
        assertEquals(ExecutionStatus.AWAITING_APPROVAL, first.status)
        assertTrue(first.dryRunOnly)
        assertFalse(first.replayed)

        val replay = UniversalActionsEngine.evaluateExecution(
            actionCode = "network.incident.create",
            role = EnterpriseRole.OPERATIONS_MANAGER,
            params = mapOf("title" to "Backhaul check", "severity" to "P2"),
            idempotencyKey = "idem-incident-001"
        )
        assertEquals(ExecutionStatus.AWAITING_APPROVAL, replay.status)
        assertTrue(replay.replayed)

        val dryRunTicket = UniversalActionsEngine.evaluateExecution(
            actionCode = "app.support.ticket.create",
            role = EnterpriseRole.SUPPORT_AGENT,
            params = mapOf("subject" to "ONT LOS alert"),
            idempotencyKey = "idem-ticket-001"
        )
        assertEquals(ExecutionStatus.DRY_RUN_COMPLETED, dryRunTicket.status)
        assertNotNull(dryRunTicket.message)
    }
}
