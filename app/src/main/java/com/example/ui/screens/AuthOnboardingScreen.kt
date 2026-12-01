package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.attemptAutoSignIn
import com.example.auth.onGoogleSignInClicked
import com.example.ui.components.GlassCard
import com.example.ui.components.GizliGradientButton
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DeepPlumInk
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GizliBrushes
import com.example.ui.theme.NeonFuchsia
import com.example.ui.theme.SoftPlumMuted

private data class OnboardingSlide(
    val number: String,
    val title: String,
    val subtitle: String,
    val badge: String
)

private val onboardingSlides = listOf(
    OnboardingSlide("01", "Anlat", "İçinde tuttuklarını kimliğini gizleyerek ya da kendi profilinle güvenle paylaş.", "🤫 Gizli İtiraflar"),
    OnboardingSlide("02", "Keşfet", "Binlerce gerçek hikâyeyi, 24 saatlik anlık paylaşımları ve gece itiraflarını keşfet.", "🔥 Canlı Topluluk"),
    OnboardingSlide("03", "Bağlan", "Anonim mesajlar, kaybolan anlık fotoğraflar ve canlı sohbet odalarıyla bağ kur.", "💬 Güvenli Mesaj"),
    OnboardingSlide("04", "Kazan", "Abonelikler, ücretli premium içerikler ve Gems destekleriyle topluluğundan gelir elde et.", "💎 Creator Studio")
)

@Composable
fun AuthOnboardingScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var slideIndex by remember { mutableIntStateOf(0) }
    var showLoginView by remember { mutableStateOf(false) }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = { /* wait for interactive Google Sign-In */ },
            scope = scope
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GizliBrushes.screenBackground)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar with Brand Logo + Skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .shadow(8.dp, RoundedCornerShape(14.dp), ambientColor = ElectricViolet)
                            .clip(RoundedCornerShape(14.dp))
                            .background(GizliBrushes.primaryNeon),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Gizli Logo",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "GİZLİ",
                            style = MaterialTheme.typography.titleLarge,
                            color = DeepPlumInk,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        )
                        Text(
                            text = "Hidden Social",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonFuchsia
                        )
                    }
                }
                if (!showLoginView) {
                    TextButton(
                        onClick = { showLoginView = true },
                        modifier = Modifier.testTag("skip_onboarding_button")
                    ) {
                        Text("Giriş Yap", color = ElectricViolet, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Hero Artwork Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .shadow(16.dp, RoundedCornerShape(32.dp), ambientColor = ElectricViolet.copy(alpha = 0.25f))
                    .clip(RoundedCornerShape(32.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_onboarding_hero_1796133381504),
                    contentDescription = "Gizli Sosyal Platform İllüstrasyonu",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0xAA23113A))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(20.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = if (showLoginView) "✨ Premium Anonim Topluluk" else onboardingSlides[slideIndex].badge,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Hidden — Söyleyemediklerini burada anlat.",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            if (!showLoginView) {
                // Onboarding Step Card
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    AnimatedContent(targetState = slideIndex, label = "onboarding_slide") { idx ->
                        val slide = onboardingSlides[idx]
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${slide.number} — ${slide.title}",
                                style = MaterialTheme.typography.headlineLarge,
                                color = DeepPlumInk,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = slide.subtitle,
                                style = MaterialTheme.typography.bodyLarge,
                                color = SoftPlumMuted,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(18.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                onboardingSlides.indices.forEach { dot ->
                                    Box(
                                        modifier = Modifier
                                            .height(8.dp)
                                            .width(if (dot == idx) 26.dp else 8.dp)
                                            .clip(CircleShape)
                                            .background(if (dot == idx) ElectricViolet else Color(0xFFD8B4FE))
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                GizliGradientButton(
                    text = if (slideIndex < onboardingSlides.lastIndex) "Devam Et" else "Başlayalım ✨",
                    onClick = {
                        if (slideIndex < onboardingSlides.lastIndex) {
                            slideIndex++
                        } else {
                            showLoginView = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTagName = "onboarding_next_button"
                )
            }

            Spacer(Modifier.height(18.dp))

            // Always-visible Google Sign-In Section (Mandatory interactive fallback!)
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Gizli Dünyana Katıl",
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepPlumInk,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Bazen yabancılara anlatmak daha kolaydır. Gerçek kimliğin gizli paylaşımlarda asla gösterilmez.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftPlumMuted,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))

                    if (isSigningIn) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = ElectricViolet, strokeWidth = 3.dp)
                        }
                    } else {
                        GizliGradientButton(
                            text = "Google ile Devam Et",
                            onClick = {
                                authError = null
                                isSigningIn = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isSigningIn = false
                                        onAuthSuccess()
                                    },
                                    onAuthError = { msg ->
                                        isSigningIn = false
                                        authError = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = {
                                        isSigningIn = false
                                    }
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTagName = "google_sign_in_button"
                        )
                    }

                    if (authError != null) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = authError ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = CrimsonAlert,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF6EEFF),
                        border = BorderStroke(1.dp, Color(0xFFE7D7FA))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shield,
                                contentDescription = "Gizlilik ve Topluluk Kuralları",
                                tint = ElectricViolet,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Devam ederek Gizlilik Politikası, 18+ içerik kuralları ve Topluluk Güvenlik Kuralları'nı kabul etmiş olursun.",
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftPlumMuted
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
