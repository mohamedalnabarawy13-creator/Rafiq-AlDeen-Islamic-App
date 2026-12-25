package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GoldenSectionDivider
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.Emerald950
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500

/**
 * Calm emerald-and-gold screen displayed while the Stories & Seerah section is temporarily closed.
 * Keeps underlying data and StoriesFullScreen preserved inside the project without deleting them.
 */
@Composable
fun SectionTemporarilyClosedScreen(
    sectionTitleAr: String = "قصص وسيرة",
    onBackToHome: () -> Unit
) {
    BackHandler { onBackToHome() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SectionHeaderRow(
            titleAr = sectionTitleAr,
            subtitleAr = "قيد المراجعة والتطوير",
            onBack = onBackToHome
        )

        GoldenSectionDivider(modifier = Modifier.padding(horizontal = 16.dp))

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.2.dp, Gold500.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                    .testTag("section_closed_card")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(Gold500.copy(alpha = 0.14f))
                            .border(1.5.dp, Gold400.copy(alpha = 0.7f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "مغلقة حاليًا",
                            tint = Gold400,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Text(
                        text = "مغلقة حاليًا",
                        fontFamily = AmiriFontFamily,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = Gold400,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("section_closed_title")
                    )

                    GoldenSectionDivider()

                    Text(
                        text = "قسم «$sectionTitleAr» مغلق مؤقتًا لمراجعة المحتوى وترتيبه بعناية علمية قبل إتاحته من جديد. جميع الأقسام الأخرى مثل القرآن الكريم والأذكار والمواقيت والموسوعة متاحة لك بالكامل.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        lineHeight = 24.sp
                    )

                    Spacer(Modifier.height(6.dp))

                    Button(
                        onClick = onBackToHome,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Gold500,
                            contentColor = Emerald950
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("section_closed_back_button")
                    ) {
                        Text(
                            text = "العودة إلى الرئيسية",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
