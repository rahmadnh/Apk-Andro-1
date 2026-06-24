package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.ContentScale
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date

@Composable
fun AdminDashboardScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val user = viewModel.currentUser ?: return

    val allUsers by viewModel.allUsersAdmin.collectAsState()
    val allSellerProfiles by viewModel.allSellersAdmin.collectAsState()
    val allServices by viewModel.allServicesAdmin.collectAsState()
    val allOrders by viewModel.allOrdersAdmin.collectAsState()
    val allReviews by viewModel.allReviewsAdmin.collectAsState()
    val activityLogs by viewModel.allLogsAdmin.collectAsState()
    val settings by viewModel.appSettings.collectAsState()

    var activeTab by remember { mutableStateOf("overview") } // overview, users, sellers, services, orders, config, logs

    // User action states
    var selectedUserForDetail by remember { mutableStateOf<User?>(null) }
    var selectedOrderForDetail by remember { mutableStateOf<Order?>(null) }

    // Settings fields
    var isMaintenance by remember { mutableStateOf(settings?.isMaintenanceMode ?: false) }
    var feeInput by remember { mutableStateOf(settings?.platformFeePercent?.toString() ?: "10") }
    var ctaBannerInput by remember { mutableStateOf(settings?.cmsPromoHeadline ?: "PROMO SPESIAL MAHASISWA: DISKON 10% JASA PENULISAN MAKALAH & LAPORAN") }

    LaunchedEffect(settings) {
        settings?.let {
            isMaintenance = it.isMaintenanceMode
            feeInput = it.platformFeePercent.toString()
            ctaBannerInput = it.cmsPromoHeadline
        }
    }

    // Calculations
    val platformEarnings = allOrders.filter { it.status == "completed" }.sumOf { it.totalAmount * (viewModel.platformFeePercent / 100.0) }
    val pendingServicesCount = allServices.filter { it.status == "pending" }.size
    val pendingSellersCount = allSellerProfiles.filter { !it.isVerified }.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMain)
    ) {
        // Admin Top Bar
        Surface(
            color = BgSurface,
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Settings, "Admin", tint = NeonPink, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "RhmdStore Control Center", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Black)
                        }
                        Text(text = "Administrator: ${user.name}", color = TextSecondary, fontSize = 11.sp)
                    }

                    IconButton(
                        onClick = { viewModel.logout() },
                        modifier = Modifier.background(DangerRed.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(Icons.Default.ExitToApp, "Keluar", tint = DangerRed, modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Scrollable Admin Menu Tab Row
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tabs = listOf(
                        "overview" to "RINGKASAN",
                        "users" to "USER",
                        "sellers" to "VERIFIKASI TOKO",
                        "services" to "MODERASI JASA",
                        "orders" to "SEMUA ORDER",
                        "config" to "PENGATURAN",
                        "logs" to "AUDIT LOG"
                    )
                    items(tabs) { (key, label) ->
                        val isActive = activeTab == key
                        Box(
                            modifier = Modifier
                                .background(if (isActive) NeonPink else BgCard, RoundedCornerShape(20.dp))
                                .border(1.dp, if (isActive) Color.Transparent else BorderColor, RoundedCornerShape(20.dp))
                                .clickable { activeTab = key }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = label,
                                color = if (isActive) BgMain else TextPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Selected View Container
        Box(modifier = Modifier.weight(1f)) {
            when (activeTab) {
                "overview" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        // Stat Cards Grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatCard(
                                title = "TOTAL PENGGUNA",
                                value = allUsers.size.toString(),
                                icon = Icons.Default.Person,
                                accentColor = NeonBlue,
                                modifier = Modifier.weight(1f)
                                    .testTag("admin_stat_users")
                            )
                            StatCard(
                                title = "JASA AKTIF",
                                value = allServices.size.toString(),
                                icon = Icons.Default.Build,
                                accentColor = NeonPurple,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatCard(
                                title = "PENDAPATAN PLATFORM",
                                value = "Rp " + String.format("%,.0f", platformEarnings),
                                icon = Icons.Default.Settings,
                                accentColor = SuccessGreen,
                                modifier = Modifier.weight(1f)
                            )
                            StatCard(
                                title = "MODERASI TERTUNDA",
                                value = (pendingServicesCount + pendingSellersCount).toString(),
                                icon = Icons.Default.Warning,
                                accentColor = WarningYellow,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Custom Neon Data Chart Canvas representing Earnings & Order Trends
                        Card(
                            colors = CardDefaults.cardColors(containerColor = BgCard),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "STATISTIK KEUANGAN & VOLUME ORDER (Canvas-drawn)",
                                    color = TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "Grafik analitik transaksi bulanan platform RhmdStore",
                                    color = TextSecondary,
                                    fontSize = 10.sp
                                )

                                Spacer(modifier = Modifier.height(24.dp))

                                // Draw line chart
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                ) {
                                    val width = size.width
                                    val height = size.height

                                    // Grid Lines
                                    val gridCount = 5
                                    for (i in 0..gridCount) {
                                        val y = (height / gridCount) * i
                                        drawLine(
                                            color = BorderColor.copy(alpha = 0.4f),
                                            start = Offset(0f, y),
                                            end = Offset(width, y),
                                            strokeWidth = 1f
                                        )
                                    }

                                    // Points data values (relative height multipliers)
                                    val pts = listOf(0.2f, 0.4f, 0.35f, 0.7f, 0.6f, 0.9f, 0.85f)
                                    val xSpacing = width / (pts.size - 1)

                                    val path = Path()
                                    pts.forEachIndexed { idx, value ->
                                        val x = xSpacing * idx
                                        val y = height - (height * value * 0.8f) // scale down to fit margins

                                        if (idx == 0) {
                                            path.moveTo(x, y)
                                        } else {
                                            path.lineTo(x, y)
                                        }
                                    }

                                    // Draw glowing curve path
                                    drawPath(
                                        path = path,
                                        brush = Brush.horizontalGradient(listOf(NeonPurple, NeonPink)),
                                        style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                    )

                                    // Draw dots with glowing outline
                                    pts.forEachIndexed { idx, value ->
                                        val x = xSpacing * idx
                                        val y = height - (height * value * 0.8f)

                                        drawCircle(
                                            color = NeonPurple.copy(alpha = 0.3f),
                                            radius = 16f,
                                            center = Offset(x, y)
                                        )
                                        drawCircle(
                                            color = NeonPink,
                                            radius = 8f,
                                            center = Offset(x, y)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    val labels = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul")
                                    labels.forEach { lbl ->
                                        Text(lbl, color = TextSecondary, fontSize = 9.sp)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Platform Fast Actions
                        Card(
                            colors = CardDefaults.cardColors(containerColor = BgCard),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Aksi Pintas Cepat", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(12.dp))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            viewModel.createNewCategory("Jasa Maket 3D", "Palette")
                                            Toast.makeText(context, "Kategori Jasa baru berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = BgSurface),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f).border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                                    ) {
                                        Text("+ Kategori Jasa", color = TextPrimary, fontSize = 10.sp)
                                    }

                                    Button(
                                        onClick = {
                                            viewModel.updateAppSettings(isMaintenance, 20.0, ctaBannerInput)
                                            Toast.makeText(context, "Komisi Platform dinaikkan menjadi 20%!", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = BgSurface),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f).border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                                    ) {
                                        Text("Set Komisi 20%", color = TextPrimary, fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                "users" -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Text("KELOLA PENGGUNA PLATFORM", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Total terdaftar: ${allUsers.size} pengguna.", color = TextSecondary, fontSize = 11.sp, modifier = Modifier.padding(bottom = 12.dp))
                        }

                        items(allUsers) { userItem ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = BgCard),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, BorderColor, RoundedCornerShape(10.dp))
                                    .clickable { selectedUserForDetail = userItem }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(LocalContext.current)
                                            .data(userItem.avatarUrl)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = userItem.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(userItem.name, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text("@${userItem.username} • Role: ${userItem.role.uppercase()}", color = TextSecondary, fontSize = 11.sp)
                                    }

                                    // Status Badge / Actions
                                    if (!userItem.isActive) {
                                        Box(
                                            modifier = Modifier
                                                .background(DangerRed.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text("SUSPENDED", color = DangerRed, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .background(SuccessGreen.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text("AKTIF", color = SuccessGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "sellers" -> {
                    val pendingSellers = allSellerProfiles.filter { !it.isVerified }

                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Text("VERIFIKASI TOKO PENYEDIA JASA", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Menunggu peninjauan: ${pendingSellers.size} seller.", color = TextSecondary, fontSize = 11.sp, modifier = Modifier.padding(bottom = 12.dp))
                        }

                        if (pendingSellers.isEmpty()) {
                            item {
                                EmptyState(
                                    title = "Sellers Bersih",
                                    description = "Tidak ada permohonan verifikasi toko seller baru saat ini.",
                                    icon = Icons.Default.CheckCircle,
                                    modifier = Modifier.fillMaxWidth().height(300.dp)
                                )
                            }
                        } else {
                            items(pendingSellers) { profile ->
                                val sellerUser = allUsers.find { it.id == profile.userId }
                                val sName = sellerUser?.name ?: "Seller"

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = BgCard),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .background(NeonPink.copy(alpha = 0.15f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Default.Home, null, tint = NeonPink, modifier = Modifier.size(18.dp))
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(profile.storeName, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                Text("Pemilik: $sName", color = TextSecondary, fontSize = 11.sp)
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = "Deskripsi Keahlian:\n${profile.shortDescription}",
                                            color = TextPrimary,
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp
                                        )

                                        Spacer(modifier = Modifier.height(16.dp))

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = {
                                                    viewModel.verifySeller(profile.userId)
                                                    Toast.makeText(context, "Toko ${profile.storeName} resmi diverifikasi!", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = NeonBlue),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Verifikasi Toko", color = BgMain, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                            }

                                            Button(
                                                onClick = {
                                                    Toast.makeText(context, "Permohonan verifikasi ditolak.", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = BgSurface),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.weight(1f).border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                                            ) {
                                                Text("Tolak", color = TextSecondary, fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "services" -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Text("MODERASI CATALOG JASA", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Total listing: ${allServices.size} layanan digital.", color = TextSecondary, fontSize = 11.sp, modifier = Modifier.padding(bottom = 12.dp))
                        }

                        items(allServices) { service ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = BgCard),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(LocalContext.current)
                                            .data(service.thumbnailUrl)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = service.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(60.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(service.title, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(service.shortDescription, color = TextSecondary, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Featured Switch
                                            Box(
                                                modifier = Modifier
                                                    .background(if (service.isFeatured) NeonPink else BgSurface, RoundedCornerShape(4.dp))
                                                    .border(1.dp, if (service.isFeatured) Color.Transparent else BorderColor, RoundedCornerShape(4.dp))
                                                    .clickable {
                                                        viewModel.toggleServiceFeatured(service.id)
                                                        Toast.makeText(context, "Status featured jasa diubah!", Toast.LENGTH_SHORT).show()
                                                    }
                                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                                            ) {
                                                Text(
                                                    text = if (service.isFeatured) "FEATURED" else "SET FEATURED",
                                                    color = if (service.isFeatured) BgMain else TextSecondary,
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            // Status Badge
                                            Box(
                                                modifier = Modifier
                                                    .background(SuccessGreen.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                                            ) {
                                                Text(service.status.uppercase(), color = SuccessGreen, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "orders" -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Text("DATABASE SEMUA TRANSAKSI", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Volume total: ${allOrders.size} pesanan.", color = TextSecondary, fontSize = 11.sp, modifier = Modifier.padding(bottom = 12.dp))
                        }

                        items(allOrders) { order ->
                            val customerUser = allUsers.find { it.id == order.customerId }
                            val cName = customerUser?.name ?: "Customer"

                            Card(
                                colors = CardDefaults.cardColors(containerColor = BgCard),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, BorderColor, RoundedCornerShape(10.dp))
                                    .clickable { selectedOrderForDetail = order }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(order.orderNumber, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text("Pembeli: $cName", color = TextSecondary, fontSize = 11.sp)
                                        Text("Jumlah: Rp ${String.format("%,.0f", order.totalAmount)}", color = NeonPink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    }

                                    Box(
                                        modifier = Modifier
                                            .background(
                                                color = when (order.status) {
                                                    "completed" -> SuccessGreen.copy(alpha = 0.15f)
                                                    "in_progress" -> NeonPurple.copy(alpha = 0.15f)
                                                    "delivered" -> NeonBlue.copy(alpha = 0.15f)
                                                    "pending" -> Color.Gray.copy(alpha = 0.15f)
                                                    else -> DangerRed.copy(alpha = 0.15f)
                                                },
                                                shape = RoundedCornerShape(4.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = order.status.uppercase(),
                                            color = when (order.status) {
                                                "completed" -> SuccessGreen
                                                "in_progress" -> NeonPurple
                                                "delivered" -> NeonBlue
                                                "pending" -> TextSecondary
                                                else -> DangerRed
                                            },
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                "config" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text("KONFIGURASI PLATFORM SAAS", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("Atur parameter inti marketplace RhmdStore secara real-time.", color = TextSecondary, fontSize = 10.sp)

                        Spacer(modifier = Modifier.height(20.dp))

                        // Maintenance Mode Toggle
                        Card(
                            colors = CardDefaults.cardColors(containerColor = BgCard),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Mode Perawatan (Maintenance)", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("Mengunci akses website untuk pengguna umum sementara waktu.", color = TextSecondary, fontSize = 10.sp)
                                }
                                Switch(
                                    checked = isMaintenance,
                                    onCheckedChange = { isMaintenance = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = NeonPink, checkedTrackColor = NeonPink.copy(alpha = 0.5f))
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Admin Commission Input
                        OutlinedTextField(
                            value = feeInput,
                            onValueChange = { feeInput = it },
                            label = { Text("Biaya Layanan Platform / Komisi (%)", color = TextSecondary) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = NeonPink, unfocusedBorderColor = BorderColor),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Headline Promotion CMS Banner
                        OutlinedTextField(
                            value = ctaBannerInput,
                            onValueChange = { ctaBannerInput = it },
                            label = { Text("CMS Berita Banner Beranda", color = TextSecondary) },
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = NeonPink, unfocusedBorderColor = BorderColor),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                val dFee = feeInput.toDoubleOrNull() ?: 10.0
                                viewModel.updateAppSettings(isMaintenance, dFee, ctaBannerInput)
                                Toast.makeText(context, "Sistem konfigurasi berhasil disimpan ke Database!", Toast.LENGTH_LONG).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonPink),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Text("SIMPAN KONFIGURASI SISTEM", color = BgMain, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                "logs" -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            Text("AUDIT LOG AKTIVITAS PLATFORM", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Log keamanan latar belakang sistem real-time.", color = TextSecondary, fontSize = 11.sp, modifier = Modifier.padding(bottom = 12.dp))
                        }

                        items(activityLogs) { log ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = BgCard),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .background(NeonBlue.copy(alpha = 0.1f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Info, null, tint = NeonBlue, modifier = Modifier.size(14.dp))
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text("${log.actorName} - ${log.action} pada ${log.entityType} (ID: ${log.entityId})", color = TextPrimary, fontSize = 11.sp)
                                        val timeStr = SimpleDateFormat("HH:mm:ss • dd/MM", Locale.getDefault()).format(Date(log.createdAt))
                                        Text(timeStr, color = TextSecondary, fontSize = 9.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // USER DETAIL ACTIONS DIALOG MODAL
    if (selectedUserForDetail != null) {
        val u = selectedUserForDetail!!
        AlertDialog(
            onDismissRequest = { selectedUserForDetail = null },
            containerColor = BgSurface,
            modifier = Modifier.border(1.dp, BorderColor, RoundedCornerShape(16.dp)),
            title = { Text("Kelola Pengguna", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(u.avatarUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = u.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(u.name, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("@${u.username}", color = TextSecondary, fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Role: ${u.role.uppercase()}", color = NeonBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Email: ${u.email}", color = TextSecondary, fontSize = 11.sp)
                    Text("WhatsApp: ${u.phone}", color = TextSecondary, fontSize = 11.sp)

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Pemberian sanksi suspend membatalkan seluruh hak login pengguna sementara.", color = TextSecondary, fontSize = 10.sp)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (u.id == user.id) {
                            Toast.makeText(context, "Anda tidak bisa suspend diri sendiri!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        viewModel.toggleUserSuspension(u.id)
                        Toast.makeText(context, "Status suspend ${u.name} berhasil diubah!", Toast.LENGTH_SHORT).show()
                        selectedUserForDetail = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = if (!u.isActive) SuccessGreen else DangerRed)
                ) {
                    Text(if (!u.isActive) "Reaktifkan Akun" else "Sanksi Suspend", color = TextPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedUserForDetail = null }) {
                    Text("Tutup", color = TextSecondary)
                }
            }
        )
    }

    // ORDER DETAIL SYSTEM ACTIONS OVERRIDE DIALOG MODAL
    if (selectedOrderForDetail != null) {
        val o = selectedOrderForDetail!!
        AlertDialog(
            onDismissRequest = { selectedOrderForDetail = null },
            containerColor = BgSurface,
            modifier = Modifier.border(1.dp, BorderColor, RoundedCornerShape(16.dp)),
            title = { Text("Audit Detail Transaksi", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Nomor Transaksi: ${o.orderNumber}", color = NeonPink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Penyelesaian Paket: ${o.packageType.uppercase()}", color = TextPrimary, fontSize = 11.sp)
                    Text("Total Biaya: Rp ${String.format("%,.0f", o.totalAmount)}", color = TextPrimary, fontSize = 11.sp)
                    Text("Status Saat Ini: ${o.status.uppercase()}", color = NeonBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Sebagai Super Admin, Anda dapat membatalkan paksa transaksi jika terdeteksi penyalahgunaan.", color = TextSecondary, fontSize = 10.sp)
                }
            },
            confirmButton = {
                if (o.status != "completed" && o.status != "canceled") {
                    Button(
                        onClick = {
                            viewModel.updateOrderStatus(o.id, "canceled")
                            Toast.makeText(context, "Order ${o.orderNumber} dibatalkan paksa oleh Admin!", Toast.LENGTH_SHORT).show()
                            selectedOrderForDetail = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                    ) {
                        Text("Batalkan Paksa Transaksi", color = TextPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedOrderForDetail = null }) {
                    Text("Tutup", color = TextSecondary)
                }
            }
        )
    }
}
