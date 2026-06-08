package com.example.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

// --- REUSABLE GRADIENTS ---
val PrimaryButtonGradient = Brush.linearGradient(
    colors = listOf(PrimaryBlue, PrimaryMidBlue)
)

val TealButtonGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF00A693), Color(0xFF00C4AE))
)

val AvatarGradients = listOf(
    Brush.linearGradient(colors = listOf(Color(0xFF1B4FD8), Color(0xFF6B8FFF))), // Blue
    Brush.linearGradient(colors = listOf(Color(0xFFE91E63), Color(0xFFFF6B8A))), // Pink
    Brush.linearGradient(colors = listOf(Color(0xFF2E7D32), Color(0xFF66BB6A))), // Green
    Brush.linearGradient(colors = listOf(Color(0xFFF57C00), Color(0xFFFFB74D))), // Orange
    Brush.linearGradient(colors = listOf(Color(0xFF7B1FA2), Color(0xFFCE93D8))), // Purple
    Brush.linearGradient(colors = listOf(Color(0xFF00796B), Color(0xFF4DB6AC))), // Teal
    Brush.linearGradient(colors = listOf(Color(0xFFC62828), Color(0xFFEF9A9A)))  // Red
)

// --- CHIP TYPES ---
enum class ChipType {
    VERIFIED_PAID,
    UNVERIFIED_UNPAID,
    ABHA
}

@Composable
fun StatusChip(
    text: String,
    type: ChipType,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor, borderColor) = when (type) {
        ChipType.VERIFIED_PAID -> Triple(
            Color(0xFFE8F5E9),
            Color(0xFF2E7D32),
            Color(0xFF2E7D32).copy(alpha = 0.2f)
        )
        ChipType.UNVERIFIED_UNPAID -> Triple(
            Color(0xFFFFEBEE),
            Color(0xFFE53935),
            Color(0xFFE53935).copy(alpha = 0.2f)
        )
        ChipType.ABHA -> Triple(
            Color(0xFFE6F7F5),
            Color(0xFF00A693),
            Color(0xFF00A693).copy(alpha = 0.2f)
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.SansSerif,
            letterSpacing = 0.5.sp
        )
    }
}

// --- AMBIENT GRADIENT AVATAR ---
@Composable
fun PatientAvatar(
    initials: String,
    gradientIndex: Int,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val brush = AvatarGradients[gradientIndex % AvatarGradients.size]
    
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(brush),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            color = Color.White,
            fontSize = if (size > 50.dp) 20.sp else 16.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.SansSerif
        )
    }
}

// --- LIVE DOT ANIMATED ---
@Composable
fun LiveDot(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 0.4f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 1500
                0.4f at 750
            },
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .alpha(alphaAnim)
                .clip(CircleShape)
                .background(Color(0xFF00A693))
        )
        Text(
            text = "LIVE QUEUE",
            color = Color(0xFF00A693),
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp
        )
    }
}

// --- BUTTONS ---
@Composable
fun WelldonePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    testTag: String = ""
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(12.dp),
                ambientColor = Color(0xFF1B4FD8).copy(alpha = 0.3f),
                spotColor = Color(0xFF1B4FD8).copy(alpha = 0.3f)
            )
            .clip(RoundedCornerShape(12.dp))
            .background(PrimaryButtonGradient)
            .clickable(
                enabled = !isLoading,
                onClick = onClick
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = Color.White,
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.5.dp
            )
        } else {
            Text(
                text = text,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun WelldoneSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFF4F6FB))
            .border(1.5.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color(0xFF475569),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.SansSerif,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun WelldoneDangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFFFEBEE))
            .border(1.5.dp, Color(0xFFE53935).copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color(0xFFE53935),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.SansSerif,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun WelldoneTealActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: String = "+",
    testTag: String = ""
) {
    Box(
        modifier = modifier
            .height(44.dp)
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(12.dp),
                ambientColor = Color(0xFF00A693).copy(alpha = 0.3f),
                spotColor = Color(0xFF00A693).copy(alpha = 0.3f)
            )
            .clip(RoundedCornerShape(12.dp))
            .background(TealButtonGradient)
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = icon,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = text,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif
            )
        }
    }
}

// --- TOAST CONTAINER COMPOSABLE ---
@Composable
fun ToastNotification(
    message: String,
    isSuccess: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSuccess) Color(0xFF00A693) else Color(0xFFE53935)
    val bgColor = if (isSuccess) Color(0xFF1E3A24) else Color(0xFF3D1C1C) // Deep elegant dark variants 

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 24.dp)
            .testTag("toast_notification")
            .clickable { onDismiss() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehindSideBorder(borderColor, strokeWidth = 4.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isSuccess) "✓" else "✕",
                color = if (isSuccess) Color(0xFF00A693) else Color(0xFFE53935),
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = message,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.SansSerif,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// Custom modifier to draw a clean side border for toast status
fun Modifier.drawBehindSideBorder(color: Color, strokeWidth: Dp): Modifier = this.drawBehind {
    val widthPx = strokeWidth.toPx()
    drawRect(
        color = color,
        topLeft = androidx.compose.ui.geometry.Offset.Zero,
        size = androidx.compose.ui.geometry.Size(widthPx, size.height)
    )
}

// --- LEFT SIDEBAR NAVIGATION COMPONENT ---
@Composable
fun LeftSidebar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        NavigationSidebarItem("dashboard", Icons.Default.Dashboard, "Dashboard"),
        NavigationSidebarItem("reception", Icons.Default.Business, "Clinic/Building"),
        NavigationSidebarItem("notifications", Icons.Default.Notifications, "Notifications"),
        NavigationSidebarItem("patients", Icons.Default.FolderOpen, "Records"),
        NavigationSidebarItem("billing", Icons.Default.PointOfSale, "Cash register"),
        NavigationSidebarItem("queue", Icons.Default.Person, "Patient profile"),
        NavigationSidebarItem("wallet", Icons.Default.AccountBalanceWallet, "Wallet", isMock = true),
        NavigationSidebarItem("target", Icons.Default.TrackChanges, "Target", isMock = true),
        NavigationSidebarItem("messages", Icons.Default.Chat, "Chat")
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(72.dp)
            .background(Color(0xFF0F172A)) // Sleek premium dark slate background
            .padding(vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // App Icon Logo badge
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PrimaryButtonGradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.LocalHospital,
                    contentDescription = "App Logo",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Navigation icons list
            items.forEach { item ->
                val isActive = currentRoute == item.route
                val activeBg = Color.White.copy(alpha = 0.15f)
                val inactiveBg = Color.Transparent
                val activeIconTint = Color(0xFF00C4AE) // Premium Teal accent
                val inactiveIconTint = Color(0xFF94A3B8)

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isActive) activeBg else inactiveBg)
                        .clickable {
                            if (item.isMock) {
                                onShowToast("${item.label} portal access simulation active.")
                            } else {
                                onNavigate(item.route)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = if (isActive) activeIconTint else inactiveIconTint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Bottom Settings gear button
        val isSettingsActive = currentRoute == "settings"
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (isSettingsActive) Color.White.copy(alpha = 0.15f) else Color.Transparent)
                .clickable { onNavigate("settings") },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Settings",
                tint = if (isSettingsActive) Color(0xFF00C4AE) else Color(0xFF94A3B8),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

data class NavigationSidebarItem(
    val route: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val label: String,
    val isMock: Boolean = false
)
