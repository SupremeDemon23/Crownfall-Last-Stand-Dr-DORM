package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ai.TauntMessage
import com.example.ai.TauntUiState
import com.example.model.BossPhase
import com.example.ui.theme.ActionCrimson
import com.example.ui.theme.ActionGold
import com.example.ui.theme.BangersFontFamily
import com.example.ui.theme.ChakraPetchFontFamily
import com.example.ui.theme.DoomEmerald
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkWhite
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.PanelDark
import com.example.ui.theme.PanelElevated

private val QUICK_TAUNTS = listOf(
    "You can't beat me!",
    "Drop that shield!",
    "I'm charging up...",
    "Any last words?"
)

@Composable
fun TauntChatDialog(
    heroName: String,
    heroColor: Color,
    lastPlayerMove: String,
    bossPhase: BossPhase,
    bossShieldActive: Boolean,
    messages: List<TauntMessage>,
    tauntUiState: TauntUiState,
    onSendTaunt: (String) -> Unit,
    onRoastLastTurn: () -> Unit,
    onUseOfflineTaunt: () -> Unit,
    onDismissError: () -> Unit,
    onDismiss: () -> Unit
) {
    var draft by remember { mutableStateOf("") }
    val isStreaming = tauntUiState is TauntUiState.Streaming
    val listState = rememberLazyListState()

    val totalItems = messages.size + if (isStreaming) 1 else 0
    LaunchedEffect(totalItems, (tauntUiState as? TauntUiState.Streaming)?.partialText?.length) {
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ComicPanel(
            containerColor = PanelDark,
            borderColor = InkBlack,
            highlightBorderColor = bossPhase.accentColor,
            shadowOffset = 5.dp,
            contentPadding = PaddingValues(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .padding(horizontal = 16.dp)
                .testTag("taunt_chat_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        DreadAvatar(
                            phase = bossPhase,
                            shieldActive = bossShieldActive,
                            hitFlash = false,
                            weakened = false,
                            size = 44.dp,
                            animateIdle = false
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.taunt_modal_title),
                                fontFamily = BangersFontFamily,
                                fontSize = 22.sp,
                                letterSpacing = 1.sp,
                                color = ActionGold,
                                maxLines = 1
                            )
                            Text(
                                text = "${bossPhase.arcLabel} • Reads your intent & battle state",
                                fontFamily = ChakraPetchFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = bossPhase.accentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("taunt_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close taunt chat",
                            tint = InkWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Conversation History
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 170.dp, max = 250.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0E1220))
                        .border(2.dp, InkBlack, RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    LazyColumn(
                        state = listState,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            TauntBubble(
                                speaker = if (msg.isBoss) "LORD DREAD" else heroName.uppercase(),
                                text = msg.text,
                                isBoss = msg.isBoss,
                                accentColor = if (msg.isBoss) bossPhase.accentColor else heroColor
                            )
                        }

                        if (tauntUiState is TauntUiState.Streaming) {
                            item(key = "streaming_reply") {
                                StreamingBossBubble(
                                    partialText = tauntUiState.partialText,
                                    accentColor = bossPhase.accentColor
                                )
                            }
                        }
                    }
                }

                // Real Error Banner (never replaced with mock lines)
                if (tauntUiState is TauntUiState.Error) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = ActionCrimson.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.5.dp, ActionCrimson),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("taunt_error_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ErrorOutline,
                                contentDescription = null,
                                tint = ActionCrimson,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tauntUiState.message,
                                fontFamily = InterFontFamily,
                                fontSize = 11.5.sp,
                                lineHeight = 15.sp,
                                color = InkWhite,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = onUseOfflineTaunt,
                                contentPadding = PaddingValues(horizontal = 6.dp)
                            ) {
                                Text(
                                    text = "OFFLINE",
                                    fontFamily = ChakraPetchFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp,
                                    color = DoomEmerald
                                )
                            }
                            TextButton(
                                onClick = onDismissError,
                                contentPadding = PaddingValues(horizontal = 6.dp)
                            ) {
                                Text(
                                    text = "OK",
                                    fontFamily = ChakraPetchFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp,
                                    color = ActionGold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Quick-intent taunt chips (48.dp touch targets)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    QuickTauntChip(
                        label = if (lastPlayerMove.isNotBlank()) "Roast: $lastPlayerMove" else "Roast my stance",
                        highlightColor = ActionGold,
                        enabled = !isStreaming,
                        testTag = "taunt_roast_chip",
                        onClick = onRoastLastTurn
                    )
                    QuickTauntChip(
                        label = "⚡ Offline Banger",
                        highlightColor = Color(0xFFC47BFF),
                        enabled = true,
                        testTag = "taunt_offline_chip",
                        onClick = onUseOfflineTaunt
                    )
                    QUICK_TAUNTS.forEachIndexed { idx, prompt ->
                        QuickTauntChip(
                            label = prompt,
                            highlightColor = DoomEmerald,
                            enabled = !isStreaming,
                            testTag = "taunt_quick_chip_$idx",
                            onClick = { onSendTaunt(prompt) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Free-form trash-talk input row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { if (it.length <= 160) draft = it },
                        placeholder = {
                            Text(
                                text = "Trash-talk Lord Dread...",
                                fontFamily = InterFontFamily,
                                fontSize = 13.sp,
                                color = InkMuted
                            )
                        },
                        singleLine = true,
                        enabled = !isStreaming,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (draft.isNotBlank() && !isStreaming) {
                                    onSendTaunt(draft)
                                    draft = ""
                                }
                            }
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = bossPhase.accentColor,
                            unfocusedBorderColor = InkBlack,
                            focusedContainerColor = PanelElevated,
                            unfocusedContainerColor = PanelElevated,
                            focusedTextColor = InkWhite,
                            unfocusedTextColor = InkWhite,
                            cursorColor = ActionGold
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("taunt_input")
                    )

                    Surface(
                        color = if (draft.isNotBlank() && !isStreaming) ActionGold else Color(0xFF282D3F),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(2.dp, InkBlack)
                    ) {
                        IconButton(
                            onClick = {
                                if (draft.isNotBlank() && !isStreaming) {
                                    onSendTaunt(draft)
                                    draft = ""
                                }
                            },
                            enabled = draft.isNotBlank() && !isStreaming,
                            modifier = Modifier
                                .size(50.dp)
                                .testTag("taunt_send_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send taunt",
                                tint = if (draft.isNotBlank() && !isStreaming) InkBlack else InkMuted,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TauntBubble(
    speaker: String,
    text: String,
    isBoss: Boolean,
    accentColor: Color
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isBoss) Alignment.Start else Alignment.End
    ) {
        Surface(
            color = if (isBoss) Color(0xFFF6F7FB) else Color(0xFF1F2740),
            shape = RoundedCornerShape(
                topStart = 10.dp,
                topEnd = 10.dp,
                bottomStart = if (isBoss) 2.dp else 10.dp,
                bottomEnd = if (isBoss) 10.dp else 2.dp
            ),
            border = BorderStroke(2.dp, if (isBoss) InkBlack else accentColor),
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                Text(
                    text = speaker,
                    fontFamily = ChakraPetchFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    letterSpacing = 0.6.sp,
                    color = if (isBoss) Color(0xFF0A4D3C) else accentColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = text,
                    fontFamily = InterFontFamily,
                    fontWeight = if (isBoss) FontWeight.SemiBold else FontWeight.Medium,
                    fontSize = 12.5.sp,
                    lineHeight = 17.sp,
                    color = if (isBoss) InkBlack else InkWhite
                )
            }
        }
    }
}

@Composable
private fun StreamingBossBubble(
    partialText: String,
    accentColor: Color
) {
    Surface(
        color = Color(0xFFF6F7FB),
        shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 2.dp, bottomEnd = 10.dp),
        border = BorderStroke(2.dp, accentColor),
        modifier = Modifier.widthIn(max = 310.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (partialText.isBlank()) {
                CircularProgressIndicator(
                    color = Color(0xFF0A4D3C),
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Lord Dread glares at you...",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = InkBlack.copy(alpha = 0.72f)
                )
            } else {
                Text(
                    text = partialText,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                    lineHeight = 17.sp,
                    color = InkBlack
                )
            }
        }
    }
}

@Composable
private fun QuickTauntChip(
    label: String,
    highlightColor: Color,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        color = if (enabled) PanelElevated else Color(0xFF151824),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.5.dp, if (enabled) highlightColor.copy(alpha = 0.85f) else InkBlack),
        modifier = Modifier
            .height(48.dp)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp)
        ) {
            Text(
                text = label,
                fontFamily = ChakraPetchFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = if (enabled) highlightColor else InkMuted,
                maxLines = 1
            )
        }
    }
}
