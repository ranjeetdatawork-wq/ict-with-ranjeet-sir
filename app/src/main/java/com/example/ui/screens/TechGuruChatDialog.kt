package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BadgeDarkBg
import com.example.ui.theme.CardWhite
import com.example.ui.theme.GoldBright
import com.example.ui.theme.InkNavy
import com.example.ui.theme.LineBorder
import com.example.ui.theme.LocalAccentPalette
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.WarmCreamBg
import com.example.ui.theme.WrongRed
import com.example.ui.theme.WrongRedBorder
import com.example.util.openWhatsApp
import com.example.viewmodel.ChatClassContext
import com.example.viewmodel.ChatMessage
import com.example.viewmodel.ChatRole
import com.example.viewmodel.ChatStatus
import com.example.viewmodel.TechGuruChatUiState

@Composable
fun TechGuruChatDialog(
    uiState: TechGuruChatUiState,
    onSelectContext: (ChatClassContext) -> Unit,
    onSendMessage: (String) -> Unit,
    onRetry: () -> Unit,
    onDismissError: () -> Unit,
    onClearChat: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val context = LocalContext.current
    val palette = LocalAccentPalette.current
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Keep latest message / streaming text visible smoothly
    val lastTextLen = uiState.messages.lastOrNull()?.text?.length ?: 0
    LaunchedEffect(uiState.messages.size, uiState.status, lastTextLen / 40) {
        val totalItems = uiState.messages.size +
            (if (uiState.status is ChatStatus.Thinking) 1 else 0) +
            (if (uiState.status is ChatStatus.Error) 1 else 0)
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    val sendAction = {
        val trimmed = inputText.trim()
        if (trimmed.isNotEmpty() && !uiState.isBusy) {
            onSendMessage(trimmed)
            inputText = ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCreamBg)
            .imePadding()
    ) {
        // Header with glowing TechGuru avatar & status
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = InkNavy,
            shadowElevation = 6.dp
        ) {
            Column(modifier = Modifier.statusBarsPadding()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(44.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(NeonCyan.copy(alpha = 0.65f), Color.Transparent)
                                    )
                                )
                        )
                        Image(
                            painter = painterResource(id = R.drawable.techguru_logo),
                            contentDescription = "TechGuru Assistant",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, NeonCyan, CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(2.dp)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF22C55E))
                                .border(1.5.dp, InkNavy, CircleShape)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TechGuru Chatbox",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when (uiState.status) {
                                is ChatStatus.Thinking -> "Thinking..."
                                is ChatStatus.Streaming -> "Typing answer..."
                                else -> "Study Assistant · Online"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = NeonCyan
                            ),
                            maxLines = 1
                        )
                    }
                    IconButton(
                        onClick = onClearChat,
                        enabled = !uiState.isBusy && uiState.messages.size > 1,
                        modifier = Modifier.testTag("chat_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteSweep,
                            contentDescription = "Clear conversation",
                            tint = if (!uiState.isBusy && uiState.messages.size > 1) {
                                Color.White
                            } else {
                                Color.White.copy(alpha = 0.35f)
                            }
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("chat_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close TechGuru Chatbox",
                            tint = Color.White
                        )
                    }
                }

                // Class context selector strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChatClassContext.entries.forEach { ctx ->
                        val active = ctx == uiState.selectedContext
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .testTag("chat_ctx_${ctx.name.lowercase()}")
                                .clickable { onSelectContext(ctx) },
                            shape = RoundedCornerShape(20.dp),
                            color = if (active) NeonCyan else Color.White.copy(alpha = 0.12f),
                            border = BorderStroke(
                                1.dp,
                                if (active) Color.White else NeonCyan.copy(alpha = 0.35f)
                            )
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = ctx.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (active) BadgeDarkBg else Color.White,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(
                            Brush.horizontalGradient(listOf(palette.primary, NeonCyan, GoldBright))
                        )
                )
            }
        }

        // Messages List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(uiState.messages, key = { it.id }) { msg ->
                ChatMessageRow(message = msg)
            }

            // Starter quick-ask chips shown when chat is fresh
            if (uiState.messages.size == 1 && !uiState.isBusy) {
                item(key = "starter_chips") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = palette.dark,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Quick questions for ${uiState.selectedContext.label}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = palette.dark,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        uiState.selectedContext.starters.forEachIndexed { idx, prompt ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("chat_starter_$idx")
                                    .clickable { onSendMessage(prompt) },
                                shape = RoundedCornerShape(12.dp),
                                color = CardWhite,
                                border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.35f)),
                                shadowElevation = 1.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = prompt,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = InkNavy,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Send,
                                        contentDescription = null,
                                        tint = palette.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        // Human mentor WhatsApp escape hatch
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable {
                                    openWhatsApp(
                                        context,
                                        "Hello Ranjeet Sir, I need help with my ${uiState.selectedContext.label} doubt."
                                    )
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = palette.primary.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.SupportAgent,
                                    contentDescription = null,
                                    tint = palette.dark,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Need Ranjeet Sir directly? Message on WhatsApp",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = palette.dark,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.status is ChatStatus.Thinking) {
                item(key = "thinking_indicator") {
                    ThinkingBubble()
                }
            }

            if (uiState.status is ChatStatus.Error) {
                val err = uiState.status
                item(key = "error_banner") {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = WrongRed.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, WrongRedBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = "Error",
                                    tint = WrongRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = err.message,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = WrongRed,
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = onDismissError) {
                                    Text("Dismiss")
                                }
                                TextButton(
                                    onClick = onRetry,
                                    modifier = Modifier.testTag("chat_retry_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Retry", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Composer
        HorizontalDivider(color = LineBorder)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = CardWhite,
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { if (it.length <= 1000) inputText = it },
                        placeholder = {
                            Text(
                                text = "Ask a doubt (SQL, Python, Calc, IT 402...)",
                                style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlate)
                            )
                        },
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Send
                        ),
                        keyboardActions = KeyboardActions(
                            onSend = { sendAction() }
                        ),
                        shape = RoundedCornerShape(22.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.primary,
                            unfocusedBorderColor = LineBorder,
                            focusedContainerColor = WarmCreamBg.copy(alpha = 0.45f),
                            unfocusedContainerColor = WarmCreamBg.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_input_field")
                    )

                    val canSend = inputText.isNotBlank() && !uiState.isBusy
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .shadow(if (canSend) 6.dp else 0.dp, CircleShape, ambientColor = NeonCyan, spotColor = NeonCyan)
                            .clip(CircleShape)
                            .background(
                                if (canSend) {
                                    Brush.linearGradient(listOf(Color(0xFF06B6D4), NeonCyan))
                                } else {
                                    Brush.linearGradient(listOf(LineBorder, LineBorder))
                                }
                            )
                            .testTag("chat_send_button")
                            .clickable(enabled = canSend, onClick = sendAction),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send message",
                            tint = if (canSend) BadgeDarkBg else MutedSlate,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatMessageRow(message: ChatMessage) {
    val palette = LocalAccentPalette.current
    val isUser = message.role == ChatRole.USER

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!isUser) {
            Image(
                painter = painterResource(id = R.drawable.techguru_logo),
                contentDescription = "TechGuru",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(28.dp)
                    .clip(CircleShape)
                    .border(1.dp, NeonCyan, CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        Surface(
            modifier = Modifier.widthIn(max = 310.dp),
            shape = if (isUser) {
                RoundedCornerShape(topStart = 16.dp, topEnd = 4.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
            } else {
                RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
            },
            color = if (isUser) palette.dark else CardWhite,
            border = if (isUser) null else BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f)),
            shadowElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp)) {
                if (!isUser) {
                    Text(
                        text = "TechGuru",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = palette.primary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                }
                if (isUser) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.White,
                            lineHeight = 20.sp
                        )
                    )
                } else {
                    FormattedChatText(
                        text = message.text,
                        isStreaming = message.isStreaming
                    )
                }
            }
        }
    }
}

@Composable
private fun ThinkingBubble() {
    val transition = rememberInfiniteTransition(label = "thinking_pulse")
    val pulseAlpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.techguru_logo),
            contentDescription = "TechGuru thinking",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .border(1.dp, NeonCyan, CircleShape)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            shape = RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp),
            color = CardWhite,
            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(3) { idx ->
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .alpha(if (idx == 1) pulseAlpha else 1.2f - pulseAlpha)
                            .clip(CircleShape)
                            .background(NeonCyan)
                    )
                }
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = "TechGuru is thinking...",
                    style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate)
                )
            }
        }
    }
}

@Composable
private fun FormattedChatText(
    text: String,
    isStreaming: Boolean
) {
    val lines = remember(text) { text.split("\n") }
    var inCodeBlock = false
    val blocks = remember(lines) {
        val result = mutableListOf<Pair<Boolean, String>>()
        val buf = StringBuilder()
        for (line in lines) {
            if (line.trimStart().startsWith("```")) {
                if (buf.isNotEmpty()) {
                    result.add(inCodeBlock to buf.toString().trimEnd('\n'))
                    buf.clear()
                }
                inCodeBlock = !inCodeBlock
            } else {
                buf.append(line).append('\n')
            }
        }
        if (buf.isNotEmpty()) {
            result.add(inCodeBlock to buf.toString().trimEnd('\n'))
        }
        result
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        blocks.forEachIndexed { idx, (isCode, content) ->
            if (isCode) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = BadgeDarkBg
                ) {
                    Text(
                        text = content,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFFE2E8F0),
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 18.sp
                        ),
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState())
                            .padding(10.dp)
                    )
                }
            } else {
                val annotated = remember(content, isStreaming, idx) {
                    val base = parseInlineMarkdown(content)
                    if (isStreaming && idx == blocks.lastIndex) {
                        buildAnnotatedString {
                            append(base)
                            append(" ▌")
                        }
                    } else {
                        base
                    }
                }
                Text(
                    text = annotated,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = InkNavy,
                        lineHeight = 20.sp
                    )
                )
            }
        }
    }
}

private fun parseInlineMarkdown(input: String): AnnotatedString = buildAnnotatedString {
    val normalized = input
        .replace(Regex("(?m)^\\s*[*-]\\s+"), "• ")
        .replace(Regex("(?m)^#{1,3}\\s+"), "")

    var i = 0
    while (i < normalized.length) {
        when {
            normalized.startsWith("**", i) -> {
                val end = normalized.indexOf("**", i + 2)
                if (end != -1) {
                    val boldText = normalized.substring(i + 2, end)
                    pushStyle(SpanStyle(fontWeight = FontWeight.Bold, color = InkNavy))
                    append(boldText)
                    pop()
                    i = end + 2
                } else {
                    append("**")
                    i += 2
                }
            }
            normalized[i] == '`' -> {
                val end = normalized.indexOf('`', i + 1)
                if (end != -1) {
                    val codeText = normalized.substring(i + 1, end)
                    pushStyle(
                        SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            background = Color(0xFFE2E8F0),
                            color = InkNavy,
                            fontSize = 13.sp
                        )
                    )
                    append(" $codeText ")
                    pop()
                    i = end + 1
                } else {
                    append('`')
                    i += 1
                }
            }
            else -> {
                append(normalized[i])
                i += 1
            }
        }
    }
}
