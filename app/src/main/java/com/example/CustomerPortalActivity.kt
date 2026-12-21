package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.switchuniversal.ui.screens.CustomerPortalScreen
import com.example.switchuniversal.ui.viewmodel.SwitchUniversalViewModel
import com.example.ui.theme.MyApplicationTheme

/**
 * Switch Universal — Dedicated Customer Portal Application
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */
class CustomerPortalActivity : ComponentActivity() {

    private val viewModel: SwitchUniversalViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val uiState by viewModel.uiState.collectAsState()

                CustomerPortalScreen(
                    offers = uiState.providerOffers,
                    selectedCurrency = uiState.selectedCurrency,
                    onSelectCurrency = { viewModel.selectCurrency(it) },
                    onSubmitEnquiry = { enquiry ->
                        viewModel.addEnquiry(enquiry)
                    },
                    onOpenNocPortal = {
                        val intent = Intent(this, MainActivity::class.java)
                        startActivity(intent)
                    },
                    orders = uiState.customerOrders,
                    activeCheckoutState = uiState.activeCheckoutState,
                    lastCompletedOrder = uiState.lastCompletedOrder,
                    onStartCheckout = { offer, currency, country ->
                        viewModel.startOfferCheckout(offer, currency, country)
                    },
                    onStartPlanCheckout = { plan, currency, country ->
                        viewModel.startPlanCheckout(plan, currency, country)
                    },
                    onSubmitOrder = { name, email, phone, countryCode, countryName, postalCode, address, rail ->
                        viewModel.submitWorldwidePurchase(name, email, phone, countryCode, countryName, postalCode, address, rail)
                    },
                    onDismissCheckout = { viewModel.dismissCheckout() },
                    onDismissCompletedOrder = { viewModel.dismissCompletedOrder() },
                    onCountryChange = { viewModel.selectCheckoutCountry(it) },
                    onCurrencyChange = { viewModel.selectCheckoutCurrency(it) },
                    onPaymentRailChange = { viewModel.selectCheckoutPaymentRail(it) },
                    onDeleteOrder = { viewModel.deleteOrder(it) }
                )
            }
        }
    }
}
