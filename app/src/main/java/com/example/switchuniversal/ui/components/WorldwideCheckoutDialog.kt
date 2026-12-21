package com.example.switchuniversal.ui.components

import android.content.Intent
import androidx.core.net.toUri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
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
import com.example.switchuniversal.data.repository.WorldwideRoverData
import com.example.switchuniversal.ui.screens.WorldwideRoverCountryDialog
import com.example.ui.theme.*

/**
 * WORLDWIDE ONLINE CHECKOUT DIALOG
 * Enables instant online purchases for any customer anywhere across 195 sovereign countries
 * Supporting 45 global currencies and 18+ payment rails.
 */
@Composable
fun WorldwideCheckoutDialog(
    checkoutState: com.example.switchuniversal.ui.viewmodel.ActiveCheckoutState,
    onDismiss: () -> Unit,
    onCountryChange: (CountryProfile) -> Unit,
    onCurrencyChange: (CurrencyRate) -> Unit,
    onPaymentRailChange: (String) -> Unit,
    onSubmitOrder: (
        name: String,
        email: String,
        phone: String,
        countryCode: String,
        countryName: String,
        postalCode: String,
        address: String,
        paymentRail: String
    ) -> Unit
) {
    var customerName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phoneInput by remember { mutableStateOf("") }
    var postalCode by remember {
        mutableStateOf(
            when (checkoutState.selectedCountry.code) {
                "ZA" -> "4068"
                "US" -> "10001"
                "GB" -> "SW1A 1AA"
                "AU" -> "2000"
                "CA" -> "M5V 2T6"
                else -> ""
            }
        )
    }
    var deliveryAddress by remember { mutableStateOf("") }
    var showCountryPicker by remember { mutableStateOf(false) }
    var showCurrencyPicker by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val activeCountry = checkoutState.selectedCountry
    val activeCurrency = checkoutState.selectedCurrency
    val rails = SwitchRepository.paymentRails

    // Total calculations
    val totalZar = checkoutState.basePriceZar + checkoutState.hardwareDepositZar
    val vatAmountZar = totalZar * 0.15
    val formattedTotal = activeCurrency.convertFromZar(totalZar)
    val formattedVat = activeCurrency.convertFromZar(vatAmountZar)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = QuantumNavySurface,
            border = BorderStroke(1.5.dp, ElectricCyan.copy(alpha = 0.8f)),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .testTag("worldwide_checkout_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header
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
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(ElectricCyan.copy(alpha = 0.2f))
                                .border(1.dp, ElectricCyan, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "WORLDWIDE CHECKOUT",
                                    color = NeutralTextWhite,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.5.sp
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(PhotonicsGreen)
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text("SSL SECURE", color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text(
                                text = "195 Countries • 45 Currencies • Instant Delivery",
                                color = ElectricCyan,
                                fontSize = 10.sp
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("checkout_close_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = NeutralTextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Item Card
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = QuantumNavyDark),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, QuantumNavyBorder)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = checkoutState.itemCategory.uppercase(),
                                            color = QuantumGold,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = 0.5.sp
                                        )
                                        Text(
                                            text = checkoutState.itemTitle,
                                            color = NeutralTextWhite,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = checkoutState.speedOrAllowance,
                                            color = NeutralTextMuted,
                                            fontSize = 10.sp
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = formattedTotal,
                                            color = ElectricCyan,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                        Text(
                                            text = "${activeCurrency.code} • Incl. VAT",
                                            color = NeutralTextSubtle,
                                            fontSize = 9.sp
                                        )
                                    }
                                }

                                if (checkoutState.isEsim) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(PhotonicsGreen.copy(alpha = 0.15f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Icon(Icons.Default.QrCode2, contentDescription = null, tint = PhotonicsGreen, modifier = Modifier.size(12.dp))
                                        Text("Instant Digital GSMA QR Delivery (No Shipping Required)", color = PhotonicsGreen, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                } else if (checkoutState.hardwareDepositZar > 0) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(QuantumGold.copy(alpha = 0.15f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Icon(Icons.Default.LocalShipping, contentDescription = null, tint = QuantumGold, modifier = Modifier.size(12.dp))
                                        Text("Free International Express Courier (DHL / Fastway)", color = QuantumGold, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }

                    // Currency & Country Quick Selector Pills
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Country selector button
                            OutlinedButton(
                                onClick = { showCountryPicker = true },
                                modifier = Modifier.weight(1f).testTag("checkout_country_picker_btn"),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(activeCountry.flagEmoji, fontSize = 16.sp)
                                    Column {
                                        Text(
                                            text = activeCountry.name,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text("Dial: ${activeCountry.dialingCode}", fontSize = 9.sp, color = NeutralTextMuted)
                                    }
                                }
                            }

                            // Currency selector button
                            OutlinedButton(
                                onClick = { showCurrencyPicker = true },
                                modifier = Modifier.weight(1f).testTag("checkout_currency_picker_btn"),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = QuantumGold),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.CurrencyExchange, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Column {
                                        Text(
                                            text = "${activeCurrency.symbol} ${activeCurrency.code}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(activeCurrency.name, fontSize = 9.sp, color = NeutralTextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }

                    // Customer Information Form
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "CUSTOMER & DELIVERY DETAILS",
                                color = NeutralTextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )

                            // Customer Full Name
                            OutlinedTextField(
                                value = customerName,
                                onValueChange = {
                                    customerName = it
                                    validationError = null
                                },
                                label = { Text("Full Name / Business Entity *") },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = ElectricCyan) },
                                modifier = Modifier.fillMaxWidth().testTag("checkout_name_input"),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ElectricCyan,
                                    unfocusedBorderColor = QuantumNavyBorder,
                                    focusedTextColor = NeutralTextWhite,
                                    unfocusedTextColor = NeutralTextWhite
                                )
                            )

                            // Email Address
                            OutlinedTextField(
                                value = email,
                                onValueChange = {
                                    email = it
                                    validationError = null
                                },
                                label = { Text("Email Address (for Digital Invoice & eSIM) *") },
                                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = ElectricCyan) },
                                modifier = Modifier.fillMaxWidth().testTag("checkout_email_input"),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ElectricCyan,
                                    unfocusedBorderColor = QuantumNavyBorder,
                                    focusedTextColor = NeutralTextWhite,
                                    unfocusedTextColor = NeutralTextWhite
                                )
                            )

                            // Telephone with Dialing Code prefix
                            OutlinedTextField(
                                value = phoneInput,
                                onValueChange = {
                                    phoneInput = it
                                    validationError = null
                                },
                                label = { Text("Mobile Phone Number *") },
                                leadingIcon = {
                                    Text(
                                        text = "${activeCountry.dialingCode} ",
                                        color = ElectricCyan,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(start = 12.dp)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth().testTag("checkout_phone_input"),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ElectricCyan,
                                    unfocusedBorderColor = QuantumNavyBorder,
                                    focusedTextColor = NeutralTextWhite,
                                    unfocusedTextColor = NeutralTextWhite
                                )
                            )

                            // Postal / ZIP Code
                            OutlinedTextField(
                                value = postalCode,
                                onValueChange = { postalCode = it },
                                label = { Text("Postal / ZIP Code (e.g. 4068, 10001)") },
                                leadingIcon = { Icon(Icons.Default.PinDrop, contentDescription = null, tint = ElectricCyan) },
                                modifier = Modifier.fillMaxWidth().testTag("checkout_postcode_input"),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ElectricCyan,
                                    unfocusedBorderColor = QuantumNavyBorder,
                                    focusedTextColor = NeutralTextWhite,
                                    unfocusedTextColor = NeutralTextWhite
                                )
                            )

                            // Delivery / Physical Address
                            OutlinedTextField(
                                value = deliveryAddress,
                                onValueChange = { deliveryAddress = it },
                                label = { Text(if (checkoutState.isEsim) "Billing Address / City" else "Physical Delivery / Premises Address") },
                                leadingIcon = { Icon(Icons.Default.Home, contentDescription = null, tint = ElectricCyan) },
                                modifier = Modifier.fillMaxWidth().testTag("checkout_address_input"),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ElectricCyan,
                                    unfocusedBorderColor = QuantumNavyBorder,
                                    focusedTextColor = NeutralTextWhite,
                                    unfocusedTextColor = NeutralTextWhite
                                )
                            )
                        }
                    }

                    // Payment Rail Selector
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "SELECT PAYMENT RAIL",
                                    color = NeutralTextMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    text = "${rails.size} Rails Active Globally",
                                    color = QuantumGold,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(rails) { rail ->
                                    val isSelected = rail == checkoutState.selectedPaymentRail
                                    Surface(
                                        color = if (isSelected) QuantumGold.copy(alpha = 0.2f) else QuantumNavyDark,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, if (isSelected) QuantumGold else QuantumNavyBorder),
                                        modifier = Modifier
                                            .clickable { onPaymentRailChange(rail) }
                                            .testTag("payment_rail_${rail.replace(" ", "_")}")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            val icon = when {
                                                rail.contains("Card", ignoreCase = true) || rail.contains("Visa", ignoreCase = true) -> Icons.Default.CreditCard
                                                rail.contains("Apple", ignoreCase = true) || rail.contains("Google", ignoreCase = true) -> Icons.Default.PhoneIphone
                                                rail.contains("EFT", ignoreCase = true) || rail.contains("Capitec", ignoreCase = true) -> Icons.Default.AccountBalance
                                                rail.contains("Crypto", ignoreCase = true) || rail.contains("Bitcoin", ignoreCase = true) -> Icons.Default.CurrencyBitcoin
                                                rail.contains("Spaza", ignoreCase = true) || rail.contains("Voucher", ignoreCase = true) -> Icons.Default.ConfirmationNumber
                                                else -> Icons.Default.Payment
                                            }
                                            Icon(icon, contentDescription = null, tint = if (isSelected) QuantumGold else NeutralTextMuted, modifier = Modifier.size(14.dp))
                                            Text(
                                                text = rail,
                                                color = if (isSelected) QuantumGold else NeutralTextWhite,
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Price Breakdown & Guarantees
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(QuantumNavyDark)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Subscription Plan:", color = NeutralTextMuted, fontSize = 11.sp)
                                Text(activeCurrency.convertFromZar(checkoutState.basePriceZar), color = NeutralTextWhite, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                            if (checkoutState.hardwareDepositZar > 0) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Hardware Kit & Router Deposit:", color = NeutralTextMuted, fontSize = 11.sp)
                                    Text(activeCurrency.convertFromZar(checkoutState.hardwareDepositZar), color = QuantumGold, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Taxes / VAT (15% Included):", color = NeutralTextMuted, fontSize = 11.sp)
                                Text(formattedVat, color = NeutralTextSubtle, fontSize = 11.sp)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("International Delivery:", color = NeutralTextMuted, fontSize = 11.sp)
                                Text("FREE EXPRESS", color = PhotonicsGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            HorizontalDivider(color = QuantumNavyBorder, modifier = Modifier.padding(vertical = 4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text("Grand Total Due Today:", color = NeutralTextWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("ZAR Base: R${"%,.2f".format(totalZar)}", color = NeutralTextSubtle, fontSize = 9.sp)
                                }
                                Text(formattedTotal, color = ElectricCyan, fontSize = 18.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }

                    // Validation error notice
                    validationError?.let { err ->
                        item {
                            Surface(
                                color = Color.Red.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, Color.Red),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color.Red, modifier = Modifier.size(16.dp))
                                    Text(err, color = Color.White, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Bottom Action Button
                Button(
                    onClick = {
                        val trimmedName = customerName.trim()
                        val trimmedEmail = email.trim()
                        val trimmedPhone = phoneInput.trim()

                        if (trimmedName.isEmpty()) {
                            validationError = "Please enter your full customer or company name."
                            return@Button
                        }
                        if (trimmedEmail.isEmpty() || !trimmedEmail.contains("@")) {
                            validationError = "Please enter a valid email address."
                            return@Button
                        }
                        if (trimmedPhone.isEmpty()) {
                            validationError = "Please enter your phone number."
                            return@Button
                        }

                        val fullPhone = "${activeCountry.dialingCode} $trimmedPhone"
                        onSubmitOrder(
                            trimmedName,
                            trimmedEmail,
                            fullPhone,
                            activeCountry.code,
                            activeCountry.name,
                            postalCode.ifBlank { "0000" },
                            deliveryAddress.ifBlank { "${activeCountry.name} Roaming Destination" },
                            checkoutState.selectedPaymentRail
                        )
                    },
                    enabled = !checkoutState.isProcessing,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color.Black),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("checkout_submit_btn")
                ) {
                    if (checkoutState.isProcessing) {
                        CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Clearing Payment & Provisioning...", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Pay $formattedTotal & Provision Now",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }

    // Nested Country Picker Dialog (195 Countries)
    if (showCountryPicker) {
        WorldwideRoverCountryDialog(
            selectedCountry = activeCountry.name,
            onSelectCountry = { profile ->
                onCountryChange(profile)
                postalCode = when (profile.code) {
                    "ZA" -> "4068"
                    "US" -> "10001"
                    "GB" -> "SW1A 1AA"
                    "AU" -> "2000"
                    "CA" -> "M5V 2T6"
                    else -> profile.dialingCode
                }
                showCountryPicker = false
            },
            onDismiss = { showCountryPicker = false }
        )
    }

    // Nested Currencies Catalog Dialog (45 Currencies)
    if (showCurrencyPicker) {
        CurrencySelectorDialog(
            selectedCurrency = activeCurrency,
            onSelectCurrency = { selected ->
                onCurrencyChange(selected)
                showCurrencyPicker = false
            },
            onDismiss = { showCurrencyPicker = false }
        )
    }
}

/**
 * ORDER CONFIRMATION & DIGITAL RECEIPT DIALOG
 * Displays verified order receipt, eSIM QR code / PPPoE credentials, tracking reference,
 * and 24/7 hotline support contact.
 */
@Composable
fun OrderConfirmationDialog(
    order: CustomerOrder,
    onDismiss: () -> Unit,
    onViewInPurchases: () -> Unit = onDismiss
) {
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    var copiedLabel by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = QuantumNavySurface,
            border = BorderStroke(1.5.dp, PhotonicsGreen),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .testTag("order_confirmation_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                // Header with Success Icon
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
                                .background(PhotonicsGreen.copy(alpha = 0.2f))
                                .border(1.5.dp, PhotonicsGreen, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PhotonicsGreen, modifier = Modifier.size(22.dp))
                        }
                        Column {
                            Text(
                                text = "PAYMENT CONFIRMED",
                                color = PhotonicsGreen,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Order ID: ${order.id}",
                                color = NeutralTextWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = NeutralTextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Summary Card
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = QuantumNavyDark),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, QuantumNavyBorder)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(order.itemTitle, color = NeutralTextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Customer: ${order.customerName} • ${order.countryName} (${order.countryCode})", color = NeutralTextMuted, fontSize = 11.sp)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Amount Paid: ${order.formattedPriceCharged}", color = ElectricCyan, fontWeight = FontWeight.Black, fontSize = 14.sp)
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(PhotonicsGreen)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(order.paymentStatus.label.uppercase(), color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Text("Cleared via ${order.paymentRail} • Dispatched to ${order.email}", color = NeutralTextSubtle, fontSize = 10.sp)
                            }
                        }
                    }

                    // Digital Delivery: eSIM QR code (if mobile eSIM)
                    if (order.isEsim && order.esimLpa != null) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = QuantumNavyCard),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("DIGITAL GSMA QR ESIM READY", color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.Black)

                                    Box(
                                        modifier = Modifier
                                            .size(150.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color.White)
                                            .padding(12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.QrCode2,
                                            contentDescription = "eSIM QR",
                                            tint = Color.Black,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }

                                    Surface(
                                        color = QuantumNavyDark,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, QuantumNavyBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(8.dp).fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = order.esimLpa,
                                                color = ElectricCyan,
                                                fontSize = 9.sp,
                                                fontFamily = FontFamily.Monospace,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(
                                                onClick = {
                                                    clipboardManager.setText(AnnotatedString(order.esimLpa))
                                                    copiedLabel = "LPA Copied!"
                                                },
                                                modifier = Modifier.size(24.dp).testTag("copy_lpa_btn")
                                            ) {
                                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = ElectricCyan, modifier = Modifier.size(14.dp))
                                            }
                                        }
                                    }

                                    order.esimQrPin?.let { pin ->
                                        Text("Offline USSD Activation: *120*789*$pin#", color = QuantumGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // Circuit Credentials (if Fibre / Internet / SD-WAN)
                    if (order.pppoeUser != null) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = QuantumNavyCard),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, QuantumNavyBorder)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("OPTICAL CIRCUIT CREDENTIALS", color = QuantumGold, fontSize = 10.sp, fontWeight = FontWeight.Black)
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("PPPoE User:", color = NeutralTextMuted, fontSize = 11.sp)
                                        Text(order.pppoeUser, color = NeutralTextWhite, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                    }
                                    order.circuitId?.let { ckt ->
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Circuit ID:", color = NeutralTextMuted, fontSize = 11.sp)
                                            Text(ckt, color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Anycast DNS:", color = NeutralTextMuted, fontSize = 11.sp)
                                        Text("1.1.1.1 • 9.9.9.9", color = NeutralTextWhite, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }

                    // Hardware Tracking (if kit ordered)
                    order.hardwareTrackingRef?.let { tracking ->
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = QuantumNavyCard),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, QuantumNavyBorder)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("INTERNATIONAL EXPRESS SHIPMENT", color = ElectricCyan, fontSize = 10.sp, fontWeight = FontWeight.Black)
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Courier:", color = NeutralTextMuted, fontSize = 11.sp)
                                        Text("DHL Express International", color = NeutralTextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Waybill / Tracking:", color = NeutralTextMuted, fontSize = 11.sp)
                                        Text(tracking, color = QuantumGold, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                    }
                                    Text("Estimated Dispatch: Next Business Day from Mount Edgecombe NOC Core", color = NeutralTextSubtle, fontSize = 9.sp)
                                }
                            }
                        }
                    }

                    // Cryptographic Audit Seal
                    item {
                        Surface(
                            color = QuantumNavyDark,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, QuantumNavyBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("CRYPTOGRAPHIC AUDIT SEAL", color = NeutralTextSubtle, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "SHA-256: ${order.auditHash}",
                                    color = NeutralTextMuted,
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text("© 2026 Switch Universal Connect Integrated (Pty) Ltd", color = NeutralTextSubtle, fontSize = 8.sp)
                            }
                        }
                    }

                    copiedLabel?.let { label ->
                        item {
                            Text(label, color = PhotonicsGreen, fontSize = 10.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Bottom Buttons
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onViewInPurchases,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("order_done_btn")
                    ) {
                        Icon(Icons.Default.Inventory2, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("View In My Active Services", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_DIAL, "tel:+27733777093".toUri())
                            try { context.startActivity(intent) } catch (_: Exception) {}
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeutralTextWhite),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(44.dp)
                    ) {
                        Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("24/7 Operations Hotline (+27 73 377 7093)", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
