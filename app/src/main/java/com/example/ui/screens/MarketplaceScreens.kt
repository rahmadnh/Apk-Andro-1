package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
import com.example.data.model.Service
import com.example.ui.components.*
import com.example.ui.viewmodel.Screen
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@Composable
fun LandingScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val featured by viewModel.featuredServices.collectAsState()
    val categories by viewModel.activeCategories.collectAsState()
    val allUsers by viewModel.allUsersAdmin.collectAsState()

    var showPwaBanner by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMain)
            .verticalScroll(rememberScrollState())
    ) {
        // Hero Section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(BgSurface, BgMain)
                    )
                )
                .statusBarsPadding()
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Glow Dot Accent
                Box(
                    modifier = Modifier
                        .size(120.dp, 12.dp)
                        .background(
                            Brush.radialGradient(listOf(NeonPurple, Color.Transparent)),
                            CircleShape
                        )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = NeonBlue,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Rhmd",
                        color = TextPrimary,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Store",
                        color = NeonPurple,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Solusi Jasa Digital & Layanan Kreatif Terpercaya",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Dapatkan pengerjaan tugas makalah, laporan, desain slide presentasi PPT, edit video, poster, hingga pembuatan website kilat oleh expert pilihan.",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // CTA Button
                Button(
                    onClick = { viewModel.navigateTo(Screen.Marketplace) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .width(220.dp)
                        .height(48.dp)
                        .border(
                            1.dp,
                            Brush.linearGradient(listOf(NeonPurple, NeonBlue)),
                            RoundedCornerShape(12.dp)
                        )
                        .shadow(8.dp, RoundedCornerShape(12.dp))
                        .testTag("explore_cta_button")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(listOf(NeonPurple, NeonBlue))),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                "MULAI CARI JASA",
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = TextPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Floating PWA Install Prompt Banner
        AnimatedVisibility(visible = showPwaBanner) {
            Card(
                colors = CardDefaults.cardColors(containerColor = BgCard),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .border(
                        1.dp,
                        Brush.linearGradient(listOf(NeonBlue.copy(alpha = 0.5f), Color.Transparent)),
                        RoundedCornerShape(12.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(NeonBlue.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                tint = NeonBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Instal RhmdStore PWA",
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Akses cepat & hemat kuota di home screen",
                                color = TextSecondary,
                                fontSize = 10.sp
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Instal",
                            color = NeonPurple,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable {
                                    Toast.makeText(context, "Berhasil diinstal ke Home Screen!", Toast.LENGTH_LONG).show()
                                    showPwaBanner = false
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                        IconButton(onClick = { showPwaBanner = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Categories Grid
        Column(modifier = Modifier.padding(vertical = 16.dp)) {
            Text(
                text = "KATEGORI PILIHAN",
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 12.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(categories) { category ->
                    Row(
                        modifier = Modifier
                            .background(BgSurface, RoundedCornerShape(24.dp))
                            .border(1.dp, BorderColor, RoundedCornerShape(24.dp))
                            .clickable {
                                viewModel.navigateTo(Screen.Marketplace)
                            }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = getIconForCategory(category.iconName),
                            contentDescription = category.name,
                            tint = NeonPurple,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = category.name,
                            color = TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Featured Services
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LAYANAN UNGGULAN FEATURING",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Lihat Semua",
                    color = NeonBlue,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { viewModel.navigateTo(Screen.Marketplace) }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            if (featured.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = NeonPurple)
                }
            } else {
                val wishlistSet by viewModel.userWishlist.collectAsState()
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    featured.take(4).forEach { service ->
                        val seller = allUsers.find { it.id == service.sellerId }
                        val sellerName = seller?.name ?: "Penyedia Jasa"

                        ServiceCard(
                            service = service,
                            sellerName = sellerName,
                            isWishlisted = wishlistSet.contains(service.id),
                            onCardClick = { viewModel.navigateTo(Screen.ServiceDetail(service.id)) },
                            onWishlistClick = {
                                if (viewModel.currentUser == null) {
                                    Toast.makeText(context, "Harap login untuk wishlist.", Toast.LENGTH_SHORT).show()
                                    viewModel.navigateTo(Screen.Login)
                                } else {
                                    viewModel.toggleWishlist(service.id)
                                }
                            }
                        )
                    }
                }
            }
        }

        // Cara Kerja Section
        Card(
            colors = CardDefaults.cardColors(containerColor = BgCard),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .padding(20.dp)
                .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "⚡ CARA KERJA ORDER DI RHMDSTORE",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(16.dp))

                val steps = listOf(
                    Triple("1", "Pilih Jasa", "Pilih layanan digital, cek ulasan, dan tentukan paket (Basic/Standard/Premium) sesuai kebutuhan Anda."),
                    Triple("2", "Isi Brief Lengkap", "Kirim detail kebutuhan Anda, upload file pendukung, dan lakukan checkout pembayaran aman."),
                    Triple("3", "Seller Mengerjakan", "Penyedia jasa terpilih akan langsung memproses pekerjaan Anda. Pantau via timeline interaktif."),
                    Triple("4", "Kirim & Revisi", "Dapatkan hasil file digital Anda. Jika belum puas, ajukan revisi. Setujui jika sudah sempurna!")
                )

                steps.forEach { (num, title, desc) ->
                    Row(
                        modifier = Modifier.padding(bottom = 12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(NeonPurple.copy(alpha = 0.15f), CircleShape)
                                .border(1.dp, NeonPurple, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(num, color = NeonBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(title, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(desc, color = TextSecondary, fontSize = 10.sp, lineHeight = 14.sp)
                        }
                    }
                }
            }
        }

        // Testimonial Section
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "⭐ APA KATA MEREKA?",
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(12.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = BgSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(NeonPink.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = NeonPink, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Andi Pratama", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Mahasiswa Universitas Indonesia", color = TextSecondary, fontSize = 10.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "\"Order makalah AI di Rahmat Jasa Kreatif hasilnya gila beneran rapi banget! Plagiasi lolos turnitin di bawah 10% dan layout persis panduan kampus. Seller ramah pol!\"",
                        color = TextPrimary,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Footer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(BgSurface)
                .padding(24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "© 2026 RhmdStore. Crafted for High Performance.",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Marketplace PWA Jasa Digital Indonesia",
                    color = TextSecondary,
                    fontSize = 9.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
fun MarketplaceScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val categories by viewModel.activeCategories.collectAsState()
    val allServices by viewModel.approvedServices.collectAsState()
    val allUsers by viewModel.allUsersAdmin.collectAsState()
    val wishlistSet by viewModel.userWishlist.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<Int?>(null) }
    var maxPriceLimit by remember { mutableStateOf("") }

    val filteredServices = allServices.filter { service ->
        val matchesSearch = service.title.contains(searchQuery, true) || service.shortDescription.contains(searchQuery, true)
        val matchesCategory = selectedCategoryId == null || service.categoryId == selectedCategoryId
        matchesSearch && matchesCategory
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMain)
    ) {
        // Search and Filter Bar
        Surface(
            color = BgSurface,
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "MARKETPLACE JASA",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Search Field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari jasa pembuatan makalah, website, desain...", color = TextSecondary, fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = NeonBlue) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = NeonPurple,
                        unfocusedBorderColor = BorderColor
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("marketplace_search_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Horizontal Category Tabs
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategoryId == null,
                            onClick = { selectedCategoryId = null },
                            label = { Text("Semua Jasa", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                labelColor = TextSecondary,
                                selectedLabelColor = TextPrimary,
                                selectedContainerColor = NeonPurple
                            )
                        )
                    }
                    items(categories) { category ->
                        FilterChip(
                            selected = selectedCategoryId == category.id,
                            onClick = { selectedCategoryId = category.id },
                            label = { Text(category.name, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                labelColor = TextSecondary,
                                selectedLabelColor = TextPrimary,
                                selectedContainerColor = NeonPurple
                            )
                        )
                    }
                }
            }
        }

        // Services Listing
        if (filteredServices.isEmpty()) {
            EmptyState(
                title = "Jasa Tidak Ditemukan",
                description = "Kami tidak menemukan layanan digital yang cocok dengan filter atau kata kunci pencarian Anda.",
                icon = Icons.Default.Search,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(1),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredServices) { service ->
                    val seller = allUsers.find { it.id == service.sellerId }
                    val sellerName = seller?.name ?: "Penyedia Jasa"

                    ServiceCard(
                        service = service,
                        sellerName = sellerName,
                        isWishlisted = wishlistSet.contains(service.id),
                        onCardClick = { viewModel.navigateTo(Screen.ServiceDetail(service.id)) },
                        onWishlistClick = {
                            if (viewModel.currentUser == null) {
                                Toast.makeText(context, "Harap login untuk wishlist.", Toast.LENGTH_SHORT).show()
                                viewModel.navigateTo(Screen.Login)
                            } else {
                                viewModel.toggleWishlist(service.id)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ServiceDetailScreen(serviceId: Int, viewModel: MainViewModel) {
    val context = LocalContext.current
    var selectedPackageType by remember { mutableStateOf("standard") } // basic, standard, premium
    var activeFaqIndex by remember { mutableStateOf(-1) }

    val allServices by viewModel.allServicesAdmin.collectAsState()
    val allUsers by viewModel.allUsersAdmin.collectAsState()

    val service = allServices.find { it.id == serviceId }
    if (service == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Layanan tidak ditemukan.", color = TextPrimary)
        }
        return
    }

    val seller = allUsers.find { it.id == service.sellerId }
    val sellerName = seller?.name ?: "Expert Seller"
    val sellerAvatar = seller?.avatarUrl ?: "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=200&q=80"

    // Simulate packages details based on price estimation
    val basePrice = when {
        service.title.contains("Makalah", true) -> 50000.0
        service.title.contains("Laporan", true) -> 75000.0
        service.title.contains("PPT", true) -> 60000.0
        service.title.contains("Poster", true) -> 40000.0
        service.title.contains("Video", true) -> 120000.0
        service.title.contains("Website", true) -> 350000.0
        else -> 50000.0
    }

    val selectedPackageName = when (selectedPackageType) {
        "basic" -> "Paket Hemat / Simple"
        "standard" -> "Paket Standard Populer"
        else -> "Paket Express Prioritas"
    }
    val selectedPackageDesc = when (selectedPackageType) {
        "basic" -> "Pengerjaan standard, waktu penyelesaian normal, 1x revisi."
        "standard" -> "Kualitas menengah, pengerjaan lebih cepat, 3x revisi, file source."
        else -> "Kualitas premium, prioritas utama, pengerjaan 24 jam, unlimited revisi."
    }
    val selectedPackagePrice = when (selectedPackageType) {
        "basic" -> basePrice
        "standard" -> basePrice * 1.5
        else -> basePrice * 2.5
    }
    val selectedPackageDays = when (selectedPackageType) {
        "basic" -> 5
        "standard" -> 3
        else -> 1
    }
    val selectedPackageRevisions = when (selectedPackageType) {
        "basic" -> 1
        "standard" -> 3
        else -> 99
    }
    val selectedPackageFeatures = when (selectedPackageType) {
        "basic" -> listOf("Format Standard", "Waktu 5 Hari", "1x Revisi", "File Master PDF")
        "standard" -> listOf("Format Profesional", "Waktu 3 Hari", "3x Revisi", "File Source Editable", "Dukungan Chat")
        else -> listOf("Kualitas Premium Terbaik", "Pengerjaan 24 Jam", "Revisi Tanpa Batas", "Prioritas Utama", "File Source & Master", "Konsultasi Privat")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMain)
    ) {
        TopBarWithBack(title = "Detail Jasa", onBackClick = { viewModel.navigateBack() })

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Service Thumbnail Cover
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(service.thumbnailUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = service.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )

            Column(modifier = Modifier.padding(16.dp)) {
                // Category Tag
                Box(
                    modifier = Modifier
                        .background(NeonPurple.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("Jasa Digital", color = NeonPurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Title
                Text(
                    text = service.title,
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Rating & Orders count
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = WarningYellow, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = String.format("%.1f", service.averageRating),
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(text = "(${service.totalReviews} review)", color = TextSecondary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Icon(Icons.Default.Star, contentDescription = null, tint = NeonBlue, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "${service.totalOrders} order selesai", color = TextSecondary, fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Seller Card info
                Card(
                    colors = CardDefaults.cardColors(containerColor = BgCard),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(sellerAvatar)
                                .crossfade(true)
                                .build(),
                            contentDescription = sellerName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = sellerName, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(6.dp).background(SuccessGreen, CircleShape))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Online • Respons cepat", color = TextSecondary, fontSize = 10.sp)
                            }
                        }
                        IconButton(
                            onClick = {
                                if (viewModel.currentUser == null) {
                                    Toast.makeText(context, "Harap login untuk berkirim pesan.", Toast.LENGTH_SHORT).show()
                                    viewModel.navigateTo(Screen.Login)
                                } else if (viewModel.currentUser!!.id == service.sellerId) {
                                    Toast.makeText(context, "Anda tidak bisa chat diri sendiri.", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.navigateTo(Screen.Chat(service.sellerId))
                                }
                            },
                            modifier = Modifier
                                .background(NeonBlue.copy(alpha = 0.1f), CircleShape)
                                .size(36.dp)
                        ) {
                            Icon(Icons.Default.Email, contentDescription = "Chat", tint = NeonBlue, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Packages choice Card
                Text(
                    text = "PILIH PAKET HARGA",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = BgSurface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
                ) {
                    Column {
                        // Package Tabs Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(BgCard)
                        ) {
                            listOf("basic", "standard", "premium").forEach { type ->
                                val isActive = selectedPackageType == type
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(if (isActive) BgSurface else Color.Transparent)
                                        .clickable { selectedPackageType = type }
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = type.uppercase(),
                                        color = if (isActive) NeonPurple else TextSecondary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        // Package Details Body
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(selectedPackageName, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Rp " + String.format("%,.0f", selectedPackagePrice), color = NeonBlue, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(selectedPackageDesc, color = TextSecondary, fontSize = 11.sp, lineHeight = 15.sp)

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Refresh, null, tint = NeonPurple, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("$selectedPackageDays Hari Pengerjaan", color = TextPrimary, fontSize = 10.sp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Refresh, null, tint = NeonPurple, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (selectedPackageRevisions > 10) "Revisi Tanpa Batas" else "$selectedPackageRevisions Revisi", color = TextPrimary, fontSize = 10.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Divider(color = BorderColor, thickness = 0.5.dp)

                            Spacer(modifier = Modifier.height(12.dp))

                            // Features list
                            selectedPackageFeatures.forEach { feature ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, null, tint = SuccessGreen, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(feature, color = TextPrimary, fontSize = 11.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    if (viewModel.currentUser == null) {
                                        Toast.makeText(context, "Silakan login terlebih dahulu untuk memesan.", Toast.LENGTH_SHORT).show()
                                        viewModel.navigateTo(Screen.Login)
                                    } else if (viewModel.currentUser!!.id == service.sellerId) {
                                        Toast.makeText(context, "Anda tidak dapat membeli layanan Anda sendiri.", Toast.LENGTH_SHORT).show()
                                    } else {
                                        viewModel.navigateTo(Screen.Checkout(service.id, selectedPackageType))
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                contentPadding = PaddingValues(),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .border(1.dp, Brush.linearGradient(listOf(NeonPurple, NeonBlue)), RoundedCornerShape(10.dp))
                                    .testTag("buy_now_btn")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Brush.linearGradient(listOf(NeonPurple, NeonBlue))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("PESAN JASA SEKARANG", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Description
                Text(
                    text = "DESKRIPSI LENGKAP",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = service.description,
                    color = TextSecondary,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // FAQs
                Text(
                    text = "FAQ LAYANAN",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                val faqs = listOf(
                    Pair("Bagaimana jika ada format khusus dari kampus/sekolah?", "Anda bisa meng-upload file format referensi/panduan di kolom upload brief saat checkout. Kami akan mengikuti panduan tersebut 100%."),
                    Pair("Apakah file master editable disertakan?", "Ya, file master editable (.docx / .pptx / figma file) otomatis disertakan pada pembelian Paket Standard dan Premium."),
                    Pair("Berapa lama proses revisi dikerjakan?", "Revisi biasanya diselesaikan dalam waktu kurang dari 24 jam setelah Anda mengajukan permohonan revisi secara resmi.")
                )

                faqs.forEachIndexed { index, pair ->
                    val isActive = activeFaqIndex == index
                    Card(
                        colors = CardDefaults.cardColors(containerColor = BgCard),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                            .clickable { activeFaqIndex = if (isActive) -1 else index }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(pair.first, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Icon(
                                    imageVector = if (isActive) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = NeonBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            if (isActive) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(pair.second, color = TextSecondary, fontSize = 10.sp, lineHeight = 14.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CheckoutScreen(serviceId: Int, packageType: String, viewModel: MainViewModel) {
    val context = LocalContext.current
    var briefText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var attachmentName by remember { mutableStateOf("") }
    var isPaying by remember { mutableStateOf(false) }

    val allServices by viewModel.allServicesAdmin.collectAsState()
    val service = allServices.find { it.id == serviceId }

    if (service == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Layanan tidak ditemukan.", color = TextPrimary)
        }
        return
    }

    val basePrice = when {
        service.title.contains("Makalah", true) -> 50000.0
        service.title.contains("Laporan", true) -> 75000.0
        service.title.contains("PPT", true) -> 60000.0
        service.title.contains("Poster", true) -> 40000.0
        service.title.contains("Video", true) -> 120000.0
        service.title.contains("Website", true) -> 350000.0
        else -> 50000.0
    }

    val price = when (packageType) {
        "basic" -> basePrice
        "standard" -> basePrice * 1.5
        else -> basePrice * 2.5
    }

    val deliveryDays = when (packageType) {
        "basic" -> 5
        "standard" -> 3
        else -> 1
    }

    val adminFee = price * (viewModel.platformFeePercent / 100.0)
    val totalAmount = price + adminFee

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMain)
    ) {
        TopBarWithBack(title = "Konfirmasi Order", onBackClick = { viewModel.navigateBack() })

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Service Summary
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
                            .size(60.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = service.title, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = "Paket: ${packageType.uppercase()}", color = NeonBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Pengerjaan: $deliveryDays Hari", color = TextSecondary, fontSize = 10.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Brief Requirement Field
            Text(
                text = "MASUKKAN BRIEF / INSTRUKSI PEKERJAAN",
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Tuliskan instruksi lengkap seperti Judul, Materi, Jumlah halaman/slide, Format penulisan, atau kriteria khusus Anda.",
                color = TextSecondary,
                fontSize = 10.sp,
                lineHeight = 14.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = briefText,
                onValueChange = { briefText = it },
                placeholder = { Text("Contoh: Buatkan Makalah judul 'Dampak Artificial Intelligence terhadap Mahasiswa Teknik', isi 12 halaman, wajib menggunakan referensi jurnal tahun 2022 ke atas, format font Times New Roman...", color = TextSecondary, fontSize = 11.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = NeonPurple,
                    unfocusedBorderColor = BorderColor
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .testTag("brief_input"),
                maxLines = 10
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Notes to seller
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                placeholder = { Text("Catatan tambahan untuk seller (Opsional)", color = TextSecondary, fontSize = 11.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = NeonPurple,
                    unfocusedBorderColor = BorderColor
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("notes_input"),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Upload File Simulator
            Text(
                text = "UNGGAH DOKUMEN INSTANSI / REFERENSI",
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(BgCard, RoundedCornerShape(12.dp))
                    .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                    .clickable {
                        attachmentName = "referensi_format_kuliah.pdf"
                        Toast
                            .makeText(context, "File berhasil diupload!", Toast.LENGTH_SHORT)
                            .show()
                    },
                contentAlignment = Alignment.Center
            ) {
                if (attachmentName.isEmpty()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Share, null, tint = NeonBlue, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Tap untuk mengunggah file referensi (.pdf, .docx, .zip)", color = TextSecondary, fontSize = 10.sp)
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Share, null, tint = SuccessGreen)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(attachmentName, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.Default.Close, null, tint = DangerRed, modifier = Modifier.size(16.dp).clickable { attachmentName = "" })
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Pricing details card
            Card(
                colors = CardDefaults.cardColors(containerColor = BgCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Rincian Biaya Layanan", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Subtotal Paket", color = TextSecondary, fontSize = 11.sp)
                        Text("Rp " + String.format("%,.0f", price), color = TextPrimary, fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Biaya Layanan Platfrom (${viewModel.platformFeePercent}%)", color = TextSecondary, fontSize = 11.sp)
                        Text("Rp " + String.format("%,.0f", adminFee), color = TextPrimary, fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = BorderColor, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Total Pembayaran", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Rp " + String.format("%,.0f", totalAmount), color = NeonPink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Payment and Place Order Button
            Button(
                onClick = {
                    if (briefText.isEmpty()) {
                        Toast.makeText(context, "Harap lengkapi brief pekerjaan terlebih dahulu.", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    isPaying = true
                    viewModel.placeOrder(
                        serviceId = serviceId,
                        packageType = packageType,
                        briefText = briefText,
                        note = notes,
                        deliveryDays = deliveryDays,
                        amount = totalAmount,
                        onSuccess = {
                            isPaying = false
                            Toast.makeText(context, "Pembayaran Sukses! Pesanan telah dikirim ke Seller.", Toast.LENGTH_LONG).show()
                            viewModel.navigateTo(Screen.CustomerDashboard)
                        },
                        onError = { error ->
                            isPaying = false
                            Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                        }
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .border(1.dp, Brush.linearGradient(listOf(NeonPurple, NeonBlue)), RoundedCornerShape(12.dp))
                    .shadow(6.dp, RoundedCornerShape(12.dp))
                    .testTag("checkout_submit_button")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(listOf(NeonPurple, NeonBlue))),
                    contentAlignment = Alignment.Center
                ) {
                    if (isPaying) {
                        CircularProgressIndicator(color = TextPrimary, modifier = Modifier.size(24.dp))
                    } else {
                        Text("BAYAR & KIRIM ORDER SEKARANG", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
