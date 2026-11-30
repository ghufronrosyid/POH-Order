package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.icons.PohIcons
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GlassPrimaryButton
import com.example.ui.theme.GlassTextField
import com.example.ui.theme.PohBorderGlass
import com.example.ui.theme.PohDanger
import com.example.ui.theme.PohDangerBg
import com.example.ui.theme.PohInputBgFocused
import com.example.ui.theme.PohInputBgUnfocused
import com.example.ui.theme.PohMint
import com.example.ui.theme.PohTextMuted
import com.example.ui.theme.PohTextPrimary
import com.example.ui.theme.PohTextSecondary
import com.example.ui.theme.ThemeModeToggleButton

/**
 * Login screen for POH Order Admin (single account = single store, no store picker).
 */
@Composable
fun LoginScreen(
    isLoading: Boolean,
    errorMessage: String?,
    onLogin: (String, String) -> Unit,
    onShowIntro: (() -> Unit)? = null
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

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
            modifier = Modifier.widthIn(max = 420.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(82.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(2.dp, PohMint.copy(alpha = 0.75f), CircleShape)
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_foreground_asset),
                        contentDescription = "Logo POH Order",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "POH Order Admin",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PohTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Masuk menggunakan akun admin toko Anda",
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

                GlassTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Email Admin Toko",
                    placeholder = "admin@toko.id",
                    leadingIcon = PohIcons.Mail,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    tag = "login_email_input"
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password", style = MaterialTheme.typography.labelMedium) },
                    placeholder = { Text("Masukkan password", style = MaterialTheme.typography.bodyMedium, color = PohTextMuted) },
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
                            if (!isLoading) onLogin(email, password)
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

                Spacer(modifier = Modifier.height(4.dp))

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
                        text = "Masuk ke Admin Toko",
                        icon = PohIcons.Store,
                        enabled = email.isNotBlank() && password.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        tag = "login_submit_button",
                        onClick = { onLogin(email, password) }
                    )
                }

                Text(
                    text = "Sesi admin disimpan aman dengan cookie terenkripsi (7 hari).",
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
        ThemeModeToggleButton(
            buttonSize = 42.dp,
            iconSize = 18.dp,
            tag = "theme_toggle_login_button",
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 12.dp, end = 16.dp)
        )
    }
}
