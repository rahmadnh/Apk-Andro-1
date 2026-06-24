package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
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
import com.example.data.model.Category
import com.example.data.model.Order
import com.example.data.model.Service
import com.example.data.model.User
import com.example.ui.components.*
import com.example.ui.viewmodel.Screen
import com.example.ui.theme.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDashboardScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val user = viewModel.currentUser ?: return
    val orders by viewModel.customerOrders.collectAsState()
    val wishlistSet by viewModel.userWishlist.collectAsState()
    val approvedServices by viewModel.approvedServices.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val allUsers by viewModel.allUsersAdmin.collectAsState()

    var activeTab by remember { mutableStateOf("orders") } // orders, wishlist, profile, notifications

    // Review modal state
    var showReviewDialog by remember { mutableStateOf(false) }
    var reviewOrderId by remember { mutableStateOf(0) }
    var reviewServiceId by remember { mutableStateOf(0) }
    var reviewSellerId by remember { mutableStateOf(0) }
    var reviewRating by remember { mutableStateOf(5) }
    var reviewComment by remember { mutableStateOf("") }

    // Revision modal state
    var showRevisionDialog by remember { mutableStateOf(false) }
    var revisionOrderId by remember { mutableStateOf(0) }
    var revisionInstructions by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMain)
    ) {
        // Dashboard Header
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(user.avatarUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = user.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .border(1.dp, NeonPurple, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = "Dashboard Pembeli", color = TextSecondary, fontSize = 11.sp)
                            Text(text = user.name, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    IconButton(
                        onClick = { viewModel.logout() },
                        modifier = Modifier.background(DangerRed.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(Icons.Default.ExitToApp, "Keluar", tint = DangerRed, modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Navigation Tabs Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BgCard, RoundedCornerShape(10.dp))
                        .padding(4.dp)
                ) {
                    val tabs = listOf("orders" to "PESANAN", "wishlist" to "WISHLIST", "notifications" to "NOTIF", "profile" to "PROFIL")
                    tabs.forEach { (key, label) ->
                        val isActive = activeTab == key
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (isActive) NeonPurple else Color.Transparent, RoundedCornerShape(8.dp))
                                .clickable { activeTab = key }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = label, color = TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Dashboard Content
        Box(modifier = Modifier.weight(1f)) {
            when (activeTab) {
                "orders" -> {
                    if (orders.isEmpty()) {
                        EmptyState(
                            title = "Belum Ada Pesanan",
                            description = "Anda belum memesan jasa apa pun. Silakan cari jasa digital terbaik Anda di marketplace kami.",
                            icon = Icons.Default.List,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(orders) { order ->
                                val service = approvedServices.find { it.id == order.serviceId }
                                val seller = allUsers.find { it.id == order.sellerId }
                                val serviceTitle = service?.title ?: "Jasa Digital"
                                val sellerName = seller?.name ?: "Penyedia Jasa"

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = BgCard),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text(order.orderNumber, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                Text("Seller: $sellerName", color = NeonBlue, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .background(
                                                        color = when (order.status) {
                                                            "completed" -> SuccessGreen.copy(alpha = 0.15f)
                                                            "in_progress" -> NeonPurple.copy(alpha = 0.15f)
                                                            "delivered" -> NeonBlue.copy(alpha = 0.15f)
                                                            "revision_requested" -> WarningYellow.copy(alpha = 0.15f)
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
                                                        "revision_requested" -> WarningYellow
                                                        "pending" -> TextSecondary
                                                        else -> DangerRed
                                                    },
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(text = serviceTitle, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(text = "Total Pembayaran: Rp ${String.format("%,.0f", order.totalAmount)}", color = NeonPink, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                                        Spacer(modifier = Modifier.height(12.dp))

                                        // Timeline component for detailed tracking
                                        OrderTimeline(currentStatus = order.status)

                                        // Deliverable review panel
                                        if (order.status == "delivered") {
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(BgSurface, RoundedCornerShape(8.dp))
                                                    .border(1.dp, NeonBlue.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                                    .padding(12.dp)
                                            ) {
                                                Column {
                                                    Text("Hasil Pengerjaan Seller:", color = NeonBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    Text(order.deliverableText, color = TextPrimary, fontSize = 11.sp, modifier = Modifier.padding(vertical = 4.dp))
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        Button(
                                                            onClick = {
                                                                viewModel.updateOrderStatus(order.id, "completed")
                                                                Toast.makeText(context, "Terima kasih, order telah disetujui!", Toast.LENGTH_SHORT).show()
                                                            },
                                                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                                            shape = RoundedCornerShape(8.dp),
                                                            modifier = Modifier.weight(1f)
                                                        ) {
                                                            Text("Setujui & Selesai", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                        }
                                                        Button(
                                                            onClick = {
                                                                revisionOrderId = order.id
                                                                showRevisionDialog = true
                                                            },
                                                            colors = ButtonDefaults.buttonColors(containerColor = WarningYellow),
                                                            shape = RoundedCornerShape(8.dp),
                                                            modifier = Modifier.weight(1f)
                                                        ) {
                                                            Text("Ajukan Revisi", color = BgMain, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        // Write Review Button
                                        if (order.status == "completed") {
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Button(
                                                onClick = {
                                                    reviewOrderId = order.id
                                                    reviewServiceId = order.serviceId
                                                    reviewSellerId = order.sellerId
                                                    reviewRating = 5
                                                    reviewComment = ""
                                                    showReviewDialog = true
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = BgSurface),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .border(1.dp, NeonPurple, RoundedCornerShape(8.dp))
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(Icons.Default.Edit, null, tint = NeonPurple, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text("Beri Ulasan / Rating Jasa", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Pengerjaan selesai dalam ${order.packageType.uppercase()}",
                                                color = TextSecondary,
                                                fontSize = 10.sp
                                            )
                                            IconButton(
                                                onClick = { viewModel.navigateTo(Screen.Chat(order.sellerId)) },
                                                modifier = Modifier
                                                    .background(NeonBlue.copy(alpha = 0.1f), CircleShape)
                                                    .size(32.dp)
                                            ) {
                                                Icon(Icons.Default.Email, "Chat", tint = NeonBlue, modifier = Modifier.size(14.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "wishlist" -> {
                    val wishlistServices = approvedServices.filter { wishlistSet.contains(it.id) }
                    if (wishlistServices.isEmpty()) {
                        EmptyState(
                            title = "Wishlist Kosong",
                            description = "Belum ada jasa digital favorit Anda di sini. Klik ikon hati pada card jasa untuk menyimpan.",
                            icon = Icons.Default.FavoriteBorder,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(wishlistServices) { service ->
                                val seller = allUsers.find { it.id == service.sellerId }
                                val sellerName = seller?.name ?: "Penyedia Jasa"

                                ServiceCard(
                                    service = service,
                                    sellerName = sellerName,
                                    isWishlisted = true,
                                    onCardClick = { viewModel.navigateTo(Screen.ServiceDetail(service.id)) },
                                    onWishlistClick = { viewModel.toggleWishlist(service.id) }
                                )
                            }
                        }
                    }
                }

                "notifications" -> {
                    if (notifications.isEmpty()) {
                        EmptyState(
                            title = "Tidak Ada Notifikasi",
                            description = "Anda belum menerima kabar terbaru saat ini.",
                            icon = Icons.Default.Notifications,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            items(notifications) { notif ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = BgCard),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp)
                                        .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .background(NeonPurple.copy(alpha = 0.15f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Notifications, null, tint = NeonPurple, modifier = Modifier.size(16.dp))
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(notif.title, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Text(notif.message, color = TextSecondary, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "profile" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(user.avatarUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = user.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .border(2.dp, NeonPurple, CircleShape)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(user.name, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("@${user.username} • ${user.email}", color = TextSecondary, fontSize = 12.sp)

                        Spacer(modifier = Modifier.height(24.dp))

                        Card(
                            colors = CardDefaults.cardColors(containerColor = BgCard),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Informasi Akun", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(12.dp))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("WhatsApp / No. HP", color = TextSecondary, fontSize = 11.sp)
                                    Text(user.phone, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Peran Keanggotaan", color = TextSecondary, fontSize = 11.sp)
                                    Text("Customer / Pembeli", color = NeonPurple, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Status Akun", color = TextSecondary, fontSize = 11.sp)
                                    Text("Aktif", color = SuccessGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // REVIEW MODAL DIALOG
    if (showReviewDialog) {
        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            containerColor = BgSurface,
            modifier = Modifier.border(1.dp, BorderColor, RoundedCornerShape(16.dp)),
            title = { Text("Beri Ulasan Jasa", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Berapa bintang yang ingin Anda berikan?", color = TextSecondary, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    // 5-Star Selection Icons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        (1..5).forEach { star ->
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = if (star <= reviewRating) WarningYellow else BorderColor.copy(alpha = 0.3f),
                                modifier = Modifier
                                    .size(36.dp)
                                    .clickable { reviewRating = star }
                                    .padding(4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = reviewComment,
                        onValueChange = { reviewComment = it },
                        placeholder = { Text("Tuliskan ulasan Anda mengenai pengerjaan jasa digital ini...", color = TextSecondary, fontSize = 11.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = NeonPurple,
                            unfocusedBorderColor = BorderColor
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (reviewComment.isEmpty()) {
                            Toast.makeText(context, "Harap masukkan ulasan tertulis.", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        viewModel.submitReview(reviewOrderId, reviewServiceId, reviewSellerId, reviewRating, reviewComment)
                        viewModel.updateOrderStatus(reviewOrderId, "completed") // keeps state completed
                        showReviewDialog = false
                        Toast.makeText(context, "Ulasan Anda berhasil dikirim!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
                ) {
                    Text("Kirim Ulasan", color = TextPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReviewDialog = false }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }

    // REVISION MODAL DIALOG
    if (showRevisionDialog) {
        AlertDialog(
            onDismissRequest = { showRevisionDialog = false },
            containerColor = BgSurface,
            modifier = Modifier.border(1.dp, BorderColor, RoundedCornerShape(16.dp)),
            title = { Text("Ajukan Revisi Pekerjaan", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Berikan instruksi revisi yang jelas untuk penyedia jasa agar bisa dikoreksi.", color = TextSecondary, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = revisionInstructions,
                        onValueChange = { revisionInstructions = it },
                        placeholder = { Text("Contoh: Bagian bab 3 mohon ditambahkan referensi dari jurnal yang diupload, serta formatting diganti TNR size 12...", color = TextSecondary, fontSize = 11.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = NeonPurple,
                            unfocusedBorderColor = BorderColor
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 4
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (revisionInstructions.isEmpty()) {
                            Toast.makeText(context, "Harap isi instruksi revisi.", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        viewModel.updateOrderStatus(revisionOrderId, "revision_requested", revisionInstructions)
                        showRevisionDialog = false
                        Toast.makeText(context, "Permohonan revisi berhasil dikirim ke Seller!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WarningYellow)
                ) {
                    Text("Kirim Instruksi Revisi", color = BgMain, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRevisionDialog = false }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
fun SellerDashboardScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val user = viewModel.currentUser ?: return
    val categories by viewModel.activeCategories.collectAsState()
    val orders by viewModel.sellerOrders.collectAsState()
    val services by viewModel.approvedServices.collectAsState() // or load seller's own
    val sellerServices = services.filter { it.sellerId == user.id }
    val allUsers by viewModel.allUsersAdmin.collectAsState()

    var activeTab by remember { mutableStateOf("orders") } // orders, services, create_service, profile

    // Order action payloads
    var showDeliverDialog by remember { mutableStateOf(false) }
    var deliverOrderId by remember { mutableStateOf(0) }
    var deliverText by remember { mutableStateOf("") }

    // Create Service Form state
    var svcTitle by remember { mutableStateOf("") }
    var svcCategoryId by remember { mutableStateOf<Int?>(null) }
    var svcShortDesc by remember { mutableStateOf("") }
    var svcDesc by remember { mutableStateOf("") }
    var svcThumbnail by remember { mutableStateOf("") }
    var svcPriceBasic by remember { mutableStateOf("") }
    var svcPriceStandard by remember { mutableStateOf("") }
    var svcPricePremium by remember { mutableStateOf("") }

    // Summary calculations
    val totalRevenue = orders.filter { it.status == "completed" }.sumOf { it.totalAmount }
    val activeOrders = orders.filter { it.status == "in_progress" || it.status == "revision_requested" || it.status == "pending" }.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMain)
    ) {
        // Seller Header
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(user.avatarUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = user.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .border(1.dp, NeonPurple, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = user.name, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Default.CheckCircle, "Verified", tint = NeonBlue, modifier = Modifier.size(14.dp))
                            }
                            Text(text = "Dashboard Seller • ${viewModel.activeSellerProfile?.storeName ?: "Mitra Jasa"}", color = TextSecondary, fontSize = 11.sp)
                        }
                    }
                    IconButton(
                        onClick = { viewModel.logout() },
                        modifier = Modifier.background(DangerRed.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(Icons.Default.ExitToApp, "Keluar", tint = DangerRed, modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Stats Summary Cards inside Header for quick glancing
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatCard(
                        title = "TOTAL PENDAPATAN",
                        value = "Rp " + String.format("%,.0f", totalRevenue),
                        icon = Icons.Default.Settings,
                        accentColor = SuccessGreen,
                        modifier = Modifier.weight(1.2f)
                    )
                    StatCard(
                        title = "ORDER AKTIF",
                        value = activeOrders.toString(),
                        icon = Icons.Default.Warning,
                        accentColor = WarningYellow,
                        modifier = Modifier.weight(0.8f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Navigation Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BgCard, RoundedCornerShape(10.dp))
                        .padding(4.dp)
                ) {
                    val tabs = listOf("orders" to "PESANAN", "services" to "KELOLA JASA", "create_service" to "+ JASA BARU", "profile" to "PROFIL TOKO")
                    tabs.forEach { (key, label) ->
                        val isActive = activeTab == key
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (isActive) NeonPurple else Color.Transparent, RoundedCornerShape(8.dp))
                                .clickable { activeTab = key }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = label, color = TextPrimary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Content switching
        Box(modifier = Modifier.weight(1f)) {
            when (activeTab) {
                "orders" -> {
                    if (orders.isEmpty()) {
                        EmptyState(
                            title = "Belum Ada Order Masuk",
                            description = "Jasa Anda belum dipesan oleh customer. Pastikan detail deskripsi jasa Anda menarik dan profesional!",
                            icon = Icons.Default.Refresh,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(orders) { order ->
                                val service = services.find { it.id == order.serviceId }
                                val customer = allUsers.find { it.id == order.customerId }
                                val serviceTitle = service?.title ?: "Jasa Layanan"
                                val customerName = customer?.name ?: "Customer"

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = BgCard),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text(order.orderNumber, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                Text("Customer: $customerName", color = NeonBlue, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .background(
                                                        color = when (order.status) {
                                                            "completed" -> SuccessGreen.copy(alpha = 0.15f)
                                                            "in_progress" -> NeonPurple.copy(alpha = 0.15f)
                                                            "delivered" -> NeonBlue.copy(alpha = 0.15f)
                                                            "revision_requested" -> WarningYellow.copy(alpha = 0.15f)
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
                                                        "revision_requested" -> WarningYellow
                                                        "pending" -> TextSecondary
                                                        else -> DangerRed
                                                    },
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(text = serviceTitle, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(text = "Pendapatan Bersih: Rp ${String.format("%,.0f", order.totalAmount * 0.9)}", color = NeonPink, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                                        Spacer(modifier = Modifier.height(12.dp))

                                        // Brief Info panel
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(BgSurface, RoundedCornerShape(8.dp))
                                                .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                                                .padding(10.dp)
                                        ) {
                                            Column {
                                                Text("Brief Kebutuhan Customer:", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                Text(order.briefText, color = TextPrimary, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                                            }
                                        }

                                        // Conditional seller Action buttons
                                        if (order.status == "pending") {
                                            Spacer(modifier = Modifier.height(16.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(
                                                    onClick = {
                                                        viewModel.updateOrderStatus(order.id, "in_progress")
                                                        Toast.makeText(context, "Order diterima! Silakan dikerjakan.", Toast.LENGTH_SHORT).show()
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text("Terima Pekerjaan", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                                Button(
                                                    onClick = {
                                                        viewModel.updateOrderStatus(order.id, "canceled")
                                                        Toast.makeText(context, "Order ditolak.", Toast.LENGTH_SHORT).show()
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text("Tolak Order", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        } else if (order.status == "in_progress" || order.status == "revision_requested") {
                                            Spacer(modifier = Modifier.height(16.dp))
                                            Button(
                                                onClick = {
                                                    deliverOrderId = order.id
                                                    deliverText = ""
                                                    showDeliverDialog = true
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = NeonBlue),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(Icons.Default.Share, null, tint = TextPrimary)
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text("Kirim / Upload Hasil Pekerjaan", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val deadlineStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(order.deadline))
                                            Text(
                                                text = "Deadline: $deadlineStr",
                                                color = TextSecondary,
                                                fontSize = 10.sp
                                            )
                                            IconButton(
                                                onClick = { viewModel.navigateTo(Screen.Chat(order.customerId)) },
                                                modifier = Modifier
                                                    .background(NeonPurple.copy(alpha = 0.1f), CircleShape)
                                                    .size(32.dp)
                                            ) {
                                                Icon(Icons.Default.Email, "Chat", tint = NeonPurple, modifier = Modifier.size(14.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "services" -> {
                    if (sellerServices.isEmpty()) {
                        EmptyState(
                            title = "Anda Belum Membuat Jasa",
                            description = "Segera buat listing layanan jasa digital Anda pada tab 'JASA BARU' untuk mulai menghasilkan uang.",
                            icon = Icons.Default.Add,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(sellerServices) { service ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = BgCard),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                                ) {
                                    Row(modifier = Modifier.padding(12.dp)) {
                                        AsyncImage(
                                            model = ImageRequest.Builder(LocalContext.current)
                                                .data(service.thumbnailUrl)
                                                .crossfade(true)
                                                .build(),
                                            contentDescription = service.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(70.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(service.title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(service.shortDescription, color = TextSecondary, fontSize = 10.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Star, null, tint = WarningYellow, modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(2.dp))
                                                Text(String.format("%.1f", service.averageRating), color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                Spacer(modifier = Modifier.width(16.dp))
                                                Text("Order Selesai: ${service.totalOrders}", color = NeonBlue, fontSize = 10.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "create_service" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text("BUAT LAYANAN JASA BARU", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("Tawarkan keahlian digital Anda di RhmdStore.", color = TextSecondary, fontSize = 10.sp)

                        Spacer(modifier = Modifier.height(16.dp))

                        // Title
                        OutlinedTextField(
                            value = svcTitle,
                            onValueChange = { svcTitle = it },
                            label = { Text("Judul Layanan", color = TextSecondary) },
                            placeholder = { Text("Contoh: Jasa Pembuatan PPT Pitch Deck Bisnis Kilat", color = TextSecondary, fontSize = 11.sp) },
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = NeonPurple, unfocusedBorderColor = BorderColor),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Category Dropdown simulated using buttons
                        Text("Pilih Kategori Jasa:", color = TextSecondary, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            categories.take(3).forEach { cat ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(if (svcCategoryId == cat.id) NeonPurple else BgCard, RoundedCornerShape(8.dp))
                                        .border(1.dp, if (svcCategoryId == cat.id) Color.Transparent else BorderColor, RoundedCornerShape(8.dp))
                                        .clickable { svcCategoryId = cat.id }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(cat.name.replace("Pembuatan ", ""), color = TextPrimary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Short desc
                        OutlinedTextField(
                            value = svcShortDesc,
                            onValueChange = { svcShortDesc = it },
                            label = { Text("Deskripsi Singkat", color = TextSecondary) },
                            placeholder = { Text("Jelaskan ringkasan 1 kalimat mengenai jasa Anda...", color = TextSecondary, fontSize = 11.sp) },
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = NeonPurple, unfocusedBorderColor = BorderColor),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Long desc
                        OutlinedTextField(
                            value = svcDesc,
                            onValueChange = { svcDesc = it },
                            label = { Text("Deskripsi Lengkap Jasa", color = TextSecondary) },
                            placeholder = { Text("Berikan detail lengkap mengenai keahlian Anda, kenapa harus memesan jasa Anda, dan apa saja yang didapat oleh customer...", color = TextSecondary, fontSize = 11.sp) },
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = NeonPurple, unfocusedBorderColor = BorderColor),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 5
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Thumbnail
                        OutlinedTextField(
                            value = svcThumbnail,
                            onValueChange = { svcThumbnail = it },
                            label = { Text("URL Gambar Thumbnail (Opsional)", color = TextSecondary) },
                            placeholder = { Text("Isi dengan link Unsplash gratis, atau biarkan kosong untuk default", color = TextSecondary, fontSize = 11.sp) },
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = NeonPurple, unfocusedBorderColor = BorderColor),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        Text("TETAPKAN HARGA PAKET", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = svcPriceBasic,
                                onValueChange = { svcPriceBasic = it },
                                label = { Text("Basic (Rp)", color = TextSecondary, fontSize = 10.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = NeonPurple, unfocusedBorderColor = BorderColor),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = svcPriceStandard,
                                onValueChange = { svcPriceStandard = it },
                                label = { Text("Standard (Rp)", color = TextSecondary, fontSize = 10.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = NeonPurple, unfocusedBorderColor = BorderColor),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = svcPricePremium,
                                onValueChange = { svcPricePremium = it },
                                label = { Text("Premium (Rp)", color = TextSecondary, fontSize = 10.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = NeonPurple, unfocusedBorderColor = BorderColor),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                if (svcTitle.isEmpty() || svcCategoryId == null || svcPriceBasic.isEmpty() || svcPriceStandard.isEmpty() || svcPricePremium.isEmpty()) {
                                    Toast.makeText(context, "Harap lengkapi semua bidang form.", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                val pBasic = svcPriceBasic.toDoubleOrNull() ?: 0.0
                                val pStd = svcPriceStandard.toDoubleOrNull() ?: 0.0
                                val pPrem = svcPricePremium.toDoubleOrNull() ?: 0.0

                                viewModel.createService(
                                    title = svcTitle.trim(),
                                    categoryId = svcCategoryId!!,
                                    shortDesc = svcShortDesc.trim(),
                                    desc = svcDesc.trim(),
                                    thumbnail = svcThumbnail.trim(),
                                    basicPrice = pBasic,
                                    stdPrice = pStd,
                                    premPrice = pPrem
                                )

                                Toast.makeText(context, "Jasa Anda berhasil dibuat dan diterbitkan!", Toast.LENGTH_LONG).show()

                                // reset fields and redirect
                                svcTitle = ""
                                svcShortDesc = ""
                                svcDesc = ""
                                svcThumbnail = ""
                                svcPriceBasic = ""
                                svcPriceStandard = ""
                                svcPricePremium = ""
                                activeTab = "services"
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Text("TERBITKAN JASA SEKARANG", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                "profile" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(user.avatarUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = user.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .border(2.dp, NeonPurple, CircleShape)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(user.name, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("@${user.username} • ${user.email}", color = TextSecondary, fontSize = 12.sp)

                        Spacer(modifier = Modifier.height(24.dp))

                        Card(
                            colors = CardDefaults.cardColors(containerColor = BgCard),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Profil Toko Seller", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(12.dp))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Nama Toko", color = TextSecondary, fontSize = 11.sp)
                                    Text(viewModel.activeSellerProfile?.storeName ?: "Mitra Jasa", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Rata-rata Respon", color = TextSecondary, fontSize = 11.sp)
                                    Text(viewModel.activeSellerProfile?.responseTimeText ?: "1 Jam", color = TextPrimary, fontSize = 11.sp)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Verifikasi Admin", color = TextSecondary, fontSize = 11.sp)
                                    Text(if (viewModel.activeSellerProfile?.isVerified == true) "Terverifikasi" else "Belum Verifikasi", color = if (viewModel.activeSellerProfile?.isVerified == true) NeonBlue else WarningYellow, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Rating Pelanggan", color = TextSecondary, fontSize = 11.sp)
                                    Text("⭐ " + String.format("%.1f", viewModel.activeSellerProfile?.ratingAvg ?: 0.0f), color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // DELIVER ORDER DIALOG
    if (showDeliverDialog) {
        AlertDialog(
            onDismissRequest = { showDeliverDialog = false },
            containerColor = BgSurface,
            modifier = Modifier.border(1.dp, BorderColor, RoundedCornerShape(16.dp)),
            title = { Text("Kirim Hasil Pekerjaan Digital", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Tuliskan deskripsi ringkasan, instruksi pengambilan file, atau link download (Google Drive/Dropbox) hasil pekerjaan Anda.", color = TextSecondary, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = deliverText,
                        onValueChange = { deliverText = it },
                        placeholder = { Text("Contoh: Berikut file makalah bab 1-bab 4 yang sudah selesai Kak, silakan didownload lewat link gdrive berikut: drive.google.com/your-file...", color = TextSecondary, fontSize = 11.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = NeonPurple,
                            unfocusedBorderColor = BorderColor
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 5
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (deliverText.isEmpty()) {
                            Toast.makeText(context, "Harap isi deskripsi hasil pengerjaan.", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        viewModel.updateOrderStatus(deliverOrderId, "delivered", deliverText)
                        showDeliverDialog = false
                        Toast.makeText(context, "Hasil pekerjaan berhasil dikirim ke Customer!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonBlue)
                ) {
                    Text("Kirim Sekarang", color = TextPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeliverDialog = false }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
fun ChatScreen(partnerId: Int, viewModel: MainViewModel) {
    val context = LocalContext.current
    val user = viewModel.currentUser ?: return
    val messages by viewModel.getChatMessages(partnerId).collectAsState(initial = emptyList())
    val allUsers by viewModel.allUsersAdmin.collectAsState()

    val partnerUser = allUsers.find { it.id == partnerId }
    val partnerName = partnerUser?.name ?: "Chat Partner"
    val partnerAvatar = partnerUser?.avatarUrl ?: "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=200&q=80"

    var typedText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMain)
    ) {
        // Chat Header Top Bar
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
                IconButton(onClick = { viewModel.navigateBack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = TextPrimary)
                }
                Spacer(modifier = Modifier.width(4.dp))
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(partnerAvatar)
                        .crossfade(true)
                        .build(),
                    contentDescription = partnerName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(partnerName, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("Aktif • Konsultasi Jasa", color = TextSecondary, fontSize = 10.sp)
                }
            }
        }

        // Message bubbles list
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            reverseLayout = false
        ) {
            items(messages) { msg ->
                val isSelf = msg.senderId == user.id

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isSelf) Arrangement.End else Arrangement.Start
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 260.dp)
                            .background(
                                color = if (isSelf) NeonPurple else BgCard,
                                shape = RoundedCornerShape(
                                    topStart = 12.dp,
                                    topEnd = 12.dp,
                                    bottomStart = if (isSelf) 12.dp else 0.dp,
                                    bottomEnd = if (isSelf) 0.dp else 12.dp
                                )
                            )
                            .border(
                                1.dp,
                                if (isSelf) Color.Transparent else BorderColor,
                                RoundedCornerShape(
                                    topStart = 12.dp,
                                    topEnd = 12.dp,
                                    bottomStart = if (isSelf) 12.dp else 0.dp,
                                    bottomEnd = if (isSelf) 0.dp else 12.dp
                                )
                            )
                            .padding(10.dp)
                    ) {
                        Column {
                            Text(text = msg.messageText, color = TextPrimary, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Text input Typing Bar
        Surface(
            color = BgSurface,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = typedText,
                    onValueChange = { typedText = it },
                    placeholder = { Text("Ketik pesan Anda ke seller/buyer...", color = TextSecondary, fontSize = 12.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = NeonPurple,
                        unfocusedBorderColor = BorderColor
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_field"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = {
                        if (typedText.trim().isEmpty()) return@IconButton
                        viewModel.sendMessage(partnerId, typedText.trim())
                        typedText = ""
                    },
                    modifier = Modifier
                        .background(NeonPurple, CircleShape)
                        .size(40.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, "Send", tint = TextPrimary, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
