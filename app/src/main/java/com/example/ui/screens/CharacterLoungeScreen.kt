package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BossPhase
import com.example.model.CharacterLoungeRoster
import com.example.model.GameUiState
import com.example.model.HERO_ROSTER
import com.example.model.LoungeChatMessage
import com.example.model.LoungeUiState
import com.example.model.ReactionMood
import com.example.ui.components.ChubbyDreadAvatar
import com.example.ui.components.ChubbyHeroAvatar
import com.example.ui.components.ComicChip
import com.example.ui.components.HalftoneComicBackground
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

@Composable
fun CharacterLoungeScreen(
    state: GameUiState,
    onSelectCharacter: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onUseOfflineReply: (String) -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeChar = state.selectedLoungeCharacter
    val messages = state.loungeHistories[activeChar.id].orEmpty()
    val uiState = state.loungeUiState
    val isStreaming = uiState is LoungeUiState.Streaming
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, uiState) {
        val total = messages.size + if (uiState is LoungeUiState.Streaming) 1 else 0
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        HalftoneComicBackground(
            accentColor = activeChar.primaryColor,
            secondaryAccent = activeChar.accentColor,
            showSpeedLines = false
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 720.dp)
                .align(Alignment.Center)
                .padding(horizontal = 14.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CHARACTER AI LOUNGE",
                        fontFamily = BangersFontFamily,
                        fontSize = 28.sp,
                        letterSpacing = 1.2.sp,
                        color = ActionGold
                    )
                    Text(
                        text = "Hang out & chat with any hero or villain in character.",
                        fontFamily = InterFontFamily,
                        fontSize = 11.5.sp,
                        color = InkMuted
                    )
                }
                ComicChip(
                    text = if (activeChar.isVillain) "VILLAIN" else "HERO",
                    backgroundColor = if (activeChar.isVillain) ActionCrimson else DoomEmerald,
                    contentColor = if (activeChar.isVillain) InkWhite else InkBlack
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Horizontal Character Switcher (Character AI-style carousel!)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(CharacterLoungeRoster.ALL, key = { it.id }) { ch ->
                    val selected = ch.id == activeChar.id
                    Surface(
                        color = if (selected) ch.primaryColor else PanelDark,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            if (selected) 2.5.dp else 1.5.dp,
                            if (selected) ActionGold else ch.accentColor.copy(alpha = 0.55f)
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = ch.accentColor),
                                onClick = { onSelectCharacter(ch.id) }
                            )
                            .testTag("lounge_char_${ch.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(text = ch.emoji, fontSize = 16.sp)
                            Text(
                                text = ch.displayName,
                                fontFamily = ChakraPetchFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = InkWhite,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Active Character Spotlight Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF141828),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(2.dp, activeChar.accentColor)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val heroDef = activeChar.heroId?.let { id -> HERO_ROSTER.firstOrNull { it.id == id } }
                    val displayMood = if (isStreaming && state.loungeMood == ReactionMood.SMIRK) {
                        ReactionMood.FLEX
                    } else {
                        state.loungeMood
                    }
                    if (heroDef != null) {
                        ChubbyHeroAvatar(
                            hero = heroDef,
                            mood = displayMood,
                            size = 68.dp
                        )
                    } else {
                        ChubbyDreadAvatar(
                            phase = BossPhase.PHASE_1,
                            mood = displayMood,
                            size = 68.dp
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${activeChar.emoji} ${activeChar.displayName.uppercase()}",
                            fontFamily = BangersFontFamily,
                            fontSize = 21.sp,
                            color = activeChar.accentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = activeChar.roleLabel,
                            fontFamily = ChakraPetchFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = InkMuted,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        ComicChip(
                            text = "VIBE: ${state.loungePatternLabel}",
                            backgroundColor = if (displayMood == ReactionMood.RAGE) ActionCrimson else activeChar.accentColor,
                            contentColor = if (displayMood == ReactionMood.RAGE) InkWhite else InkBlack
                        )
                    }
                    if (isStreaming) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = activeChar.accentColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Chat History Feed
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color(0xFF0E1220), RoundedCornerShape(12.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    LoungeBubble(
                        message = msg,
                        charName = activeChar.displayName,
                        charColor = activeChar.accentColor
                    )
                }
                if (uiState is LoungeUiState.Streaming) {
                    item(key = "streaming") {
                        LoungeBubble(
                            message = LoungeChatMessage(
                                id = -1L,
                                isCharacter = true,
                                text = uiState.partialText.ifBlank { "..." }
                            ),
                            charName = activeChar.displayName,
                            charColor = activeChar.accentColor
                        )
                    }
                }
            }

            // Error Banner with explicit OFFLINE fallback option
            if (uiState is LoungeUiState.Error) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = Color(0xFF3A1620),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.5.dp, ActionCrimson),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = uiState.message,
                            modifier = Modifier.weight(1f),
                            fontFamily = InterFontFamily,
                            fontSize = 11.sp,
                            color = InkWhite,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            color = ActionGold,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.5.dp, InkBlack),
                            modifier = Modifier
                                .height(48.dp)
                                .clickable {
                                    onDismissError()
                                    onUseOfflineReply(draft)
                                }
                                .testTag("lounge_offline_error_button")
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "OFFLINE",
                                    fontFamily = ChakraPetchFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = InkBlack
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Quick Conversation Prompts + Offline Vault chip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = PanelElevated,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.5.dp, ActionGold),
                    modifier = Modifier
                        .height(48.dp)
                        .clickable { onUseOfflineReply(draft) }
                        .testTag("lounge_offline_chip")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "⚡ Offline Reply",
                            fontFamily = ChakraPetchFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp,
                            color = ActionGold
                        )
                    }
                }
                activeChar.quickPrompts.forEachIndexed { idx, prompt ->
                    Surface(
                        color = PanelDark,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.5.dp, activeChar.accentColor.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .height(48.dp)
                            .clickable(enabled = !isStreaming) {
                                onSendMessage(prompt)
                            }
                            .testTag("lounge_prompt_$idx")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = prompt,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp,
                                color = InkWhite,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Message Input Row
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { if (it.length <= 180) draft = it },
                    placeholder = {
                        Text(
                            text = "Message ${activeChar.displayName}...",
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = InkMuted
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (draft.isNotBlank() && !isStreaming) {
                                onSendMessage(draft)
                                draft = ""
                            }
                        }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = activeChar.accentColor,
                        unfocusedBorderColor = InkMuted.copy(alpha = 0.5f),
                        focusedTextColor = InkWhite,
                        unfocusedTextColor = InkWhite,
                        focusedContainerColor = PanelDark,
                        unfocusedContainerColor = PanelDark
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("lounge_message_input")
                )
                Surface(
                    color = if (draft.isNotBlank() && !isStreaming) ActionGold else PanelElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(2.dp, InkBlack)
                ) {
                    IconButton(
                        enabled = draft.isNotBlank() && !isStreaming,
                        onClick = {
                            onSendMessage(draft)
                            draft = ""
                        },
                        modifier = Modifier.testTag("lounge_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send message",
                            tint = if (draft.isNotBlank() && !isStreaming) InkBlack else InkMuted,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LoungeBubble(
    message: LoungeChatMessage,
    charName: String,
    charColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isCharacter) Arrangement.Start else Arrangement.End
    ) {
        Surface(
            color = if (message.isCharacter) Color(0xFF1E243B) else ActionGold,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(
                1.5.dp,
                if (message.isCharacter) charColor.copy(alpha = 0.8f) else InkBlack
            ),
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                Text(
                    text = if (message.isCharacter) charName.uppercase() else "YOU",
                    fontFamily = ChakraPetchFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    color = if (message.isCharacter) charColor else InkBlack.copy(alpha = 0.7f)
                )
                Text(
                    text = message.text,
                    fontFamily = InterFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = if (message.isCharacter) InkWhite else InkBlack
                )
            }
        }
    }
}
