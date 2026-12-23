package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.HashUtils
import com.example.data.LoadState
import com.example.data.NotificationItem
import com.example.ui.components.Playful3DButton
import com.example.ui.components.RoseCard
import com.example.ui.components.RoseEmptyState
import com.example.ui.components.RoseTopBar
import com.example.ui.theme.LocalMotionSettings
import com.example.ui.theme.RoseVerseSfx
import com.example.ui.theme.RoseVerseTokens

@Composable
fun NotificationsScreen(
    notificationsState: LoadState<List<NotificationItem>>,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: (List<NotificationItem>) -> Unit,
    onSendTestNotification: () -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val motion = LocalMotionSettings.current
    val extra = RoseVerseTokens.extra
    val items = (notificationsState as? LoadState.Success)?.data.orEmpty()

    var hasNotifPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        RoseVerseSfx.notifBell(motion.soundEnabled)
        onSendTestNotification()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        RoseTopBar(
            title = "Notifications",
            subtitle = "Real-time Class 7 – Rose alerts",
            onBack = onBack,
            actions = {
                if (items.any { !it.read }) {
                    IconButton(onClick = { onMarkAllRead(items) }) {
                        Icon(Icons.Rounded.DoneAll, "Mark all read", tint = Color.White)
                    }
                }
            }
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF281A49),
                    border = BorderStroke(
                        1.5.dp,
                        if (hasNotifPermission) Color(0xFF80FFDB).copy(alpha = 0.6f)
                        else Color(0xFFFFD166).copy(alpha = 0.7f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (hasNotifPermission) Color(0xFF153E36) else Color(0xFF4C350B)
                            ) {
                                Icon(
                                    Icons.Rounded.NotificationsActive,
                                    contentDescription = "App alerts",
                                    tint = if (hasNotifPermission) Color(0xFF80FFDB) else Color(0xFFFFD166),
                                    modifier = Modifier.padding(10.dp).size(24.dp)
                                )
                            }
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = if (hasNotifPermission) "App Alerts Active" else "Enable App Alerts",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = if (hasNotifPermission)
                                        "Get instant Roj Rockstar, Spotlight & class bell alerts."
                                    else
                                        "Allow Android notifications so you never miss class news.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE6DCFF)
                                )
                            }
                        }
                        Playful3DButton(
                            text = if (hasNotifPermission) "Send Test Bell Alert" else "Enable & Test Alert",
                            icon = Icons.Rounded.NotificationsActive,
                            containerColor = if (hasNotifPermission) Color(0xFF009F7F) else Color(0xFFC87E00),
                            shadowColor = if (hasNotifPermission) Color(0xFF006B55) else Color(0xFF8A5400),
                            contentColor = Color.White,
                            testTag = "enable_test_notif_btn",
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    RoseVerseSfx.notifBell(motion.soundEnabled)
                                    onSendTestNotification()
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (items.isEmpty()) {
                item {
                    Spacer(Modifier.height(12.dp))
                    RoseEmptyState(
                        title = "You're all caught up!",
                        subtitle = "Roj Rockstar cheers, Star of the Week alerts, approved memories, and report card notices will appear here.",
                        illustrationRes = R.drawable.img_rose_mascot
                    )
                }
            } else {
                items(items, key = { it.id }) { n ->
                    val (icon, bg, tint) = when (n.category) {
                        "rockstar" -> Triple(Icons.Rounded.AutoAwesome, Color(0xFF49340B), Color(0xFFFFD166))
                        "spotlight" -> Triple(Icons.Rounded.Star, extra.goldContainer, Color(0xFFFFE58F))
                        "memory" -> Triple(Icons.Rounded.PhotoLibrary, extra.peachContainer, Color(0xFFFFC19A))
                        "report" -> Triple(Icons.Rounded.EmojiEvents, extra.lavenderContainer, Color(0xFFD9C2FF))
                        else -> Triple(Icons.Rounded.Campaign, MaterialTheme.colorScheme.primaryContainer, Color(0xFFFF9BD2))
                    }
                    RoseCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onMarkRead(n.id) },
                        borderColor = if (!n.read) tint else extra.cardBorder,
                        borderWidth = if (!n.read) 2.dp else 1.dp
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = RoundedCornerShape(14.dp), color = bg) {
                                Icon(icon, null, tint = tint, modifier = Modifier.padding(10.dp).size(22.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(n.title, style = MaterialTheme.typography.titleSmall, color = Color.White)
                                Text(n.body, style = MaterialTheme.typography.bodySmall, color = Color(0xFFE6DCFF))
                                Text(
                                    HashUtils.formatDateTime(n.createdAt?.toDate()),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFCBBCEB)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
