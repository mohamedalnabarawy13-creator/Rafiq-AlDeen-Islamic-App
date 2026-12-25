package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CompassCalibration
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.domain.AppSection
import com.example.domain.QuranMetadata
import com.example.ui.theme.Emerald950
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import kotlin.math.max
import kotlin.math.roundToInt

data class GuidedTourStep(
    val number: Int,
    val titleAr: String,
    val descriptionAr: String,
    val tipAr: String,
    val icon: ImageVector,
    val targetSection: AppSection,
    val targetKey: String,
    val openSurahStories: Boolean = false
)

val rafeeqGuidedTourSteps: List<GuidedTourStep> = listOf(
    GuidedTourStep(
        number = 1,
        titleAr = "الرئيسية",
        descriptionAr = "من هنا تلاقي كل الأقسام الـ ١٥ منظّمة قدّامك، ومعاها الصلاة القادمة وآية وذكر ومعلومة اليوم.",
        tipAr = "اضغط على أي قسم أو استخدم زر البحث الشامل بالأعلى للوصول السريع.",
        icon = Icons.Rounded.Home,
        targetSection = AppSection.HOME,
        targetKey = "tab_home"
    ),
    GuidedTourStep(
        number = 2,
        titleAr = "القرآن الكريم",
        descriptionAr = "من هنا تقدر تقرأ القرآن الكريم وتتصفح المصحف صفحة صفحة بالرسم العثماني على خلفية سوداء هادئة وإطار ذهبي.",
        tipAr = "اسحب يمين وشمال لتقليب الصفحات، واضغط على أي آية للتفسير المقارن، أو كبّر الخط بإصبعين.",
        icon = Icons.Rounded.MenuBook,
        targetSection = AppSection.QURAN,
        targetKey = "tab_quran"
    ),
    GuidedTourStep(
        number = 3,
        titleAr = "قصص سور القرآن",
        descriptionAr = "هنا تلاقي مقاصد السور الـ ١١٤ وقصصها وسياق نزولها بأمانة علمية واضحة.",
        tipAr = "تقدر تسمع شرح السورة بصوت التطبيق أو تفتح السورة مباشرة في المصحف.",
        icon = Icons.Rounded.AutoStories,
        targetSection = AppSection.QURAN,
        targetKey = "tab_quran",
        openSurahStories = true
    ),
    GuidedTourStep(
        number = 4,
        titleAr = "الأذكار والدعاء والسبحة",
        descriptionAr = "من هنا تقدر تقرأ أذكار الصباح والمساء والأدعية المأثورة وتسبّح بالسبحة الإلكترونية.",
        tipAr = "من تبويب «حسب حاجتك» اكتب اللي شاغل بالك وهيظهرلك أدعية مناسبة بإذن الله.",
        icon = Icons.Rounded.VolunteerActivism,
        targetSection = AppSection.ADHKAR,
        targetKey = "tab_adhkar"
    ),
    GuidedTourStep(
        number = 5,
        titleAr = "اسأل الشيخ",
        descriptionAr = "من هنا تقدر تسأل الشيخ في أي مسألة دينية وتكمل الحوار معاه بشكل طبيعي مع الأدلة والمصادر.",
        tipAr = "الخدمة تحتاج إنترنت ومؤمّنة بـ Firebase App Check؛ وفي الأعلى زر لعرض حالة الاتصال.",
        icon = Icons.Rounded.AutoAwesome,
        targetSection = AppSection.ASK_SHEIKH,
        targetKey = "tab_ask_sheikh"
    ),
    GuidedTourStep(
        number = 6,
        titleAr = "البث والإذاعة والمقامات",
        descriptionAr = "من قسم الأقسام أو اختصار الإذاعة تقدر تشغّل إذاعة القرآن الكريم من القاهرة وتسمع القراء وتتعرف على المقامات الـ ٨.",
        tipAr = "في المشغل هتلاقي تحسينات صوتية اختيارية (الوضوح، الدفء، الصدى الخفيف) مغلقة افتراضيًا.",
        icon = Icons.Rounded.Radio,
        targetSection = AppSection.BROADCAST,
        targetKey = "tab_sections_hub"
    ),
    GuidedTourStep(
        number = 7,
        titleAr = "مواقيت الصلاة والقبلة",
        descriptionAr = "تقدر تتابع مواقيت الصلاة المصرية من غير GPS، وتحدد وضع كل صلاة لوحده (أذان أو إشعار أو صامت).",
        tipAr = "بوصلة القبلة بتصحح الاتجاه وتنبهك لو احتاجت معايرة خفيفة.",
        icon = Icons.Rounded.CompassCalibration,
        targetSection = AppSection.PRAYER_QIBLA,
        targetKey = "tab_sections_hub"
    ),
    GuidedTourStep(
        number = 8,
        titleAr = "الأقسام والموسوعة والمكتبة",
        descriptionAr = "من هنا توصل للأحاديث النبوية والموسوعة الإسلامية وتصحيح المفاهيم والمكتبة الإسلامية.",
        tipAr = "ملاحظة: قسم «قصص وسيرة» مغلق مؤقتًا لمراجعة المحتوى وترتيبه.",
        icon = Icons.Rounded.LibraryBooks,
        targetSection = AppSection.ENCYCLOPEDIA,
        targetKey = "tab_sections_hub"
    ),
    GuidedTourStep(
        number = 9,
        titleAr = "إعداداتي",
        descriptionAr = "من هنا تعدّل اسمك ومدينتك وحجم خط المصحف وإعدادات الصوت والتنبيهات.",
        tipAr = "تقدر تعيد الجولة الإرشادية دي في أي وقت من الإعدادات.",
        icon = Icons.Rounded.Settings,
        targetSection = AppSection.SETTINGS,
        targetKey = "tab_sections_hub"
    )
)

/**
 * Calm one-time post-onboarding welcome overview listing core features (1 sentence each).
 */
@Composable
fun WelcomeOverviewScreen(
    userName: String,
    onStartTour: () -> Unit,
    onSkipToHome: () -> Unit
) {
    val overviewItems = listOf(
        Triple(Icons.Rounded.MenuBook, "القرآن الكريم (٦٠٤ صفحات)", "مصحف أسود وذهبي مريح للعين وتقليب أفقي وتفسير مقارن."),
        Triple(Icons.Rounded.AutoStories, "قصص السور (١١٤ سورة)", "سياق ومقاصد كل سورة بأمانة علمية وقراءة واستماع."),
        Triple(Icons.Rounded.AutoAwesome, "اسأل الشيخ", "حوار إسلامي منظّم بالأدلة والمصادر والخلاف الفقهي المعتبر."),
        Triple(Icons.Rounded.VolunteerActivism, "الأذكار والدعاء والسبحة", "١٦ بابًا للأدعية المأثورة والعامة ومقترحات حسب حاجتك."),
        Triple(Icons.Rounded.Radio, "الإذاعة المباشرة والمقامات", "إذاعة القرآن الكريم من القاهرة والقراء والمقامات الـ ٨."),
        Triple(Icons.Rounded.CompassCalibration, "المواقيت والقبلة والأذان", "توقيت مصري دقيق بلا GPS ومنبّه مستقل لكل صلاة.")
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .border(1.2.dp, Gold400.copy(alpha = 0.6f), CircleShape)
                    .align(Alignment.CenterHorizontally),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Explore, contentDescription = null, tint = Gold400, modifier = Modifier.size(30.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = if (userName.isNotBlank()) "مرحبًا بك يا $userName في رفيق الدين الإسلامي" else "مرحبًا بك في رفيق الدين الإسلامي",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "دليل سريع لأهم المزايا المتاحة لك — بياناتك محفوظة محليًا على هاتفك دون حساب أو GPS.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(14.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(overviewItems) { (icon, title, desc) ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Gold500.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(icon, contentDescription = null, tint = Gold400, modifier = Modifier.size(26.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onStartTour,
                colors = ButtonDefaults.buttonColors(containerColor = Gold500, contentColor = Emerald950),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("welcome_start_tour_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("بدء الجولة التفاعلية (٩ خطوات)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(6.dp))
            TextButton(
                onClick = onSkipToHome,
                modifier = Modifier.fillMaxWidth().testTag("welcome_skip_tour_button")
            ) {
                Text("تخطي والدخول مباشرة إلى الرئيسية")
            }
        }
    }
}

/**
 * Real Spotlight Interactive Guided Tour overlay.
 * Punches a transparent circular cutout over the actual target UI control (using onGloballyPositioned rects)
 * with a pulsing antique-gold ring and positions the concise Egyptian-Arabic tooltip above or below it
 * without covering the highlighted control.
 */
@Composable
fun GuidedTourOverlay(
    stepIndex: Int,
    targetRects: Map<String, Rect>,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSkip: () -> Unit
) {
    val total = rafeeqGuidedTourSteps.size
    val safeIndex = stepIndex.coerceIn(0, total - 1)
    val step = rafeeqGuidedTourSteps[safeIndex]
    val progress = (safeIndex + 1).toFloat() / total.toFloat()

    val infiniteTransition = rememberInfiniteTransition(label = "spotlight_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val density = LocalDensity.current
    val targetRect = targetRects[step.targetKey]

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .testTag("guided_tour_overlay")
    ) {
        val containerHeightPx = with(density) { maxHeight.toPx() }
        val holePaddingPx = with(density) { 12.dp.toPx() }
        val minHoleRadiusPx = with(density) { 36.dp.toPx() }
        val maxHoleRadiusPx = with(density) { 58.dp.toPx() }

        val holeCenter: Offset? = targetRect?.center
        val holeRadius: Float = if (targetRect != null) {
            (max(targetRect.width, targetRect.height) / 2f + holePaddingPx)
                .coerceIn(minHoleRadiusPx, maxHoleRadiusPx)
        } else 0f

        // Real dark scrim with circular transparent cutout + animated gold ring
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        ) {
            drawRect(color = Color.Black.copy(alpha = 0.72f))
            if (holeCenter != null && holeRadius > 0f) {
                drawCircle(
                    color = Color.Transparent,
                    radius = holeRadius,
                    center = holeCenter,
                    blendMode = BlendMode.Clear
                )
                drawCircle(
                    color = Gold400.copy(alpha = 0.95f),
                    radius = holeRadius,
                    center = holeCenter,
                    style = Stroke(width = 3.dp.toPx())
                )
                drawCircle(
                    color = Gold500.copy(alpha = 0.35f),
                    radius = holeRadius * pulseScale,
                    center = holeCenter,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }

        // Smart tooltip positioning: above the spotlight if target is in the lower half, else below it
        val placeAbove = holeCenter != null && holeCenter.y > containerHeightPx * 0.52f
        val gapPx = with(density) { 18.dp.toPx() }
        val tooltipModifier = when {
            holeCenter != null && placeAbove -> {
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = with(density) {
                        ((containerHeightPx - holeCenter.y + holeRadius + gapPx).coerceAtLeast(16f)).toDp()
                    })
            }
            holeCenter != null && !placeAbove -> {
                Modifier
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 16.dp)
                    .offset {
                        IntOffset(0, (holeCenter.y + holeRadius + gapPx).roundToInt())
                    }
            }
            else -> {
                Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(16.dp)
            }
        }

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 12.dp,
            modifier = tooltipModifier
                .fillMaxWidth()
                .border(1.3.dp, Gold400.copy(alpha = 0.78f), RoundedCornerShape(22.dp))
                .testTag("guided_tour_card")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Gold500.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "خطوة ${QuranMetadata.toArabicDigits(step.number)} / ${QuranMetadata.toArabicDigits(total)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Gold400,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    TextButton(onClick = onSkip, modifier = Modifier.testTag("tour_skip_button")) {
                        Text("تخطي الجولة", color = Gold400)
                    }
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(5.dp)),
                    color = Gold400
                )

                AnimatedContent(targetState = step, label = "tour_step") { active ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .border(1.dp, Gold400.copy(alpha = 0.5f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(active.icon, contentDescription = null, tint = Gold400, modifier = Modifier.size(20.dp))
                            }
                            Text(
                                text = active.titleAr,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = active.descriptionAr,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "نصيحة: ${active.tipAr}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(9.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onPrev,
                        enabled = safeIndex > 0,
                        modifier = Modifier.weight(1f).height(48.dp).testTag("tour_prev_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("السابق")
                    }
                    Button(
                        onClick = onNext,
                        colors = ButtonDefaults.buttonColors(containerColor = Gold500, contentColor = Emerald950),
                        modifier = Modifier.weight(1.4f).height(48.dp).testTag("tour_next_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            if (safeIndex == total - 1) "إنهاء الجولة" else "التالي",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
