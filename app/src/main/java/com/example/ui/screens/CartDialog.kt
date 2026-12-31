package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.StaticContent
import com.example.ui.components.AccentCard
import com.example.ui.components.PrimaryCtaButton
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DealGreen
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.InkNavy
import com.example.ui.theme.LineBorder
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmCreamBg
import com.example.ui.theme.WrongRed
import com.example.util.openWhatsApp

@Composable
fun CartDialog(
    cartClassNumbers: Set<Int>,
    onRemoveItem: (Int) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val context = LocalContext.current
    val selectedItems = StaticContent.storeItems.filter { it.classNumber in cartClassNumbers }
    val total = selectedItems.sumOf { it.price }

    var utr by remember { mutableStateOf("") }
    var whatsappNumber by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCreamBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = InkNavy,
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Your Notes Cart (${selectedItems.size})",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("cart_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close Cart",
                        tint = Color.White
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (selectedItems.isEmpty()) {
                AccentCard(accentColor = GoldAccent) {
                    Text(
                        text = "Your cart is empty",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = InkNavy,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Add notes packs from the Notes tab to proceed with UPI checkout.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlate)
                    )
                }
            } else {
                AccentCard(accentColor = DealGreen) {
                    selectedItems.forEachIndexed { idx, item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = InkNavy,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "₹${item.price}",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = DealGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            IconButton(onClick = { onRemoveItem(item.classNumber) }) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Remove ${item.title}",
                                    tint = WrongRed
                                )
                            }
                        }
                        if (idx != selectedItems.lastIndex) {
                            HorizontalDivider(
                                color = LineBorder,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }
                    HorizontalDivider(
                        color = InkNavy.copy(alpha = 0.25f),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Total Payable",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = InkNavy,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "₹$total",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = DealGreen,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                // UPI QR Code
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = CardWhite,
                    border = BorderStroke(1.dp, LineBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Scan UPI QR Code to Pay ₹$total",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = InkNavy,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Image(
                            painter = painterResource(id = R.drawable.upi_qr_code),
                            contentDescription = "UPI Payment QR Code",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(220.dp)
                                .border(1.dp, LineBorder, RoundedCornerShape(10.dp))
                                .padding(8.dp)
                        )
                        Text(
                            text = "Pay ₹$total via PhonePe, GPay, Paytm, or any UPI app.",
                            style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate)
                        )
                    }
                }

                // Screenshot warning
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SoftGold,
                    border = BorderStroke(1.dp, GoldAccent)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = Color(0xFF9A3412)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "Take a payment screenshot and attach it in WhatsApp along with your UTR number so your notes PDF can be verified and sent quickly.",
                            style = MaterialTheme.typography.bodySmall.copy(color = InkNavy)
                        )
                    }
                }

                OutlinedTextField(
                    value = utr,
                    onValueChange = { utr = it; errorMsg = null },
                    label = { Text("UPI Reference / UTR Number *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cart_utr_input")
                )
                OutlinedTextField(
                    value = whatsappNumber,
                    onValueChange = { input ->
                        if (input.length <= 10 && input.all { it.isDigit() }) {
                            whatsappNumber = input
                            errorMsg = null
                        }
                    },
                    label = { Text("Your 10-digit WhatsApp number *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cart_whatsapp_input")
                )
                errorMsg?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall.copy(color = WrongRed))
                }

                PrimaryCtaButton(
                    text = "Send Payment Details on WhatsApp",
                    leadingIcon = Icons.Rounded.Send,
                    onClick = {
                        when {
                            utr.trim().length < 6 ->
                                errorMsg = "Enter your valid UPI UTR / reference number."
                            whatsappNumber.trim().length != 10 ->
                                errorMsg = "Enter a valid 10-digit WhatsApp number."
                            else -> {
                                val itemLines = selectedItems.joinToString("\n") { "- ${it.title} (₹${it.price})" }
                                val msg = "Notes Store Payment Details\n$itemLines\nTotal: ₹$total\nUTR: ${utr.trim()}\nMy WhatsApp: ${whatsappNumber.trim()}\n(Payment screenshot attached)"
                                openWhatsApp(context, msg)
                            }
                        }
                    },
                    testTag = "cart_send_whatsapp_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
