package com.example.switchuniversal.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.switchuniversal.data.repository.EscrowActivationResult
import com.example.switchuniversal.data.repository.SovereignComplianceCatalog
import com.example.switchuniversal.data.repository.SovereignSkuGroup
import com.example.switchuniversal.ui.components.GovernanceFooterNotice
import com.example.ui.theme.*
import java.util.Locale

/**
 * Illuminated-Connect Sovereign Master OS v6.0 Tab.
 * - 10-Jurisdiction Global Country Policy Resolver (ZA, GB, EU + 12 member codes, US, AE, NG, IN, AU, BR, GLOBAL)
 * - Multi-language Opt-Out Keyword Checker (EN/PT/FR/DE) & SHA-256 Consent Vault hash preview
 * - 17-SKU Master Service Catalog
 * - Interactive ESCROW_HOLD / 7-Day Pilot Mandate Gate Simulator (HTTP 402 aligned)
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */
@Composable
fun IlluminatedSovereignTab() {
    var countryInput by remember { mutableStateOf("ZA") }
    val resolvedPolicy = remember(countryInput) {
        SovereignComplianceCatalog.resolveCountryPolicy(countryInput)
    }

    var optOutSample by remember { mutableStateOf("") }
    val isOptOut = remember(optOutSample) { SovereignComplianceCatalog.isOptOutMessage(optOutSample) }

    var selectedGroup by remember { mutableStateOf<SovereignSkuGroup?>(null) }
    val filteredSkus = remember(selectedGroup) {
        if (selectedGroup == null) SovereignComplianceCatalog.serviceCatalog
        else SovereignComplianceCatalog.serviceCatalog.filter { it.group == selectedGroup }
    }

    var simSku by remember { mutableStateOf("STARTUP_BPO_POD") }
    var simSettledZar by remember { mutableStateOf("1000") }
    var simIsPilot by remember { mutableStateOf(false) }
    var simMandate by remember { mutableStateOf("") }
    var simResult by remember { mutableStateOf<EscrowActivationResult?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("illuminated_sovereign_tab")
    ) {
        // 1. Country Policy Resolver
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface.copy(alpha = 0.92f)),
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Public, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                        Text("GLOBAL COUNTRY POLICY RESOLVER", color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 0.7.sp)
                    }
                    Text(
                        "Architectural compliance targets across 10 jurisdictions (EU codes DE/FR/NL/ES/IT/IE/PT/BE/SE/PL/AT/GR map automatically to EU GDPR & EU AI Act Art. 50).",
                        color = NeutralTextMuted,
                        fontSize = 10.sp,
                        lineHeight = 14.sp
                    )
                    val quickCodes = listOf("ZA", "GB", "DE", "US", "AE", "NG", "IN", "AU", "BR", "XX")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(quickCodes) { code ->
                            val label = if (code == "XX") "GLOBAL" else code
                            FilterChip(
                                selected = countryInput.trim().equals(code, ignoreCase = true),
                                onClick = { countryInput = code },
                                label = { Text(label, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricCyan,
                                    selectedLabelColor = Color.Black,
                                    containerColor = QuantumNavyCard,
                                    labelColor = NeutralTextMuted
                                ),
                                modifier = Modifier.testTag("sovereign_cc_$code")
                            )
                        }
                    }
                    OutlinedTextField(
                        value = countryInput,
                        onValueChange = { countryInput = it.uppercase(Locale.US).take(6) },
                        label = { Text("ISO Country Code (e.g., ZA, FR, BR)", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("sovereign_country_input")
                    )

                    Surface(
                        color = QuantumNavyDark.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, PhotonicsGreen.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${resolvedPolicy.region} (${resolvedPolicy.code})", color = NeutralTextWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("${resolvedPolicy.currency} • ${resolvedPolicy.ismBandMhz} MHz", color = QuantumGold, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            }
                            Text("Privacy: ${resolvedPolicy.privacyLaw}", color = PhotonicsGreen, fontSize = 10.sp)
                            Text("Telecom / AI: ${resolvedPolicy.telecomLaw}", color = ElectricCyan, fontSize = 10.sp)
                            Text("Target Rail: ${resolvedPolicy.paymentRail} • TZ: ${resolvedPolicy.timezone}", color = NeutralTextMuted, fontSize = 10.sp)
                            Text("AI Disclosure: \"${resolvedPolicy.aiDisclosure}\"", color = NeutralTextWhite.copy(alpha = 0.9f), fontSize = 10.sp, lineHeight = 14.sp)
                        }
                    }
                }
            }
        }

        // 2. Multi-Language Opt-Out & SHA-256 Consent Vault Checker
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface.copy(alpha = 0.92f)),
                border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Gavel, contentDescription = null, tint = QuantumGold, modifier = Modifier.size(18.dp))
                        Text("CONSENT VAULT & OPT-OUT GUARD", color = QuantumGold, fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                    Text(
                        "Honored opt-out keywords (EN/PT/FR/DE): ${SovereignComplianceCatalog.optOutWords.joinToString(", ")}",
                        color = NeutralTextMuted,
                        fontSize = 10.sp
                    )
                    OutlinedTextField(
                        value = optOutSample,
                        onValueChange = { optOutSample = it },
                        label = { Text("Test inbound message (e.g., \"stop\", \"pare\", \"arreter\")", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("sovereign_optout_input")
                    )
                    if (optOutSample.isNotBlank()) {
                        val hashPreview = remember(optOutSample) {
                            SovereignComplianceCatalog.hashContactSha256(optOutSample).take(16)
                        }
                        Text(
                            text = if (isOptOut) "OPT-OUT TRIGGERED • Vault status set to OPTED_OUT (SHA-256: $hashPreview…)"
                            else "No opt-out keyword detected (SHA-256 digest: $hashPreview…)",
                            color = if (isOptOut) AlertRed else PhotonicsGreen,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        // 3. Escrow Gate Simulator (POST /v6/activate)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface.copy(alpha = 0.92f)),
                border = BorderStroke(1.dp, PhotonicsGreen.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = PhotonicsGreen, modifier = Modifier.size(18.dp))
                        Text("ESCROW_HOLD GATE SIMULATOR (HTTP 402)", color = PhotonicsGreen, fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = simSku,
                            onValueChange = { simSku = it.uppercase(Locale.US) },
                            label = { Text("SKU", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1.4f)
                        )
                        OutlinedTextField(
                            value = simSettledZar,
                            onValueChange = { simSettledZar = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("Settled ZAR", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = simIsPilot, onCheckedChange = { simIsPilot = it })
                        Text("7-day unlimited pilot (requires mandate token)", color = NeutralTextWhite, fontSize = 10.sp)
                    }
                    if (simIsPilot) {
                        OutlinedTextField(
                            value = simMandate,
                            onValueChange = { simMandate = it },
                            label = { Text("Mandate Token", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Button(
                        onClick = {
                            simResult = SovereignComplianceCatalog.evaluateEscrowActivation(
                                planSku = simSku,
                                countryCode = countryInput,
                                settledUpfrontZar = simSettledZar.toDoubleOrNull() ?: 0.0,
                                isUnlimited7DayPilot = simIsPilot,
                                mandateToken = simMandate
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color.Black),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("sovereign_sim_activate_btn")
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Evaluate Activation Gate", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    simResult?.let { res ->
                        Text(
                            text = "${res.status}: ${res.reason}",
                            color = if (res.activated) PhotonicsGreen else QuantumGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 4. 17-SKU Master Service Catalog
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "SOVEREIGN v6.0 SERVICE CATALOG (${filteredSkus.size} / ${SovereignComplianceCatalog.serviceCatalog.size} SKUs • BLUEPRINT)",
                    color = ElectricCyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = selectedGroup == null,
                            onClick = { selectedGroup = null },
                            label = { Text("All 17", fontSize = 10.sp) }
                        )
                    }
                    items(SovereignSkuGroup.values()) { grp ->
                        FilterChip(
                            selected = selectedGroup == grp,
                            onClick = { selectedGroup = grp },
                            label = { Text(grp.label, fontSize = 10.sp) }
                        )
                    }
                }
            }
        }

        items(filteredSkus, key = { it.sku }) { item ->
            Card(
                colors = CardDefaults.cardColors(containerColor = QuantumNavyCard.copy(alpha = 0.9f)),
                border = BorderStroke(1.dp, QuantumNavyBorder),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(item.sku, color = NeutralTextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, modifier = Modifier.weight(1f))
                        Text("R${"%,.0f".format(Locale.US, item.monthlyZar)}/mo", color = ElectricCyan, fontSize = 12.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Upfront: R${"%,.0f".format(Locale.US, item.upfrontZar)} • ${item.group.label}", color = PhotonicsGreen, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        val speedLabel = if (item.symMbps > 0) "${item.symMbps} Mbps • " else ""
                        Text("$speedLabel${"%,d".format(Locale.US, item.mins)} mins • ${item.tokens / 1000}k tok", color = NeutralTextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }

        item { GovernanceFooterNotice() }
    }
}
