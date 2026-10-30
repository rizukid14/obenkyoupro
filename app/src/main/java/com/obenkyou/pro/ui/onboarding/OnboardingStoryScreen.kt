package com.obenkyou.pro.ui.onboarding

import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

data class GuideStorySlide(
    val step: Int,
    val title: String,
    val subtitle: String,
    val description: String,
    val assetPath: String
)

private val GUIDE_SLIDES = listOf(
    GuideStorySlide(
        step = 1,
        title = "Dasbor Belajar Harian",
        subtitle = "Bangun Kebiasaan Belajar Konsisten",
        description = "Pantau perolehan XP, jaga streak harian agar tidak terputus, dan langsung uji hafalan lewat kuis pintar bersama Sensei AI.",
        assetPath = "guide/slide1.webp"
    ),
    GuideStorySlide(
        step = 2,
        title = "Huruf Hiragana & Katakana",
        subtitle = "104 Aksara dengan Audio Penutur Asli",
        description = "Pelajari bentuk dasar huruf Jepang, dengarkan pelafalan asli, dan pantau warna penguasaan setiap huruf hingga Anda hafal di luar kepala.",
        assetPath = "guide/slide2.webp"
    ),
    GuideStorySlide(
        step = 3,
        title = "Panduan Partikel (Joshi)",
        subtitle = "Kunci Penghubung Kata & Makna Kalimat",
        description = "Kuasai 35 partikel penting (seperti は, が, を, に, で) agar Anda tahu siapa pelaku, topik pembicaraan, waktu, serta tujuan dalam kalimat.",
        assetPath = "guide/slide3.webp"
    ),
    GuideStorySlide(
        step = 4,
        title = "Pola Tata Bahasa (Bunpou)",
        subtitle = "82 Pola Percakapan Sehari-hari",
        description = "Pahami rumus pembentukan kalimat yang dikelompokkan ke tema praktis, seperti meminta tolong, menyatakan keinginan, hingga meminta izin.",
        assetPath = "guide/slide4.webp"
    ),
    GuideStorySlide(
        step = 5,
        title = "Kosakata & Contoh Kalimat",
        subtitle = "Dilengkapi Cara Baca Furigana",
        description = "Tiap kosakata dilengkapi kalimat percakapan nyata, cara baca Furigana di atas huruf kanji, panduan huruf Romaji, serta terjemahan bahasa Indonesia.",
        assetPath = "guide/slide5.webp"
    ),
    GuideStorySlide(
        step = 6,
        title = "Belajar Menulis & Membaca Kanji",
        subtitle = "Urutan Goresan, Arti & Contoh Kata",
        description = "Pelajari cara menulis kanji melalui animasi urutan goresan langkah demi langkah, cara baca Onyomi/Kunyomi, serta contoh kata gabungannya.",
        assetPath = "guide/slide6.webp"
    ),
    GuideStorySlide(
        step = 7,
        title = "Kuis Pintar & Pengulangan Berkala",
        subtitle = "Soal Menyesuaikan Kemampuan Anda",
        description = "Uji hafalan Anda secara bertahap. Sistem otomatis mencatat huruf atau kata yang masih sulit dan menjadwalkan pengulangan sampai Anda benar-benar lancar.",
        assetPath = "guide/slide7.webp"
    )
)

@Composable
fun OnboardingStoryScreen(
    onFinish: () -> Unit
) {
    val palette = LocalObenkyouPalette.current
    val context = LocalContext.current

    var currentIndex by remember { mutableIntStateOf(0) }
    var showSkipConfirmDialog by remember { mutableStateOf(false) }
    val totalSlides = GUIDE_SLIDES.size

    val currentSlide = GUIDE_SLIDES[currentIndex]

    // Preload / cache bitmaps from assets
    val imageBitmaps = remember(context) {
        GUIDE_SLIDES.map { slide ->
            try {
                context.assets.open(slide.assetPath).use { input ->
                    BitmapFactory.decodeStream(input)?.asImageBitmap()
                }
            } catch (e: Exception) {
                null
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = palette.background
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                // 1. Instagram-Style Story Progress Bars
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    repeat(totalSlides) { index ->
                        val isFilled = index <= currentIndex
                        val segmentColor = when {
                            index < currentIndex -> palette.primary
                            index == currentIndex -> palette.primary
                            else -> palette.primary.copy(alpha = 0.22f)
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(3.5.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(segmentColor)
                        )
                    }
                }

                // 2. Top Header Controls (Step Counter & Tombol Lewati)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.primary.copy(alpha = 0.12f),
                        contentColor = palette.primary
                    ) {
                        Text(
                            text = "Panduan ${currentIndex + 1} / $totalSlides",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    TextButton(
                        onClick = { showSkipConfirmDialog = true },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = palette.textSecondary
                        )
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Lewati",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Lewati",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // 3. Animated Slide Content (Screenshot Image & Description Card)
                AnimatedContent(
                    targetState = currentIndex,
                    transitionSpec = {
                        if (targetState > initialState) {
                            (slideInHorizontally { width -> (width * 0.25f).toInt() } + fadeIn()).togetherWith(
                                slideOutHorizontally { width -> -(width * 0.25f).toInt() } + fadeOut()
                            )
                        } else {
                            (slideInHorizontally { width -> -(width * 0.25f).toInt() } + fadeIn()).togetherWith(
                                slideOutHorizontally { width -> (width * 0.25f).toInt() } + fadeOut()
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    label = "StorySlideTransition"
                ) { targetIndex ->
                    val slide = GUIDE_SLIDES[targetIndex]
                    val bitmap = imageBitmaps.getOrNull(targetIndex)

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Image Card with Spotlight Cutout annotation
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clip(RoundedCornerShape(22.dp)),
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(1.dp, palette.outline.copy(alpha = 0.4f)),
                            colors = CardDefaults.cardColors(
                                containerColor = if (palette.isDark) Color(0xFF181A1B) else Color(0xFFF7F5F0)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap,
                                    contentDescription = slide.title,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit
                                )
                            } else {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.School,
                                        contentDescription = null,
                                        modifier = Modifier.size(64.dp),
                                        tint = palette.textSecondary.copy(alpha = 0.5f)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Hero Explanation Card (High Contrast & Prominently Highlighted)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (palette.isDark) palette.surfaceVariant else Color.White
                            ),
                            border = BorderStroke(2.dp, palette.primary),
                            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp)
                            ) {
                                // Category Pill & Subtitle
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = palette.primary,
                                        contentColor = palette.onPrimary
                                    ) {
                                        Text(
                                            text = "FOKUS FITUR",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                            letterSpacing = 0.6.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = slide.subtitle,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                // Main Title
                                Text(
                                    text = slide.title,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Black,
                                    color = palette.textPrimary,
                                    lineHeight = 23.sp
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                // Description
                                Text(
                                    text = slide.description,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = palette.textPrimary.copy(alpha = 0.88f),
                                    lineHeight = 19.sp
                                )

                                if (targetIndex == totalSlides - 1) {
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Button(
                                        onClick = onFinish,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = palette.primary,
                                            contentColor = palette.onPrimary
                                        )
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = "Mulai Belajar Sekarang",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                contentDescription = null,
                                                tint = palette.textSecondary.copy(alpha = 0.7f),
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Ketuk kiri untuk mundur",
                                                fontSize = 11.5.sp,
                                                color = palette.textSecondary.copy(alpha = 0.7f)
                                            )
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = palette.primary.copy(alpha = 0.12f),
                                            contentColor = palette.primary
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = "Ketuk kanan untuk lanjut",
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Invisible Full-Screen Tap Detection Layer (Left 35% = Prev, Right 65% = Next)
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 90.dp, bottom = 120.dp)
            ) {
                // Left 35% tap area
                Box(
                    modifier = Modifier
                        .weight(0.35f)
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = {
                                    if (currentIndex > 0) {
                                        currentIndex--
                                    }
                                }
                            )
                        }
                )

                // Right 65% tap area
                Box(
                    modifier = Modifier
                        .weight(0.65f)
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = {
                                    if (currentIndex < totalSlides - 1) {
                                        currentIndex++
                                    } else {
                                        onFinish()
                                    }
                                }
                            )
                        }
                )
            }

            // 5. Confirmation Dialog when Skip is tapped
            if (showSkipConfirmDialog) {
                AlertDialog(
                    onDismissRequest = { showSkipConfirmDialog = false },
                    shape = RoundedCornerShape(20.dp),
                    containerColor = palette.surface,
                    title = {
                        Text(
                            text = "Lewati Panduan Belajar?",
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary,
                            fontSize = 18.sp
                        )
                    },
                    text = {
                        Text(
                            text = "Anda dapat membuka kembali panduan visual ini kapan saja melalui menu Pengaturan.",
                            color = palette.textSecondary,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showSkipConfirmDialog = false
                                onFinish()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.primary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Ya, Lewati", fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        OutlinedButton(
                            onClick = { showSkipConfirmDialog = false },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Lanjut Panduan", color = palette.textPrimary)
                        }
                    }
                )
            }
        }
    }
}
