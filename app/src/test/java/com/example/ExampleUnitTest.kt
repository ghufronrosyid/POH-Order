package com.example

import com.example.data.model.BillingResponse
import com.example.data.model.DashboardStatsResponse
import com.example.data.model.LoginRequest
import com.example.data.model.LoginResponse
import com.example.data.model.OrdersListResponse
import com.example.data.model.PaymentSettings
import com.example.data.model.TenantProfile
import com.example.ui.icons.PohIcons
import com.example.ui.theme.PohBorderGlass
import com.example.ui.theme.PohBorderSubtle
import com.example.ui.theme.PohCardGradientBottom
import com.example.ui.theme.PohCardGradientTop
import com.example.ui.theme.PohCharcoalBg
import com.example.ui.theme.PohCharcoalDeep
import com.example.ui.theme.PohDanger
import com.example.ui.theme.PohGlassFill
import com.example.ui.theme.PohGlassInset
import com.example.ui.theme.PohInputBgFocused
import com.example.ui.theme.PohMapCanvasBg
import com.example.ui.theme.PohMint
import com.example.ui.theme.PohNeutralPillBg
import com.example.ui.theme.PohOnAccent
import com.example.ui.theme.PohSnackbarBg
import com.example.ui.theme.PohSurfaceElevated
import com.example.ui.theme.PohSwitchOffTrack
import com.example.ui.theme.PohTextPrimary
import com.example.ui.theme.PohTextSecondary
import com.example.ui.theme.PohThemeState
import com.example.data.model.LaporanResponse
import com.example.data.model.Order
import com.example.data.model.OrderItem
import com.example.data.model.ReportPerHariDto
import com.example.data.model.ReportProdukTerlarisDto
import com.example.data.model.ReportRingkasanDto
import com.example.util.CoordinateParser
import com.example.util.MapProjection
import com.example.util.PohAdminUtils
import com.example.util.PohPrintHelper
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun themeTokens_switchBetweenDarkAndLightWithoutError() {
        PohThemeState.setDarkModeForTest(true)
        val darkBg = PohCharcoalBg
        val darkText = PohTextPrimary
        val darkCardTop = PohCardGradientTop
        val darkMint = PohMint
        val darkInput = PohInputBgFocused

        PohThemeState.setDarkModeForTest(false)
        val lightBg = PohCharcoalBg
        val lightText = PohTextPrimary
        val lightCardTop = PohCardGradientTop
        val lightMint = PohMint
        val lightInput = PohInputBgFocused

        assertNotEquals(darkBg, lightBg)
        assertNotEquals(darkText, lightText)
        assertNotEquals(darkCardTop, lightCardTop)
        assertNotEquals(darkMint, lightMint)
        assertNotEquals(darkInput, lightInput)
        assertNotNull(PohCharcoalDeep)
        assertNotNull(PohSurfaceElevated)
        assertNotNull(PohGlassFill)
        assertNotNull(PohCardGradientBottom)
        assertNotNull(PohGlassInset)
        assertNotNull(PohSwitchOffTrack)
        assertNotNull(PohMapCanvasBg)
        assertNotNull(PohSnackbarBg)
        assertNotNull(PohNeutralPillBg)
        assertNotNull(PohBorderGlass)
        assertNotNull(PohBorderSubtle)
        assertNotNull(PohTextSecondary)
        assertNotNull(PohDanger)
        assertNotNull(PohOnAccent)

        PohThemeState.setDarkModeForTest(true)
    }

    @Test
    fun themeToggleIcons_buildCleanly() {
        assertNotNull(PohIcons.Sun)
        assertNotNull(PohIcons.Moon)
        assertNotNull(PohIcons.Home)
        assertNotNull(PohIcons.Bell)
    }

    @Test
    fun moshiReflectionAdapters_serializeAndDeserializeModels() {
        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()

        val loginJson = moshi.adapter(LoginRequest::class.java)
            .toJson(LoginRequest("admin@toko.id", "secret123"))
        assertEquals("""{"email":"admin@toko.id","password":"secret123"}""", loginJson)

        val loginResp = moshi.adapter(LoginResponse::class.java)
            .fromJson("""{"ok":true,"role":"TENANT_ADMIN","redirect":"/admin"}""")
        assertEquals("TENANT_ADMIN", loginResp?.role)

        assertNotNull(moshi.adapter(DashboardStatsResponse::class.java))
        assertNotNull(moshi.adapter(OrdersListResponse::class.java))
        assertNotNull(moshi.adapter(TenantProfile::class.java))
        assertNotNull(moshi.adapter(PaymentSettings::class.java))
        assertNotNull(moshi.adapter(BillingResponse::class.java))
    }

    @Test
    fun coordinateParser_extractsMapsUrlsAndRawPairs() {
        val raw = CoordinateParser.parse("-6.2088, 106.8456")
        assertNotNull(raw)
        assertEquals(-6.2088, raw!!.first, 0.0001)
        assertEquals(106.8456, raw.second, 0.0001)

        val mapsAt = CoordinateParser.parse("https://www.google.com/maps/place/Toko/@-7.795580,110.369490,17z")
        assertNotNull(mapsAt)
        assertEquals(-7.795580, mapsAt!!.first, 0.0001)
        assertEquals(110.369490, mapsAt.second, 0.0001)

        val mapsQuery = CoordinateParser.parse("https://maps.google.com/?q=-6.9175,107.6191")
        assertNotNull(mapsQuery)
        assertEquals(-6.9175, mapsQuery!!.first, 0.0001)
        assertEquals(107.6191, mapsQuery.second, 0.0001)

        val mapsEmbed = CoordinateParser.parse("https://www.google.com/maps/place/x/data=!3d-8.6500!4d115.2167")
        assertNotNull(mapsEmbed)
        assertEquals(-8.6500, mapsEmbed!!.first, 0.0001)
        assertEquals(115.2167, mapsEmbed.second, 0.0001)

        assertNull(CoordinateParser.parse("95.0, 200.0"))
        assertNull(CoordinateParser.parse("bukan koordinat"))
    }

    @Test
    fun printHelper_escapesHtmlAndFormatsReceipt() {
        assertEquals("&lt;script&gt;&amp;&quot;&#39;", PohPrintHelper.escapeHtml("<script>&\"'"))

        val profile = TenantProfile(name = "Kedai Kopi Poh", phone = "628123456789", address = "Jl. Merdeka 10")
        val order = Order(
            id = "ord-1",
            code = "POH-12345678",
            customerName = "Budi",
            customerWa = "0812345678",
            type = "DINE_IN",
            tableNumber = "4",
            paymentMethod = "QRIS",
            subtotal = 50000,
            status = "DIPROSES",
            createdAt = "2026-11-30T10:00:00Z",
            items = listOf(OrderItem(name = "Kopi Susu", qty = 2, price = 25000))
        )
        val text = PohPrintHelper.buildOrderReceiptText(profile, order)
        assertTrue(text.contains("KEDAI KOPI POH"))
        assertTrue(text.contains("POH-12345678"))
        assertTrue(text.contains("2x Kopi Susu"))
        assertTrue(text.contains("Meja     : 4"))
    }

    @Test
    fun mapProjection_roundTripsCoordinatesAndRadius() {
        val points = listOf(
            -6.2088 to 106.8456, // Jakarta
            -7.2575 to 112.7521, // Surabaya
            -8.6705 to 115.2126, // Denpasar
            3.5952 to 98.6722    // Medan
        )
        for ((lat, lng) in points) {
            for (zoom in listOf(10, 14, 17)) {
                val tile = MapProjection.latLngToTile(lat, lng, zoom)
                val (roundLat, roundLng) = MapProjection.tileToLatLng(tile.x, tile.y, zoom)
                assertEquals(lat, roundLat, 0.00001)
                assertEquals(lng, roundLng, 0.00001)
            }
        }

        val radiusDp = MapProjection.radiusKmToDp(radiusKm = 2.0, latitude = -6.2088, zoom = 14)
        assertTrue(radiusDp > 100f && radiusDp < 350f)
        assertEquals(15, MapProjection.recommendedZoomForRadius(null))
        assertEquals(12, MapProjection.recommendedZoomForRadius(5.0))
        assertTrue(MapProjection.tileUrl(15, 26111, 16955, isDark = true).contains("tile.openstreetmap.org/15/26111/16955.png"))
        assertTrue(MapProjection.tileUrl(15, 26111, 16955, isDark = false).contains("tile.openstreetmap.org/15/26111/16955.png"))
    }

    @Test
    fun pohAdminUtils_whatsappStorefrontTimeAndCsvWorkCorrectly() {
        assertEquals("628123456789", PohAdminUtils.normalizeWhatsAppNumber("0812-3456-789"))
        assertEquals("628123456789", PohAdminUtils.normalizeWhatsAppNumber("+62 812 3456 789"))
        assertEquals("628123456789", PohAdminUtils.normalizeWhatsAppNumber("8123456789"))
        assertNull(PohAdminUtils.normalizeWhatsAppNumber("123"))

        val waUrl = PohAdminUtils.buildWhatsAppChatUrl("08123456789", "Halo Kak!")
        assertNotNull(waUrl)
        assertTrue(waUrl!!.startsWith("https://wa.me/628123456789?text="))
        assertTrue(waUrl.contains("Halo%20Kak"))

        assertEquals("https://order.mazpoh.site/kopi-poh", PohAdminUtils.buildStorefrontUrl("/kopi-poh/"))
        assertNull(PohAdminUtils.buildStorefrontUrl("  "))

        assertTrue(PohAdminUtils.isValidTimeHhMm(""))
        assertTrue(PohAdminUtils.isValidTimeHhMm("08:30"))
        assertTrue(PohAdminUtils.isValidTimeHhMm("23:59"))
        assertFalse(PohAdminUtils.isValidTimeHhMm("24:00"))
        assertFalse(PohAdminUtils.isValidTimeHhMm("8:00"))

        assertEquals("\"Kopi, \"\"Susu\"\"\"", PohAdminUtils.csvEscape("Kopi, \"Susu\""))

        val csv = PohAdminUtils.buildSalesReportCsv(
            storeName = "Kedai, Poh",
            periodLabel = "7 Hari",
            periodSubtitle = "01-07 Des",
            laporan = LaporanResponse(
                ringkasan = ReportRingkasanDto(omzet = 150_000, pesanan = 3, rataRata = 50_000),
                produkTerlaris = listOf(ReportProdukTerlarisDto(nama = "Es Kopi, Gula Aren", qty = 3, omzet = 75_000)),
                perHari = listOf(ReportPerHariDto(tanggal = "2026-12-01", omzet = 150_000, pesanan = 3))
            )
        )
        assertTrue(csv.contains("Toko,\"Kedai, Poh\""))
        assertTrue(csv.contains("Total Omzet,150000"))
        assertTrue(csv.contains("1,\"Es Kopi, Gula Aren\",3,75000"))
        assertTrue(csv.contains("2026-12-01,3,150000,50000"))
    }
}

