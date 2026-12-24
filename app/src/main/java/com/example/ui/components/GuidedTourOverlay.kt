package com.example.ui.components

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.AppSection
import com.example.domain.QuranMetadata
import com.example.ui.theme.Emerald950
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500

data class GuidedTourStep(
    val number: Int,
    val titleAr: String,
    val descriptionAr: String,
    val tipAr: String,
    val icon: ImageVector,
    val targetSection: AppSection,
    val openSurahStories: Boolean = false
)

val rafeeqGuidedTourSteps: List<GuidedTourStep> = listOf(
    GuidedTourStep(
        number = 1,
        titleAr = "الرئيسية",
        descriptionAr = "لوحة يومك الهادئة: تضم الصلاة القادمة، وورد القرآن، وبطاقة «معلومة اليوم» و«حديث اليوم»، واختصارات سريعة للبث المباشر وقصص السور.",
        tipAr = "استخدم زر البحث الشامل بالأعلى للوصول الفوري لأي باب أو حديث أو دعاء أو سورة.",
        icon = Icons.Rounded.Home,
        targetSection = AppSection.HOME
    ),
    GuidedTourStep(
        number = 2,
        titleAr = "القرآن الكريم (المصحف الشريف)",
        descriptionAr = "تصفح ٦٠٤ صفحات بتصميم هادئ مريح للعين (ليلي أسود، دافئ، أبيض) مع السحب الأفقي وتكبير الخط والفهرس والختمة.",
        tipAr = "اضغط على أي آية لعرض التفاسير المقارنة (الميسّر، الجلالين، القرطبي، البغوي) دون تشويش.",
        icon = Icons.Rounded.MenuBook,
        targetSection = AppSection.QURAN
    ),
    GuidedTourStep(
        number = 3,
        titleAr = "قصص سور القرآن (١١٤ سورة)",
        descriptionAr = "مكتبة متكاملة توضّح سياق نزول كل سورة ومقاصدها ودروسها العملية مع فصل أمين بين سبب النزول الثابت والمختلف فيه والسياق العام.",
        tipAr = "يمكنك الاستماع إلى القصة بنطق صوتي اصطناعي (موضّح صراحة) مع التحكم في السرعة.",
        icon = Icons.Rounded.AutoStories,
        targetSection = AppSection.QURAN,
        openSurahStories = true
    ),
    GuidedTourStep(
        number = 4,
        titleAr = "الأذكار والدعاء والسبحة",
        descriptionAr = "أذكار الصباح والمساء، والسبحة الإلكترونية، ومكتبة دعاء من ١٦ بابًا تفصل بدقة بين الدعاء المأثور الموثق والدعاء العام.",
        tipAr = "من تبويب «حسب حاجتك» اكتب شعورك بالعامية أو الفصحى واضغط «عرض المزيد من الأدعية».",
        icon = Icons.Rounded.VolunteerActivism,
        targetSection = AppSection.ADHKAR
    ),
    GuidedTourStep(
        number = 5,
        titleAr = "اسأل الشيخ",
        descriptionAr = "مساعد إسلامي ذكي يبحث أولًا داخل مراجع التطبيق المحلية ثم ينظم جوابه بالأدلة والخلاف الفقهي المعتبر والمصادر.",
        tipAr = "يتطلب إنترنت وApp Check؛ احفظ الإجابات المهمة أو شاركها أو كبّر الخط من الأعلى.",
        icon = Icons.Rounded.AutoAwesome,
        targetSection = AppSection.ASK_SHEIKH
    ),
    GuidedTourStep(
        number = 6,
        titleAr = "البث والاستماع والإذاعة المباشرة",
        descriptionAr = "استمع لتلاوات موثّقة باختيار متدرّج (القارئ ← الرواية ← السورة ← نوع التسجيل) مع تنزيل السور للاستماع دون إنترنت.",
        tipAr = "افتح تبويب «الإذاعة المباشرة» للبث الحي عبر الإنترنت مع مؤشر حالة الاتصال.",
        icon = Icons.Rounded.Radio,
        targetSection = AppSection.BROADCAST
    ),
    GuidedTourStep(
        number = 7,
        titleAr = "مواقيت الصلاة والقبلة",
        descriptionAr = "مواقيت الهيئة المصرية العامة للمساحة حسب مدينتك المختارة يدويًا دون GPS، مع منبّه مستقل لكل صلاة.",
        tipAr = "بوصلة القبلة تصحح الانحراف المغناطيسي تلقائيًا وتنبهك عند حاجة المستشعر للمعايرة.",
        icon = Icons.Rounded.CompassCalibration,
        targetSection = AppSection.PRAYER_QIBLA
    ),
    GuidedTourStep(
        number = 8,
        titleAr = "الأقسام والموسوعة والمكتبة",
        descriptionAr = "يجمع هذا الباب الأحاديث (١٦ بابًا)، الموسوعة الإسلامية (٢٥ مجالًا)، تصحيح المفاهيم، القصص والسيرة، والمكتبة الإسلامية.",
        tipAr = "استفد من بطاقات المشاركة والقراءة دون إنترنت في أي وقت.",
        icon = Icons.Rounded.LibraryBooks,
        targetSection = AppSection.ENCYCLOPEDIA
    ),
    GuidedTourStep(
        number = 9,
        titleAr = "إعداداتي والخصوصية والتنزيلات",
        descriptionAr = "عدّل اسمك ومدينتك والمظهر والتنبيهات الـ ١١ ومدير التخزين والمفضلة. جميع بياناتك تبقى محليًا على هاتفك دون حساب أو GPS.",
        tipAr = "يمكنك إعادة تشغيل هذه الجولة في أي وقت من خيار «إعادة شرح التطبيق» في الإعدادات.",
        icon = Icons.Rounded.Settings,
        targetSection = AppSection.SETTINGS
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
        Triple(Icons.Rounded.MenuBook, "القرآن الكريم (٦٠٤ صفحات)", "مصحف مريح بثلاث خلفيات وتفسير مقارن مع خطط الختمة."),
        Triple(Icons.Rounded.AutoStories, "قصص السور (١١٤ سورة)", "سياق ومقاصد كل سورة بأمانة علمية وقراءة واستماع."),
        Triple(Icons.Rounded.AutoAwesome, "اسأل الشيخ", "إجابات منظمة بالأدلة والخلاف المعتبر بالاعتماد على المراجع المحلية."),
        Triple(Icons.Rounded.VolunteerActivism, "الأذكار والدعاء والسبحة", "١٦ بابًا للأدعية المأثورة والعامة ومقترحات حسب حاجتك."),
        Triple(Icons.Rounded.Radio, "الإذاعة المباشرة والقراء", "بث حي وتلاوات موثّقة بالرواية مع التحميل دون إنترنت."),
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
                    .align(Alignment.CenterHorizontally),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Explore, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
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
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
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
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("welcome_start_tour_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("بدء الجولة الإرشادية (٩ خطوات)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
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
 * Interactive 9-step Guided Tour overlay anchored cleanly near the bottom so the navigated screen remains visible above.
 */
@Composable
fun GuidedTourOverlay(
    stepIndex: Int,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSkip: () -> Unit
) {
    val total = rafeeqGuidedTourSteps.size
    val safeIndex = stepIndex.coerceIn(0, total - 1)
    val step = rafeeqGuidedTourSteps[safeIndex]
    val progress = (safeIndex + 1).toFloat() / total.toFloat()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.42f))
            .navigationBarsPadding(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Gold500.copy(alpha = 0.55f), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .testTag("guided_tour_card")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "خطوة ${QuranMetadata.toArabicDigits(step.number)} / ${QuranMetadata.toArabicDigits(total)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    TextButton(onClick = onSkip, modifier = Modifier.testTag("tour_skip_button")) {
                        Text("تخطي الجولة")
                    }
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(6.dp)),
                    color = Gold500
                )

                AnimatedContent(targetState = step, label = "tour_step") { active ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(active.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                            Text(
                                text = active.titleAr,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = active.descriptionAr,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "نصيحة: ${active.tipAr}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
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
                        colors = if (safeIndex == total - 1) {
                            ButtonDefaults.buttonColors(containerColor = Gold500, contentColor = Emerald950)
                        } else ButtonDefaults.buttonColors(),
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
