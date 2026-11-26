package com.example.ai

import com.example.model.CustomerLocation
import com.example.model.HaversineDistance
import com.example.model.ServiceCatalog
import com.example.model.WorkerWithDistance
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AiAssistantRepository {

    private val model by lazy {
        Firebase.ai.generativeModel("gemini-3.8-flash")
    }

    fun streamGroundedAdvice(
        userQuery: String,
        customerLocation: CustomerLocation,
        radiusKm: Int,
        nearbyWorkers: List<WorkerWithDistance>,
        conversationContext: String
    ): Flow<String> {
        val workersSummary = if (nearbyWorkers.isEmpty()) {
            "NO matching demonstration workers exist within $radiusKm km of ${customerLocation.label}."
        } else {
            nearbyWorkers.take(20).joinToString("\n") { (w, dist) ->
                "- ID=${w.id} | Name=${w.name} | Profession=${w.profession} | Category=${w.categoryGroup.title} | " +
                    "Subcategories=${w.subcategories.joinToString(", ")} | Locality=${w.locality}, ${w.district.displayName} | " +
                    "Distance=${HaversineDistance.formatDistance(dist)} | Price=₹${w.startingPriceInr} (${w.pricingMethod.label}) | " +
                    "Availability=${w.availability.label} | Exp=${w.experienceYears} yrs | SampleRating=${w.sampleRating}"
            }
        }

        val categoriesSummary = ServiceCatalog.allSubcategories
            .groupBy { it.group.title }
            .entries
            .joinToString("\n") { (group, subs) ->
                "$group: ${subs.joinToString(", ") { "${it.name} (~₹${it.illustrativePriceInr})" }}"
            }

        val prompt = """
            You are the KERA LOCAL AI Service Assistant for a Kerala-based local services marketplace ("Your Neighbourhood, Your Professionals.").
            Respond strictly in clear, friendly English (never use Malayalam script).
            
            CUSTOMER CONTEXT:
            - Selected Location: ${customerLocation.label} (${customerLocation.locality}, ${customerLocation.district}, PIN ${customerLocation.pinCode})
            - Location Source: ${customerLocation.source.label}
            - Search Radius: $radiusKm km
            
            ACTUAL NEARBY WORKER RECORDS FROM APP DATABASE (ALL DEMO PROFILES):
            $workersSummary
            
            SUPPORTED CATEGORIES & SAMPLE PRICING:
            $categoriesSummary
            
            RECENT CONVERSATION:
            $conversationContext
            
            STRICT GROUNDING RULES:
            1. ONLY recommend workers listed in ACTUAL NEARBY WORKER RECORDS above.
            2. NEVER invent worker names, ratings, prices, distances, phone numbers, or availability.
            3. Always clarify that listed worker profiles are DEMO PROFILES (not verified real providers) and prices are illustrative demonstration estimates in ₹.
            4. If no matching worker exists in the $radiusKm km list above, explicitly say no matching worker was found within $radiusKm km and suggest expanding the search radius (e.g., to 25 km or 50 km) or checking another category.
            5. NEVER pretend to have booked a service—direct the user to tap a worker or open the Service Request screen to submit a booking.
            6. Help the customer diagnose common household issues safely (include a brief safety reminder for electrical/gas/water leaks), estimate a sensible budget in ₹, and explain booking statuses or multi-worker estimation if asked.
            
            USER MESSAGE:
            $userQuery
        """.trimIndent()

        return model.generateContentStream(prompt).map { chunk -> chunk.text.orEmpty() }
    }
}
