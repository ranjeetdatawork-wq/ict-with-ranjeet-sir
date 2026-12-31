package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MainTab
import com.example.data.SyllabusUnit
import com.example.ui.theme.AccentPalette
import com.example.ui.theme.ActiveSlateBottom
import com.example.ui.theme.ActiveSlateMid
import com.example.ui.theme.ActiveSlateShadow
import com.example.ui.theme.ActiveSlateTop
import com.example.ui.theme.AppPalettes
import com.example.ui.theme.BadgeDarkBg
import com.example.ui.theme.CardWhite
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.InkNavy
import com.example.ui.theme.LineBorder
import com.example.ui.theme.LocalAccentPalette
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.SilverBorder
import com.example.ui.theme.SilverBottom
import com.example.ui.theme.SilverMid
import com.example.ui.theme.SilverShadow
import com.example.ui.theme.SilverTop

private val QuadStripeColors = listOf(
    Color(0xFFFACC15),
    Color(0xFF2563EB),
    Color(0xFF111827),
    Color(0xFF6B7280)
)

@Composable
fun TactileButton(
    text: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    testTag: String? = null
) {
    val shape = RoundedCornerShape(12.dp)
    val bgBrush = if (active) {
        Brush.verticalGradient(listOf(ActiveSlateTop, ActiveSlateMid, ActiveSlateBottom))
    } else {
        Brush.verticalGradient(listOf(SilverTop, SilverMid, SilverBottom))
    }
    val borderColor = if (active) NeonCyan else SilverBorder
    val contentColor = if (active) Color.White else InkNavy
    val lipColor = if (active) ActiveSlateShadow else SilverShadow

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .shadow(elevation = if (active) 5.dp else 2.dp, shape = shape)
            .clip(shape)
            .background(lipColor)
            .padding(bottom = if (active) 2.dp else 3.dp)
            .clip(shape)
            .background(bgBrush)
            .border(width = if (active) 1.5.dp else 1.dp, color = borderColor, shape = shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                    color = contentColor
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PrimaryCtaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isGlowingCyan: Boolean = false,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    testTag: String? = null
) {
    val shape = RoundedCornerShape(14.dp)
    val bgBrush = when {
        !enabled -> Brush.horizontalGradient(listOf(SilverMid, SilverBottom))
        isGlowingCyan -> Brush.horizontalGradient(listOf(Color(0xFF06B6D4), NeonCyan, Color(0xFF38BDF8)))
        else -> Brush.horizontalGradient(listOf(GoldAccent, GoldBright))
    }
    val textColor = when {
        !enabled -> MutedSlate
        isGlowingCyan -> BadgeDarkBg
        else -> InkNavy
    }

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .heightIn(min = 50.dp)
            .shadow(
                elevation = if (enabled && isGlowingCyan) 10.dp else if (enabled) 4.dp else 0.dp,
                shape = shape,
                ambientColor = if (isGlowingCyan) NeonCyan else GoldAccent,
                spotColor = if (isGlowingCyan) NeonCyan else GoldAccent
            )
            .clip(shape)
            .background(bgBrush)
            .border(
                width = if (isGlowingCyan && enabled) 1.5.dp else 1.dp,
                color = when {
                    !enabled -> SilverBorder
                    isGlowingCyan -> Color.White.copy(alpha = 0.7f)
                    else -> Color(0xFFB8860B).copy(alpha = 0.4f)
                },
                shape = shape
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = textColor
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun AccentCard(
    modifier: Modifier = Modifier,
    accentColor: Color = LocalAccentPalette.current.primary,
    backgroundColor: Color = CardWhite,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = backgroundColor,
        border = BorderStroke(1.dp, LineBorder),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(accentColor)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(contentPadding),
                content = content
            )
        }
    }
}

@Composable
fun AccordionCard(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    testTag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalAccentPalette.current
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "accordion_chevron"
    )
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, if (expanded) palette.primary.copy(alpha = 0.45f) else LineBorder),
        shadowElevation = 1.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
                    .heightIn(min = 52.dp)
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = InkNavy
                        )
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate)
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse $title" else "Expand $title",
                    tint = palette.dark,
                    modifier = Modifier
                        .size(24.dp)
                        .rotate(rotation)
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                    content = content
                )
            }
        }
    }
}

@Composable
fun MindMapTree(
    rootTitle: String,
    units: List<SyllabusUnit>,
    modifier: Modifier = Modifier
) {
    val palette = LocalAccentPalette.current
    Column(modifier = modifier.fillMaxWidth()) {
        // Dark root pill
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = InkNavy,
            border = BorderStroke(1.5.dp, palette.primary)
        ) {
            Text(
                text = rootTitle,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Column(modifier = Modifier.padding(start = 18.dp)) {
            units.forEachIndexed { index, unit ->
                val isLast = index == units.lastIndex
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    // Connector stem + branch tick
                    Box(
                        modifier = Modifier
                            .width(22.dp)
                            .height(52.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeW = 2.5.dp.toPx()
                            drawLine(
                                color = palette.primary,
                                start = Offset(0f, 0f),
                                end = Offset(0f, if (isLast) size.height / 2f else size.height),
                                strokeWidth = strokeW
                            )
                            drawLine(
                                color = palette.primary,
                                start = Offset(0f, size.height / 2f),
                                end = Offset(size.width, size.height / 2f),
                                strokeWidth = strokeW
                            )
                            drawCircle(
                                color = palette.dark,
                                radius = 3.5.dp.toPx(),
                                center = Offset(0f, size.height / 2f)
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = palette.primary.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.30f))
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = unit.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = palette.dark
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = InkNavy
                                ) {
                                    Text(
                                        text = "${unit.marks} marks",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = GoldBright,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = unit.topics,
                                style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BrandTopBar(
    isAdminVerified: Boolean,
    showThemePicker: Boolean,
    onToggleThemePicker: () -> Unit,
    onOpenAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAccentPalette.current
    var tapCount by remember { mutableIntStateOf(0) }
    var lastTapTime by remember { mutableLongStateOf(0L) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = InkNavy,
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            if (palette.isQuad) {
                QuadStripeBar()
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // TechGuru Logo with subtle cyan glow & 5-tap admin trigger
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("brand_logo_button")
                        .semantics { contentDescription = "TechGuru logo" }
                        .clickable {
                            val now = System.currentTimeMillis()
                            if (now - lastTapTime > 2000L) tapCount = 0
                            lastTapTime = now
                            tapCount += 1
                            if (tapCount >= 5) {
                                tapCount = 0
                                onOpenAdmin()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(NeonCyan.copy(alpha = 0.55f), Color.Transparent)
                                )
                            )
                    )
                    Image(
                        painter = painterResource(id = R.drawable.techguru_logo),
                        contentDescription = "ICT with Ranjeet Sir TechGuru logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, NeonCyan, CircleShape)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ICT with Ranjeet Sir",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "CBSE Class 9–12 · IT 402 · IT 802 · CS 083",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = NeonCyan.copy(alpha = 0.9f)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                // Theme palette toggle
                IconButton(
                    onClick = onToggleThemePicker,
                    modifier = Modifier.testTag("theme_picker_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Palette,
                        contentDescription = "Choose color theme",
                        tint = if (showThemePicker) GoldBright else Color.White
                    )
                }
                // Admin entry icon with subtle active badge when verified
                Box(contentAlignment = Alignment.Center) {
                    IconButton(
                        onClick = onOpenAdmin,
                        modifier = Modifier.testTag("admin_panel_button")
                    ) {
                        Icon(
                            imageVector = if (isAdminVerified) {
                                Icons.Rounded.AdminPanelSettings
                            } else {
                                Icons.Outlined.AdminPanelSettings
                            },
                            contentDescription = "Admin panel sign in",
                            tint = if (isAdminVerified) GoldBright else Color.White.copy(alpha = 0.85f)
                        )
                    }
                    if (isAdminVerified) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 10.dp, end = 10.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF22C55E))
                                .border(1.dp, InkNavy, CircleShape)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuadStripeBar(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(4.dp)
    ) {
        QuadStripeColors.forEach { color ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(color)
            )
        }
    }
}

@Composable
fun ThemePickerGrid(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, LineBorder),
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Choose Theme Colour (16)",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = InkNavy
                    )
                )
                Text(
                    text = AppPalettes.getOrElse(selectedIndex) { AppPalettes[0] }.name,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = LocalAccentPalette.current.dark,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            // 2 rows of 8 swatches with 48dp minimum touch targets
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                for (row in 0..1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        for (col in 0..7) {
                            val palette = AppPalettes[row * 8 + col]
                            PaletteSwatch(
                                palette = palette,
                                selected = palette.index == selectedIndex,
                                onClick = { onSelect(palette.index) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaletteSwatch(
    palette: AccentPalette,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .testTag("theme_swatch_${palette.index}")
            .clickable(onClick = onClick)
            .semantics { contentDescription = "Theme ${palette.name}" },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(
                    if (palette.isQuad) {
                        Brush.sweepGradient(QuadStripeColors + QuadStripeColors.first())
                    } else {
                        Brush.linearGradient(listOf(palette.primary, palette.dark))
                    }
                )
                .border(
                    width = if (selected) 2.5.dp else 1.dp,
                    color = if (selected) InkNavy else Color.White,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun HeroHeader(modifier: Modifier = Modifier) {
    val palette = LocalAccentPalette.current
    val heroBrush = Brush.linearGradient(
        listOf(
            Color(0xFF0B1F3A),
            palette.dark,
            palette.primary.copy(alpha = 0.92f)
        )
    )
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        shadowElevation = 6.dp
    ) {
        Column(modifier = Modifier.background(heroBrush)) {
            if (palette.isQuad) QuadStripeBar()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "LIVE BATCH · MON–SAT · 6–7 PM",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = GoldBright,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Master CBSE\nIT & Computer Science",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 29.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Concept clarity, notes, mind maps & 400+ practice MCQs with Ranjeet Sir.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color.White.copy(alpha = 0.88f),
                            lineHeight = 18.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HeroTagPill("9–10: ₹500/mo")
                        HeroTagPill("11–12: ₹750/mo")
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                // Ranjeet Sir portrait with subtle radial smoke/halo
                Box(
                    modifier = Modifier.size(116.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(116.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.50f),
                                        NeonCyan.copy(alpha = 0.20f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Image(
                        painter = painterResource(id = R.drawable.ranjeet_sir_photo),
                        contentDescription = "Ranjeet Sir portrait",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .border(2.5.dp, GoldAccent, CircleShape)
                    )
                }
            }
            if (palette.isQuad) QuadStripeBar()
        }
    }
}

@Composable
private fun HeroTagPill(text: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = BadgeDarkBg.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.65f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            ),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun StickyCartBar(
    itemCount: Int,
    totalPrice: Int,
    onOpenCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("sticky_cart_bar")
            .clickable(onClick = onOpenCart),
        color = Color(0xFF0F2942),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.ShoppingCart,
                    contentDescription = null,
                    tint = GoldBright,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Cart ($itemCount) · Total ₹$totalPrice",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = GoldBright
            ) {
                Text(
                    text = "Checkout",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = InkNavy,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
fun QuadNavBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAccentPalette.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = InkNavy,
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(
                        if (palette.isQuad) {
                            Brush.horizontalGradient(QuadStripeColors)
                        } else {
                            Brush.horizontalGradient(listOf(palette.primary, NeonCyan, palette.primary))
                        }
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MainTab.entries.forEach { tab ->
                    val active = tab == selectedTab
                    val icon = navIconFor(tab, active)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (active) palette.primary.copy(alpha = 0.25f) else Color.Transparent
                            )
                            .testTag("nav_tab_${tab.name.lowercase()}")
                            .clickable { onSelectTab(tab) }
                            .padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                            tint = if (active) GoldBright else Color.White.copy(alpha = 0.72f),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (active) Color.White else Color.White.copy(alpha = 0.72f),
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuadNavRail(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationRail(
        modifier = modifier.fillMaxHeight(),
        containerColor = InkNavy,
        contentColor = Color.White
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        MainTab.entries.forEach { tab ->
            val active = tab == selectedTab
            NavigationRailItem(
                selected = active,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = navIconFor(tab, active),
                        contentDescription = tab.label
                    )
                },
                label = { Text(tab.label) },
                modifier = Modifier.testTag("nav_rail_${tab.name.lowercase()}"),
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = InkNavy,
                    selectedTextColor = GoldBright,
                    indicatorColor = GoldBright,
                    unselectedIconColor = Color.White.copy(alpha = 0.75f),
                    unselectedTextColor = Color.White.copy(alpha = 0.75f)
                )
            )
        }
    }
}

private fun navIconFor(tab: MainTab, active: Boolean): ImageVector = when (tab) {
    MainTab.HOME -> if (active) Icons.Rounded.Home else Icons.Outlined.Home
    MainTab.QUIZ -> if (active) Icons.Rounded.Quiz else Icons.Outlined.Quiz
    MainTab.NOTES -> if (active) Icons.Rounded.AutoStories else Icons.Outlined.AutoStories
    MainTab.COURSES -> if (active) Icons.Rounded.School else Icons.Outlined.School
}
