package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddShoppingCart
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.ShoppingCartCheckout
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.StaticContent
import com.example.data.StoreItem
import com.example.ui.components.AccentCard
import com.example.ui.components.AccordionCard
import com.example.ui.components.PrimaryCtaButton
import com.example.ui.components.TactileButton
import com.example.ui.theme.BadgeDarkBg
import com.example.ui.theme.DealGreen
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.InkNavy
import com.example.ui.theme.LocalAccentPalette
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.SoftGold
import com.example.util.openUrl

@Composable
fun NotesScreen(
    cartClassNumbers: Set<Int>,
    onToggleCartItem: (Int) -> Unit,
    onOpenCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalAccentPalette.current
    val expandedCbse = remember { mutableStateMapOf<Int, Boolean>(0 to true) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Notes Store",
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = palette.dark,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "Short revision notes + chapterwise question banks for CBSE exams.",
                style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlate)
            )
        }

        // Promo banner
        AccentCard(
            accentColor = NeonMagenta,
            backgroundColor = SoftGold
        ) {
            Text(
                text = "Special Exam Offer · Up to 70% OFF",
                style = MaterialTheme.typography.titleSmall.copy(
                    color = InkNavy,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Every pack includes FREE PDF mind maps + previous year trend highlights.",
                style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate)
            )
        }

        // Store cards
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            StaticContent.storeItems.forEach { item ->
                StoreItemCard(
                    item = item,
                    inCart = item.classNumber in cartClassNumbers,
                    onToggle = { onToggleCartItem(item.classNumber) }
                )
            }
        }

        if (cartClassNumbers.isNotEmpty()) {
            val total = StaticContent.storeItems
                .filter { it.classNumber in cartClassNumbers }
                .sumOf { it.price }
            PrimaryCtaButton(
                text = "Go to Cart (${cartClassNumbers.size}) · ₹$total",
                leadingIcon = Icons.Outlined.ShoppingCartCheckout,
                onClick = onOpenCart,
                testTag = "notes_go_to_cart_button",
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Official CBSE Syllabus & Sample Papers
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Description,
                    contentDescription = null,
                    tint = palette.dark,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Official CBSE PDFs",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = palette.dark,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Text(
                text = "Direct links to official CBSE syllabus, sample papers, and marking schemes.",
                style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate)
            )

            StaticContent.cbseLinks.forEachIndexed { idx, group ->
                AccordionCard(
                    title = group.title,
                    expanded = expandedCbse[idx] == true,
                    onToggle = { expandedCbse[idx] = !(expandedCbse[idx] == true) },
                    testTag = "cbse_accordion_$idx"
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        group.links.forEach { link ->
                            TactileButton(
                                text = link.label,
                                active = false,
                                leadingIcon = Icons.Outlined.OpenInNew,
                                onClick = { openUrl(context, link.url) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (!group.note.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SoftGold,
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = group.note,
                                    style = MaterialTheme.typography.bodySmall.copy(color = InkNavy),
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun StoreItemCard(
    item: StoreItem,
    inCart: Boolean,
    onToggle: () -> Unit
) {
    val palette = LocalAccentPalette.current
    AccentCard(
        accentColor = if (inCart) DealGreen else palette.primary
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                // Neon Magenta % OFF badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(BadgeDarkBg)
                        .border(1.5.dp, NeonMagenta, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${item.discountPercent}% OFF",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = NeonMagenta,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = InkNavy,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "FREE bonus: Mind Map & Quick Revision Sheet",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = palette.dark,
                        fontWeight = FontWeight.Medium
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "₹${item.regularPrice}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MutedSlate,
                            textDecoration = TextDecoration.LineThrough
                        )
                    )
                    Text(
                        text = "₹${item.price}",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = DealGreen,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            TactileButton(
                text = if (inCart) "Added" else "Add",
                active = inCart,
                leadingIcon = if (inCart) Icons.Outlined.Check else Icons.Outlined.AddShoppingCart,
                onClick = onToggle,
                testTag = "store_toggle_${item.classNumber}"
            )
        }
    }
}
