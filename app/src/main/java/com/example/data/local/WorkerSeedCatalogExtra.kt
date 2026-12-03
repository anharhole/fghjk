package com.example.data.local

import com.example.model.AvailabilityStatus
import com.example.model.KeralaDistrict
import com.example.model.PricingMethod
import com.example.model.ServiceCategoryGroup
import com.example.model.WorkerProfile

object WorkerSeedCatalogExtra {
    val additionalWorkers: List<WorkerProfile> = listOf(
        WorkerProfile(
            id = "kl_ekm_33", name = "Vineeth Mohan", profession = "Electrician & Solar Tech",
            categoryGroup = ServiceCategoryGroup.HOME_SERVICES,
            subcategories = listOf("Electricians"),
            specialisations = listOf("Roof Solar Inverter", "DB Wiring", "Pump Auto-Cutoff"),
            description = "Sample profile: Residential electrician covering Palarivattom and Edappally for wiring and inverter checks.",
            experienceYears = 8, locality = "Edappally", district = KeralaDistrict.ERNAKULAM, pinCode = "682024",
            latitude = 10.0218, longitude = 76.3075, startingPriceInr = 189, pricingMethod = PricingMethod.INSPECTION_CHARGE,
            labourChargesInr = 189, materialChargesInr = 0, transportChargesInr = 0, additionalChargesInr = 0,
            availability = AvailabilityStatus.AVAILABLE_TODAY, sampleRating = 4.7, sampleReviewCount = 19,
            sampleReviews = listOf("Sample review: Budget-friendly ₹189 inspection charge."),
            servicesOffered = listOf("Wiring check", "Switchboard repair", "Fan install"),
            estimatedDuration = "45–60 mins", avatarSeed = 133, isEmergencyEligible = true
        ),
        WorkerProfile(
            id = "kl_ekm_34", name = "Prakash Pillai", profession = "Master Plumber",
            categoryGroup = ServiceCategoryGroup.HOME_SERVICES,
            subcategories = listOf("Plumbers", "Plumbing Contractors"),
            specialisations = listOf("Bathroom Leakage", "Water Heater", "Pressure Pump"),
            description = "Sample profile: Experienced plumber across Kakkanad and Vazhakkala with transparent spare pricing.",
            experienceYears = 13, locality = "Kakkanad", district = KeralaDistrict.ERNAKULAM, pinCode = "682030",
            latitude = 10.0132, longitude = 76.3340, startingPriceInr = 199, pricingMethod = PricingMethod.INSPECTION_CHARGE,
            labourChargesInr = 199, materialChargesInr = 0, transportChargesInr = 0, additionalChargesInr = 0,
            availability = AvailabilityStatus.AVAILABLE_TODAY, sampleRating = 4.9, sampleReviewCount = 35,
            sampleReviews = listOf("Sample review: Fixed bathroom seepage neatly."),
            servicesOffered = listOf("Leak repair", "Geyser plumbing", "Flush cistern"),
            estimatedDuration = "1 hr", avatarSeed = 134, isEmergencyEligible = true
        ),
        WorkerProfile(
            id = "kl_ekm_35", name = "Salim P A", profession = "Refrigerator & Microwave Tech",
            categoryGroup = ServiceCategoryGroup.APPLIANCE_SERVICES,
            subcategories = listOf("Refrigerator Repair", "Microwave Repair", "Kitchen Appliance Repair"),
            specialisations = listOf("Frost-Free Fridge", "Convection Oven", "Gas Chimney"),
            description = "Sample profile: Component repair for refrigerators, microwave ovens, and kitchen chimneys in Vyttila.",
            experienceYears = 10, locality = "Vyttila", district = KeralaDistrict.ERNAKULAM, pinCode = "682019",
            latitude = 9.9660, longitude = 76.3230, startingPriceInr = 249, pricingMethod = PricingMethod.INSPECTION_CHARGE,
            labourChargesInr = 249, materialChargesInr = 0, transportChargesInr = 0, additionalChargesInr = 0,
            availability = AvailabilityStatus.AVAILABLE_TODAY, sampleRating = 4.8, sampleReviewCount = 27,
            sampleReviews = listOf("Sample review: Fixed microwave touchpad in 40 mins."),
            servicesOffered = listOf("Fridge cooling fix", "Microwave magnetron", "Chimney motor"),
            estimatedDuration = "1 hr", avatarSeed = 135, isEmergencyEligible = true
        ),
        WorkerProfile(
            id = "kl_ekm_36", name = "Babu Raj", profession = "Concrete & Construction Helper",
            categoryGroup = ServiceCategoryGroup.CONSTRUCTION_LABOUR,
            subcategories = listOf("Construction Workers", "Concrete Workers", "General Helpers"),
            specialisations = listOf("Slab Patching", "Interlock Repair", "Site Labour"),
            description = "Sample profile: Experienced construction and concrete worker available for daily residential maintenance.",
            experienceYears = 14, locality = "Edappally", district = KeralaDistrict.ERNAKULAM, pinCode = "682024",
            latitude = 10.0320, longitude = 76.3145, startingPriceInr = 750, pricingMethod = PricingMethod.DAILY,
            labourChargesInr = 750, materialChargesInr = 0, transportChargesInr = 0, additionalChargesInr = 0,
            availability = AvailabilityStatus.AVAILABLE_TODAY, sampleRating = 4.7, sampleReviewCount = 24,
            sampleReviews = listOf("Sample review: Solid compound wall plastering."),
            servicesOffered = listOf("Compound wall repair", "Concrete patch", "Material shifting"),
            estimatedDuration = "Full day", avatarSeed = 136
        ),
        WorkerProfile(
            id = "kl_ekm_37", name = "Shameena Beevi", profession = "Household & Laundry Helper",
            categoryGroup = ServiceCategoryGroup.DAILY_NEEDS,
            subcategories = listOf("Laundry", "Household Assistance", "House Cleaning"),
            specialisations = listOf("Wash & Steam Iron", "Kitchen Organising", "Curtain Wash"),
            description = "Sample profile: Dependable household assistance and laundry pickup around Edappally and Kalamassery.",
            experienceYears = 7, locality = "Edappally", district = KeralaDistrict.ERNAKULAM, pinCode = "682024",
            latitude = 10.0258, longitude = 76.3175, startingPriceInr = 149, pricingMethod = PricingMethod.PER_UNIT,
            labourChargesInr = 149, materialChargesInr = 0, transportChargesInr = 0, additionalChargesInr = 0,
            availability = AvailabilityStatus.AVAILABLE_TODAY, sampleRating = 4.9, sampleReviewCount = 30,
            sampleReviews = listOf("Sample review: Crisp linen delivery on time."),
            servicesOffered = listOf("Steam ironing", "Weekly laundry", "Pantry organising"),
            estimatedDuration = "2–4 hrs", avatarSeed = 137
        ),
        WorkerProfile(
            id = "kl_ekm_38", name = "Gokul Krishna", profession = "Car Cleaning & Two-Wheeler Care",
            categoryGroup = ServiceCategoryGroup.VEHICLE_SERVICES,
            subcategories = listOf("Car Cleaning", "Vehicle Washing", "Two-Wheeler Mechanics"),
            specialisations = listOf("Waterless Car Wash", "Interior Sanitize", "Chain & Oil Service"),
            description = "Sample profile: Eco-friendly doorstep car detailing and two-wheeler tune-ups in Kakkanad.",
            experienceYears = 5, locality = "Kakkanad", district = KeralaDistrict.ERNAKULAM, pinCode = "682030",
            latitude = 10.0168, longitude = 76.3482, startingPriceInr = 299, pricingMethod = PricingMethod.FIXED,
            labourChargesInr = 249, materialChargesInr = 50, transportChargesInr = 0, additionalChargesInr = 0,
            availability = AvailabilityStatus.AVAILABLE_TODAY, sampleRating = 4.8, sampleReviewCount = 26,
            sampleReviews = listOf("Sample review: Apartment basement car wash was spotless."),
            servicesOffered = listOf("Doorstep car wash", "Interior vacuum", "Bike chain tune"),
            estimatedDuration = "1 hr", avatarSeed = 138
        ),
        WorkerProfile(
            id = "kl_ekm_39", name = "Gayathri Menon", profession = "Home Salon & Hair Stylist",
            categoryGroup = ServiceCategoryGroup.BEAUTY_PERSONAL,
            subcategories = listOf("Hair Stylists", "Home Salon Services", "Beauticians"),
            specialisations = listOf("Layer Haircut", "Head Massage", "Pedicure at Home"),
            description = "Sample profile: Certified hair stylist offering hygienic home salon sessions in Edappally.",
            experienceYears = 6, locality = "Edappally", district = KeralaDistrict.ERNAKULAM, pinCode = "682024",
            latitude = 10.0249, longitude = 76.3130, startingPriceInr = 399, pricingMethod = PricingMethod.FIXED,
            labourChargesInr = 349, materialChargesInr = 50, transportChargesInr = 0, additionalChargesInr = 0,
            availability = AvailabilityStatus.AVAILABLE_TODAY, sampleRating = 4.9, sampleReviewCount = 31,
            sampleReviews = listOf("Sample review: Relaxing oil massage and neat haircut."),
            servicesOffered = listOf("Haircut & blowdry", "Spa facial", "Manicure & pedicure"),
            estimatedDuration = "1–1.5 hrs", avatarSeed = 139
        ),
        WorkerProfile(
            id = "kl_ekm_40", name = "Abhilash V", profession = "Computer & Coding Tutor",
            categoryGroup = ServiceCategoryGroup.EDUCATION,
            subcategories = listOf("Computer Tutors", "Skill Trainers", "Home Tutors"),
            specialisations = listOf("Python & Web Basics", "MS Excel", "School Computer Science"),
            description = "Sample profile: Practical weekend and evening coding & Excel coach in Edappally.",
            experienceYears = 7, locality = "Edappally", district = KeralaDistrict.ERNAKULAM, pinCode = "682024",
            latitude = 10.0291, longitude = 76.3112, startingPriceInr = 450, pricingMethod = PricingMethod.HOURLY,
            labourChargesInr = 450, materialChargesInr = 0, transportChargesInr = 0, additionalChargesInr = 0,
            availability = AvailabilityStatus.AVAILABLE_TOMORROW, sampleRating = 4.8, sampleReviewCount = 21,
            sampleReviews = listOf("Sample review: Built first Python project in 4 sessions."),
            servicesOffered = listOf("Python tutoring", "Excel automation", "CBSE CS prep"),
            estimatedDuration = "1 hr/session", avatarSeed = 140
        ),
        WorkerProfile(
            id = "kl_tvm_09", name = "Reshma Nair", profession = "Electrician & Water Purifier",
            categoryGroup = ServiceCategoryGroup.APPLIANCE_SERVICES,
            subcategories = listOf("Water Purifier Repair", "Microwave Repair", "Electricians"),
            specialisations = listOf("RO Filter Care", "Induction Cooker", "Safety Breakers"),
            description = "Sample profile: Trained female home technician handling purifiers, kitchen appliances, and electrical checks in Pattom.",
            experienceYears = 6, locality = "Pattom", district = KeralaDistrict.THIRUVANANTHAPURAM, pinCode = "695004",
            latitude = 8.5180, longitude = 76.9410, startingPriceInr = 249, pricingMethod = PricingMethod.INSPECTION_CHARGE,
            labourChargesInr = 249, materialChargesInr = 0, transportChargesInr = 0, additionalChargesInr = 0,
            availability = AvailabilityStatus.AVAILABLE_TODAY, sampleRating = 4.9, sampleReviewCount = 29,
            sampleReviews = listOf("Sample review: Very reassuring for elderly parents at home."),
            servicesOffered = listOf("RO servicing", "Induction hob fix", "Switchboard check"),
            estimatedDuration = "1 hr", avatarSeed = 209, demoBadges = listOf("Sample Women Tech"), isLocalTalentFeatured = true, isEmergencyEligible = true
        ),
        WorkerProfile(
            id = "kl_tvm_10", name = "Sajith Kumar P", profession = "Mason, Welder & Painter",
            categoryGroup = ServiceCategoryGroup.CONSTRUCTION_LABOUR,
            subcategories = listOf("Masons", "Welders", "Painters", "General Helpers"),
            specialisations = listOf("Boundary Wall", "Gate Repair", "Exterior Repaint"),
            description = "Sample profile: Handles small masonry, welding, and home repainting jobs in Kazhakkoottam.",
            experienceYears = 12, locality = "Kazhakkoottam", district = KeralaDistrict.THIRUVANANTHAPURAM, pinCode = "695582",
            latitude = 8.5670, longitude = 76.8755, startingPriceInr = 750, pricingMethod = PricingMethod.DAILY,
            labourChargesInr = 750, materialChargesInr = 0, transportChargesInr = 0, additionalChargesInr = 0,
            availability = AvailabilityStatus.AVAILABLE_TOMORROW, sampleRating = 4.7, sampleReviewCount = 18,
            sampleReviews = listOf("Sample review: Neat tile repair in balcony."),
            servicesOffered = listOf("Tile patching", "Gate welding", "Wall repaint"),
            estimatedDuration = "Full day", avatarSeed = 210
        ),
        WorkerProfile(
            id = "kl_kkd_06", name = "Latha Vijayan", profession = "Home Cleaning & Tailoring",
            categoryGroup = ServiceCategoryGroup.DAILY_NEEDS,
            subcategories = listOf("Tailoring", "House Cleaning", "Deep Cleaning", "Laundry"),
            specialisations = listOf("Kitchen Deep Clean", "Alterations", "Ironing"),
            description = "Sample profile: Reliable home cleaning and tailoring support around Mavoor Road, Kozhikode.",
            experienceYears = 9, locality = "Mavoor Road", district = KeralaDistrict.KOZHIKODE, pinCode = "673004",
            latitude = 11.2602, longitude = 75.7835, startingPriceInr = 199, pricingMethod = PricingMethod.PER_UNIT,
            labourChargesInr = 199, materialChargesInr = 0, transportChargesInr = 0, additionalChargesInr = 0,
            availability = AvailabilityStatus.AVAILABLE_TODAY, sampleRating = 4.8, sampleReviewCount = 24,
            sampleReviews = listOf("Sample review: Thorough kitchen and wardrobe cleaning."),
            servicesOffered = listOf("Home cleaning", "Blouse alteration", "Laundry press"),
            estimatedDuration = "2–3 hrs", avatarSeed = 306
        ),
        WorkerProfile(
            id = "kl_tsr_05", name = "Meenakshi Menon", profession = "Bridal Makeup & Beautician",
            categoryGroup = ServiceCategoryGroup.BEAUTY_PERSONAL,
            subcategories = listOf("Beauticians", "Makeup Artists", "Mehendi Artists"),
            specialisations = listOf("Temple Wedding Look", "Natural Skin Prep", "Henna"),
            description = "Sample profile: Home-visit bridal artist and beautician near Swaraj Round, Thrissur.",
            experienceYears = 8, locality = "Swaraj Round", district = KeralaDistrict.THRISSUR, pinCode = "680001",
            latitude = 10.5265, longitude = 76.2165, startingPriceInr = 499, pricingMethod = PricingMethod.FIXED,
            labourChargesInr = 449, materialChargesInr = 50, transportChargesInr = 0, additionalChargesInr = 0,
            availability = AvailabilityStatus.AVAILABLE_TODAY, sampleRating = 4.9, sampleReviewCount = 31,
            sampleReviews = listOf("Sample review: Very calm and hygienic kit."),
            servicesOffered = listOf("Facial & cleanup", "Saree draping", "Bridal henna"),
            estimatedDuration = "1.5 hrs", avatarSeed = 405
        )
    ).map { it.copy(photoUri = WorkerPhotoCatalog.getPhotoForId(it.id)) }
}
