package com.example.util

import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sinh
import kotlin.math.tan

/**
 * Pure Web Mercator (EPSG:3857) projection utilities for rendering real OpenStreetMap / CartoDB
 * slippy-tile minimaps and accurate metric delivery radius overlays without API keys.
 */
object MapProjection {

    const val TILE_SIZE_DP: Float = 256f
    const val MIN_ZOOM: Int = 6
    const val MAX_ZOOM: Int = 18
    private const val EARTH_CIRCUMFERENCE_METERS = 40_075_016.686

    data class TileCoord(val x: Double, val y: Double)

    fun latLngToTile(latitude: Double, longitude: Double, zoom: Int): TileCoord {
        val n = 2.0.pow(zoom)
        val clampedLat = latitude.coerceIn(-85.05112878, 85.05112878)
        val latRad = Math.toRadians(clampedLat)
        val x = ((longitude + 180.0) / 360.0) * n
        val y = (1.0 - ln(tan(latRad) + 1.0 / cos(latRad)) / PI) / 2.0 * n
        return TileCoord(x, y)
    }

    fun tileToLatLng(tileX: Double, tileY: Double, zoom: Int): Pair<Double, Double> {
        val n = 2.0.pow(zoom)
        val lon = (tileX / n) * 360.0 - 180.0
        val latRad = atan(sinh(PI * (1.0 - 2.0 * tileY / n)))
        val lat = Math.toDegrees(latRad).coerceIn(-85.05112878, 85.05112878)
        val normalizedLon = ((lon + 540.0) % 360.0) - 180.0
        return Pair(lat, normalizedLon)
    }

    fun metersPerDp(latitude: Double, zoom: Int): Double {
        val latRad = Math.toRadians(latitude.coerceIn(-85.0, 85.0))
        val metersPerTile = (EARTH_CIRCUMFERENCE_METERS * cos(latRad)) / 2.0.pow(zoom)
        return (metersPerTile / TILE_SIZE_DP).coerceAtLeast(0.01)
    }

    fun radiusKmToDp(radiusKm: Double, latitude: Double, zoom: Int): Float {
        if (radiusKm <= 0.0) return 0f
        return ((radiusKm * 1000.0) / metersPerDp(latitude, zoom)).toFloat()
    }

    fun recommendedZoomForRadius(radiusKm: Double?): Int {
        if (radiusKm == null || radiusKm <= 0.0) return 15
        return when {
            radiusKm <= 0.8 -> 15
            radiusKm <= 1.8 -> 14
            radiusKm <= 3.5 -> 13
            radiusKm <= 7.0 -> 12
            radiusKm <= 15.0 -> 11
            radiusKm <= 30.0 -> 10
            radiusKm <= 65.0 -> 9
            radiusKm <= 130.0 -> 8
            else -> 7
        }
    }

    fun tileUrl(zoom: Int, tileX: Int, tileY: Int, isDark: Boolean): String {
        val subdomains = charArrayOf('a', 'b', 'c', 'd')
        val sub = subdomains[((tileX + tileY) and 0x7FFFFFFF) % subdomains.size]
        val style = if (isDark) "dark_all" else "rastertiles/voyager"
        return "https://$sub.basemaps.cartocdn.com/$style/$zoom/$tileX/$tileY@2x.png"
    }

    fun wrapTileX(x: Int, zoom: Int): Int {
        val count = 1 shl zoom
        return ((x % count) + count) % count
    }
}
