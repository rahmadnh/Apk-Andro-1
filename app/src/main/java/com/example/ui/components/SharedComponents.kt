package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.Service
import com.example.ui.theme.*

// Helper to convert web lucide icon string to Android Material icon
fun getIconForCategory(iconName: String): ImageVector {
    return when (iconName) {
        "FileText" -> Icons.Default.Edit
        "ClipboardList" -> Icons.Default.List
        "Presentation" -> Icons.Default.Info
        "Palette" -> Icons.Default.Build
        "Video" -> Icons.Default.PlayArrow
        "Globe" -> Icons.Default.Share
        "Home" -> Icons.Default.Home
        "Store" -> Icons.Default.Home
        "Analytics" -> Icons.Default.Star
        "History" -> Icons.Default.List
        "Settings" -> Icons.Default.Settings
        "Chat" -> Icons.Default.Email
        "Person" -> Icons.Default.Person
        "Lock" -> Icons.Default.Lock
        "Check" -> Icons.Default.Check
        "Notifications" -> Icons.Default.Notifications
        else -> Icons.Default.List
    }
}

@Composable
fun NeonCard(
    modifier: Modifier = Modifier,
    borderBrush: Brush = Brush.linearGradient(listOf(NeonPurple, NeonBlue)),
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = BgCard),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .border(1.dp, borderBrush, RoundedCornerShape(16.dp))
            .shadow(4.dp, RoundedCornerShape(16.dp), ambientColor = NeonPurple, spotColor = NeonBlue)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    accentColor: Color = NeonBlue,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = BgSurface),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .border(1.dp, BorderColor, RoundedCornerShape(14.dp))
            .shadow(2.dp, RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = title,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = value,
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(accentColor.copy(alpha = 0.15f), CircleShape)
                    .border(1.dp, accentColor.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun ServiceCard(
    service: Service,
    sellerName: String,
    onCardClick: () -> Unit,
    onWishlistClick: () -> Unit,
    isWishlisted: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = BgCard),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                brush = if (service.isFeatured) {
                    Brush.linearGradient(listOf(NeonPurple, NeonPink))
                } else {
                    SolidColor(BorderColor)
                },
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onCardClick() }
            .shadow(3.dp, RoundedCornerShape(16.dp))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                // Thumbnail
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(service.thumbnailUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = service.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Featured Badge
                if (service.isFeatured) {
                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                            .background(
                                Brush.linearGradient(listOf(NeonPurple, NeonPink)),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .align(Alignment.TopStart)
                    ) {
                        Text(
                            text = "FEATURED",
                            color = TextPrimary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Wishlist Button
                IconButton(
                    onClick = onWishlistClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .background(BgMain.copy(alpha = 0.6f), CircleShape)
                        .size(32.dp)
                        .testTag("wishlist_btn_${service.id}")
                ) {
                    Icon(
                        imageVector = if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Wishlist",
                        tint = if (isWishlisted) NeonPink else TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                // Seller Name
                Text(
                    text = sellerName,
                    color = NeonBlue,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Title
                Text(
                    text = service.title,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                Divider(color = BorderColor, thickness = 0.5.dp)

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Rating
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = WarningYellow,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = String.format("%.1f", service.averageRating),
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "(${service.totalReviews})",
                            color = TextSecondary,
                            fontSize = 10.sp
                        )
                    }

                    // Price info placeholder starts at
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Mulai dari",
                            color = TextSecondary,
                            fontSize = 9.sp
                        )
                        Text(
                            text = "Rp " + when {
                                service.title.contains("Makalah", true) -> "30k"
                                service.title.contains("Laporan", true) -> "75k"
                                service.title.contains("PPT", true) -> "60k"
                                service.title.contains("Poster", true) -> "40k"
                                service.title.contains("Video", true) -> "120k"
                                service.title.contains("Website", true) -> "350k"
                                else -> "50k"
                            },
                            color = NeonPurple,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OrderTimeline(
    currentStatus: String,
    modifier: Modifier = Modifier
) {
    val statuses = listOf(
        Pair("pending", "Menunggu"),
        Pair("in_progress", "Dikerjakan"),
        Pair("delivered", "Terkirim"),
        Pair("completed", "Selesai")
    )

    val activeIndex = statuses.indexOfFirst { it.first == currentStatus }.let {
        if (it == -1) {
            if (currentStatus == "revision_requested") 1 else 0
        } else it
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = BgSurface),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Status Alur Pengerjaan",
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                statuses.forEachIndexed { index, pair ->
                    val isActive = index <= activeIndex
                    val isCurrent = index == activeIndex

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(
                                    color = if (isActive) {
                                        if (isCurrent && currentStatus == "revision_requested") WarningYellow else NeonPurple
                                    } else BgCard,
                                    shape = CircleShape
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isActive) Color.Transparent else BorderColor,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isActive) {
                                Icon(
                                    imageVector = if (isCurrent && currentStatus == "revision_requested") Icons.Default.Refresh else Icons.Default.Check,
                                    contentDescription = null,
                                    tint = TextPrimary,
                                    modifier = Modifier.size(12.dp)
                                )
                            } else {
                                Text(
                                    text = (index + 1).toString(),
                                    color = TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = if (isCurrent && currentStatus == "revision_requested") "Revisi" else pair.second,
                            color = if (isActive) {
                                if (isCurrent && currentStatus == "revision_requested") WarningYellow else NeonBlue
                            } else TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
                        )
                    }

                    if (index < statuses.size - 1) {
                        val isLineActive = index < activeIndex
                        Box(
                            modifier = Modifier
                                .weight(0.5f)
                                .height(2.dp)
                                .background(if (isLineActive) NeonPurple else BorderColor)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyState(
    title: String,
    description: String,
    icon: ImageVector = Icons.Default.Info,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(NeonPurple.copy(alpha = 0.1f), CircleShape)
                .border(1.dp, NeonPurple.copy(alpha = 0.3f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = NeonPurple,
                modifier = Modifier.size(36.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            color = TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = description,
            color = TextSecondary,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 16.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
fun TopBarWithBack(
    title: String,
    onBackClick: () -> Unit
) {
    Surface(
        color = BgSurface,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
