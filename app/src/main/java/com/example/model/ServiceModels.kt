package com.example.model

enum class ServiceCategoryGroup(
    val title: String,
    val subtitle: String,
    val startingFromInr: Int
) {
    HOME_SERVICES("Home Services", "Electrical, plumbing, carpentry & upkeep", 199),
    APPLIANCE_SERVICES("Appliance Services", "AC, fridge, washer, TV & purifier care", 249),
    CONSTRUCTION_LABOUR("Construction & Labour", "Masons, helpers, welders & interiors", 600),
    VEHICLE_SERVICES("Vehicle Services", "Drivers, car wash & two-wheeler care", 249),
    BEAUTY_PERSONAL("Beauty & Personal", "Hair, bridal makeup, mehendi & home salon", 399),
    EVENTS("Events", "Photography, catering, stage decor & lighting", 1500),
    EDUCATION("Education", "Home tutors, music, coding & art classes", 350),
    DAILY_NEEDS("Daily Needs", "Laundry, tailoring, delivery & home help", 149)
}

data class ServiceSubcategory(
    val id: String,
    val name: String,
    val group: ServiceCategoryGroup,
    val illustrativePriceInr: Int,
    val pricingMethod: PricingMethod,
    val estimatedDuration: String,
    val keywords: List<String> = emptyList(),
    val isUrgentEligible: Boolean = false
)

enum class PricingMethod(val label: String, val unitSuffix: String) {
    FIXED("Fixed price", ""),
    HOURLY("Hourly price", "/hr"),
    DAILY("Daily price", "/day"),
    PER_UNIT("Per-unit price", "/unit"),
    INSPECTION_CHARGE("Inspection charge", " visit"),
    CUSTOM_QUOTATION("Custom quotation", " quote")
}

enum class AvailabilityStatus(val label: String, val priorityOrder: Int) {
    AVAILABLE_TODAY("Available Today", 0),
    AVAILABLE_TOMORROW("Available Tomorrow", 1),
    NEXT_2_DAYS("Within 2 Days", 2),
    WEEKEND_ONLY("Weekends", 3),
    ON_REQUEST("By Appointment", 4)
}

enum class BookingStatus(val label: String, val stepIndex: Int) {
    REQUEST_SUBMITTED("Request Submitted", 0),
    PROVIDER_NOTIFIED("Provider Notified", 1),
    PROVIDER_ACCEPTED("Provider Accepted", 2),
    QUOTATION_RECEIVED("Quotation Received", 3),
    CUSTOMER_APPROVED("Customer Approval", 4),
    BOOKING_CONFIRMED("Booking Confirmed", 5),
    IN_PROGRESS("Service In Progress", 6),
    COMPLETED("Service Completed", 7),
    CANCELLED("Cancelled", -1)
}

enum class WorkerSortOption(val label: String) {
    NEAREST("Nearest worker"),
    LOWEST_PRICE("Lowest price"),
    HIGHEST_RATING("Highest sample rating"),
    MOST_EXPERIENCED("Most experienced"),
    EARLIEST_AVAILABILITY("Earliest availability")
}

data class PriceBreakdown(
    val startingPriceInr: Int,
    val labourChargesInr: Int,
    val materialChargesInr: Int,
    val transportChargesInr: Int,
    val additionalChargesInr: Int
) {
    val estimatedTotalInr: Int
        get() = labourChargesInr + materialChargesInr + transportChargesInr + additionalChargesInr
}

data class WorkerProfile(
    val id: String,
    val name: String,
    val profession: String,
    val categoryGroup: ServiceCategoryGroup,
    val subcategories: List<String>,
    val specialisations: List<String>,
    val description: String,
    val experienceYears: Int,
    val locality: String,
    val district: KeralaDistrict,
    val pinCode: String,
    val latitude: Double,
    val longitude: Double,
    val startingPriceInr: Int,
    val pricingMethod: PricingMethod,
    val labourChargesInr: Int,
    val materialChargesInr: Int,
    val transportChargesInr: Int,
    val additionalChargesInr: Int,
    val availability: AvailabilityStatus,
    val sampleRating: Double,
    val sampleReviewCount: Int,
    val sampleReviews: List<String>,
    val servicesOffered: List<String>,
    val estimatedDuration: String,
    val avatarSeed: Int,
    val photoUri: String? = null,
    val demoBadges: List<String> = emptyList(),
    val isLocalTalentFeatured: Boolean = false,
    val isEmergencyEligible: Boolean = false,
    val isDemoProfile: Boolean = true
) {
    val priceBreakdown: PriceBreakdown
        get() = PriceBreakdown(
            startingPriceInr = startingPriceInr,
            labourChargesInr = labourChargesInr,
            materialChargesInr = materialChargesInr,
            transportChargesInr = transportChargesInr,
            additionalChargesInr = additionalChargesInr
        )
}

data class WorkerWithDistance(
    val worker: WorkerProfile,
    val distanceKm: Double
)

object ServiceCatalog {
    val allSubcategories: List<ServiceSubcategory> = listOf(
        // Home Services (10)
        ServiceSubcategory("hs_electricians", "Electricians", ServiceCategoryGroup.HOME_SERVICES, 199, PricingMethod.INSPECTION_CHARGE, "45–90 mins", listOf("wiring", "fuse", "mcb", "fan", "light", "switch", "inverter"), true),
        ServiceSubcategory("hs_plumbers", "Plumbers", ServiceCategoryGroup.HOME_SERVICES, 199, PricingMethod.INSPECTION_CHARGE, "45–90 mins", listOf("pipe", "tap", "leak", "motor", "tank", "bathroom", "sink"), true),
        ServiceSubcategory("hs_carpenters", "Carpenters", ServiceCategoryGroup.HOME_SERVICES, 299, PricingMethod.INSPECTION_CHARGE, "1–3 hrs", listOf("wood", "door", "lock", "furniture", "cupboard", "hinge")),
        ServiceSubcategory("hs_painters", "Painters", ServiceCategoryGroup.HOME_SERVICES, 750, PricingMethod.CUSTOM_QUOTATION, "1–3 days", listOf("wall", "putty", "emulsion", "exterior", "primer")),
        ServiceSubcategory("hs_house_cleaning", "House Cleaning", ServiceCategoryGroup.HOME_SERVICES, 499, PricingMethod.FIXED, "2–4 hrs", listOf("sweep", "mop", "dust", "kitchen", "room")),
        ServiceSubcategory("hs_deep_cleaning", "Deep Cleaning", ServiceCategoryGroup.HOME_SERVICES, 1499, PricingMethod.FIXED, "4–6 hrs", listOf("sanitize", "bathroom", "sofa", "scrub", "full home")),
        ServiceSubcategory("hs_pest_control", "Pest Control", ServiceCategoryGroup.HOME_SERVICES, 899, PricingMethod.FIXED, "1–2 hrs", listOf("termite", "cockroach", "ant", "mosquito", "spray")),
        ServiceSubcategory("hs_gardening", "Gardening", ServiceCategoryGroup.HOME_SERVICES, 450, PricingMethod.DAILY, "2–5 hrs", listOf("lawn", "coconut", "trimming", "plants", "yard")),
        ServiceSubcategory("hs_roofing", "Roofing", ServiceCategoryGroup.HOME_SERVICES, 1200, PricingMethod.CUSTOM_QUOTATION, "1–2 days", listOf("truss", "sheet", "tile", "terrace", "shed")),
        ServiceSubcategory("hs_waterproofing", "Waterproofing", ServiceCategoryGroup.HOME_SERVICES, 950, PricingMethod.CUSTOM_QUOTATION, "4–8 hrs", listOf("terrace", "leakage", "dampness", "sealing", "coating")),

        // Appliance Services (9)
        ServiceSubcategory("ap_ac_install", "AC Installation", ServiceCategoryGroup.APPLIANCE_SERVICES, 1199, PricingMethod.FIXED, "2–3 hrs", listOf("split ac", "window ac", "mounting", "piping")),
        ServiceSubcategory("ap_ac_repair", "AC Repair", ServiceCategoryGroup.APPLIANCE_SERVICES, 299, PricingMethod.INSPECTION_CHARGE, "1–2 hrs", listOf("cooling", "gas", "compressor", "pcb", "air conditioner"), true),
        ServiceSubcategory("ap_ac_servicing", "AC Servicing", ServiceCategoryGroup.APPLIANCE_SERVICES, 499, PricingMethod.FIXED, "1 hr", listOf("jet wash", "filter", "cleaning", "maintenance")),
        ServiceSubcategory("ap_fridge", "Refrigerator Repair", ServiceCategoryGroup.APPLIANCE_SERVICES, 249, PricingMethod.INSPECTION_CHARGE, "1–2 hrs", listOf("fridge", "freezer", "thermostat", "cooling"), true),
        ServiceSubcategory("ap_washing", "Washing Machine Repair", ServiceCategoryGroup.APPLIANCE_SERVICES, 249, PricingMethod.INSPECTION_CHARGE, "1–2 hrs", listOf("drum", "spin", "drain", "front load", "top load"), true),
        ServiceSubcategory("ap_tv", "Television Repair", ServiceCategoryGroup.APPLIANCE_SERVICES, 299, PricingMethod.INSPECTION_CHARGE, "1–2 hrs", listOf("led tv", "smart tv", "display", "backlight", "sound")),
        ServiceSubcategory("ap_microwave", "Microwave Repair", ServiceCategoryGroup.APPLIANCE_SERVICES, 249, PricingMethod.INSPECTION_CHARGE, "1 hr", listOf("oven", "magnetron", "heating", "touchpad")),
        ServiceSubcategory("ap_purifier", "Water Purifier Repair", ServiceCategoryGroup.APPLIANCE_SERVICES, 249, PricingMethod.INSPECTION_CHARGE, "45 mins", listOf("ro", "uv", "filter", "membrane", "water")),
        ServiceSubcategory("ap_kitchen", "Kitchen Appliance Repair", ServiceCategoryGroup.APPLIANCE_SERVICES, 199, PricingMethod.INSPECTION_CHARGE, "45–60 mins", listOf("mixer", "grinder", "chimney", "hob", "induction")),

        // Construction and Labour (9)
        ServiceSubcategory("cl_masons", "Masons", ServiceCategoryGroup.CONSTRUCTION_LABOUR, 900, PricingMethod.DAILY, "Full day", listOf("brick", "plaster", "cement", "wall", "tile")),
        ServiceSubcategory("cl_construction", "Construction Workers", ServiceCategoryGroup.CONSTRUCTION_LABOUR, 750, PricingMethod.DAILY, "Full day", listOf("site", "building", "renovation", "labour")),
        ServiceSubcategory("cl_helpers", "General Helpers", ServiceCategoryGroup.CONSTRUCTION_LABOUR, 600, PricingMethod.DAILY, "Full day", listOf("shifting", "loading", "cleaning", "assistance")),
        ServiceSubcategory("cl_tiles", "Tile Workers", ServiceCategoryGroup.CONSTRUCTION_LABOUR, 950, PricingMethod.PER_UNIT, "1–3 days", listOf("granite", "marble", "flooring", "bathroom tile")),
        ServiceSubcategory("cl_welders", "Welders", ServiceCategoryGroup.CONSTRUCTION_LABOUR, 550, PricingMethod.PER_UNIT, "2–4 hrs", listOf("gate", "grill", "steel", "fabrication", "iron")),
        ServiceSubcategory("cl_concrete", "Concrete Workers", ServiceCategoryGroup.CONSTRUCTION_LABOUR, 850, PricingMethod.DAILY, "Full day", listOf("slab", "pillar", "mix", "centering")),
        ServiceSubcategory("cl_building_painters", "Building Painters", ServiceCategoryGroup.CONSTRUCTION_LABOUR, 850, PricingMethod.DAILY, "1–4 days", listOf("exterior", "weather coat", "scaffolding")),
        ServiceSubcategory("cl_plumbing_contractors", "Plumbing Contractors", ServiceCategoryGroup.CONSTRUCTION_LABOUR, 1200, PricingMethod.CUSTOM_QUOTATION, "1–5 days", listOf("new house", "pipeline", "borewell", "sanitary")),
        ServiceSubcategory("cl_interior", "Interior Workers", ServiceCategoryGroup.CONSTRUCTION_LABOUR, 1000, PricingMethod.CUSTOM_QUOTATION, "2–5 days", listOf("gypsum", "false ceiling", "modular", "plywood")),

        // Vehicle Services (6)
        ServiceSubcategory("vs_drivers", "Local Drivers", ServiceCategoryGroup.VEHICLE_SERVICES, 650, PricingMethod.DAILY, "4–12 hrs", listOf("acting driver", "airport", "outstation", "chauffeur")),
        ServiceSubcategory("vs_car_clean", "Car Cleaning", ServiceCategoryGroup.VEHICLE_SERVICES, 349, PricingMethod.FIXED, "1 hr", listOf("interior vacuum", "wax", "foam wash")),
        ServiceSubcategory("vs_two_wheeler", "Two-Wheeler Mechanics", ServiceCategoryGroup.VEHICLE_SERVICES, 249, PricingMethod.INSPECTION_CHARGE, "1 hr", listOf("scooter", "bike", "puncture", "clutch", "battery"), true),
        ServiceSubcategory("vs_car_mech", "Car Mechanics", ServiceCategoryGroup.VEHICLE_SERVICES, 399, PricingMethod.INSPECTION_CHARGE, "1–2 hrs", listOf("breakdown", "battery jumpstart", "brake", "ac"), true),
        ServiceSubcategory("vs_vehicle_wash", "Vehicle Washing", ServiceCategoryGroup.VEHICLE_SERVICES, 249, PricingMethod.FIXED, "45 mins", listOf("pressure wash", "bike wash", "suv wash")),
        ServiceSubcategory("vs_transport", "Local Transport", ServiceCategoryGroup.VEHICLE_SERVICES, 500, PricingMethod.PER_UNIT, "1–3 hrs", listOf("mini truck", "auto", "shifting", "goods")),

        // Beauty and Personal Services (5)
        ServiceSubcategory("bp_hair", "Hair Stylists", ServiceCategoryGroup.BEAUTY_PERSONAL, 399, PricingMethod.FIXED, "45–90 mins", listOf("haircut", "spa", "blowdry", "grooming")),
        ServiceSubcategory("bp_beauticians", "Beauticians", ServiceCategoryGroup.BEAUTY_PERSONAL, 499, PricingMethod.FIXED, "1–2 hrs", listOf("facial", "waxing", "threading", "pedicure")),
        ServiceSubcategory("bp_makeup", "Makeup Artists", ServiceCategoryGroup.BEAUTY_PERSONAL, 2499, PricingMethod.CUSTOM_QUOTATION, "2–4 hrs", listOf("bridal", "party", "saree draping", "hd makeup")),
        ServiceSubcategory("bp_mehendi", "Mehendi Artists", ServiceCategoryGroup.BEAUTY_PERSONAL, 799, PricingMethod.FIXED, "1–3 hrs", listOf("henna", "bridal mehendi", "arabic")),
        ServiceSubcategory("bp_home_salon", "Home Salon Services", ServiceCategoryGroup.BEAUTY_PERSONAL, 599, PricingMethod.FIXED, "1–2 hrs", listOf("manicure", "cleanup", "hair care")),

        // Events (7)
        ServiceSubcategory("ev_photo", "Photographers", ServiceCategoryGroup.EVENTS, 2500, PricingMethod.CUSTOM_QUOTATION, "Half/Full day", listOf("wedding", "birthday", "portrait", "candid")),
        ServiceSubcategory("ev_video", "Videographers", ServiceCategoryGroup.EVENTS, 3000, PricingMethod.CUSTOM_QUOTATION, "Half/Full day", listOf("reels", "4k", "drone", "wedding film")),
        ServiceSubcategory("ev_caterers", "Caterers", ServiceCategoryGroup.EVENTS, 1500, PricingMethod.PER_UNIT, "Event day", listOf("sadya", "biryani", "snacks", "buffet")),
        ServiceSubcategory("ev_decor", "Event Decorators", ServiceCategoryGroup.EVENTS, 2200, PricingMethod.CUSTOM_QUOTATION, "3–6 hrs", listOf("stage", "flowers", "balloon", "mandap")),
        ServiceSubcategory("ev_djs", "DJs", ServiceCategoryGroup.EVENTS, 3500, PricingMethod.FIXED, "4–6 hrs", listOf("sound", "music", "party", "console")),
        ServiceSubcategory("ev_tent", "Tent Services", ServiceCategoryGroup.EVENTS, 1800, PricingMethod.CUSTOM_QUOTATION, "1–2 days", listOf("pandal", "chairs", "tables", "shamiyana")),
        ServiceSubcategory("ev_lighting", "Event Lighting", ServiceCategoryGroup.EVENTS, 1600, PricingMethod.CUSTOM_QUOTATION, "4–8 hrs", listOf("led", "serial lights", "stage light", "generator")),

        // Education (6)
        ServiceSubcategory("ed_home_tutors", "Home Tutors", ServiceCategoryGroup.EDUCATION, 350, PricingMethod.HOURLY, "1 hr/session", listOf("maths", "science", "cbse", "state syllabus")),
        ServiceSubcategory("ed_music", "Music Teachers", ServiceCategoryGroup.EDUCATION, 450, PricingMethod.HOURLY, "1 hr/session", listOf("carnatic", "guitar", "keyboard", "violin")),
        ServiceSubcategory("ed_language", "Language Tutors", ServiceCategoryGroup.EDUCATION, 350, PricingMethod.HOURLY, "1 hr/session", listOf("english", "spoken english", "hindi", "ielts")),
        ServiceSubcategory("ed_computer", "Computer Tutors", ServiceCategoryGroup.EDUCATION, 450, PricingMethod.HOURLY, "1–1.5 hrs", listOf("python", "coding", "excel", "office")),
        ServiceSubcategory("ed_art", "Art Instructors", ServiceCategoryGroup.EDUCATION, 400, PricingMethod.HOURLY, "1 hr/session", listOf("drawing", "mural", "watercolor", "craft")),
        ServiceSubcategory("ed_skill", "Skill Trainers", ServiceCategoryGroup.EDUCATION, 500, PricingMethod.HOURLY, "1–2 hrs", listOf("spoken", "accounting", "tally", "photography")),

        // Daily Needs (5)
        ServiceSubcategory("dn_laundry", "Laundry", ServiceCategoryGroup.DAILY_NEEDS, 149, PricingMethod.PER_UNIT, "24 hrs", listOf("ironing", "dry clean", "wash and fold", "curtains")),
        ServiceSubcategory("dn_tailoring", "Tailoring", ServiceCategoryGroup.DAILY_NEEDS, 199, PricingMethod.PER_UNIT, "1–3 days", listOf("blouse", "alteration", "churidar", "stitching")),
        ServiceSubcategory("dn_garden_assist", "Gardening Assistance", ServiceCategoryGroup.DAILY_NEEDS, 350, PricingMethod.HOURLY, "2–3 hrs", listOf("watering", "weeding", "potting", "compost")),
        ServiceSubcategory("dn_delivery", "Local Delivery", ServiceCategoryGroup.DAILY_NEEDS, 99, PricingMethod.PER_UNIT, "30–60 mins", listOf("parcel", "groceries", "errands", "medicines")),
        ServiceSubcategory("dn_household", "Household Assistance", ServiceCategoryGroup.DAILY_NEEDS, 399, PricingMethod.DAILY, "3–6 hrs", listOf("elder care support", "kitchen prep", "errands", "organizing"))
    )

    fun subcategoriesFor(group: ServiceCategoryGroup): List<ServiceSubcategory> =
        allSubcategories.filter { it.group == group }
}
