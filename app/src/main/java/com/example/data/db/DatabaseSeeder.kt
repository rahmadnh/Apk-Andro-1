package com.example.data.db

import android.util.Log
import com.example.data.dao.*
import com.example.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DatabaseSeeder {

    suspend fun seedIfNeeded(db: AppDatabase) = withContext(Dispatchers.IO) {
        val userDao = db.userDao()
        // Check if database is already seeded
        val existingUsers = userDao.getUserByEmail("admin@rhmdstore.com")
        if (existingUsers != null) {
            Log.d("DatabaseSeeder", "Database already seeded. Skipping seeder.")
            return@withContext
        }

        Log.d("DatabaseSeeder", "Seeding database with default marketplace data...")

        // 1. Seed Categories
        val categoryDao = db.categoryDao()
        val categories = listOf(
            Category(id = 1, name = "Pembuatan Makalah", slug = "pembuatan-makalah", iconName = "FileText", description = "Layanan penulisan makalah, tugas, dan karya ilmiah akademik.", isActive = true, sortOrder = 1),
            Category(id = 2, name = "Pembuatan Laporan", slug = "pembuatan-laporan", iconName = "ClipboardList", description = "Jasa penyusunan laporan magang, PKL, keuangan, dan bisnis.", isActive = true, sortOrder = 2),
            Category(id = 3, name = "Desain PPT Presentasi", slug = "desain-ppt-presentasi", iconName = "Presentation", description = "Desain slide PPT presentasi skripsi, pitch deck, dan webinar.", isActive = true, sortOrder = 3),
            Category(id = 4, name = "Desain Poster & Banner", slug = "desain-poster-banner", iconName = "Palette", description = "Jasa desain grafis untuk poster, banner, baliho, dan sosial media.", isActive = true, sortOrder = 4),
            Category(id = 5, name = "Edit Video Kreatif", slug = "edit-video-kreatif", iconName = "Video", description = "Editing video Reels, TikTok, YouTube, dan company profile.", isActive = true, sortOrder = 5),
            Category(id = 6, name = "Website Landing Page", slug = "website-landing-page", iconName = "Globe", description = "Pembuatan landing page bisnis, portofolio, dan website kustom.", isActive = true, sortOrder = 6)
        )
        categories.forEach { categoryDao.insertCategory(it) }

        // 2. Seed Users
        // Admin
        val adminId = userDao.insertUser(
            User(
                name = "Admin RhmdStore",
                username = "admin",
                email = "admin@rhmdstore.com",
                passwordHash = "admin123", // Using plain password for ease of prototype login
                phone = "081234567890",
                role = "admin",
                avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=200&q=80",
                isActive = true
            )
        ).toInt()

        // Sellers
        val seller1Id = userDao.insertUser(
            User(
                name = "Rahmat Jasa Kreatif",
                username = "rahmat_jasa",
                email = "rahmat@gmail.com",
                passwordHash = "password",
                phone = "081223344551",
                role = "seller",
                avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=200&q=80",
                isActive = true
            )
        ).toInt()

        val seller2Id = userDao.insertUser(
            User(
                name = "Fahri Tech Solusindo",
                username = "fahri_tech",
                email = "fahri@gmail.com",
                passwordHash = "password",
                phone = "081223344552",
                role = "seller",
                avatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=200&q=80",
                isActive = true
            )
        ).toInt()

        val seller3Id = userDao.insertUser(
            User(
                name = "Susi Desain Studio",
                username = "susi_desain",
                email = "susi@gmail.com",
                passwordHash = "password",
                phone = "081223344553",
                role = "seller",
                avatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=200&q=80",
                isActive = true
            )
        ).toInt()

        // Customers
        val customerIds = mutableListOf<Int>()
        val customerNames = listOf("Andi Pratama", "Budi Santoso", "Citra Lestari", "Dewi Sartika", "Eko Wijaya", "Fitri Indah", "Gilang Ramadhan", "Hesti Putri")
        val customerUsernames = listOf("andi_pratama", "budi_santoso", "citra_lestari", "dewi_sartika", "eko_wijaya", "fitri_indah", "gilang_r", "hesti_p")
        val customerEmails = listOf("andi@gmail.com", "budi@gmail.com", "citra@gmail.com", "dewi@gmail.com", "eko@gmail.com", "fitri@gmail.com", "gilang@gmail.com", "hesti@gmail.com")
        val customerAvatars = listOf(
            "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=200&q=80",
            "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=200&q=80",
            "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=200&q=80",
            "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?auto=format&fit=crop&w=200&q=80",
            "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?auto=format&fit=crop&w=200&q=80",
            "https://images.unsplash.com/photo-1544005313-94ddf0286df2?auto=format&fit=crop&w=200&q=80",
            "https://images.unsplash.com/photo-1522075469751-3a6694fb2f61?auto=format&fit=crop&w=200&q=80",
            "https://images.unsplash.com/photo-1554151228-14d9def656e4?auto=format&fit=crop&w=200&q=80"
        )

        for (i in customerNames.indices) {
            val cId = userDao.insertUser(
                User(
                    name = customerNames[i],
                    username = customerUsernames[i],
                    email = customerEmails[i],
                    passwordHash = "password",
                    phone = "08987654321$i",
                    role = "customer",
                    avatarUrl = customerAvatars[i],
                    isActive = true
                )
            ).toInt()
            customerIds.add(cId)
        }

        // 3. Seed Seller Profiles
        val sellerDao = db.sellerDao()
        val sp1 = SellerProfile(
            userId = seller1Id,
            storeName = "Rahmat Jasa Kreatif",
            slug = "rahmat-jasa-kreatif",
            logoUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=200&q=80",
            bannerUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?auto=format&fit=crop&w=800&q=80",
            shortDescription = "Spesialis penulisan tugas, makalah ilmiah, dan editing video.",
            fullDescription = "Kami menyediakan layanan penulisan akademik berkualitas tinggi untuk mahasiswa dan pelajar, serta layanan editing video Reels/TikTok untuk kebutuhan branding sosial media Anda.",
            ratingAvg = 4.8f,
            totalReviews = 15,
            totalOrders = 32,
            responseTimeText = "1 Jam",
            isVerified = true
        )
        val sp2 = SellerProfile(
            userId = seller2Id,
            storeName = "Fahri Tech Solusindo",
            slug = "fahri-tech-solusindo",
            logoUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=200&q=80",
            bannerUrl = "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?auto=format&fit=crop&w=800&q=80",
            shortDescription = "Pembuatan website modern Next.js, WordPress, dan Landing Page.",
            fullDescription = "Fahri Tech Solusindo menyediakan jasa pembuatan website responsif, landing page interaktif, serta integrasi backend dan database. Berpengalaman 5+ tahun di bidang software engineering.",
            ratingAvg = 4.9f,
            totalReviews = 24,
            totalOrders = 41,
            responseTimeText = "30 Menit",
            isVerified = true
        )
        val sp3 = SellerProfile(
            userId = seller3Id,
            storeName = "Susi Desain Studio",
            slug = "susi-desain-studio",
            logoUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=200&q=80",
            bannerUrl = "https://images.unsplash.com/photo-1550684848-fac1c5b4e853?auto=format&fit=crop&w=800&q=80",
            shortDescription = "Jasa desain grafis kreatif, logo, poster, banner, dan presentasi.",
            fullDescription = "Studio kami siap membantu mempercantik brand visual Anda. Kami melayani pembuatan slide PPT presentasi modern, desain poster/banner promosi, dan desain postingan feed Instagram yang estetik.",
            ratingAvg = 4.7f,
            totalReviews = 18,
            totalOrders = 28,
            responseTimeText = "2 Jam",
            isVerified = false
        )
        sellerDao.insertProfile(sp1)
        sellerDao.insertProfile(sp2)
        sellerDao.insertProfile(sp3)

        // 4. Seed Services and Packages (20 Services)
        val serviceDao = db.serviceDao()
        val pkgDao = db.servicePackageDao()

        val serviceTemplates = listOf(
            // Seller 1 Services
            Triple(1, seller1Id, "Jasa Pembuatan Makalah Akademik Standard"),
            Triple(1, seller1Id, "Penulisan Jurnal Ilmiah SINTA"),
            Triple(2, seller1Id, "Pembuatan Laporan Prakerin / Magang"),
            Triple(3, seller1Id, "PPT Presentasi Skripsi Modern & Animatif"),
            Triple(3, seller1Id, "Desain PPT Bisnis Pitch Deck"),
            Triple(5, seller1Id, "Edit Video TikTok / Reels Kreatif"),
            // Seller 2 Services
            Triple(6, seller2Id, "Website Landing Page Next.js Express"),
            Triple(6, seller2Id, "Pembuatan Blog WordPress Custom"),
            Triple(6, seller2Id, "Website Toko Online Laravel"),
            Triple(6, seller2Id, "Integrasi API Payment Gateway"),
            Triple(3, seller2Id, "Pembuatan PPT Interaktif Dashboard"),
            Triple(6, seller2Id, "Jasa Review Code & Bug Fixing Website"),
            // Seller 3 Services
            Triple(4, seller3Id, "Desain Poster Event Neon Futuristic"),
            Triple(4, seller3Id, "Desain Banner Spanduk Promosi Toko"),
            Triple(4, seller3Id, "Desain Feed Instagram Estetik"),
            Triple(4, seller3Id, "Edit Foto Background & Retouch Pro"),
            Triple(2, seller3Id, "Pembuatan Laporan Keuangan Neraca"),
            Triple(5, seller3Id, "Edit Video Company Profile"),
            Triple(4, seller3Id, "Jasa Desain UI/UX Mobile App Figma"),
            Triple(1, seller3Id, "Pembuatan Makalah SMA / Umum Cepat")
        )

        val serviceThumbs = listOf(
            "https://images.unsplash.com/photo-1456513080510-7bf3a84b82f8?auto=format&fit=crop&w=400&q=80", // Makalah
            "https://images.unsplash.com/photo-1506784983877-45594efa4cbe?auto=format&fit=crop&w=400&q=80", // Jurnal
            "https://images.unsplash.com/photo-1554415707-6e8cfc93fe23?auto=format&fit=crop&w=400&q=80", // Laporan PKL
            "https://images.unsplash.com/photo-1517245386807-bb43f82c33c4?auto=format&fit=crop&w=400&q=80", // PPT Skripsi
            "https://images.unsplash.com/photo-1542744094-3a31f103e35f?auto=format&fit=crop&w=400&q=80", // PPT Pitch
            "https://images.unsplash.com/photo-1536240478700-b869070f9279?auto=format&fit=crop&w=400&q=80", // Video Reels
            "https://images.unsplash.com/photo-1507238691740-187a5b1d37b8?auto=format&fit=crop&w=400&q=80", // NextJS
            "https://images.unsplash.com/photo-1598128558393-70ff21433be0?auto=format&fit=crop&w=400&q=80", // WordPress
            "https://images.unsplash.com/photo-1460925895917-afdab827c52f?auto=format&fit=crop&w=400&q=80", // Toko Laravel
            "https://images.unsplash.com/photo-1559526324-4b87b5e36e44?auto=format&fit=crop&w=400&q=80", // Gateway
            "https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?auto=format&fit=crop&w=400&q=80", // PPT Dashboard
            "https://images.unsplash.com/photo-1555066931-4365d14bab8c?auto=format&fit=crop&w=400&q=80", // Bug fixing
            "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?auto=format&fit=crop&w=400&q=80", // Poster Neon
            "https://images.unsplash.com/photo-1561070791-26c113006238?auto=format&fit=crop&w=400&q=80", // Spanduk
            "https://images.unsplash.com/photo-1611162617213-7d7a39e9b1d7?auto=format&fit=crop&w=400&q=80", // Instagram Feed
            "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?auto=format&fit=crop&w=400&q=80", // Edit Foto
            "https://images.unsplash.com/photo-1454165804606-c3d57bc86b40?auto=format&fit=crop&w=400&q=80", // Neraca
            "https://images.unsplash.com/photo-1492691527719-9d1e07e534b4?auto=format&fit=crop&w=400&q=80", // Video Profile
            "https://images.unsplash.com/photo-1586717791821-3f44a563fa4c?auto=format&fit=crop&w=400&q=80", // UI Figma
            "https://images.unsplash.com/photo-1455390582262-044cdead277a?auto=format&fit=crop&w=400&q=80"  // Makalah SMA
        )

        val basePrices = listOf(
            50000.0, 300000.0, 75000.0, 60000.0, 120000.0, 45000.0,
            350000.0, 200000.0, 600000.0, 150000.0, 80000.0, 100000.0,
            40000.0, 50000.0, 35000.0, 15000.0, 100000.0, 250000.0, 300000.0, 30000.0
        )

        for (i in serviceTemplates.indices) {
            val (catId, sellerId, title) = serviceTemplates[i]
            val slug = title.lowercase().replace(" ", "-").replace("/", "-").replace("&", "and")
            val basePrice = basePrices[i]

            val serviceId = serviceDao.insertService(
                Service(
                    sellerId = sellerId,
                    categoryId = catId,
                    title = title,
                    slug = slug,
                    shortDescription = "Layanan $title profesional, pengerjaan cepat dengan hasil memuaskan.",
                    description = "Butuh $title yang berkualitas tinggi, terstruktur dengan baik, serta bebas plagiasi? Kami adalah solusi terbaik untuk Anda! Berpengalaman mengerjakan ratusan order dari customer di seluruh Indonesia.\n\nKenapa memilih kami?\n- Hasil pengerjaan dijamin rapi dan sesuai format\n- Revisi tanpa batas (sesuai paket)\n- Konsultasi gratis seputar revisi\n- Harga terjangkau untuk pelajar dan pebisnis.",
                    thumbnailUrl = serviceThumbs[i],
                    status = "approved",
                    isFeatured = i % 3 == 0,
                    averageRating = 4.5f + (i % 6) * 0.1f,
                    totalReviews = 3 + i,
                    totalOrders = 5 + i * 2
                )
            ).toInt()

            // Packages
            pkgDao.insertPackage(
                ServicePackage(
                    serviceId = serviceId,
                    packageType = "basic",
                    name = "Paket Hemat / Simple",
                    description = "Pengerjaan standard, waktu penyelesaian normal, 1x revisi.",
                    price = basePrice,
                    deliveryDays = 5,
                    revisionCount = 1,
                    features = "Format Standard|Waktu 5 Hari|1x Revisi|File Master PDF"
                )
            )
            pkgDao.insertPackage(
                ServicePackage(
                    serviceId = serviceId,
                    packageType = "standard",
                    name = "Paket Standard Populer",
                    description = "Kualitas menengah, pengerjaan lebih cepat, 3x revisi, file source.",
                    price = basePrice * 1.5,
                    deliveryDays = 3,
                    revisionCount = 3,
                    features = "Format Profesional|Waktu 3 Hari|3x Revisi|File Source Editable|Dukungan Chat"
                )
            )
            pkgDao.insertPackage(
                ServicePackage(
                    serviceId = serviceId,
                    packageType = "premium",
                    name = "Paket Express Prioritas",
                    description = "Kualitas premium, prioritas utama, pengerjaan 24 jam, unlimited revisi.",
                    price = basePrice * 2.5,
                    deliveryDays = 1,
                    revisionCount = 99,
                    features = "Kualitas Premium Terbaik|Pengerjaan 24 Jam|Revisi Tanpa Batas|Prioritas Utama|File Source & Master|Konsultasi Privat"
                )
            )
        }

        // 5. Seed historic Orders
        val orderDao = db.orderDao()
        val historicOrders = listOf(
            Order(
                orderNumber = "ORD-20260624-001",
                customerId = customerIds[0],
                sellerId = seller1Id,
                serviceId = 1,
                servicePackageId = 1,
                packageType = "basic",
                status = "completed",
                totalAmount = 50000.0,
                note = "Tolong buatkan makalah tentang dampak AI di era modern.",
                deadline = System.currentTimeMillis() - 86400000 * 5,
                briefText = "Judul: Dampak AI bagi Mahasiswa. Minimal 10 halaman.",
                deliverableText = "Berikut file makalah yang sudah selesai, Kak. Terima kasih.",
                createdAt = System.currentTimeMillis() - 86400000 * 10
            ),
            Order(
                orderNumber = "ORD-20260624-002",
                customerId = customerIds[1],
                sellerId = seller2Id,
                serviceId = 7,
                servicePackageId = 20, // Next.js standard package
                packageType = "standard",
                status = "in_progress",
                totalAmount = 525000.0,
                note = "Landing page untuk toko roti saya.",
                deadline = System.currentTimeMillis() + 86400000 * 3,
                briefText = "Nama toko: Bakery Cozy. Warna dominan coklat pastel.",
                createdAt = System.currentTimeMillis() - 86400000 * 2
            ),
            Order(
                orderNumber = "ORD-20260624-003",
                customerId = customerIds[2],
                sellerId = seller3Id,
                serviceId = 13,
                servicePackageId = 37, // Poster basic package
                packageType = "basic",
                status = "pending",
                totalAmount = 40000.0,
                note = "Poster musik indie band local.",
                deadline = System.currentTimeMillis() + 86400000 * 5,
                briefText = "Tulisan: 'Neon Echoes'. Tanggal 30 Juni 2026.",
                createdAt = System.currentTimeMillis() - 3600000 * 4
            )
        )
        historicOrders.forEach { orderDao.insertOrder(it) }

        // 6. Seed reviews
        val reviewDao = db.reviewDao()
        val dummyReviews = listOf(
            Review(
                orderId = 1,
                serviceId = 1,
                customerId = customerIds[0],
                sellerId = seller1Id,
                rating = 5,
                comment = "Sangat memuaskan! Makalahnya sangat rapi, data lengkap dan sesuai referensi. Recommended seller!",
                createdAt = System.currentTimeMillis() - 86400000 * 4
            ),
            Review(
                orderId = 1,
                serviceId = 1,
                customerId = customerIds[3],
                sellerId = seller1Id,
                rating = 4,
                comment = "Hasilnya bagus, penulisan rapi. Sedikit terlambat 2 jam tapi dimaafkan karena revisinya cepat.",
                createdAt = System.currentTimeMillis() - 86400000 * 3
            )
        )
        dummyReviews.forEach { reviewDao.insertReview(it) }

        // 7. Seed Notifications
        val notifDao = db.notificationDao()
        notifDao.insertNotification(
            Notification(
                userId = customerIds[0],
                title = "Pesanan Selesai",
                message = "Pesanan ORD-20260624-001 Anda telah selesai. Silakan berikan review!",
                type = "order_status"
            )
        )
        notifDao.insertNotification(
            Notification(
                userId = seller2Id,
                title = "Pesanan Baru Masuk",
                message = "Anda menerima pesanan baru ORD-20260624-002 dari Andi Pratama.",
                type = "order_status"
            )
        )

        // 8. Seed Activity logs
        val logDao = db.activityLogDao()
        logDao.insertLog(
            ActivityLog(
                actorName = "System Seeder",
                action = "INITIALIZED_DATABASE",
                entityType = "System",
                entityId = 0
            )
        )

        // 9. Seed App settings
        val settingDao = db.appSettingDao()
        settingDao.insertSetting(AppSetting("app_name", "RhmdStore"))
        settingDao.insertSetting(AppSetting("default_currency", "Rp"))
        settingDao.insertSetting(AppSetting("platform_fee_percent", "10"))

        Log.d("DatabaseSeeder", "Database seeded successfully with all mock data!")
    }
}
