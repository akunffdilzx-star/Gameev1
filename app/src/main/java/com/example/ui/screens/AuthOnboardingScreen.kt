package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.social.UserAccountProfile
import com.example.ui.theme.FluxAmber
import com.example.ui.theme.FluxCoral
import com.example.ui.theme.FluxCyan
import com.example.ui.theme.FluxMint
import com.example.ui.theme.FluxPink
import com.example.ui.theme.FluxPurple
import com.example.ui.theme.GlassFillElevated
import com.example.ui.theme.LiquidGlassBackdrop
import com.example.ui.theme.LiquidGlassButton
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AuthGateScreen(
    isSigningIn: Boolean,
    errorMessage: String?,
    onSignInWithGoogle: () -> Unit
) {
    LiquidGlassBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
            ) {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    fillColor = GlassFillElevated,
                    accentColor = FluxCyan
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(18.dp))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_hero_aurora_1797613278807),
                                contentDescription = "Flux Party",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color(0xBB0A0F24))
                                        )
                                    ),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Text(
                                    text = "Flux Party",
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(bottom = 14.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = "Masuk dengan Akun Google",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Masuk untuk mabar online, tambah teman, voice chat, dan naik rank.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(18.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FeatureBullet(Icons.Rounded.Badge, FluxCyan, "ID unik 5 angka otomatis")
                            FeatureBullet(Icons.Rounded.GroupAdd, FluxMint, "Tambah teman & invite mabar")
                            FeatureBullet(Icons.Rounded.EmojiEvents, FluxAmber, "Rank musiman Pemula → Abadi")
                            FeatureBullet(Icons.Rounded.Mic, FluxPink, "Voice chat ON/OFF mic")
                        }

                        if (!errorMessage.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            androidx.compose.foundation.text.selection.SelectionContainer {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(FluxCoral.copy(alpha = 0.14f))
                                        .border(1.dp, FluxCoral.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = errorMessage,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = FluxCoral,
                                        textAlign = TextAlign.Start
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(22.dp))
                        if (isSigningIn) {
                            CircularProgressIndicator(color = FluxCyan)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Menghubungkan akun Google...",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        } else {
                            LiquidGlassButton(
                                text = "Login dengan Google",
                                onClick = onSignInWithGoogle,
                                leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Login, contentDescription = null, tint = Color.White) },
                                accentStart = FluxCyan,
                                accentEnd = FluxPurple,
                                testTag = "auth_google_signin_button",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NicknameOnboardingScreen(
    account: UserAccountProfile,
    currentPhotoPath: String?,
    isBusy: Boolean,
    errorMessage: String?,
    onPickPhoto: (Uri) -> Unit,
    onSaveNickname: (nickname: String, avatarIndex: Int) -> Unit,
    onSignOut: () -> Unit
) {
    var nickname by remember(account.uid) { mutableStateOf(account.nickname.takeIf { it != "Pemain" } ?: "") }
    var selectedAvatar by remember(account.uid) { mutableIntStateOf(account.avatarIndex) }
    var localError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickPhoto(uri)
    }

    LiquidGlassBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
            ) {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    fillColor = GlassFillElevated,
                    accentColor = FluxMint
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Atur Nickname & Profil",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(FluxCyan.copy(alpha = 0.16f))
                                .border(1.dp, FluxCyan.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Badge, contentDescription = null, tint = FluxCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ID: ${account.uniqueId}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = FluxCyan
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        Box(contentAlignment = Alignment.BottomEnd) {
                            AvatarBadge(
                                index = selectedAvatar,
                                photoPath = currentPhotoPath,
                                modifier = Modifier.size(84.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(FluxCyan)
                                    .border(2.dp, Color(0xFF0E1428), CircleShape)
                                    .clickable {
                                        photoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddAPhoto,
                                    contentDescription = "Pilih foto profil",
                                    tint = Color.Black,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            for (idx in 0..5) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .border(
                                            width = if (selectedAvatar == idx) 2.5.dp else 1.dp,
                                            color = if (selectedAvatar == idx) FluxMint else Color.White.copy(alpha = 0.2f),
                                            shape = CircleShape
                                        )
                                        .clickable { selectedAvatar = idx }
                                        .padding(2.dp)
                                ) {
                                    AvatarBadge(index = idx, modifier = Modifier.size(38.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        OutlinedTextField(
                            value = nickname,
                            onValueChange = {
                                if (it.length <= 20) {
                                    nickname = it
                                    localError = null
                                }
                            },
                            label = { Text("Nickname") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_nickname_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = FluxMint,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.30f),
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedLabelColor = FluxMint,
                                unfocusedLabelColor = TextSecondary
                            )
                        )

                        val shownErr = localError ?: errorMessage
                        if (!shownErr.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = shownErr,
                                style = MaterialTheme.typography.bodySmall,
                                color = FluxCoral
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                        if (isBusy) {
                            CircularProgressIndicator(color = FluxMint)
                        } else {
                            LiquidGlassButton(
                                text = "Simpan & Mulai Main",
                                onClick = {
                                    val cleaned = nickname.trim()
                                    if (cleaned.length < 2) {
                                        localError = "Nickname minimal 2 karakter."
                                    } else {
                                        onSaveNickname(cleaned, selectedAvatar)
                                    }
                                },
                                leadingIcon = { Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White) },
                                accentStart = FluxMint,
                                accentEnd = FluxCyan,
                                testTag = "onboarding_save_nickname_button",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(onClick = onSignOut) {
                            Text("Ganti Akun Google", color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureBullet(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    text: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(text = text, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
    }
}
