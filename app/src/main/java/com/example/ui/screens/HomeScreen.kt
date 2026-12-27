package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AlarmOff
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.FajrProgressRing
import com.example.ui.components.GoldOrnamentDivider
import com.example.ui.components.TimeFormatters
import com.example.ui.state.FajrUiState

@Composable
fun HomeScreen(
    state: FajrUiState,
    onToggleAlarm: () -> Unit,
    onOpenCheckIn: () -> Unit,
    onOpenLocationSettings: () -> Unit,
    onSendTestReminder: () -> Unit,
    onOpenLog: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        onToggleAlarm()
    }
    val testReminderPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onSendTestReminder()
    }

    val previewHero = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_fajr_hero)
    } else {
        null
    }

    val alarmColor by animateColorAsState(
        targetValue = if (state.settings.alarmEnabled) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainerHighest
        },
        animationSpec = spring(),
        label = "alarm_button_color"
    )
    val alarmTextColor by animateColorAsState(
        targetValue = if (state.settings.alarmEnabled) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = spring(),
        label = "alarm_text_color"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hero Banner + Live Clock
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(28.dp)
                    )
            ) {
                AsyncImage(
                    model = R.drawable.img_fajr_hero,
                    contentDescription = stringResource(R.string.cd_app_hero),
                    placeholder = previewHero,
                    error = previewHero,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x88060A13),
                                    Color(0x55060A13),
                                    Color(0xEE060A13)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "قمت للفجر 🌙",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFFF6F1E6)
                            )
                            Text(
                                text = TimeFormatters.formatArabicDate(state.nowMillis),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFD5DCE8)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = Color(0xAA0B1324),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50.dp))
                                .border(
                                    width = 1.dp,
                                    color = Color(0x66D9B44A),
                                    shape = RoundedCornerShape(50.dp)
                                )
                                .clickable { onOpenLocationSettings() }
                                .testTag("home_city_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = stringResource(R.string.settings_location),
                                    tint = Color(0xFFF0CF75),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = state.settings.cityName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFF6F1E6)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "الساعة الآن",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFF0CF75)
                            )
                            Text(
                                text = TimeFormatters.formatClockWithSeconds(state.nowMillis),
                                style = MaterialTheme.typography.displayMedium,
                                color = Color(0xFFF6F1E6)
                            )
                        }
                        // Alarm status badge
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = if (state.settings.alarmEnabled) {
                                Color(0xCC123027)
                            } else {
                                Color(0xCC232A3A)
                            },
                            modifier = Modifier.border(
                                1.dp,
                                if (state.settings.alarmEnabled) Color(0xFF42B883) else Color(0x558A97B0),
                                RoundedCornerShape(50.dp)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (state.settings.alarmEnabled) Color(0xFF42B883)
                                            else Color(0xFF8A97B0)
                                        )
                                )
                                Text(
                                    text = if (state.settings.alarmEnabled) {
                                        stringResource(R.string.home_alarm_active)
                                    } else {
                                        stringResource(R.string.home_alarm_inactive)
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFF6F1E6)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Countdown Ring + Next Fajr Time + BIG Toggle Alarm Button
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    FajrProgressRing(
                        progress = state.nextFajr.progressToFajr,
                        size = 214.dp,
                        strokeWidth = 9.dp
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WbTwilight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                            Text(
                                text = stringResource(R.string.home_time_until_fajr),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = TimeFormatters.formatCountdown(state.nextFajr.remainingMillis),
                                style = MaterialTheme.typography.displayMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${stringResource(R.string.home_next_fajr)}: " +
                                    TimeFormatters.formatPrayerTime12Ar(state.nextFajr.fajrMillis) +
                                    " (" +
                                    stringResource(
                                        if (state.nextFajr.isTomorrow) R.string.home_tomorrow
                                        else R.string.home_today
                                    ) + ")",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // BIG primary button to activate/deactivate Fajr alarm
                    Button(
                        onClick = {
                            if (!state.settings.alarmEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onToggleAlarm()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .testTag("toggle_fajr_alarm_button"),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = alarmColor,
                            contentColor = alarmTextColor
                        )
                    ) {
                        Icon(
                            imageVector = if (state.settings.alarmEnabled) Icons.Rounded.Alarm else Icons.Rounded.AlarmOff,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (state.settings.alarmEnabled) {
                                "منبه الفجر مفعّل — اضغط للإيقاف"
                            } else {
                                stringResource(R.string.home_enable_alarm)
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (state.settings.alarmEnabled && state.settings.preAlarmMinutes > 0) {
                        Text(
                            text = "مع تنبيه مبكر قبل الفجر بـ ${state.settings.preAlarmMinutes} دقيقة • التذكير بالتوثيق بعد ${state.settings.reminderDelayMinutes} دقيقة",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Dual stats row (Logged days + Current streak)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricTile(
                    title = stringResource(R.string.home_logged_days),
                    value = state.stats.totalDays.toString(),
                    unit = "يوم موثّق",
                    icon = Icons.Rounded.CheckCircle,
                    iconTint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpenLog() }
                        .testTag("home_logged_days_card")
                )
                MetricTile(
                    title = stringResource(R.string.home_current_streak),
                    value = state.stats.currentStreak.toString(),
                    unit = if (state.stats.currentStreak == 1) "يوم متتالٍ" else "أيام متتالية",
                    icon = Icons.Rounded.LocalFireDepartment,
                    iconTint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpenLog() }
                        .testTag("home_streak_card")
                )
            }
        }

        // Quick photo & share CTA + Notification preview button
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (state.stats.confirmedToday) {
                            stringResource(R.string.home_fajr_confirmed_today)
                        } else {
                            "«${state.stats.encouragingQuote}»"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = onOpenCheckIn,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("home_quick_photo_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.home_quick_photo),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                testReminderPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onSendTestReminder()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("home_preview_notification_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.home_test_reminder),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // Daily Prayer Times Strip
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.home_today_prayers),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = state.settings.calculationMethod.titleAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    GoldOrnamentDivider()
                    val prayers = listOf(
                        stringResource(R.string.prayer_fajr) to state.todayPrayers.fajrMillis,
                        stringResource(R.string.prayer_sunrise) to state.todayPrayers.sunriseMillis,
                        stringResource(R.string.prayer_dhuhr) to state.todayPrayers.dhuhrMillis,
                        stringResource(R.string.prayer_asr) to state.todayPrayers.asrMillis,
                        stringResource(R.string.prayer_maghrib) to state.todayPrayers.maghribMillis,
                        stringResource(R.string.prayer_isha) to state.todayPrayers.ishaMillis
                    )
                    prayers.forEachIndexed { idx, (name, millis) ->
                        val isFajr = idx == 0
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isFajr) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                    else Color.Transparent
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isFajr) FontWeight.Bold else FontWeight.Medium,
                                color = if (isFajr) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = TimeFormatters.formatPrayerTime12Ar(millis),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isFajr) FontWeight.Bold else FontWeight.Normal,
                                color = if (isFajr) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    title: String,
    value: String,
    unit: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = unit,
                style = MaterialTheme.typography.bodySmall,
                color = iconTint
            )
        }
    }
}
