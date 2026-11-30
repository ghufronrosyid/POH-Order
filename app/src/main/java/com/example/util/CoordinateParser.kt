package com.example.util

/**
 * Parses latitude/longitude from raw coordinate inputs or Google Maps URLs.
 */
object CoordinateParser {

    private val rawPairRegex = Regex("""(-?\d{1,2}(?:\.\d+)?)\s*[,;\s]\s*(-?\d{1,3}(?:\.\d+)?)""")
    private val atLatLngRegex = Regex("""@(-?\d{1,2}\.\d+),(-?\d{1,3}\.\d+)""")
    private val queryLatLngRegex = Regex("""(?:[?&](?:q|ll|center|destination)=)(-?\d{1,2}\.\d+)(?:%2C|,)(-?\d{1,3}\.\d+)""", RegexOption.IGNORE_CASE)
    private val embed3d4dRegex = Regex("""!3d(-?\d{1,2}\.\d+)!4d(-?\d{1,3}\.\d+)""")

    fun parse(input: String): Pair<Double, Double>? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null

        // 1. Check specific Google Maps URL patterns first (highest precision)
        val urlMatches = listOfNotNull(
            embed3d4dRegex.find(trimmed),
            queryLatLngRegex.find(trimmed),
            atLatLngRegex.find(trimmed)
        )
        for (match in urlMatches) {
            val lat = match.groupValues[1].toDoubleOrNull()
            val lng = match.groupValues[2].toDoubleOrNull()
            if (isValid(lat, lng)) return Pair(lat!!, lng!!)
        }

        // 2. Fallback: plain "lat, lng" or "lat lng"
        val plain = rawPairRegex.find(trimmed)
        if (plain != null) {
            val lat = plain.groupValues[1].toDoubleOrNull()
            val lng = plain.groupValues[2].toDoubleOrNull()
            if (isValid(lat, lng)) return Pair(lat!!, lng!!)
        }

        return null
    }

    fun isValid(lat: Double?, lng: Double?): Boolean {
        if (lat == null || lng == null) return false
        if (lat.isNaN() || lng.isNaN()) return false
        return lat in -90.0..90.0 && lng in -180.0..180.0
    }
}
