package com.example.switchuniversal.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.switchuniversal.data.repository.*
import com.example.ui.theme.*

/**
 * Reusable Material 3 Direct Plan Checkout Dialog for Illuminated-Connect & AETHER-NeT SUPER v8.
 * Supports Customer & Business buyers, Annual -10% billing, multi-site qty, POPIA/GDPR opt-in,
 * HTTP 402 ESCROW_HOLD receipt with SHA-256 digest, and WhatsApp order dispatch.
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */
@Composable
fun DirectPlanCheckoutDialog(
    plan: DirectInternetPlan,
    initialCurrency: CatalogCurrency = CatalogCurrency.ZAR,
    onDismiss: () -> Unit,
    onOrderCreated: (DirectOrderReceipt) -> Unit = {}
) {
    val context = LocalContext.current
    var buyerType by remember(plan.sku) { mutableStateOf(plan.segment) }
    var billingCycle by remember(plan.sku) { mutableStateOf(PlanBillingCycle.MONTHLY) }
    var quantityText by remember(plan.sku) { mutableStateOf("1") }
    var fullName by remember { mutableStateOf("") }
    var companyName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("uMhlanga / Durban") }
    var consentChecked by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var receipt by remember { mutableStateOf<DirectOrderReceipt?>(null) }

    val qty = (quantityText.toIntOrNull() ?: 1).coerceIn(1, 100)
    val (recurring, deposit, total) = remember(plan, billingCycle, qty) {
        InternetPlanCatalog.calculateTotals(plan, billingCycle, qty)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = QuantumNavySurface,
            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 560.dp)
                .testTag("direct_plan_checkout_dialog")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${plan.brand.label.uppercase()} • DIRECT BUY",
                            color = ElectricCyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.6.sp
                        )
                        Text(
                            text = plan.name,
                            color = NeutralTextWhite,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "${plan.sku} • ${plan.speedLabel}",
                            color = NeutralTextMuted,
                            fontSize = 11.sp
                        )
                    }
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("checkout_close_btn")
                    ) {
                        Text("Close", color = NeutralTextMuted, fontWeight = FontWeight.Bold)
                    }
                }

                val currentReceipt = receipt
                if (currentReceipt != null) {
                    Surface(
                        color = PhotonicsGreen.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, PhotonicsGreen.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("checkout_receipt_card")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (currentReceipt.httpStatus == 201) "ORDER STAGED • PENDING ACTIVATION" else "HTTP 402 ESCROW_HOLD • INVOICE READY",
                                color = PhotonicsGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = currentReceipt.orderRef,
                                color = ElectricCyan,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "Due Now: ${InternetPlanCatalog.formatZar(currentReceipt.amountDueNowZar.toDouble())}" +
                                    if (initialCurrency != CatalogCurrency.ZAR) " (${currentReceipt.amountDueConverted})" else "",
                                color = QuantumGold,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Recurring: ${InternetPlanCatalog.formatZar(currentReceipt.recurringSubtotalZar.toDouble())} • Deposit: ${InternetPlanCatalog.formatZar(currentReceipt.upfrontDepositTotalZar.toDouble())}",
                                color = NeutralTextWhite,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "Masked Email: ${currentReceipt.emailMasked}",
                                color = NeutralTextMuted,
                                fontSize = 10.sp
                            )
                            Text(
                                text = "SHA-256: ${currentReceipt.receiptHashSha256.take(28)}...",
                                color = NeutralTextSubtle,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "Non-custodial staging only • Settled baseline: ACTUAL R0.00 • USSD: ${InternetPlanCatalog.USSD_FALLBACK}",
                                color = NeutralTextMuted,
                                fontSize = 10.sp,
                                lineHeight = 14.sp
                            )
                        }
                    }

                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(currentReceipt.whatsAppUrl))
                            runCatching { context.startActivity(intent) }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = QuantumGold, contentColor = Color.Black),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("checkout_whatsapp_btn")
                    ) {
                        Text("Send Order on WhatsApp", fontWeight = FontWeight.Black)
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text("Done", color = ElectricCyan, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        PlanSegment.entries.forEach { seg ->
                            FilterChip(
                                selected = buyerType == seg,
                                onClick = { buyerType = seg },
                                label = { Text(if (seg == PlanSegment.CUSTOMER) "Customer / Home" else "Business", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = QuantumGold,
                                    selectedLabelColor = Color.Black
                                ),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("checkout_buyer_${seg.name}")
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        PlanBillingCycle.entries.forEach { cyc ->
                            FilterChip(
                                selected = billingCycle == cyc,
                                onClick = { billingCycle = cyc },
                                label = { Text(cyc.label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricCyan,
                                    selectedLabelColor = Color.Black
                                ),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("checkout_cycle_${cyc.name}")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Name *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("checkout_fullname_input")
                    )
                    if (buyerType == PlanSegment.BUSINESS) {
                        OutlinedTextField(
                            value = companyName,
                            onValueChange = { companyName = it },
                            label = { Text("Company Name *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("checkout_company_input")
                        )
                    }
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("checkout_email_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone / WhatsApp *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.weight(1.4f).testTag("checkout_phone_input")
                        )
                        OutlinedTextField(
                            value = quantityText,
                            onValueChange = { quantityText = it.filter(Char::isDigit).take(3) },
                            label = { Text("Sites") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.6f).testTag("checkout_qty_input")
                        )
                    }
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Install Street Address *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("checkout_address_input")
                    )
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = { Text("City / Area") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Surface(
                        color = QuantumNavyCard,
                        border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Recurring ($qty × ${billingCycle.label})", color = NeutralTextMuted, fontSize = 11.sp)
                                Text(InternetPlanCatalog.formatZar(recurring.toDouble()), color = NeutralTextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Hardware / Setup Deposit", color = NeutralTextMuted, fontSize = 11.sp)
                                Text(if (deposit > 0) InternetPlanCatalog.formatZar(deposit.toDouble()) else "R0 (Included)", color = NeutralTextWhite, fontSize = 11.sp)
                            }
                            HorizontalDivider(color = QuantumNavyBorder, modifier = Modifier.padding(vertical = 2.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Total Due Now (ZAR)", color = QuantumGold, fontSize = 13.sp, fontWeight = FontWeight.Black)
                                Text(
                                    text = InternetPlanCatalog.formatZar(total.toDouble()) +
                                        if (initialCurrency != CatalogCurrency.ZAR) " (${InternetPlanCatalog.formatFromZar(total.toDouble(), initialCurrency)})" else "",
                                    color = QuantumGold,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                    ) {
                        Checkbox(
                            checked = consentChecked,
                            onCheckedChange = { consentChecked = it },
                            modifier = Modifier.testTag("checkout_consent_checkbox")
                        )
                        Text(
                            text = "POPIA / GDPR opt-in: stage my order & issue non-custodial HTTP 402 escrow invoice. Reply STOP anytime.",
                            color = NeutralTextMuted,
                            fontSize = 10.sp,
                            lineHeight = 14.sp
                        )
                    }

                    errorMsg?.let { err ->
                        Text(err, color = AlertRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            val result = InternetPlanCatalog.buildOrderReceipt(
                                DirectOrderRequest(
                                    plan = plan,
                                    buyerType = buyerType,
                                    fullName = fullName,
                                    companyName = companyName,
                                    email = email,
                                    phone = phone,
                                    installAddress = address,
                                    city = city.ifBlank { "uMhlanga / Durban" },
                                    currency = initialCurrency,
                                    billingCycle = billingCycle,
                                    quantity = qty,
                                    consentGiven = consentChecked
                                )
                            )
                            result.onSuccess {
                                errorMsg = null
                                receipt = it
                                onOrderCreated(it)
                            }.onFailure {
                                errorMsg = it.message ?: "Please check your order details."
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (plan.isFreePlan) PhotonicsGreen else QuantumGold,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("checkout_submit_btn")
                    ) {
                        Text(
                            text = if (plan.isFreePlan) "Activate Free Plan (R0)" else "Confirm & Get Escrow Invoice (${InternetPlanCatalog.formatZar(total.toDouble())})",
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}
