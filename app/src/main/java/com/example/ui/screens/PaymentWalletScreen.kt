package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.PaymentEntity
import com.example.ui.AppCurrency
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@Composable
fun PaymentWalletScreen(
    walletBalance: Double,
    paymentsList: List<PaymentEntity>,
    selectedCurrency: AppCurrency = AppCurrency.USD,
    onCurrencySelected: (AppCurrency) -> Unit = {},
    onTopUpWallet: (Double) -> Unit,
    onTopUpInSelectedCurrency: (Double) -> Unit = {}
) {
    val context = LocalContext.current
    var selectedMethod by remember { mutableStateOf("Nexa Digital Wallet") }
    var customAmountText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(12.dp)
            .testTag("screen_payment_wallet"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        item {
            Text(
                text = "Wallet & Multi-Currency Payments",
                color = TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Manage your Nexa Pay digital balance in USD ($) or INR (₹)",
                color = TextMuted,
                fontSize = 12.sp
            )
        }

        // Currency Selector Card
        item {
            GlassCard(
                borderColor = GlassBorder,
                backgroundColor = DarkSurface,
                modifier = Modifier.testTag("currency_selector_card")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Select Active Display Currency",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "1 USD = ₹83.50 INR",
                            color = CyberCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(DarkBackground)
                            .border(1.dp, GlassBorderSlate, RoundedCornerShape(10.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selectedCurrency == AppCurrency.USD) CyberCyan else Color.Transparent)
                                .clickable { onCurrencySelected(AppCurrency.USD) }
                                .testTag("btn_currency_usd"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$ USD (US Dollar)",
                                color = if (selectedCurrency == AppCurrency.USD) Color.Black else TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selectedCurrency == AppCurrency.INR) CyberCyan else Color.Transparent)
                                .clickable { onCurrencySelected(AppCurrency.INR) }
                                .testTag("btn_currency_inr"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "₹ INR (Indian Rupee)",
                                color = if (selectedCurrency == AppCurrency.INR) Color.Black else TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Digital Wallet Balance Card
        item {
            GlassCard(
                borderColor = CyberCyan,
                backgroundColor = DarkSurface,
                modifier = Modifier.testTag("wallet_balance_card")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Nexa Wallet Balance (${selectedCurrency.code})",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CyberCyan.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "INSTANT PAY",
                                color = CyberCyan,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Column {
                        Text(
                            text = selectedCurrency.format(walletBalance),
                            color = TextPrimary,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        val subText = if (selectedCurrency == AppCurrency.INR) {
                            "Approx $${String.format("%.2f", walletBalance)} USD"
                        } else {
                            "Approx ₹${String.format("%,.2f", walletBalance * AppCurrency.INR.exchangeRateFromUsd)} INR"
                        }
                        Text(
                            text = subText,
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }

                    HorizontalDivider(color = GlassBorder)

                    // Add Custom Amount Input Field
                    Text(
                        text = "Add Custom Amount (${selectedCurrency.symbol})",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = customAmountText,
                            onValueChange = { customAmountText = it },
                            placeholder = { Text("Enter amount in ${selectedCurrency.code}", color = TextMuted, fontSize = 12.sp) },
                            prefix = { Text("${selectedCurrency.symbol} ", color = CyberCyan, fontWeight = FontWeight.Bold) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberCyan,
                                unfocusedBorderColor = GlassBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedContainerColor = DarkBackground,
                                unfocusedContainerColor = DarkBackground
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_custom_amount")
                        )

                        Button(
                            onClick = {
                                val parsed = customAmountText.toDoubleOrNull()
                                if (parsed != null && parsed > 0) {
                                    onTopUpInSelectedCurrency(parsed)
                                    val formattedMsg = if (selectedCurrency == AppCurrency.INR) {
                                        "Added ₹${String.format("%.2f", parsed)} to Nexa Wallet!"
                                    } else {
                                        "Added $${String.format("%.2f", parsed)} to Nexa Wallet!"
                                    }
                                    Toast.makeText(context, formattedMsg, Toast.LENGTH_SHORT).show()
                                    customAmountText = ""
                                } else {
                                    Toast.makeText(context, "Please enter a valid amount", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("btn_add_custom_amount")
                        ) {
                            Text("Add Amount", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    // Quick Top-Up Preset Amounts
                    Text(text = "Quick Top-Up Presets", color = TextSecondary, fontSize = 12.sp)

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val presets = if (selectedCurrency == AppCurrency.INR) {
                            listOf(250.0, 500.0, 1000.0, 2500.0)
                        } else {
                            listOf(10.0, 25.0, 50.0, 100.0)
                        }

                        presets.forEach { presetAmt ->
                            TopUpPill(
                                amount = presetAmt,
                                currency = selectedCurrency,
                                onClick = {
                                    onTopUpInSelectedCurrency(presetAmt)
                                    val msg = if (selectedCurrency == AppCurrency.INR) {
                                        "Added ₹${presetAmt.toInt()} to Nexa Wallet!"
                                    } else {
                                        "Added $${presetAmt.toInt()} to Nexa Wallet!"
                                    }
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                }
            }
        }

        // Payment Methods List
        item {
            Text(
                text = "Payment Methods",
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PaymentMethodRow(
                    name = "Nexa Digital Wallet",
                    subtitle = "Default • ${selectedCurrency.format(walletBalance)} available",
                    icon = Icons.Default.AccountBalanceWallet,
                    isSelected = selectedMethod == "Nexa Digital Wallet",
                    onSelect = { selectedMethod = "Nexa Digital Wallet" },
                    testTag = "pay_method_wallet"
                )

                PaymentMethodRow(
                    name = "Credit Card / UPI",
                    subtitle = "Visa • Expires 08/28",
                    icon = Icons.Default.CreditCard,
                    isSelected = selectedMethod == "Credit Card",
                    onSelect = { selectedMethod = "Credit Card" },
                    testTag = "pay_method_card"
                )

                PaymentMethodRow(
                    name = "Google Pay / Crypto",
                    subtitle = "Connected Account",
                    icon = Icons.Default.Payment,
                    isSelected = selectedMethod == "Google Pay",
                    onSelect = { selectedMethod = "Google Pay" },
                    testTag = "pay_method_gpay"
                )
            }
        }

        // Transaction History
        item {
            Text(
                text = "Recent Transactions",
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (paymentsList.isEmpty()) {
            item {
                Text("No past transactions found.", color = TextMuted, fontSize = 12.sp)
            }
        } else {
            items(paymentsList) { payment ->
                GlassCard(modifier = Modifier.testTag("tx_item_${payment.id}")) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (payment.type == "WALLET_TOPUP") SuccessGreen.copy(alpha = 0.2f) else DarkSurfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (payment.type == "WALLET_TOPUP") Icons.Default.AddCard else Icons.Default.DirectionsCar,
                                    contentDescription = null,
                                    tint = if (payment.type == "WALLET_TOPUP") SuccessGreen else CyberCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (payment.type == "WALLET_TOPUP") "Wallet Top-Up" else "Ride Payment",
                                    color = TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = payment.paymentMethod,
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Text(
                            text = "${if (payment.type == "WALLET_TOPUP") "+" else "-"}${selectedCurrency.format(payment.amount)}",
                            color = if (payment.type == "WALLET_TOPUP") SuccessGreen else TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
private fun RowScope.TopUpPill(amount: Double, currency: AppCurrency, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceVariant),
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
        modifier = Modifier
            .weight(1f)
            .testTag("btn_topup_${amount.toInt()}")
    ) {
        Text("+${currency.symbol}${amount.toInt()}", color = CyberCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PaymentMethodRow(
    name: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onSelect: () -> Unit,
    testTag: String
) {
    GlassCard(
        borderColor = if (isSelected) CyberCyan else GlassBorder,
        onClick = onSelect,
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = if (isSelected) CyberCyan else TextMuted)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(name, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = TextMuted, fontSize = 11.sp)
            }
            RadioButton(
                selected = isSelected,
                onClick = onSelect,
                colors = RadioButtonDefaults.colors(selectedColor = CyberCyan)
            )
        }
    }
}

