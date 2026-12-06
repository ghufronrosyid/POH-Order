package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ChatMessage
import com.example.data.model.ChatSession
import com.example.data.model.Faq
import com.example.data.model.FaqSuggestion
import com.example.data.model.formatIsoToWib
import com.example.ui.icons.PohIcons
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GlassEmptyState
import com.example.ui.theme.GlassIconBadge
import com.example.ui.theme.GlassInnerBox
import com.example.ui.theme.GlassOutlinedButton
import com.example.ui.theme.GlassOverlayLoadingBar
import com.example.ui.theme.GlassPrimaryButton
import com.example.ui.theme.GlassPullToRefresh
import com.example.ui.theme.GlassSegmentedControl
import com.example.ui.theme.GlassSwitch
import com.example.ui.theme.GlassTextField
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.theme.PohAlertTone
import com.example.ui.theme.PohBorderGlass
import com.example.ui.theme.PohBottomNavClearance
import com.example.ui.theme.PohDanger
import com.example.ui.theme.PohDangerBg
import com.example.ui.theme.PohGlassDialog
import com.example.ui.theme.PohGlassFill
import com.example.ui.theme.PohGlassFillLight
import com.example.ui.theme.PohInfo
import com.example.ui.theme.PohMint
import com.example.ui.theme.PohSuccess
import com.example.ui.theme.PohSurfaceElevated
import com.example.ui.theme.PohTealAccent
import com.example.ui.theme.PohTealPrimary
import com.example.ui.theme.PohTextMuted
import com.example.ui.theme.PohTextPrimary
import com.example.ui.theme.PohTextSecondary
import com.example.ui.theme.FixedGlassHeaderTitle
import com.example.ui.theme.FixedGlassTopBar
import com.example.ui.theme.PohTopBarClearance
import com.example.ui.theme.StatusPill
import com.example.ui.theme.SubScreenTopBar
import com.example.ui.theme.ThemeModeToggleButton
import com.example.ui.theme.rememberIsListScrolled
import com.example.viewmodel.PohAdminUiState
import com.example.viewmodel.PohAdminViewModel

@Composable
fun ChatAiScreen(
    state: PohAdminUiState,
    onRefresh: () -> Unit,
    onOpenSession: (String) -> Unit,
    onCloseSession: () -> Unit,
    onDeleteSession: (String) -> Unit,
    onUpsertFaq: (String?, String, String, Boolean) -> Unit,
    onToggleFaqActive: (Faq) -> Unit,
    onDeleteFaq: (String) -> Unit,
    onApproveSuggestion: (FaqSuggestion, String, String) -> Unit,
    onRejectSuggestion: (String) -> Unit,
    onLoadMoreSessions: () -> Unit = {},
    onLoadMoreFaqs: () -> Unit = {},
    onShowMessage: (String) -> Unit = {}
) {
    val activeSession = state.chatSessions.find { it.sessionId == state.selectedChatSessionId }

    var segmentIdx by remember { mutableIntStateOf(0) }
    var editingFaq by remember { mutableStateOf<Faq?>(null) }
    var showFaqDialog by remember { mutableStateOf(false) }
    var deletingSession by remember { mutableStateOf<ChatSession?>(null) }
    var approvingSuggestion by remember { mutableStateOf<FaqSuggestion?>(null) }

    AnimatedContent(
        targetState = activeSession,
        contentKey = { it?.sessionId },
        transitionSpec = {
            if (targetState != null) {
                (fadeIn(tween(200)) + slideInHorizontally(tween(220)) { it / 10 }) togetherWith
                    fadeOut(tween(140)) using SizeTransform(clip = false)
            } else {
                (fadeIn(tween(180)) + slideInHorizontally(tween(200)) { -it / 12 }) togetherWith
                    (fadeOut(tween(140)) + slideOutHorizontally(tween(160)) { it / 12 }) using SizeTransform(clip = false)
            }
        },
        label = "chat_list_detail_transition"
    ) { sessionTarget ->
        if (sessionTarget != null) {
            ChatSessionDetailView(
                session = sessionTarget,
                messages = state.activeChatMessages,
                isLoading = state.isChatMessagesLoading,
                onBack = onCloseSession,
                onDelete = { onDeleteSession(sessionTarget.sessionId) },
                onShowMessage = onShowMessage
            )
        } else {
            val listState = rememberLazyListState()
            val isScrolled by rememberIsListScrolled(listState)
            Box(modifier = Modifier.fillMaxSize()) {
                GlassPullToRefresh(
                    isRefreshing = state.isChatLoading,
                    onRefresh = onRefresh,
                    indicatorTopPadding = PohTopBarClearance
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = PohTopBarClearance, bottom = PohBottomNavClearance),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                GlassSegmentedControl(
                    options = listOf(
                        "Sesi (${state.chatSessions.size})",
                        "FAQ (${state.faqs.size})",
                        "Saran AI (${state.faqSuggestions.size})"
                    ),
                    selectedIndex = segmentIdx,
                    onSelect = { segmentIdx = it }
                )
            }
        }

        when (segmentIdx) {
            0 -> {
                if (state.chatSessions.isEmpty() && !state.isChatLoading) {
                    item {
                        GlassEmptyState(
                            icon = PohIcons.Chat,
                            title = "Belum Ada Sesi Chat",
                            subtitle = "Percakapan pelanggan dengan asisten AI toko akan tampil di sini."
                        )
                    }
                } else {
                    items(state.chatSessions, key = { it.sessionId }) { session ->
                        ChatSessionCard(
                            session = session,
                            onClick = { onOpenSession(session.sessionId) },
                            onDeleteClick = { deletingSession = session }
                        )
                    }
                    if (state.hasMoreChatSessions) {
                        item {
                            GlassOutlinedButton(
                                text = if (state.isLoadingMoreChats) "Memuat Sesi..." else "Muat Sesi Lainnya",
                                icon = PohIcons.Refresh,
                                tint = PohMint,
                                enabled = !state.isLoadingMoreChats,
                                modifier = Modifier.fillMaxWidth(),
                                tag = "load_more_chats_button",
                                onClick = onLoadMoreSessions
                            )
                        }
                    }
                }
            }

            1 -> {
                if (state.faqs.isEmpty() && !state.isChatLoading) {
                    item {
                        GlassEmptyState(
                            icon = PohIcons.Bot,
                            title = "Belum Ada FAQ Toko",
                            subtitle = "Tambahkan FAQ agar AI menjawab pertanyaan pelanggan secara akurat."
                        )
                    }
                } else {
                    items(state.faqs, key = { it.id }) { faq ->
                        FaqItemCard(
                            faq = faq,
                            onToggleActive = { onToggleFaqActive(faq) },
                            onEdit = {
                                editingFaq = faq
                                showFaqDialog = true
                            },
                            onDelete = { onDeleteFaq(faq.id) }
                        )
                    }
                    // AN-R2: halaman FAQ berikutnya (hasMore dari server).
                    if (state.hasMoreFaqs) {
                        item {
                            GlassOutlinedButton(
                                text = if (state.isLoadingMoreFaqs) "Memuat FAQ..." else "Muat FAQ Lainnya",
                                icon = PohIcons.Refresh,
                                tint = PohMint,
                                enabled = !state.isLoadingMoreFaqs,
                                modifier = Modifier.fillMaxWidth(),
                                tag = "load_more_faqs_button",
                                onClick = onLoadMoreFaqs
                            )
                        }
                    }
                }
            }

            else -> {
                if (state.faqSuggestions.isEmpty() && !state.isChatLoading) {
                    item {
                        GlassEmptyState(
                            icon = PohIcons.Sparkles,
                            title = "Tidak Ada Saran Menunggu",
                            subtitle = "Usulan FAQ dari percakapan AI pelanggan akan muncul di sini."
                        )
                    }
                } else {
                    items(state.faqSuggestions, key = { it.id }) { suggestion ->
                        AiSuggestionCard(
                            suggestion = suggestion,
                            onApproveClick = { approvingSuggestion = suggestion },
                            onRejectClick = { onRejectSuggestion(suggestion.id) }
                        )
                    }
                }
            }
        }
                    }
                }

                FixedGlassTopBar(
                    isScrolled = isScrolled,
                    modifier = Modifier.align(Alignment.TopCenter)
                ) {
                    FixedGlassHeaderTitle(
                        title = "Konsultasi AI",
                        subtitle = "Riwayat chat bot, FAQ & saran AI",
                        isScrolled = isScrolled,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        ThemeModeToggleButton(
                            buttonSize = 40.dp,
                            iconSize = 18.dp,
                            tag = "theme_toggle_chat_button"
                        )
                        AnimatedVisibility(
                            visible = segmentIdx == 1,
                            enter = fadeIn(tween(180)) + expandHorizontally(),
                            exit = fadeOut(tween(140)) + shrinkHorizontally()
                        ) {
                            GlassPrimaryButton(
                                text = "FAQ Baru",
                                icon = PohIcons.Plus,
                                tag = "add_faq_button",
                                onClick = {
                                    editingFaq = null
                                    showFaqDialog = true
                                }
                            )
                        }
                    }
                }

                GlassOverlayLoadingBar(
                    visible = state.isMutatingAction(PohAdminViewModel.MUT_CHAT, PohAdminViewModel.MUT_FAQ),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 64.dp)
                )
            }
        }
    }

    if (showFaqDialog) {
        FaqEditorDialog(
            faq = editingFaq,
            onDismiss = { showFaqDialog = false },
            onSave = { q, a, active ->
                onUpsertFaq(editingFaq?.id, q, a, active)
                showFaqDialog = false
            }
        )
    }

    approvingSuggestion?.let { suggestion ->
        ApproveSuggestionDialog(
            suggestion = suggestion,
            onDismiss = { approvingSuggestion = null },
            onConfirm = { q, a ->
                onApproveSuggestion(suggestion, q, a)
                approvingSuggestion = null
            }
        )
    }

    deletingSession?.let { target ->
        PohGlassDialog(
            onDismissRequest = { deletingSession = null },
            title = "Hapus Sesi Chat?",
            subtitle = "Riwayat percakapan pelanggan",
            tone = PohAlertTone.DANGER,
            icon = PohIcons.Trash,
            tag = "delete_chat_dialog",
            confirmButton = {
                GlassPrimaryButton(
                    text = "Hapus",
                    icon = PohIcons.Trash,
                    containerColor = PohDanger,
                    contentColor = Color.White,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        onDeleteSession(target.sessionId)
                        deletingSession = null
                    }
                )
            }
        ) {
            GlassInnerBox {
                Text(
                    text = "Riwayat percakapan sesi ${target.sessionId.take(12)} akan dihapus permanen.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PohTextSecondary
                )
            }
        }
    }
}

@Composable
private fun ChatSessionCard(
    session: ChatSession,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    GlassCard(
        contentPadding = PaddingValues(14.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlassIconBadge(icon = PohIcons.Chat, tint = PohMint)
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sesi #${session.sessionId.take(8)}",
                        style = MonoMetricSmall,
                        color = PohMint,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    StatusPill(
                        text = "${session.count} pesan",
                        color = PohTealAccent,
                        icon = PohIcons.Bot
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = session.lastMsg.ifBlank { "(Tanpa pesan)" },
                    style = MaterialTheme.typography.bodySmall,
                    color = PohTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                onClick = onDeleteClick,
                shape = CircleShape,
                color = PohDangerBg,
                border = BorderStroke(1.dp, PohDanger.copy(alpha = 0.35f)),
                modifier = Modifier
                    .size(42.dp)
                    .testTag("delete_chat_${session.sessionId}")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(PohIcons.Trash, contentDescription = "Hapus sesi", tint = PohDanger, modifier = Modifier.size(17.dp))
                }
            }
        }
    }
}

/**
 * Read-only transcript viewer + delete session (no reply box per backend spec).
 */
@Composable
private fun ChatSessionDetailView(
    session: ChatSession,
    messages: List<ChatMessage>,
    isLoading: Boolean,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val clipboardManager = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current
    val detailListState = rememberLazyListState()
    val detailScrolled by rememberIsListScrolled(detailListState)

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = detailListState,
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = PohTopBarClearance, bottom = PohBottomNavClearance),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

        if (messages.isEmpty() && !isLoading) {
            item {
                GlassEmptyState(
                    icon = PohIcons.Chat,
                    title = "Percakapan Kosong",
                    subtitle = "Tidak ada pesan pada sesi chat ini."
                )
            }
        } else {
            items(messages) { msg ->
                val isBot = msg.role.equals("assistant", ignoreCase = true)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isBot) Arrangement.End else Arrangement.Start
                ) {
                    val bubbleShape = RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (isBot) 18.dp else 4.dp,
                        bottomEnd = if (isBot) 4.dp else 18.dp
                    )
                    Column(
                        modifier = Modifier
                            .widthIn(max = 295.dp)
                            .clip(bubbleShape)
                            .background(if (isBot) PohTealPrimary.copy(alpha = 0.3f) else PohGlassFillLight)
                            .border(
                                1.dp,
                                if (isBot) PohMint.copy(alpha = 0.35f) else PohBorderGlass,
                                bubbleShape
                            )
                            .padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (isBot) PohIcons.Bot else PohIcons.User,
                                contentDescription = null,
                                tint = if (isBot) PohMint else PohTextSecondary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (isBot) "AI Bot • ${formatIsoToWib(msg.createdAt, false)}" else "Pelanggan • ${formatIsoToWib(msg.createdAt, false)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isBot) PohMint else PohTextMuted
                            )
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = msg.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PohTextPrimary
                        )
                    }
                }
            }
        }
        }
        SubScreenTopBar(
            title = "Sesi #${session.sessionId.take(8)}",
            subtitle = "${session.count} pesan • Riwayat AI (hanya baca)",
            onBack = onBack,
            isScrolled = detailScrolled,
            modifier = Modifier.align(Alignment.TopCenter),
            trailing = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(session.sessionId))
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onShowMessage("ID sesi chat disalin")
                        },
                        shape = CircleShape,
                        color = PohTealPrimary.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, PohMint.copy(alpha = 0.35f)),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(PohIcons.Copy, contentDescription = "Salin ID sesi", tint = PohMint, modifier = Modifier.size(17.dp))
                        }
                    }
                    Surface(
                        onClick = onDelete,
                        shape = CircleShape,
                        color = PohDangerBg,
                        border = BorderStroke(1.dp, PohDanger.copy(alpha = 0.4f)),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(PohIcons.Trash, contentDescription = "Hapus sesi chat", tint = PohDanger, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        )
        GlassOverlayLoadingBar(
            visible = isLoading,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 64.dp)
        )
    }
}

@Composable
private fun FaqItemCard(
    faq: Faq,
    onToggleActive: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val sourceColor = when (faq.source) {
        "AI_LEARNED" -> PohInfo
        "TEMPLATE" -> PohTealAccent
        else -> PohMint
    }
    GlassCard(contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusPill(text = faq.source.replace("_", " "), color = sourceColor)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (faq.isActive) "Aktif" else "Nonaktif",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (faq.isActive) PohSuccess else PohTextMuted
                )
                GlassSwitch(
                    checked = faq.isActive,
                    onCheckedChange = { onToggleActive() },
                    tag = "faq_switch_${faq.id}"
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = faq.question, style = MaterialTheme.typography.titleSmall, color = PohTextPrimary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = faq.answer, style = MaterialTheme.typography.bodySmall, color = PohTextSecondary)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassOutlinedButton(text = "Edit", icon = PohIcons.Edit, onClick = onEdit)
            Spacer(modifier = Modifier.size(8.dp))
            GlassOutlinedButton(text = "Hapus", icon = PohIcons.Trash, tint = PohDanger, onClick = onDelete)
        }
    }
}

@Composable
private fun AiSuggestionCard(
    suggestion: FaqSuggestion,
    onApproveClick: () -> Unit,
    onRejectClick: () -> Unit
) {
    GlassCard(highlightBorder = true, contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusPill(text = "Usulan AI", color = PohMint, icon = PohIcons.Sparkles)
            Text(
                text = formatIsoToWib(suggestion.createdAt),
                style = MaterialTheme.typography.labelSmall,
                color = PohTextMuted
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = suggestion.question,
            style = MaterialTheme.typography.titleSmall,
            color = PohTextPrimary,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        GlassInnerBox {
            Text("Balasan AI Sebelumnya:", style = MaterialTheme.typography.labelSmall, color = PohMint)
            Spacer(modifier = Modifier.height(3.dp))
            Text(suggestion.aiReply, style = MaterialTheme.typography.bodySmall, color = PohTextSecondary)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GlassOutlinedButton(
                text = "Tolak",
                icon = PohIcons.X,
                tint = PohDanger,
                onClick = onRejectClick,
                modifier = Modifier.weight(0.8f)
            )
            GlassPrimaryButton(
                text = "Jadikan FAQ",
                icon = PohIcons.Check,
                onClick = onApproveClick,
                modifier = Modifier.weight(1.3f),
                tag = "convert_suggestion_${suggestion.id}"
            )
        }
    }
}

@Composable
private fun ApproveSuggestionDialog(
    suggestion: FaqSuggestion,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var question by remember { mutableStateOf(suggestion.question) }
    var answer by remember { mutableStateOf(suggestion.aiReply) }

    PohGlassDialog(
        onDismissRequest = onDismiss,
        title = "Jadikan FAQ Aktif",
        subtitle = "Latih POH Agent dengan jawaban resmi",
        tone = PohAlertTone.BRAND,
        icon = PohIcons.Sparkles,
        tag = "approve_suggestion_dialog",
        confirmButton = {
            GlassPrimaryButton(
                text = "Setujui & Simpan",
                icon = PohIcons.Check,
                enabled = question.isNotBlank() && answer.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                onClick = { onConfirm(question, answer) }
            )
        }
    ) {
        Text(
            text = "Anda dapat menyempurnakan pertanyaan dan jawaban final sebelum disimpan sebagai FAQ AI.",
            style = MaterialTheme.typography.bodySmall,
            color = PohTextSecondary
        )
        GlassTextField(
            value = question,
            onValueChange = { if (it.length <= 300) question = it },
            label = "Pertanyaan (maks 300)",
            singleLine = false,
            minLines = 2
        )
        GlassTextField(
            value = answer,
            onValueChange = { if (it.length <= 2000) answer = it },
            label = "Jawaban Final (wajib, maks 2000)",
            singleLine = false,
            minLines = 3
        )
    }
}

@Composable
private fun FaqEditorDialog(
    faq: Faq?,
    onDismiss: () -> Unit,
    onSave: (String, String, Boolean) -> Unit
) {
    var question by remember { mutableStateOf(faq?.question ?: "") }
    var answer by remember { mutableStateOf(faq?.answer ?: "") }
    var isActive by remember { mutableStateOf(faq?.isActive ?: true) }

    PohGlassDialog(
        onDismissRequest = onDismiss,
        title = if (faq == null) "Tambah FAQ Toko" else "Edit FAQ Toko",
        subtitle = "Pengetahuan AI Customer Service",
        tone = PohAlertTone.BRAND,
        icon = PohIcons.Bot,
        tag = "faq_editor_dialog",
        confirmButton = {
            GlassPrimaryButton(
                text = "Simpan FAQ",
                icon = PohIcons.Check,
                enabled = question.isNotBlank() && answer.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                onClick = { onSave(question, answer, isActive) }
            )
        }
    ) {
        GlassTextField(
            value = question,
            onValueChange = { if (it.length <= 300) question = it },
            label = "Pertanyaan (maks 300)",
            singleLine = false,
            minLines = 2
        )
        GlassTextField(
            value = answer,
            onValueChange = { if (it.length <= 2000) answer = it },
            label = "Jawaban AI Toko (maks 2000)",
            singleLine = false,
            minLines = 3
        )
        if (faq != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Aktifkan di AI Bot", style = MaterialTheme.typography.bodySmall, color = PohTextPrimary)
                GlassSwitch(checked = isActive, onCheckedChange = { isActive = it })
            }
        }
    }
}
