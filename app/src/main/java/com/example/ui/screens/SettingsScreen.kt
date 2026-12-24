package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.FavoriteEntity
import com.example.data.local.OfflinePackEntity
import com.example.data.local.PrayerAlertMode
import com.example.data.local.ReminderType
import com.example.data.local.UserPrefsState
import com.example.domain.ContentVersionRegistry
import com.example.domain.EgyptCitiesData
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.AppThemeMode
import java.util.Locale

private val storageQuotasMb = listOf(500, 1024, 2048, 5120, 10240)
private val builtInPacks = listOf(
    "adhkar" to "حزمة الأذكار والأدعية المأثورة",
    "encyclopedia" to "حزمة الموسوعة الإسلامية (25 بابًا)",
    "stories" to "حزمة القصص والسيرة النبوية",
    "names" to "حزمة أسماء الله الحسنى",
    "books" to "حزمة المكتبة الإسلامية المفتوحة"
)

@Composable
fun SettingsScreen(
    prefs: UserPrefsState,
    favorites: List<FavoriteEntity>,
    cachedAyahCount: Int,
    downloadsBytes: Long,
    packsBytes: Long = 0L,
    offlinePacks: List<OfflinePackEntity> = emptyList(),
    storageFeedback: String? = null,
    onUpdateName: (String) -> Unit,
    onUpdateCity: (String) -> Unit,
    onUpdateTheme: (AppThemeMode) -> Unit,
    onUpdateFontSize: (Float) -> Unit = {},
    onUpdateAudioVolume: (Float) -> Unit = {},
    onUpdatePrayerAlertMode: (PrayerAlertMode) -> Unit = {},
    onToggleReminder: (Boolean) -> Unit,
    onUpdateReminderType: (ReminderType, Boolean, Int, Int) -> Unit = { _, _, _, _ -> },
    onUpdateStorageLimitMb: (Int) -> Unit = {},
    onUpdateWifiOnly: (Boolean) -> Unit = {},
    onDownloadBuiltInPack: (String) -> Unit = {},
    onDeleteOfflinePack: (OfflinePackEntity) -> Unit = {},
    onRemoveFavorite: (String) -> Unit,
    onClearQuranCache: () -> Unit,
    onClearDownloads: () -> Unit,
    onWipeAllLocalData: () -> Unit = {},
    onReplayTour: () -> Unit = {},
    onBack: (() -> Unit)? = null
) {
    val city = remember(prefs.cityId) { EgyptCitiesData.findById(prefs.cityId) }
    var showNameDialog by remember { mutableStateOf(false) }
    var showCityDialog by remember { mutableStateOf(false) }
    var showFavorites by remember { mutableStateOf(false) }
    var showAllReminders by remember { mutableStateOf(false) }
    var showWipeDialog by remember { mutableStateOf(false) }
    var pendingReminderType by remember { mutableStateOf<ReminderType?>(null) }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val pending = pendingReminderType
        if (pending != null) {
            val s = prefs.reminderSettings[pending.id]
            onUpdateReminderType(pending, granted, s?.hour ?: pending.defaultHour, s?.minute ?: pending.defaultMinute)
            pendingReminderType = null
        } else {
            onToggleReminder(granted)
        }
    }

    val usedBytes = downloadsBytes + packsBytes
    val usedMb = usedBytes / (1024.0 * 1024.0)
    val limitMb = prefs.storageLimitMb.coerceAtLeast(500)
    val usageFraction = (usedMb / limitMb.toDouble()).toFloat().coerceIn(0f, 1f)
    val mbDownloads = remember(downloadsBytes) { String.format(Locale.US, "%.1f م.ب", downloadsBytes / (1024.0 * 1024.0)) }
    val mbPacks = remember(packsBytes) { String.format(Locale.US, "%.2f م.ب", packsBytes / (1024.0 * 1024.0)) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SectionHeaderRow(
            titleAr = "إعداداتي",
            subtitleAr = "الاسم، المدينة، التنبيهات، الصوت، التخزين، الخصوصية والمفضلة",
            onBack = onBack
        )

        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                SettingsRowCard(
                    icon = Icons.Rounded.Edit,
                    title = "الاسم",
                    subtitle = prefs.userName.ifBlank { "غير محدد" },
                    onClick = { showNameDialog = true }
                )
            }
            item {
                SettingsRowCard(
                    icon = Icons.Rounded.LocationCity,
                    title = "المحافظة والمدينة (يدويًا دون GPS)",
                    subtitle = "${city.governorateAr} • ${city.nameAr}",
                    onClick = { showCityDialog = true }
                )
            }
            item {
                SettingsRowCard(
                    icon = Icons.Rounded.Explore,
                    title = "إعادة شرح التطبيق",
                    subtitle = "عرض الدليل السريع والجولة الإرشادية التفاعلية (٩ خطوات)",
                    onClick = onReplayTour
                )
            }
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Text("المظهر وحجم خط القرآن", style = MaterialTheme.typography.titleMedium)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = prefs.themeMode == mode,
                                    onClick = { onUpdateTheme(mode) },
                                    label = { Text(mode.labelAr) }
                                )
                            }
                        }
                        Text("حجم خط المصحف: ${prefs.quranFontSizeSp.toInt()} نقطة", style = MaterialTheme.typography.bodySmall)
                        Slider(
                            value = prefs.quranFontSizeSp,
                            onValueChange = onUpdateFontSize,
                            valueRange = 18f..38f
                        )
                    }
                }
            }

            // Audio volume & preferred reciter
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Text("الصوت والقارئ المفضّل", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            "آخر قارئ: ${prefs.lastReciterName.ifBlank { "اختر من قسم البث والاستماع" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text("مستوى الصوت: ${(prefs.audioVolume * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
                        Slider(value = prefs.audioVolume, onValueChange = onUpdateAudioVolume, valueRange = 0f..1f)
                        Text("وضع تنبيه الصلاة:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PrayerAlertMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = prefs.prayerAlertMode == mode,
                                    onClick = { onUpdatePrayerAlertMode(mode) },
                                    label = { Text(mode.labelAr) }
                                )
                            }
                        }
                    }
                }
            }

            // 11 Independent Optional Reminders
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { showAllReminders = !showAllReminders },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("التنبيهات الاختيارية (11 نوعًا)", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "تحكم مستقل لكل تذكير؛ رفض الإذن لا يعطّل التطبيق.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(onClick = { showAllReminders = !showAllReminders }) {
                                Text(if (showAllReminders) "إخفاء" else "عرض")
                            }
                        }
                        if (showAllReminders) {
                            HorizontalDivider()
                            ReminderType.entries.forEach { rt ->
                                val setting = prefs.reminderSettings[rt.id]
                                val enabled = setting?.enabled ?: false
                                val hh = String.format(Locale.US, "%02d:%02d", setting?.hour ?: rt.defaultHour, setting?.minute ?: rt.defaultMinute)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(rt.titleAr, style = MaterialTheme.typography.bodyMedium)
                                        Text("الوقت الافتراضي: $hh", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Switch(
                                        checked = enabled,
                                        onCheckedChange = { enable ->
                                            if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                pendingReminderType = rt
                                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            } else {
                                                onUpdateReminderType(rt, enable, setting?.hour ?: rt.defaultHour, setting?.minute ?: rt.defaultMinute)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Favorites
            item {
                SettingsRowCard(
                    icon = Icons.Rounded.Bookmark,
                    title = "المفضلة المحفوظة محليًا",
                    subtitle = "${favorites.size} عنصر (آيات، أحاديث، أذكار، معلومات، كتب، أسماء)",
                    onClick = { showFavorites = !showFavorites }
                )
            }
            if (showFavorites && favorites.isNotEmpty()) {
                items(favorites, key = { it.key }) { fav ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${fav.itemType} • ${fav.titleAr}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                Text(fav.bodyAr, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                            }
                            IconButton(onClick = { onRemoveFavorite(fav.key) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف من المفضلة")
                            }
                        }
                    }
                }
            }

            // Full Storage & Download Manager
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Storage, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Text("مدير التخزين والتنزيلات دون إنترنت", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            "المستخدم: ${String.format(Locale.US, "%.1f", usedMb)} م.ب من أصل ${if (limitMb >= 1024) "${limitMb / 1024} ج.ب" else "$limitMb م.ب"}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                        LinearProgressIndicator(
                            progress = { usageFraction },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp))
                        )
                        Text("آيات القرآن المخزنة محليًا: $cachedAyahCount آية • التلاوات: $mbDownloads • الحزم النصية: $mbPacks", style = MaterialTheme.typography.labelSmall)
                        Text("الحد الأقصى للتخزين:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            storageQuotasMb.forEach { q ->
                                val label = if (q >= 1024) "${q / 1024} GB" else "$q MB"
                                FilterChip(
                                    selected = prefs.storageLimitMb == q,
                                    onClick = { onUpdateStorageLimitMb(q) },
                                    label = { Text(label) }
                                )
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("التنزيل عبر Wi-Fi فقط", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = prefs.wifiOnlyDownloads, onCheckedChange = onUpdateWifiOnly)
                        }
                        if (!storageFeedback.isNullOrBlank()) {
                            Text(storageFeedback, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                        HorizontalDivider()
                        Text("حزم المحتوى للقراءة دون إنترنت:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        builtInPacks.forEach { (key, title) ->
                            val saved = offlinePacks.firstOrNull { it.packId == "pack_$key" }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(title, style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        if (saved != null) "محفوظ محليًا (${saved.sizeBytes / 1024} ك.ب)" else "متاح للحفظ",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (saved != null) {
                                    IconButton(onClick = { onDeleteOfflinePack(saved) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف الحزمة")
                                    }
                                } else {
                                    IconButton(onClick = { onDownloadBuiltInPack(key) }) {
                                        Icon(Icons.Rounded.Download, contentDescription = "حفظ دون إنترنت")
                                    }
                                }
                            }
                        }
                        Text(
                            "ملاحظة صادقة: خدمة «اسأل الشيخ» والبث الإذاعي المباشر تتطلب اتصالًا بالإنترنت ولا يمكن تخزينها مسبقًا دون شبكة.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = onClearQuranCache, modifier = Modifier.weight(1f)) { Text("مسح كاش القرآن") }
                            OutlinedButton(onClick = onClearDownloads, modifier = Modifier.weight(1f)) { Text("حذف التلاوات") }
                        }
                    }
                }
            }

            // Knowledge Version, Verified Sources, Licensing & Multi-Language Readiness
            item {
                val uriHandler = LocalUriHandler.current
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("إصدار قاعدة المعرفة والتوثيق", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "الإصدار ${ContentVersionRegistry.CURRENT_VERSION} • آخر مراجعة: ${ContentVersionRegistry.LAST_REVIEW_DATE}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Text(
                            "تحديثات قاعدة المعرفة لا تحذف المفضلة أو علامات القراءة أو سجل العبادات أو إجابات الشيخ المحفوظة.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        ContentVersionRegistry.changelogAr.forEach { line ->
                            Text("• $line", style = MaterialTheme.typography.bodySmall)
                        }
                        HorizontalDivider()
                        Text("المصادر والواجهات المتصلة وحقوق الاستخدام:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        ContentVersionRegistry.connectedSources.forEach { src ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(src.sourceNameAr, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                    Text("${src.verificationStatusAr} • ${src.licenseNoteAr}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (src.url.startsWith("https://")) {
                                    IconButton(onClick = { runCatching { uriHandler.openUri(src.url) } }) {
                                        Icon(Icons.Rounded.OpenInNew, contentDescription = "فتح المصدر", tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                        HorizontalDivider()
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("اللغات المدعومة ومستقبل الترجمات:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                        ContentVersionRegistry.supportedLanguages.forEach { lang ->
                            Text(
                                "• ${lang.nameAr} (${lang.nameNative}): ${lang.statusNoteAr}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (lang.isEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Privacy & Wipe Local Data
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "الخصوصية والأمان: لا يستخدم التطبيق تسجيل دخول Google، ولا قاعدة بيانات سحابية لحسابك، ولا يطلب GPS. تُحفظ بياناتك محليًا فقط على جهازك.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        OutlinedButton(
                            onClick = { showWipeDialog = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.DeleteForever, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("حذف جميع البيانات المحلية والتنزيلات")
                        }
                    }
                }
            }
        }
    }

    if (showNameDialog) {
        var nameInput by remember { mutableStateOf(prefs.userName) }
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("تعديل الاسم") },
            text = { OutlinedTextField(value = nameInput, onValueChange = { nameInput = it }, label = { Text("الاسم") }) },
            confirmButton = {
                Button(onClick = {
                    if (nameInput.isNotBlank()) onUpdateName(nameInput)
                    showNameDialog = false
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showNameDialog = false }) { Text("إلغاء") } }
        )
    }

    if (showCityDialog) {
        var gov by remember { mutableStateOf(city.governorateAr) }
        var pickedId by remember { mutableStateOf(city.id) }
        val cities = remember(gov) { EgyptCitiesData.citiesIn(gov) }
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            title = { Text("تغيير المحافظة والمدينة") },
            text = {
                LazyColumn(modifier = Modifier.height(320.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        CityGovernorateGrid(
                            governorates = EgyptCitiesData.governorates,
                            selectedGov = gov,
                            onSelect = { newGov ->
                                gov = newGov
                                EgyptCitiesData.citiesIn(newGov).firstOrNull()?.let { pickedId = it.id }
                            }
                        )
                    }
                    items(cities, key = { it.id }) { c ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable { pickedId = c.id },
                            shape = RoundedCornerShape(10.dp),
                            color = if (pickedId == c.id) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                        ) {
                            Text(c.nameAr, modifier = Modifier.padding(12.dp))
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateCity(pickedId)
                    showCityDialog = false
                }) { Text("اعتماد") }
            },
            dismissButton = { TextButton(onClick = { showCityDialog = false }) { Text("إلغاء") } }
        )
    }

    if (showWipeDialog) {
        AlertDialog(
            onDismissRequest = { showWipeDialog = false },
            title = { Text("تأكيد حذف البيانات المحلية") },
            text = { Text("سيؤدي هذا إلى مسح المفضلة، سجل العبادات، محادثات اسأل الشيخ، خطة الختمة، نتائج الاختبارات، الكاش، والتلاوات والحزم المنزّلة. لا يمكن التراجع.") },
            confirmButton = {
                Button(
                    onClick = {
                        onWipeAllLocalData()
                        showWipeDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("حذف الكل") }
            },
            dismissButton = { TextButton(onClick = { showWipeDialog = false }) { Text("إلغاء") } }
        )
    }
}

@Composable
private fun SettingsRowCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
