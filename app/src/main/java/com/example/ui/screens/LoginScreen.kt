package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ui.components.AnimatedPohOrderLogo
import com.example.ui.components.rememberLoginChoreography
import com.example.ui.components.syncedRowReveal
import com.example.ui.icons.PohIcons
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GlassPrimaryButton
import com.example.ui.theme.GlassTextField
import com.example.ui.theme.PohBorderGlass
import com.example.ui.theme.PohDanger
import com.example.ui.theme.PohDangerBg
import com.example.ui.theme.PohGlassFillLight
import com.example.ui.theme.PohInputBgFocused
import com.example.ui.theme.PohInputBgUnfocused
import com.example.ui.theme.PohMint
import com.example.ui.theme.PohTextMuted
import com.example.ui.theme.PohTextPrimary
import com.example.ui.theme.PohTextSecondary
import com.example.ui.theme.ThemeModeToggleButton
import kotlinx.coroutines.launch

/**
 * Login screen for POH Order Admin (single account = single store, no store picker).
 * Features a separated multi-layer animated POH Order logo synchronized beat-by-beat
 * with every row of the login form — including a seamless choreographed arrival after Step 3.
 */
@Composable
fun LoginScreen(
    isLoading: Boolean,
    errorMessage: String?,
    onLogin: (String, String, Boolean) -> Unit,
    onShowIntro: (() -> Unit)? = null,
    entranceKey: Int = 0,
    fromOnboardingStep3: Boolean = false
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var superadminMode by remember { mutableStateOf(false) }
    var hiddenDotTapCount by remember { mutableIntStateOf(0) }
    var hiddenDotFirstTapAt by remember { mutableLongStateOf(0L) }
    val hiddenDotInteractionSource = remember { MutableInteractionSource() }

    val choreography = rememberLoginChoreography(
        entranceKey = entranceKey,
        fromOnboardingStep3 = fromOnboardingStep3
    )
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            GlassCard(
                highlightBorder = true,
                contentPadding = PaddingValues(24.dp),
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .syncedRowReveal(
                        progress = choreography.cardProgress.value,
                        slideDistanceDp = if (fromOnboardingStep3) 34f else 22f,
                        startScale = if (fromOnboardingStep3) 0.94f else 0.97f
                    )
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // BEAT 0..6: Separated POH Order vector logo (Headband, Left/Right Earcups,
                    // Curved Mic Boom, Gold Mic Orb, 4-Point AI Sparkle Star, Lock-in Shimmer)
                    AnimatedPohOrderLogo(
                        choreography = choreography,
                        isLoading = isLoading,
                        size = 96.dp,
                        onClick = {
                            scope.launch { choreography.replayLogoOnly() }
                        }
                    )

                    // BEAT 2 (synced with Earcup pills snapping into place): Header Row
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .syncedRowReveal(
                                progress = choreography.headerRowProgress.value,
                                slideDistanceDp = 18f,
                                startScale = 0.96f
                            )
                    ) {
                        if (superadminMode || fromOnboardingStep3) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = PohGlassFillLight,
                                border = BorderStroke(1.dp, PohMint.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .padding(bottom = 8.dp)
                                    .testTag("login_step3_ready_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (superadminMode) PohIcons.ShieldCheck else PohIcons.Sparkles,
                                        contentDescription = null,
                                        tint = PohMint,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = if (superadminMode) "MODE SUPERADMIN" else "POH Agent Siap Aktif",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PohMint,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Text(
                            text = if (superadminMode) "POH Superadmin" else "POH Order Admin",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PohTextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (superadminMode) {
                                "Masuk menggunakan akun superadmin POH Agent"
                            } else {
                                "Masuk menggunakan akun admin toko Anda"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = PohTextSecondary
                        )
                    }

                    AnimatedVisibility(
                        visible = !errorMessage.isNullOrBlank(),
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(PohDangerBg)
                                .border(1.dp, PohDanger.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = PohIcons.Alert,
                                contentDescription = null,
                                tint = PohDanger,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = PohDanger
                            )
                        }
                    }

                    // BEAT 3 (synced with Mic Boom Arm sweeping out): Email Input Row
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .syncedRowReveal(
                                progress = choreography.emailRowProgress.value,
                                slideDistanceDp = 22f,
                                startScale = 0.965f
                            )
                    ) {
                        GlassTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = if (superadminMode) "Email Superadmin" else "Email Admin Toko",
                            placeholder = if (superadminMode) "superadmin@poh.id" else "admin@toko.id",
                            leadingIcon = PohIcons.Mail,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            ),
                            tag = "login_email_input"
                        )
                    }

                    // BEAT 4 (synced with Gold Mic Tip Orb landing): Password Input Row
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .syncedRowReveal(
                                progress = choreography.passwordRowProgress.value,
                                slideDistanceDp = 22f,
                                startScale = 0.965f
                            )
                    ) {
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password", style = MaterialTheme.typography.labelMedium) },
                            placeholder = {
                                Text(
                                    "Masukkan password",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PohTextMuted
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = PohIcons.Lock,
                                    contentDescription = null,
                                    tint = PohMint,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            trailingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .clickable { passwordVisible = !passwordVisible },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (passwordVisible) PohIcons.EyeOff else PohIcons.Eye,
                                        contentDescription = if (passwordVisible) "Sembunyikan password" else "Lihat password",
                                        tint = PohTextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (!isLoading) onLogin(email, password, superadminMode)
                                }
                            ),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PohMint,
                                unfocusedBorderColor = PohBorderGlass,
                                focusedContainerColor = PohInputBgFocused,
                                unfocusedContainerColor = PohInputBgUnfocused,
                                focusedLabelColor = PohMint,
                                unfocusedLabelColor = PohTextSecondary,
                                focusedTextColor = PohTextPrimary,
                                unfocusedTextColor = PohTextPrimary,
                                cursorColor = PohMint
                            ),
                            textStyle = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_password_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // BEAT 5 (synced with 4-Point AI Sparkle Star blooming): Submit Button Row
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .syncedRowReveal(
                                progress = choreography.buttonRowProgress.value,
                                slideDistanceDp = 24f,
                                startScale = 0.95f
                            )
                    ) {
                        if (isLoading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = PohMint,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        } else {
                            GlassPrimaryButton(
                                text = if (superadminMode) "Masuk ke Superadmin" else "Masuk ke Admin Toko",
                                icon = if (superadminMode) PohIcons.ShieldCheck else PohIcons.Store,
                                enabled = email.isNotBlank() && password.isNotBlank(),
                                modifier = Modifier.fillMaxWidth(),
                                tag = "login_submit_button",
                                onClick = { onLogin(email, password, superadminMode) }
                            )
                        }
                    }

                    // BEAT 6 (synced with final logo lock-in shimmer): Footer & Replay Intro Row
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .syncedRowReveal(
                                progress = choreography.footerRowProgress.value,
                                slideDistanceDp = 16f,
                                startScale = 0.98f
                            )
                    ) {
                        Text(
                            text = if (superadminMode) {
                                "Akses superadmin tetap diverifikasi server."
                            } else {
                                "Sesi admin disimpan aman dengan cookie terenkripsi (7 hari)."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = PohTextMuted
                        )

                        if (onShowIntro != null) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onShowIntro() }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("login_replay_intro_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = PohIcons.Bot,
                                    contentDescription = null,
                                    tint = PohMint,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Lihat Intro POH Agent AI",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PohMint
                                )
                            }
                        }
                    }
                }
            }
        }

        // Titik akses tersembunyi: ketuk 5 kali dalam 3 detik untuk
        // berpindah mode login. Ini hanya pintu UI; otorisasi tetap
        // sepenuhnya diverifikasi server berdasarkan role akun.
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 4.dp, bottom = 4.dp)
                .size(48.dp)
                .clickable(
                    interactionSource = hiddenDotInteractionSource,
                    indication = null
                ) {
                    val now = System.currentTimeMillis()
                    if (hiddenDotTapCount == 0 || now - hiddenDotFirstTapAt > 3_000L) {
                        hiddenDotFirstTapAt = now
                        hiddenDotTapCount = 1
                    } else {
                        hiddenDotTapCount += 1
                    }
                    if (hiddenDotTapCount >= 5) {
                        superadminMode = !superadminMode
                        password = ""
                        passwordVisible = false
                        hiddenDotTapCount = 0
                        hiddenDotFirstTapAt = 0L
                    }
                }
                .testTag("hidden_superadmin_dot"),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(
                        if (superadminMode) PohMint.copy(alpha = 0.92f)
                        else PohTextMuted.copy(alpha = 0.28f)
                    )
            )
        }

        ThemeModeToggleButton(
            buttonSize = 42.dp,
            iconSize = 18.dp,
            tag = "theme_toggle_login_button",
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 12.dp, end = 16.dp)
                .syncedRowReveal(
                    progress = choreography.cardProgress.value,
                    slideDistanceDp = -12f,
                    startScale = 0.92f
                )
        )
    }
}
