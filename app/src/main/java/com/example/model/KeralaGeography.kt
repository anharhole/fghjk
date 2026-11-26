package com.example.model

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

enum class KeralaDistrict(val displayName: String, val centerLat: Double, val centerLng: Double) {
    THIRUVANANTHAPURAM("Thiruvananthapuram", 8.5241, 76.9366),
    KOLLAM("Kollam", 8.8932, 76.6141),
    PATHANAMTHITTA("Pathanamthitta", 9.2648, 76.7870),
    ALAPPUZHA("Alappuzha", 9.4981, 76.3388),
    KOTTAYAM("Kottayam", 9.5916, 76.5222),
    IDUKKI("Idukki", 9.9189, 77.1025),
    ERNAKULAM("Ernakulam", 9.9816, 76.2999),
    THRISSUR("Thrissur", 10.5276, 76.2144),
    PALAKKAD("Palakkad", 10.7867, 76.6548),
    MALAPPURAM("Malappuram", 11.0510, 76.0711),
    KOZHIKODE("Kozhikode", 11.2588, 75.7804),
    WAYANAD("Wayanad", 11.6854, 76.1320),
    KANNUR("Kannur", 11.8745, 75.3704),
    KASARAGOD("Kasaragod", 12.4996, 74.9869)
}

data class KeralaLocality(
    val id: String,
    val name: String,
    val district: KeralaDistrict,
    val pinCode: String,
    val latitude: Double,
    val longitude: Double,
    val aliases: List<String> = emptyList()
)

enum class LocationSource(val label: String) {
    GPS("Live GPS"),
    MANUAL("Selected Locality"),
    DEMO_SIMULATOR("Demo Simulator")
}

data class CustomerLocation(
    val label: String,
    val locality: String,
    val district: String,
    val pinCode: String,
    val latitude: Double,
    val longitude: Double,
    val source: LocationSource
)

object HaversineDistance {
    private const val EARTH_RADIUS_KM = 6371.0

    fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return EARTH_RADIUS_KM * c
    }

    fun formatDistance(km: Double): String {
        return if (km < 1.0) {
            "${(km * 1000).toInt().coerceAtLeast(50)} m"
        } else {
            String.format(java.util.Locale.US, "%.1f km", km)
        }
    }
}

object KeralaLocations {
    val supportedRadiiKm = listOf(1, 2, 3, 5, 10, 15, 25, 50)

    val allLocalities: List<KeralaLocality> = listOf(
        // Thiruvananthapuram
        KeralaLocality("tvm_kazhakkoottam", "Kazhakkoottam", KeralaDistrict.THIRUVANANTHAPURAM, "695582", 8.5684, 76.8732, listOf("Trivandrum", "Technopark")),
        KeralaLocality("tvm_pattom", "Pattom", KeralaDistrict.THIRUVANANTHAPURAM, "695004", 8.5193, 76.9438, listOf("Trivandrum", "TVM")),
        KeralaLocality("tvm_kowdiar", "Kowdiar", KeralaDistrict.THIRUVANANTHAPURAM, "695003", 8.5262, 76.9602, listOf("Trivandrum")),
        KeralaLocality("tvm_neyyattinkara", "Neyyattinkara", KeralaDistrict.THIRUVANANTHAPURAM, "695121", 8.4027, 77.0871),
        // Kollam
        KeralaLocality("klm_chinnakada", "Chinnakada", KeralaDistrict.KOLLAM, "691001", 8.8879, 76.5955, listOf("Quilon", "Kollam Town")),
        KeralaLocality("klm_karunagappally", "Karunagappally", KeralaDistrict.KOLLAM, "690518", 9.0545, 76.5355),
        KeralaLocality("klm_kottarakkara", "Kottarakkara", KeralaDistrict.KOLLAM, "691506", 9.0005, 76.7712),
        // Pathanamthitta
        KeralaLocality("pta_thiruvalla", "Thiruvalla", KeralaDistrict.PATHANAMTHITTA, "689101", 9.3853, 76.5750),
        KeralaLocality("pta_adoor", "Adoor", KeralaDistrict.PATHANAMTHITTA, "691523", 9.1528, 76.7356),
        KeralaLocality("pta_town", "Pathanamthitta Town", KeralaDistrict.PATHANAMTHITTA, "689645", 9.2648, 76.7870),
        // Alappuzha
        KeralaLocality("alp_mullakkal", "Mullakkal", KeralaDistrict.ALAPPUZHA, "688011", 9.4981, 76.3388, listOf("Alleppey", "Alappuzha Town")),
        KeralaLocality("alp_cherthala", "Cherthala", KeralaDistrict.ALAPPUZHA, "688524", 9.6836, 76.3358),
        KeralaLocality("alp_kayamkulam", "Kayamkulam", KeralaDistrict.ALAPPUZHA, "690502", 9.1748, 76.5015),
        // Kottayam
        KeralaLocality("ktm_kanjikuzhy", "Kanjikuzhy", KeralaDistrict.KOTTAYAM, "686004", 9.5865, 76.5444, listOf("Kottayam Town")),
        KeralaLocality("ktm_pala", "Pala", KeralaDistrict.KOTTAYAM, "686575", 9.7138, 76.6828),
        KeralaLocality("ktm_changanassery", "Changanassery", KeralaDistrict.KOTTAYAM, "686101", 9.4426, 76.5364),
        // Idukki
        KeralaLocality("idk_thodupuzha", "Thodupuzha", KeralaDistrict.IDUKKI, "685584", 9.8959, 76.7184),
        KeralaLocality("idk_munnar", "Munnar", KeralaDistrict.IDUKKI, "685612", 10.0889, 77.0595, listOf("Tea Hills")),
        KeralaLocality("idk_kattappana", "Kattappana", KeralaDistrict.IDUKKI, "685508", 9.7568, 77.1157),
        // Ernakulam
        KeralaLocality("ekm_edappally", "Edappally", KeralaDistrict.ERNAKULAM, "682024", 10.0261, 76.3125, listOf("Kochi", "Cochin")),
        KeralaLocality("ekm_kakkanad", "Kakkanad", KeralaDistrict.ERNAKULAM, "682030", 10.0159, 76.3419, listOf("Kochi", "Infopark")),
        KeralaLocality("ekm_fort_kochi", "Fort Kochi", KeralaDistrict.ERNAKULAM, "682001", 9.9658, 76.2421, listOf("Kochi", "Cochin")),
        KeralaLocality("ekm_aluva", "Aluva", KeralaDistrict.ERNAKULAM, "683101", 10.1004, 76.3570, listOf("Kochi")),
        KeralaLocality("ekm_vyttila", "Vyttila", KeralaDistrict.ERNAKULAM, "682019", 9.9679, 76.3183, listOf("Kochi", "Ernakulam")),
        // Thrissur
        KeralaLocality("tsr_round", "Swaraj Round", KeralaDistrict.THRISSUR, "680001", 10.5276, 76.2144, listOf("Trichur", "Thrissur Town")),
        KeralaLocality("tsr_irinjalakuda", "Irinjalakuda", KeralaDistrict.THRISSUR, "680121", 10.3456, 76.2156),
        KeralaLocality("tsr_chalakudy", "Chalakudy", KeralaDistrict.THRISSUR, "680307", 10.3071, 76.3324),
        // Palakkad
        KeralaLocality("pkd_kalpathy", "Kalpathy", KeralaDistrict.PALAKKAD, "678003", 10.7885, 76.6476, listOf("Palghat", "Palakkad Town")),
        KeralaLocality("pkd_ottapalam", "Ottapalam", KeralaDistrict.PALAKKAD, "679101", 10.7729, 76.3774),
        // Malappuram
        KeralaLocality("mlp_manjeri", "Manjeri", KeralaDistrict.MALAPPURAM, "676121", 11.1202, 76.1199),
        KeralaLocality("mlp_tirur", "Tirur", KeralaDistrict.MALAPPURAM, "676101", 10.9167, 75.9245),
        KeralaLocality("mlp_kottakkal", "Kottakkal", KeralaDistrict.MALAPPURAM, "676503", 11.0014, 76.0049),
        // Kozhikode
        KeralaLocality("kkd_mavoor_road", "Mavoor Road", KeralaDistrict.KOZHIKODE, "673004", 11.2588, 75.7804, listOf("Calicut", "Kozhikode Town")),
        KeralaLocality("kkd_nadakkavu", "Nadakkavu", KeralaDistrict.KOZHIKODE, "673011", 11.2738, 75.7745, listOf("Calicut")),
        KeralaLocality("kkd_vadakara", "Vadakara", KeralaDistrict.KOZHIKODE, "673101", 11.6012, 75.5917),
        // Wayanad
        KeralaLocality("wyd_kalpetta", "Kalpetta", KeralaDistrict.WAYANAD, "673121", 11.6103, 76.0828),
        KeralaLocality("wyd_sulthan_bathery", "Sulthan Bathery", KeralaDistrict.WAYANAD, "673592", 11.6634, 76.2570),
        // Kannur
        KeralaLocality("knr_fort_road", "Fort Road", KeralaDistrict.KANNUR, "670001", 11.8745, 75.3704, listOf("Cannanore", "Kannur Town")),
        KeralaLocality("knr_thalassery", "Thalassery", KeralaDistrict.KANNUR, "670101", 11.7491, 75.4890),
        // Kasaragod
        KeralaLocality("ksd_vidyanagar", "Vidyanagar", KeralaDistrict.KASARAGOD, "671123", 12.5125, 74.9896, listOf("Kasaragod Town")),
        KeralaLocality("ksd_kanhangad", "Kanhangad", KeralaDistrict.KASARAGOD, "671315", 12.3314, 75.0919)
    )

    val defaultCustomerLocation = CustomerLocation(
        label = "Edappally, Ernakulam",
        locality = "Edappally",
        district = "Ernakulam",
        pinCode = "682024",
        latitude = 10.0261,
        longitude = 76.3125,
        source = LocationSource.MANUAL
    )

    fun isWithinKeralaBounds(lat: Double, lng: Double): Boolean {
        return lat in 8.15..12.85 && lng in 74.75..77.55
    }

    fun nearestLocality(lat: Double, lng: Double): KeralaLocality {
        return allLocalities.minByOrNull {
            HaversineDistance.distanceKm(lat, lng, it.latitude, it.longitude)
        } ?: allLocalities.first()
    }
}
