package com.example.switchuniversal.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.switchuniversal.data.repository.SwitchRepository
import com.example.switchuniversal.ui.components.GovernanceFooterNotice
import com.example.ui.theme.*

@Composable
fun ActivationScreen(
    spazaInput: String,
    spazaResult: String?,
    onSpazaInputChange: (String) -> Unit,
    onRedeemSpazaPin: () -> Unit,
    onOpenUssdSimulator: () -> Unit,
    onOpenQrScanner: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("activation_screen"),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        // Header
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "24/7 ACTIVATION MATRIX",
                    color = PhotonicsGreen,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Omnichannel Online & Offline Rails",
                    color = NeutralTextWhite,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp
                )
                Text(
                    text = "Activate circuits & vouchers with zero data or full web connectivity.",
                    color = NeutralTextMuted,
                    fontSize = 12.sp
                )
            }
        }

        // CameraX QR Code Scanner Hero Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clickable { onOpenQrScanner() }
                    .testTag("open_camera_scanner_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, ElectricCyan)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(ElectricCyan.copy(alpha = 0.2f))
                                .border(1.dp, ElectricCyan, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "CameraX Optical QR Scanner",
                                    color = NeutralTextWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(PhotonicsGreen)
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "INSTANT",
                                        color = Color.Black,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = "Scan Digital QR eSIM cards & hardware kit labels for instant activation",
                                color = NeutralTextMuted,
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        }
                    }

                    Button(
                        onClick = onOpenQrScanner,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Scan", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // 6-Digit Spaza Cash PIN Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("spaza_pin_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, QuantumGold)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(QuantumGold.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ConfirmationNumber,
                                contentDescription = null,
                                tint = QuantumGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "6-Digit Spaza Cash PIN Voucher",
                                color = NeutralTextWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Phoenix 4068, Newlands East & local tuckshops",
                                color = QuantumGold,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Text(
                        text = "Bought a cash voucher at your local store? Enter the 6-digit PIN below to instantly credit your circuit or mobile data bundle.",
                        color = NeutralTextMuted,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )

                    OutlinedTextField(
                        value = spazaInput,
                        onValueChange = onSpazaInputChange,
                        placeholder = { Text("e.g. 784912", color = NeutralTextSubtle, fontSize = 14.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("spaza_pin_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = QuantumGold,
                            unfocusedBorderColor = QuantumNavyBorder
                        )
                    )

                    Button(
                        onClick = onRedeemSpazaPin,
                        enabled = spazaInput.length == 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("redeem_spaza_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = QuantumGold,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.CreditScore, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Redeem 6-Digit Voucher", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    if (spazaResult != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (spazaResult.startsWith("SUCCESS")) PhotonicsGreen.copy(alpha = 0.15f) else AlertRed.copy(alpha = 0.15f))
                                .border(
                                    1.dp,
                                    if (spazaResult.startsWith("SUCCESS")) PhotonicsGreen else AlertRed,
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(10.dp)
                        ) {
                            Text(
                                text = spazaResult,
                                color = if (spazaResult.startsWith("SUCCESS")) PhotonicsGreen else AlertRed,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Offline Activation Channels Grid
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Offline Activation Rails (Zero Data Required)",
                    color = NeutralTextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )

                // USSD Rail
                OfflineRailCard(
                    title = "Zero-Data USSD Portal",
                    code = "*120*789#",
                    description = "Interactive self-service menu accessible on any 2G/3G/4G/5G handset without airtime or data balance.",
                    actionLabel = "Open USSD Terminal",
                    secondaryActionLabel = "Dial System Phone",
                    icon = Icons.Default.Dialpad,
                    tint = PhotonicsGreen,
                    onPrimaryClick = onOpenUssdSimulator,
                    onSecondaryClick = {
                        val intent = Intent(Intent.ACTION_DIAL, ("tel:" + Uri.encode(SwitchRepository.USSD_CODE)).toUri())
                        try { context.startActivity(intent) } catch (_: Exception) {}
                    }
                )

                // WhatsApp Hotline Rail
                OfflineRailCard(
                    title = "24/7 Operations WhatsApp & Hotline",
                    code = "+27 73 377 7093",
                    description = "Direct line to Mount Edgecombe Central Operations & technical dispatch engineers.",
                    actionLabel = "Open WhatsApp Chat",
                    secondaryActionLabel = "Call Hotline",
                    icon = Icons.Default.Chat,
                    tint = ElectricCyan,
                    onPrimaryClick = {
                        val intent = Intent(Intent.ACTION_VIEW, "https://wa.me/27733777093?text=Hello%20Switch%20Universal%20Operations%20Agent".toUri())
                        try { context.startActivity(intent) } catch (_: Exception) {}
                    },
                    onSecondaryClick = {
                        val intent = Intent(Intent.ACTION_DIAL, "tel:+27733777093".toUri())
                        try { context.startActivity(intent) } catch (_: Exception) {}
                    }
                )

                // 2G SMS Bridge
                OfflineRailCard(
                    title = "2G SMS Bridge",
                    code = "SMS 'SWITCH' to +27 73 377 7093",
                    description = "Fallback offline provisioning for remote, farm, or low-connectivity zones.",
                    actionLabel = "Compose SMS",
                    secondaryActionLabel = null,
                    icon = Icons.Default.Sms,
                    tint = QuantumGold,
                    onPrimaryClick = {
                        val intent = Intent(Intent.ACTION_SENDTO, "smsto:+27733777093".toUri()).apply {
                            putExtra("sms_body", "SWITCH CONNECT REQUEST")
                        }
                        try { context.startActivity(intent) } catch (_: Exception) {}
                    },
                    onSecondaryClick = {}
                )
            }
        }

        // Online Activation Portals
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Online Activation Portals (Cloudflare & Netlify)",
                    color = NeutralTextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, QuantumNavyBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.CloudQueue, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(20.dp))
                            Text(
                                text = "WebOS Edge Portals (index.html & group.html)",
                                color = NeutralTextWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }

                        Text(
                            text = "Globally cached on Cloudflare Pages and Netlify with instant HTTP 402 clearing and live WebRTC diagnostic feeds.",
                            color = NeutralTextMuted,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, "https://switchuniversal.global/portal".toUri())
                                    try { context.startActivity(intent) } catch (_: Exception) {}
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan)
                            ) {
                                Text("Portal (index.html)", fontSize = 11.sp)
                            }

                            OutlinedButton(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, "https://switchuniversal.global/group".toUri())
                                    try { context.startActivity(intent) } catch (_: Exception) {}
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = QuantumGold)
                            ) {
                                Text("Group (group.html)", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        // Support Email Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, QuantumNavyBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Email, contentDescription = null, tint = NeutralTextWhite, modifier = Modifier.size(20.dp))
                        Column {
                            Text(text = "Official Inquiries", color = NeutralTextWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(text = SwitchRepository.SUPPORT_EMAIL, color = NeutralTextMuted, fontSize = 11.sp)
                        }
                    }

                    IconButton(onClick = {
                        val intent = Intent(Intent.ACTION_SENDTO, "mailto:${SwitchRepository.SUPPORT_EMAIL}".toUri())
                        try { context.startActivity(intent) } catch (_: Exception) {}
                    }) {
                        Icon(Icons.Default.OpenInNew, contentDescription = "Email", tint = ElectricCyan)
                    }
                }
            }
        }

        // Governance Notice
        item {
            GovernanceFooterNotice(modifier = Modifier.padding(top = 16.dp))
        }
    }
}

@Composable
private fun OfflineRailCard(
    title: String,
    code: String,
    description: String,
    actionLabel: String,
    secondaryActionLabel: String?,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    onPrimaryClick: () -> Unit,
    onSecondaryClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, tint.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                    Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                    Text(text = title, color = NeutralTextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(QuantumNavyDark)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = code,
                        color = tint,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp
                    )
                }
            }

            Text(text = description, color = NeutralTextMuted, fontSize = 11.sp, lineHeight = 15.sp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onPrimaryClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = tint, contentColor = Color.Black),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(vertical = 6.dp)
                ) {
                    Text(text = actionLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                if (secondaryActionLabel != null) {
                    OutlinedButton(
                        onClick = onSecondaryClick,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = tint),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(vertical = 6.dp)
                    ) {
                        Text(text = secondaryActionLabel, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
