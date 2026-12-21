package com.example.switchuniversal.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.switchuniversal.data.model.*
import com.example.switchuniversal.data.repository.SwitchRepository
import com.example.ui.theme.*

@Composable
fun SwitchHeaderBanner(
    modifier: Modifier = Modifier,
    onHotlineClick: () -> Unit = {},
    onScanClick: () -> Unit = {},
    onCustomerPortalClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("switch_header_banner"),
        color = QuantumNavySurface.copy(alpha = 0.88f),
        tonalElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SwitchBrandLogoBadge(
                        size = 46.dp,
                        showGlowHalo = true
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "SWITCH UNIVERSAL",
                                color = NeutralTextWhite,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                letterSpacing = 0.6.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(QuantumGold)
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "V35",
                                    color = Color.Black,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(
                            text = "Central NOC • af-south-1 • Durban HQ",
                            color = NeutralTextMuted,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // QR Scanner button
                    FilledTonalButton(
                        onClick = onScanClick,
                        modifier = Modifier.testTag("scan_qr_header_btn"),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = ElectricCyan,
                            contentColor = Color.Black
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = "Scan QR",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Scan",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Quick Hotline button
                    FilledTonalButton(
                        onClick = onHotlineClick,
                        modifier = Modifier.testTag("hotline_quick_button"),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = QuantumNavyBorder,
                            contentColor = ElectricCyan
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhoneInTalk,
                            contentDescription = "Call Hotline",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "24/7",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Customer Portal button
                    FilledTonalButton(
                        onClick = onCustomerPortalClick,
                        modifier = Modifier.testTag("open_customer_portal_header_btn"),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = ElectricCyan.copy(alpha = 0.2f),
                            contentColor = ElectricCyan
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Customer Portal",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Portal",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Sub-status strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(QuantumNavyDark.copy(alpha = 0.6f))
                    .border(1.dp, QuantumNavyBorder.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(PhotonicsGreen)
                    )
                    Text(
                        text = "Phoenix (4068) & Newlands East Optical Nodes ACTIVE",
                        color = PhotonicsGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = "195 Countries",
                    color = NeutralTextMuted,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
fun GovernanceFooterNotice(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .testTag("governance_footer"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        HorizontalDivider(
            color = QuantumNavyBorder,
            thickness = 1.dp,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = SwitchRepository.LEGAL_NOTICE,
            color = NeutralTextWhite,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = SwitchRepository.HQ_ADDRESS,
            color = NeutralTextMuted,
            fontSize = 11.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Canonical V35 Engine • HTTP 402 Pre-Payment & Zero-Trust SLA Enforced",
            color = NeutralTextSubtle,
            fontSize = 10.sp,
            textAlign = TextAlign.Center
        )
    }
}

// Digital GSMA QR Code Dialog for eSIM
@Composable
fun EsimQrDialog(
    profile: EsimProfile,
    onDismiss: () -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    var copiedPin by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .testTag("esim_qr_modal"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, ElectricCyan)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "GSMA DIGITAL QR eSIM",
                            color = ElectricCyan,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        )
                        Text(
                            text = profile.planName,
                            color = NeutralTextMuted,
                            fontSize = 12.sp
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = NeutralTextMuted
                        )
                    }
                }

                // Styled QR Canvas representation
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val canvasSize = size.minDimension
                        val moduleCount = 21
                        val moduleSize = canvasSize / moduleCount

                        // Draw finder patterns at top-left, top-right, bottom-left
                        fun drawFinder(x: Float, y: Float) {
                            // Outer black square 7x7
                            drawRect(
                                color = Color.Black,
                                topLeft = Offset(x, y),
                                size = Size(moduleSize * 7, moduleSize * 7)
                            )
                            // White inner square 5x5
                            drawRect(
                                color = Color.White,
                                topLeft = Offset(x + moduleSize, y + moduleSize),
                                size = Size(moduleSize * 5, moduleSize * 5)
                            )
                            // Black center square 3x3
                            drawRect(
                                color = Color.Black,
                                topLeft = Offset(x + moduleSize * 2, y + moduleSize * 2),
                                size = Size(moduleSize * 3, moduleSize * 3)
                            )
                        }

                        drawFinder(0f, 0f)
                        drawFinder((moduleCount - 7) * moduleSize, 0f)
                        drawFinder(0f, (moduleCount - 7) * moduleSize)

                        // Draw pseudo random deterministic data modules
                        val hash = profile.activationPin.hashCode()
                        for (r in 0 until moduleCount) {
                            for (c in 0 until moduleCount) {
                                val inFinder = (r < 7 && c < 7) ||
                                        (r < 7 && c >= moduleCount - 7) ||
                                        (r >= moduleCount - 7 && c < 7)
                                if (!inFinder) {
                                    val bit = ((r * 31 + c * 17 + hash) % 3 == 0)
                                    if (bit) {
                                        drawRect(
                                            color = Color.Black,
                                            topLeft = Offset(c * moduleSize, r * moduleSize),
                                            size = Size(moduleSize, moduleSize)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Text(
                    text = "Scan with your Camera or eSIM Settings",
                    color = NeutralTextWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )

                // Details Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(QuantumNavyDark)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DetailRow(label = "APN", value = profile.apn)
                    DetailRow(label = "Activation PIN", value = profile.activationPin)
                    DetailRow(label = "Coverage", value = profile.coverage)
                    DetailRow(label = "Calls & SMS", value = "FREE Unlimited Worldwide")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(profile.smdpAddress + profile.activationPin))
                            copiedPin = true
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("copy_esim_btn"),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan)
                    ) {
                        Icon(
                            imageVector = if (copiedPin) Icons.Default.Check else Icons.Default.ContentCopy,
                            contentDescription = "Copy",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = if (copiedPin) "Copied!" else "Copy Code", fontSize = 12.sp)
                    }

                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("done_esim_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color.Black)
                    ) {
                        Text(text = "Ready", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = NeutralTextMuted, fontSize = 11.sp)
        Text(
            text = value,
            color = NeutralTextWhite,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = FontFamily.Monospace
        )
    }
}

// HTTP 402 Pre-Payment Clearance Dialog
@Composable
fun PaymentClearanceDialog(
    plan: PlanItem,
    selectedCurrency: CurrencyRate,
    selectedRail: String,
    isClearing: Boolean,
    onSelectRail: (String) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit
) {
    val rails = SwitchRepository.paymentRails

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .testTag("payment_clearance_modal"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, QuantumGold)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = "HTTP 402 Guard",
                                tint = QuantumGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "HTTP 402 CLEARANCE",
                                color = QuantumGold,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp
                            )
                        }
                        Text(
                            text = "Pre-Payment Security Clearance Engine",
                            color = NeutralTextMuted,
                            fontSize = 11.sp
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = NeutralTextMuted)
                    }
                }

                // Plan summary card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(QuantumNavyDark)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = plan.name, color = NeutralTextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Monthly Subscription:", color = NeutralTextMuted, fontSize = 12.sp)
                        Text(
                            text = "${selectedCurrency.convertFromZar(plan.monthlyPriceZar)}/mo",
                            color = ElectricCyan,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                    if (plan.requiresHardwareKit) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Client Hardware Deposit:", color = NeutralTextMuted, fontSize = 12.sp)
                            Text(
                                text = selectedCurrency.convertFromZar(plan.clientFundedDepositZar),
                                color = QuantumGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Select Payment Rail (18+ Available):",
                        color = NeutralTextWhite,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "${rails.size} Rails Active",
                        color = QuantumGold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Scrollable rails grid
                androidx.compose.foundation.lazy.LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(QuantumNavyDark.copy(alpha = 0.5f))
                        .padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(rails.chunked(2)) { rowRails ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowRails.forEach { rail ->
                                val isSelected = rail == selectedRail
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) QuantumGold.copy(alpha = 0.2f) else QuantumNavySurface)
                                        .border(
                                            1.dp,
                                            if (isSelected) QuantumGold else QuantumNavyBorder,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { onSelectRail(rail) }
                                        .padding(horizontal = 8.dp, vertical = 7.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = rail,
                                        color = if (isSelected) QuantumGold else NeutralTextMuted,
                                        fontSize = 10.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                            if (rowRails.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Button(
                    onClick = onSubmit,
                    enabled = !isClearing,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("clear_and_provision_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = QuantumGold,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    if (isClearing) {
                        CircularProgressIndicator(
                            color = Color.Black,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Clearing HTTP 402 Handshake...", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Clear & Provision Circuit", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Interactive Zero-Data USSD Simulator Dialog (*120*789#)
@Composable
fun UssdSimulatorDialog(
    displayText: String,
    onSendInput: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var userInput by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .testTag("ussd_simulator_modal"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, PhotonicsGreen)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Dialpad,
                            contentDescription = "USSD",
                            tint = PhotonicsGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Zero-Data USSD *120*789#",
                            color = PhotonicsGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    Text(
                        text = "FREE / R0.00",
                        color = PhotonicsGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // USSD text window
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .border(1.dp, QuantumNavyBorder, RoundedCornerShape(8.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = displayText,
                        color = Color(0xFFE2E8F0),
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 18.sp
                    )
                }

                OutlinedTextField(
                    value = userInput,
                    onValueChange = { userInput = it },
                    placeholder = { Text("Enter option or PIN...", color = NeutralTextSubtle, fontSize = 12.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = PhotonicsGreen,
                        unfocusedBorderColor = QuantumNavyBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ussd_input_field")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ussd_cancel_btn"),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeutralTextMuted)
                    ) {
                        Text("Cancel", fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            onSendInput(userInput)
                            userInput = ""
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ussd_send_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PhotonicsGreen,
                            contentColor = Color.Black
                        )
                    ) {
                        Text("Send", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

// Telemetry Node Deep Inspection Dialog
@Composable
fun NodeDetailDialog(
    node: TelemetryNode,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .testTag("node_detail_modal"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, ElectricCyan)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(QuantumNavyDark)
                                .border(1.dp, ElectricCyan, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (node.isCoreGateway) Icons.Default.Dns else Icons.Default.Router,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = node.name,
                                color = NeutralTextWhite,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "${node.location} • ${node.region}",
                                color = NeutralTextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = NeutralTextMuted)
                    }
                }

                // Status Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(PhotonicsGreen.copy(alpha = 0.15f))
                        .border(1.dp, PhotonicsGreen.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "STATUS: ${node.status.label}",
                            color = PhotonicsGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "Loss: ${node.packetLossPct}%",
                            color = NeutralTextWhite,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Grid Metrics
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(QuantumNavyDark)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DetailRow("Round-Trip Ping", "${node.latencyMs} ms")
                    DetailRow("Failover Latency SLA", "<4.2 ms (Verified)")
                    DetailRow("Optical Power (Rx)", "${node.opticalPowerDbm} dBm")
                    DetailRow("Optical Wavelength", node.wavelength)
                    DetailRow("Peak Throughput Capacity", "${node.throughputGbps} Gbps")
                    DetailRow("Active Connected Circuits", "${"%,d".format(node.connectedCircuits)} CPEs")
                }

                // BGP & Peering
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(QuantumNavyDark)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Active Upstream & Peering Transit:",
                        color = QuantumGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                    Text(
                        text = node.bgpPeers,
                        color = NeutralTextMuted,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color.Black),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Close Telemetry View", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

// 45 Currencies Search & Picker Dialog
@Composable
fun CurrencySelectorDialog(
    selectedCurrency: CurrencyRate,
    onSelectCurrency: (CurrencyRate) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filtered = remember(searchQuery) {
        SwitchRepository.canonicalCurrencies.filter {
            it.code.contains(searchQuery, ignoreCase = true) ||
            it.name.contains(searchQuery, ignoreCase = true)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .testTag("currency_picker_modal"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, ElectricCyan)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "CANONICAL CURRENCIES (45)",
                            color = ElectricCyan,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Pegged at \$1.00 = R17.49 ZAR Base",
                            color = NeutralTextMuted,
                            fontSize = 11.sp
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = NeutralTextMuted)
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search currency or code (e.g. USD, EUR, NGN)...", color = NeutralTextSubtle, fontSize = 11.sp) },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = QuantumNavyBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                androidx.compose.foundation.lazy.LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered) { curr ->
                        val isSelected = curr.code == selectedCurrency.code
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) ElectricCyan.copy(alpha = 0.2f) else QuantumNavyDark)
                                .border(
                                    1.dp,
                                    if (isSelected) ElectricCyan else QuantumNavyBorder,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    onSelectCurrency(curr)
                                    onDismiss()
                                }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${curr.symbol} ${curr.code}",
                                    color = if (isSelected) ElectricCyan else NeutralTextWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = curr.name,
                                    color = NeutralTextMuted,
                                    fontSize = 10.sp
                                )
                            }
                            Text(
                                text = if (curr.code == "ZAR") "1.00 (Base)" else "1 ${curr.code} = R${"%,.2f".format(curr.zarPerUnit)}",
                                color = NeutralTextSubtle,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }
}
