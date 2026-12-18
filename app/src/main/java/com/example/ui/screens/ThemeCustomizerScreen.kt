package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.calendar.CalendarDayInfo
import com.example.calendar.VietnameseLunarCalendar
import com.example.data.preferences.AppFontChoice
import com.example.data.preferences.AppThemePreset
import com.example.data.preferences.BackgroundSource
import com.example.data.preferences.CardFrameStyle
import com.example.data.preferences.CustomStyleTarget
import com.example.data.preferences.ElementTextStyle
import com.example.data.preferences.QrSourceMode
import com.example.data.preferences.ThemeConfig
import com.example.ui.components.LockscreenInfoQrBanner
import com.example.ui.components.ThemedBackdrop
import com.example.ui.components.ThemedCard
import com.example.ui.theme.ColorSwatchOption
import com.example.ui.theme.FontDefinitions
import com.example.ui.theme.ThemePresets
import com.example.util.VietQrGenerator
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemeCustomizerScreen(
    currentDateTime: ZonedDateTime,
    dayInfo: CalendarDayInfo,
    savedTheme: ThemeConfig,
    draftTheme: ThemeConfig?,
    lockscreenEnabled: Boolean,
    onToggleLockscreen: (Boolean) -> Unit,
    onTogglePinnedCard: (Boolean) -> Unit = {},
    onBeginEditing: () -> Unit,
    onSelectPreset: (AppThemePreset) -> Unit,
    onUpdateDraft: ((ThemeConfig) -> ThemeConfig) -> Unit,
    onImportGalleryImage: (android.net.Uri) -> Unit,
    onImportQrImage: (android.net.Uri) -> Unit = {},
    onImportCustomFont: (android.net.Uri, (Boolean, String?) -> Unit) -> Unit,
    onApplyTheme: () -> Unit,
    onDiscardTheme: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(bottom = 16.dp)
) {
    DisposableEffect(Unit) {
        onBeginEditing()
        onDispose { }
    }

    val activeConfig = draftTheme ?: savedTheme
    val hasChanges = draftTheme != null && draftTheme != savedTheme
    var showFullPreviewDialog by remember { mutableStateOf(false) }
    var fontImportMessage by remember { mutableStateOf<String?>(null) }
    var selectedTarget by remember { mutableStateOf(CustomStyleTarget.SOLAR_NUMBER) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImportGalleryImage(uri)
        }
    }

    val qrPhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImportQrImage(uri)
        }
    }

    val fontPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportCustomFont(uri) { ok, name ->
                fontImportMessage = if (ok) {
                    "Đã nạp font \"$name\". Hãy chọn \"Font máy: $name\" bên dưới và bấm Áp dụng."
                } else {
                    "Tệp không hợp lệ. Vui lòng chọn tệp font .ttf hoặc .otf."
                }
            }
        }
    }

    val clockText = remember(currentDateTime) {
        currentDateTime.format(DateTimeFormatter.ofPattern("HH:mm:ss"))
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .testTag("theme_customizer_list"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 12.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Live Preview Card + Apply/Discard Controls
            item(key = "live_preview_card") {
                ThemedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("theme_live_preview_card"),
                    overrideConfig = activeConfig,
                    highlightBorder = true
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Xem trước giao diện",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = if (hasChanges) {
                                    "Đang xem trước • Chưa lưu thay đổi"
                                } else {
                                    "Đang áp dụng: ${activeConfig.preset.displayName}"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        TextButton(
                            onClick = { showFullPreviewDialog = true },
                            modifier = Modifier.testTag("fullscreen_preview_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fullscreen,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Phóng to")
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Chạm trực tiếp vào Đồng hồ, Số/Chữ Dương lịch hoặc Âm lịch bên dưới để tùy chỉnh riêng:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))

                    val defaultAccent = Color(activeConfig.accentColorArgb)
                    val defaultText = Color(activeConfig.textColorArgb)
                    val defaultSecondary = Color(activeConfig.secondaryTextColorArgb)

                    // Interactive tap-to-edit preview frame
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                1.dp,
                                defaultAccent.copy(alpha = 0.4f),
                                RoundedCornerShape(16.dp)
                            )
                    ) {
                        ThemedBackdrop(overrideConfig = activeConfig) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ThemedCard(
                                    overrideConfig = activeConfig,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                    cornerRadius = 14.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                // Clock (tappable)
                                TappablePreviewTargetBox(
                                    selected = selectedTarget == CustomStyleTarget.CLOCK,
                                    accentColor = defaultAccent,
                                    onClick = { selectedTarget = CustomStyleTarget.CLOCK },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("preview_target_clock")
                                ) {
                                    Text(
                                        text = clockText,
                                        style = FontDefinitions.resolveTextStyle(
                                            baseStyle = MaterialTheme.typography.displayMedium.copy(
                                                fontFeatureSettings = "tnum"
                                            ),
                                            elementStyle = activeConfig.clockStyle,
                                            customFontPath = activeConfig.customFontPath
                                        ),
                                        color = FontDefinitions.resolveColor(activeConfig.clockStyle, defaultAccent)
                                    )
                                }

                                Spacer(Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    // Solar Column (Number + Text separately tappable)
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        TappablePreviewTargetBox(
                                            selected = selectedTarget == CustomStyleTarget.SOLAR_NUMBER,
                                            accentColor = defaultAccent,
                                            onClick = { selectedTarget = CustomStyleTarget.SOLAR_NUMBER },
                                            modifier = Modifier.testTag("preview_target_solar_number")
                                        ) {
                                            Text(
                                                text = dayInfo.solarDate.dayOfMonth.toString().padStart(2, '0'),
                                                style = FontDefinitions.resolveTextStyle(
                                                    baseStyle = MaterialTheme.typography.displayMedium.copy(
                                                        fontFeatureSettings = "tnum"
                                                    ),
                                                    elementStyle = activeConfig.solarNumberStyle,
                                                    customFontPath = activeConfig.customFontPath
                                                ),
                                                color = FontDefinitions.resolveColor(
                                                    activeConfig.solarNumberStyle,
                                                    defaultText
                                                )
                                            )
                                        }

                                        Spacer(Modifier.height(2.dp))

                                        TappablePreviewTargetBox(
                                            selected = selectedTarget == CustomStyleTarget.SOLAR_TEXT,
                                            accentColor = defaultAccent,
                                            onClick = { selectedTarget = CustomStyleTarget.SOLAR_TEXT },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("preview_target_solar_text")
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = "DƯƠNG LỊCH • ${dayInfo.dayOfWeekLabel}",
                                                    style = FontDefinitions.resolveTextStyle(
                                                        baseStyle = MaterialTheme.typography.labelMedium,
                                                        elementStyle = activeConfig.solarTextStyle,
                                                        customFontPath = activeConfig.customFontPath
                                                    ),
                                                    color = FontDefinitions.resolveColor(
                                                        activeConfig.solarTextStyle,
                                                        defaultAccent
                                                    ),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "Tháng ${dayInfo.solarDate.monthValue}, ${dayInfo.solarDate.year}",
                                                    style = FontDefinitions.resolveTextStyle(
                                                        baseStyle = MaterialTheme.typography.bodyMedium,
                                                        elementStyle = activeConfig.solarTextStyle,
                                                        customFontPath = activeConfig.customFontPath
                                                    ),
                                                    color = FontDefinitions.resolveColor(
                                                        activeConfig.solarTextStyle,
                                                        defaultSecondary
                                                    ),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }

                                    // Lunar Column (Number + Text separately tappable)
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        TappablePreviewTargetBox(
                                            selected = selectedTarget == CustomStyleTarget.LUNAR_NUMBER,
                                            accentColor = defaultAccent,
                                            onClick = { selectedTarget = CustomStyleTarget.LUNAR_NUMBER },
                                            modifier = Modifier.testTag("preview_target_lunar_number")
                                        ) {
                                            Text(
                                                text = dayInfo.lunarDate.day.toString().padStart(2, '0'),
                                                style = FontDefinitions.resolveTextStyle(
                                                    baseStyle = MaterialTheme.typography.displayMedium.copy(
                                                        fontFeatureSettings = "tnum"
                                                    ),
                                                    elementStyle = activeConfig.lunarNumberStyle,
                                                    customFontPath = activeConfig.customFontPath
                                                ),
                                                color = FontDefinitions.resolveColor(
                                                    activeConfig.lunarNumberStyle,
                                                    defaultAccent
                                                )
                                            )
                                        }

                                        Spacer(Modifier.height(2.dp))

                                        TappablePreviewTargetBox(
                                            selected = selectedTarget == CustomStyleTarget.LUNAR_TEXT,
                                            accentColor = defaultAccent,
                                            onClick = { selectedTarget = CustomStyleTarget.LUNAR_TEXT },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("preview_target_lunar_text")
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = VietnameseLunarCalendar.lunarMonthVietnamese(
                                                        dayInfo.lunarDate.month,
                                                        dayInfo.lunarDate.isLeap
                                                    ),
                                                    style = FontDefinitions.resolveTextStyle(
                                                        baseStyle = MaterialTheme.typography.labelMedium,
                                                        elementStyle = activeConfig.lunarTextStyle,
                                                        customFontPath = activeConfig.customFontPath
                                                    ),
                                                    color = FontDefinitions.resolveColor(
                                                        activeConfig.lunarTextStyle,
                                                        defaultText
                                                    ),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "Âm lịch • Năm ${dayInfo.yearCanChi}",
                                                    style = FontDefinitions.resolveTextStyle(
                                                        baseStyle = MaterialTheme.typography.bodyMedium,
                                                        elementStyle = activeConfig.lunarTextStyle,
                                                        customFontPath = activeConfig.customFontPath
                                                    ),
                                                    color = FontDefinitions.resolveColor(
                                                        activeConfig.lunarTextStyle,
                                                        defaultSecondary
                                                    ),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                                LockscreenInfoQrBanner(
                                    config = activeConfig,
                                    qrSize = 72.dp
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Inline Tap-to-Edit Inspector for selected element
                    ElementStyleInspector(
                        selectedTarget = selectedTarget,
                        onSelectTarget = { selectedTarget = it },
                        config = activeConfig,
                        onUpdateStyle = { updater ->
                            onUpdateDraft { cfg ->
                                when (selectedTarget) {
                                    CustomStyleTarget.CLOCK -> cfg.copy(clockStyle = updater(cfg.clockStyle))
                                    CustomStyleTarget.SOLAR_NUMBER -> cfg.copy(solarNumberStyle = updater(cfg.solarNumberStyle))
                                    CustomStyleTarget.SOLAR_TEXT -> cfg.copy(solarTextStyle = updater(cfg.solarTextStyle))
                                    CustomStyleTarget.LUNAR_NUMBER -> cfg.copy(lunarNumberStyle = updater(cfg.lunarNumberStyle))
                                    CustomStyleTarget.LUNAR_TEXT -> cfg.copy(lunarTextStyle = updater(cfg.lunarTextStyle))
                                }
                            }
                        }
                    )

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDiscardTheme,
                            enabled = hasChanges,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("discard_theme_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.RestartAlt,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Hoàn tác")
                        }

                        Button(
                            onClick = onApplyTheme,
                            modifier = Modifier
                                .weight(1.3f)
                                .testTag("apply_theme_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (hasChanges) "Áp dụng giao diện" else "Đã lưu")
                        }
                    }
                }
            }

            // Lockscreen Standby Settings
            item(key = "lockscreen_standby_card") {
                com.example.ui.components.LockScreenStandbyCard(
                    lockscreenEnabled = lockscreenEnabled,
                    onToggleLockscreen = onToggleLockscreen,
                    showPinnedCard = activeConfig.showPinnedCard,
                    onTogglePinnedCard = onTogglePinnedCard
                )
            }

            // Owner Name / Info & Lockscreen QR Controls
            item(key = "owner_info_and_qr") {
                ThemedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("owner_info_qr_card")
                ) {
                    Text(
                        text = "Thông tin cá nhân & Mã QR màn chờ",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Hiển thị tên, thông tin liên hệ và mã QR ngân hàng/cá nhân gọn gàng trên màn hình khóa (quét trực tiếp không cần phóng to).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Badge,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Hiện Tên & Thông tin",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Switch(
                            checked = activeConfig.showOwnerInfo,
                            onCheckedChange = { enabled ->
                                onUpdateDraft { it.copy(showOwnerInfo = enabled) }
                            },
                            modifier = Modifier.testTag("owner_info_switch")
                        )
                    }

                    if (activeConfig.showOwnerInfo) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = activeConfig.ownerDisplayName,
                            onValueChange = { value ->
                                onUpdateDraft { it.copy(ownerDisplayName = value.take(60)) }
                            },
                            label = { Text("Tên hiển thị (VD: Nguyễn Văn A)") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("owner_name_input")
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = activeConfig.ownerSubtitle,
                            onValueChange = { value ->
                                onUpdateDraft { it.copy(ownerSubtitle = value.take(120)) }
                            },
                            label = { Text("Thông tin thêm (SĐT, lời nhắn...)") },
                            maxLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("owner_subtitle_input")
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCode2,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Hiện mã QR trên màn chờ",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Switch(
                            checked = activeConfig.showLockscreenQr,
                            onCheckedChange = { enabled ->
                                onUpdateDraft { it.copy(showLockscreenQr = enabled) }
                            },
                            modifier = Modifier.testTag("lockscreen_qr_switch")
                        )
                    }

                    if (activeConfig.showLockscreenQr) {
                        Spacer(Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            FilterChip(
                                selected = activeConfig.qrSourceMode == QrSourceMode.BANK_VIETQR,
                                onClick = {
                                    onUpdateDraft { it.copy(qrSourceMode = QrSourceMode.BANK_VIETQR) }
                                },
                                label = { Text("Tạo VietQR Ngân hàng") },
                                modifier = Modifier.testTag("qr_mode_bank_chip")
                            )
                            FilterChip(
                                selected = activeConfig.qrSourceMode == QrSourceMode.UPLOADED_IMAGE,
                                onClick = {
                                    onUpdateDraft { it.copy(qrSourceMode = QrSourceMode.UPLOADED_IMAGE) }
                                },
                                label = { Text("Chọn ảnh QR từ máy") },
                                modifier = Modifier.testTag("qr_mode_upload_chip")
                            )
                        }

                        Spacer(Modifier.height(10.dp))

                        if (activeConfig.qrSourceMode == QrSourceMode.BANK_VIETQR) {
                            Text(
                                text = "Chọn ngân hàng",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                VietQrGenerator.supportedBanks.forEach { bank ->
                                    FilterChip(
                                        selected = activeConfig.qrBankBin == bank.bin,
                                        onClick = {
                                            onUpdateDraft { it.copy(qrBankBin = bank.bin) }
                                        },
                                        label = { Text(bank.shortName) },
                                        modifier = Modifier.testTag("qr_bank_${bank.bin}")
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = activeConfig.qrBankAccount,
                                onValueChange = { value ->
                                    val filtered = value.filter { it.isLetterOrDigit() }.take(24)
                                    onUpdateDraft { it.copy(qrBankAccount = filtered) }
                                },
                                label = { Text("Số tài khoản ngân hàng") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("qr_bank_account_input")
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = activeConfig.qrAccountOwner,
                                onValueChange = { value ->
                                    onUpdateDraft { it.copy(qrAccountOwner = value.take(40)) }
                                },
                                label = { Text("Tên chủ tài khoản (không bắt buộc)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Characters
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("qr_account_owner_input")
                            )
                        } else {
                            OutlinedButton(
                                onClick = {
                                    qrPhotoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pick_qr_image_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoLibrary,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    if (activeConfig.customQrImagePath != null) {
                                        "Đổi ảnh mã QR khác từ thư viện"
                                    } else {
                                        "Chọn ảnh mã QR từ thư viện"
                                    }
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        LockscreenInfoQrBanner(
                            config = activeConfig,
                            qrSize = 84.dp
                        )
                    }
                }
            }

            // 2. 5 Distinct Theme Presets
            item(key = "theme_presets") {
                ThemedCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "5 Giao diện thiết kế sẵn",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AppThemePreset.entries.forEach { preset ->
                            val presetCfg = remember(preset) { ThemePresets.forPreset(preset) }
                            val isSelected = activeConfig.preset == preset
                            val previewRes = ThemePresets.drawableForWallpaperId(presetCfg.builtinWallpaperId)

                            Surface(
                                modifier = Modifier
                                    .width(148.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSelectPreset(preset) }
                                    .testTag("theme_preset_${preset.id}"),
                                shape = RoundedCornerShape(16.dp),
                                color = Color(presetCfg.cardColorArgb),
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) {
                                        Color(presetCfg.accentColorArgb)
                                    } else {
                                        MaterialTheme.colorScheme.outline
                                    }
                                )
                            ) {
                                Column {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(74.dp)
                                            .background(Color(presetCfg.surfaceBackgroundArgb))
                                    ) {
                                        if (previewRes != null) {
                                            Image(
                                                painter = painterResource(id = previewRes),
                                                contentDescription = preset.displayName,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        }
                                        Row(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(8.dp),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(14.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(presetCfg.accentColorArgb))
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(14.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(presetCfg.textColorArgb))
                                            )
                                        }
                                    }

                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = preset.displayName,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color(presetCfg.textColorArgb),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = preset.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(presetCfg.secondaryTextColorArgb),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Background & Gallery Picker + Dim/Opacity
            item(key = "wallpaper_section") {
                ThemedCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Hình nền & Độ mờ",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ThemePresets.builtinWallpapers.forEach { wp ->
                            val isSelected = activeConfig.backgroundSource != BackgroundSource.CUSTOM_GALLERY &&
                                activeConfig.builtinWallpaperId == wp.id
                            Surface(
                                modifier = Modifier
                                    .width(86.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        onUpdateDraft {
                                            it.copy(
                                                backgroundSource = BackgroundSource.BUILTIN_WALLPAPER,
                                                builtinWallpaperId = wp.id
                                            )
                                        }
                                    },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outline
                                    }
                                )
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(72.dp)
                                            .background(Color(activeConfig.surfaceBackgroundArgb)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (wp.drawableRes != null) {
                                            Image(
                                                painter = painterResource(id = wp.drawableRes),
                                                contentDescription = wp.label,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.Image,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    Text(
                                        text = wp.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pick_gallery_wallpaper_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (activeConfig.backgroundSource == BackgroundSource.CUSTOM_GALLERY) {
                                "Đổi ảnh nền khác từ thư viện"
                            } else {
                                "Chọn ảnh nền từ thư viện"
                            }
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    LabeledSlider(
                        label = "Độ phủ mờ nền",
                        valueText = "${(activeConfig.backgroundDimAlpha * 100).roundToInt()}%",
                        value = activeConfig.backgroundDimAlpha,
                        valueRange = 0f..0.85f,
                        onValueChange = { dim ->
                            onUpdateDraft { it.copy(backgroundDimAlpha = dim) }
                        }
                    )

                    LabeledSlider(
                        label = "Độ đặc khung thẻ thông tin",
                        valueText = "${(activeConfig.cardOpacity * 100).roundToInt()}%",
                        value = activeConfig.cardOpacity,
                        valueRange = 0.25f..1.0f,
                        onValueChange = { op ->
                            onUpdateDraft { it.copy(cardOpacity = op) }
                        }
                    )
                }
            }

            // 4. Colors & Card Frame Style
            item(key = "colors_and_frame") {
                ThemedCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Màu sắc & Khung thông tin",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(10.dp))

                    ColorSwatchRow(
                        title = "Màu nhấn (Accent)",
                        swatches = ThemePresets.accentSwatches,
                        selectedArgb = activeConfig.accentColorArgb,
                        onSelect = { argb ->
                            onUpdateDraft { it.copy(accentColorArgb = argb) }
                        }
                    )

                    Spacer(Modifier.height(10.dp))

                    ColorSwatchRow(
                        title = "Màu chữ chính",
                        swatches = ThemePresets.textSwatches,
                        selectedArgb = activeConfig.textColorArgb,
                        onSelect = { argb ->
                            val secondary = Color(argb).copy(alpha = 0.74f)
                            val secondaryArgb = (
                                ((secondary.alpha * 255).toInt() shl 24) or
                                    ((secondary.red * 255).toInt() shl 16) or
                                    ((secondary.green * 255).toInt() shl 8) or
                                    (secondary.blue * 255).toInt()
                                ).toLong() and 0xFFFFFFFFL
                            onUpdateDraft {
                                it.copy(
                                    textColorArgb = argb,
                                    secondaryTextColorArgb = secondaryArgb
                                )
                            }
                        }
                    )

                    Spacer(Modifier.height(10.dp))

                    ColorSwatchRow(
                        title = "Màu nền khung thẻ",
                        swatches = ThemePresets.cardSwatches,
                        selectedArgb = activeConfig.cardColorArgb,
                        onSelect = { argb ->
                            onUpdateDraft { it.copy(cardColorArgb = argb) }
                        }
                    )

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Kiểu khung thông tin",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CardFrameStyle.entries.forEach { style ->
                            FilterChip(
                                selected = activeConfig.cardFrameStyle == style,
                                onClick = {
                                    onUpdateDraft { it.copy(cardFrameStyle = style) }
                                },
                                label = { Text(style.displayName) }
                            )
                        }
                    }
                }
            }

            // 5. Typography: Bookerlam, Bookerly, Bookerlam Sans + System Fonts + Custom Device Font File
            item(key = "typography_customizer") {
                ThemedCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Kiểu chữ & Cỡ chữ",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Chọn font Bookerlam, Bookerly, Bookerlam Sans, font hệ thống hoặc nạp tệp font (.ttf / .otf) từ máy.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = {
                            fontPickerLauncher.launch(
                                arrayOf(
                                    "font/ttf",
                                    "font/otf",
                                    "application/x-font-ttf",
                                    "application/font-sfnt",
                                    "application/octet-stream",
                                    "*/*"
                                )
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pick_custom_font_button")
                    ) {
                        Text(
                            if (activeConfig.customFontName != null) {
                                "Đổi tệp font khác (Đang có: ${activeConfig.customFontName})"
                            } else {
                                "Thêm font từ thiết bị (.ttf / .otf)"
                            }
                        )
                    }

                    if (fontImportMessage != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = fontImportMessage.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    FontTargetSelector(
                        label = "Font đồng hồ",
                        selected = activeConfig.clockFont,
                        customFontName = activeConfig.customFontName,
                        hasCustomFont = activeConfig.customFontPath != null,
                        onSelect = { choice ->
                            if (choice == AppFontChoice.CUSTOM_FILE && activeConfig.customFontPath == null) {
                                fontPickerLauncher.launch(arrayOf("*/*"))
                            } else {
                                onUpdateDraft { it.copy(clockFont = choice) }
                            }
                        }
                    )
                    Spacer(Modifier.height(10.dp))

                    FontTargetSelector(
                        label = "Font tiêu đề",
                        selected = activeConfig.headingFont,
                        customFontName = activeConfig.customFontName,
                        hasCustomFont = activeConfig.customFontPath != null,
                        onSelect = { choice ->
                            if (choice == AppFontChoice.CUSTOM_FILE && activeConfig.customFontPath == null) {
                                fontPickerLauncher.launch(arrayOf("*/*"))
                            } else {
                                onUpdateDraft { it.copy(headingFont = choice) }
                            }
                        }
                    )
                    Spacer(Modifier.height(10.dp))

                    FontTargetSelector(
                        label = "Font nội dung",
                        selected = activeConfig.bodyFont,
                        customFontName = activeConfig.customFontName,
                        hasCustomFont = activeConfig.customFontPath != null,
                        onSelect = { choice ->
                            if (choice == AppFontChoice.CUSTOM_FILE && activeConfig.customFontPath == null) {
                                fontPickerLauncher.launch(arrayOf("*/*"))
                            } else {
                                onUpdateDraft { it.copy(bodyFont = choice) }
                            }
                        }
                    )

                    Spacer(Modifier.height(14.dp))

                    LabeledSlider(
                        label = "Kích thước chữ",
                        valueText = "${(activeConfig.fontSizeScale * 100).roundToInt()}%",
                        value = activeConfig.fontSizeScale,
                        valueRange = 0.85f..1.30f,
                        onValueChange = { scale ->
                            onUpdateDraft { it.copy(fontSizeScale = scale) }
                        }
                    )

                    Text(
                        text = "Độ đậm chữ",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0 to "Nhẹ", 1 to "Vừa", 2 to "Đậm").forEach { (level, label) ->
                            FilterChip(
                                selected = activeConfig.fontWeightLevel == level,
                                onClick = {
                                    onUpdateDraft { it.copy(fontWeightLevel = level) }
                                },
                                label = { Text(label) }
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    LabeledSlider(
                        label = "Khoảng cách chữ",
                        valueText = String.format("%.1f sp", activeConfig.letterSpacingSp),
                        value = activeConfig.letterSpacingSp,
                        valueRange = -0.5f..2.0f,
                        onValueChange = { spacing ->
                            onUpdateDraft { it.copy(letterSpacingSp = spacing) }
                        }
                    )
                }
            }
        }
    }

    if (showFullPreviewDialog) {
        Dialog(
            onDismissRequest = { showFullPreviewDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            ThemedBackdrop(overrideConfig = activeConfig) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(activeConfig.cardColorArgb).copy(alpha = 0.85f)
                        ) {
                            Text(
                                text = "Xem trước toàn màn hình",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(activeConfig.textColorArgb),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color(activeConfig.cardColorArgb).copy(alpha = 0.85f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable { showFullPreviewDialog = false }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Đóng xem trước",
                                tint = Color(activeConfig.textColorArgb),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        val previewAccent = Color(activeConfig.accentColorArgb)
                        val previewText = Color(activeConfig.textColorArgb)
                        val previewSecondary = Color(activeConfig.secondaryTextColorArgb)

                        ThemedCard(overrideConfig = activeConfig, highlightBorder = true) {
                            Text(
                                text = clockText,
                                style = FontDefinitions.resolveTextStyle(
                                    baseStyle = MaterialTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum"),
                                    elementStyle = activeConfig.clockStyle,
                                    customFontPath = activeConfig.customFontPath
                                ),
                                color = FontDefinitions.resolveColor(activeConfig.clockStyle, previewAccent)
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = dayInfo.solarDate.dayOfMonth.toString().padStart(2, '0'),
                                        style = FontDefinitions.resolveTextStyle(
                                            baseStyle = MaterialTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum"),
                                            elementStyle = activeConfig.solarNumberStyle,
                                            customFontPath = activeConfig.customFontPath
                                        ),
                                        color = FontDefinitions.resolveColor(activeConfig.solarNumberStyle, previewText)
                                    )
                                    Text(
                                        text = "${dayInfo.dayOfWeekLabel}, ${dayInfo.solarDate.monthValue}/${dayInfo.solarDate.year}",
                                        style = FontDefinitions.resolveTextStyle(
                                            baseStyle = MaterialTheme.typography.titleMedium,
                                            elementStyle = activeConfig.solarTextStyle,
                                            customFontPath = activeConfig.customFontPath
                                        ),
                                        color = FontDefinitions.resolveColor(activeConfig.solarTextStyle, previewAccent)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = dayInfo.lunarDate.day.toString().padStart(2, '0'),
                                        style = FontDefinitions.resolveTextStyle(
                                            baseStyle = MaterialTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum"),
                                            elementStyle = activeConfig.lunarNumberStyle,
                                            customFontPath = activeConfig.customFontPath
                                        ),
                                        color = FontDefinitions.resolveColor(activeConfig.lunarNumberStyle, previewAccent)
                                    )
                                    Text(
                                        text = "${VietnameseLunarCalendar.lunarMonthVietnamese(dayInfo.lunarDate.month, dayInfo.lunarDate.isLeap)} • ${dayInfo.yearCanChi}",
                                        style = FontDefinitions.resolveTextStyle(
                                            baseStyle = MaterialTheme.typography.bodyMedium,
                                            elementStyle = activeConfig.lunarTextStyle,
                                            customFontPath = activeConfig.customFontPath
                                        ),
                                        color = FontDefinitions.resolveColor(activeConfig.lunarTextStyle, previewSecondary)
                                    )
                                }
                            }
                        }

                        ThemedCard(overrideConfig = activeConfig) {
                            Text(
                                text = "Can Chi & Tiết Khí",
                                style = MaterialTheme.typography.titleLarge,
                                color = previewText
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Ngày ${dayInfo.dayCanChi} • Tiết ${dayInfo.solarTerm.name} • Trực ${dayInfo.truc.name}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = previewSecondary
                            )
                        }

                        LockscreenInfoQrBanner(
                            config = activeConfig,
                            qrSize = 84.dp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showFullPreviewDialog = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Tiếp tục chỉnh")
                        }
                        Button(
                            onClick = {
                                onApplyTheme()
                                showFullPreviewDialog = false
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Áp dụng ngay")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FontTargetSelector(
    label: String,
    selected: AppFontChoice,
    customFontName: String?,
    hasCustomFont: Boolean,
    onSelect: (AppFontChoice) -> Unit
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge
        )
        Spacer(Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AppFontChoice.entries.forEach { choice ->
                val chipLabel = when (choice) {
                    AppFontChoice.CUSTOM_FILE -> if (hasCustomFont && customFontName != null) {
                        "Font máy: $customFontName"
                    } else {
                        "+ Chọn font từ máy"
                    }
                    else -> choice.displayName
                }
                FilterChip(
                    selected = selected == choice,
                    onClick = { onSelect(choice) },
                    label = { Text(chipLabel) }
                )
            }
        }
    }
}

@Composable
private fun ColorSwatchRow(
    title: String,
    swatches: List<ColorSwatchOption>,
    selectedArgb: Long,
    onSelect: (Long) -> Unit
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            swatches.forEach { swatch ->
                val isSelected = swatch.argb == selectedArgb
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelect(swatch.argb) }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(swatch.argb))
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)
                                },
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            val checkTint = if (Color(swatch.argb).red > 0.6f && Color(swatch.argb).green > 0.6f) {
                                Color.Black
                            } else {
                                Color.White
                            }
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = swatch.label,
                                tint = checkTint,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = swatch.label,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.labelLarge)
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange
        )
    }
}

@Composable
private fun TappablePreviewTargetBox(
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (selected) accentColor.copy(alpha = 0.14f) else Color.Transparent
            )
            .border(
                width = if (selected) 1.5.dp else 0.7.dp,
                color = if (selected) accentColor else accentColor.copy(alpha = 0.22f),
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ElementStyleInspector(
    selectedTarget: CustomStyleTarget,
    onSelectTarget: (CustomStyleTarget) -> Unit,
    config: ThemeConfig,
    onUpdateStyle: ((ElementTextStyle) -> ElementTextStyle) -> Unit
) {
    val currentStyle = when (selectedTarget) {
        CustomStyleTarget.CLOCK -> config.clockStyle
        CustomStyleTarget.SOLAR_NUMBER -> config.solarNumberStyle
        CustomStyleTarget.SOLAR_TEXT -> config.solarTextStyle
        CustomStyleTarget.LUNAR_NUMBER -> config.lunarNumberStyle
        CustomStyleTarget.LUNAR_TEXT -> config.lunarTextStyle
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("element_style_inspector")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Đang chỉnh: ${selectedTarget.label}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )
                TextButton(
                    onClick = { onUpdateStyle { ElementTextStyle() } },
                    modifier = Modifier.testTag("reset_selected_element_style")
                ) {
                    Text("Đặt lại mục này")
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CustomStyleTarget.entries.forEach { target ->
                    FilterChip(
                        selected = target == selectedTarget,
                        onClick = { onSelectTarget(target) },
                        label = { Text(target.label) },
                        modifier = Modifier.testTag("target_chip_${target.id}")
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Color swatches + Reset-to-default
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Màu chữ (${selectedTarget.label})",
                    style = MaterialTheme.typography.labelLarge
                )
                if (currentStyle.colorArgb != null) {
                    TextButton(
                        onClick = { onUpdateStyle { it.copy(colorArgb = null) } }
                    ) {
                        Text("Theo màu giao diện")
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThemePresets.elementColorSwatches.forEach { swatch ->
                    val isSelected = currentStyle.colorArgb == swatch.argb
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                onUpdateStyle { it.copy(colorArgb = swatch.argb) }
                            }
                            .padding(horizontal = 3.dp, vertical = 2.dp)
                            .testTag("element_color_${swatch.label}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color(swatch.argb))
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)
                                    },
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                val checkTint = if (Color(swatch.argb).red > 0.6f && Color(swatch.argb).green > 0.6f) {
                                    Color.Black
                                } else {
                                    Color.White
                                }
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = swatch.label,
                                    tint = checkTint,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = swatch.label,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Font Size scale slider
            LabeledSlider(
                label = "Độ lớn (${selectedTarget.label})",
                valueText = "${(currentStyle.sizeScale * 100).roundToInt()}%",
                value = currentStyle.sizeScale,
                valueRange = 0.70f..1.65f,
                onValueChange = { scale ->
                    onUpdateStyle { it.copy(sizeScale = scale) }
                }
            )

            // Weight & Italic controls
            Text(
                text = "Nét chữ",
                style = MaterialTheme.typography.labelLarge
            )
            Spacer(Modifier.height(4.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    null to "Mặc định",
                    0 to "Mảnh",
                    1 to "Thường",
                    2 to "Vừa",
                    3 to "Đậm",
                    4 to "Rất đậm"
                ).forEach { (level, label) ->
                    FilterChip(
                        selected = currentStyle.weightLevel == level,
                        onClick = { onUpdateStyle { it.copy(weightLevel = level) } },
                        label = { Text(label) }
                    )
                }
                FilterChip(
                    selected = currentStyle.isItalic,
                    onClick = { onUpdateStyle { it.copy(isItalic = !it.isItalic) } },
                    label = { Text("Nghiêng") }
                )
            }

            Spacer(Modifier.height(8.dp))

            // Optional per-element font family override
            Text(
                text = "Kiểu chữ riêng",
                style = MaterialTheme.typography.labelLarge
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = currentStyle.fontChoice == null,
                    onClick = { onUpdateStyle { it.copy(fontChoice = null) } },
                    label = { Text("Theo giao diện") }
                )
                AppFontChoice.entries.forEach { choice ->
                    if (choice != AppFontChoice.CUSTOM_FILE || config.customFontPath != null) {
                        val label = if (choice == AppFontChoice.CUSTOM_FILE && config.customFontName != null) {
                            "Font máy: ${config.customFontName}"
                        } else {
                            choice.displayName
                        }
                        FilterChip(
                            selected = currentStyle.fontChoice == choice,
                            onClick = { onUpdateStyle { it.copy(fontChoice = choice) } },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }
    }
}
