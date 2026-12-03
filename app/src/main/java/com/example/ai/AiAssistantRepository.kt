package com.example.ai

import android.graphics.Bitmap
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
        imageBitmap: Bitmap?,
        selectedMode: String,
        selectedLanguage: String,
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
                    "Availability=${w.availability.label} | Exp=${w.experienceYears} yrs | Rating=${w.sampleRating}"
            }
        }

        val categoriesSummary = ServiceCatalog.allSubcategories
            .groupBy { it.group.title }
            .entries
            .joinToString("\n") { (group, subs) ->
                "$group: ${subs.joinToString(", ") { "${it.name} (~₹${it.illustrativePriceInr})" }}"
            }

        val modeInstructions = when (selectedMode) {
            "Fix My Problem" -> "Mode: COCO Vision & Fix My Problem. Analyze any uploaded photo for appliance/household damage, identify symptoms, recommend suitable service categories, and suggest safety precautions."
            "Find Nearby" -> "Mode: COCO Smart Finder. Match user requests strictly with nearby workers from the database, calculating distances and comparing prices."
            "Smart Estimate" -> "Mode: COCO Price Intelligence. Compare quotations, separate labour and material charges, and estimate reasonable budgets in ₹."
            "Learning Mode" -> "Mode: COCO Learning Mode. Provide expert educational tutoring in math, science, programming, and Kerala knowledge with step-by-step clarity."
            "HomeCare Planner" -> "Mode: COCO HomeCare Planner. Create maintenance schedules, reminders for AC/plumbing/electrical, and seasonal checklist items."
            "Project Planner" -> "Mode: COCO Project Planner. Break home renovation or repair projects into sequential tasks, required professions, and material estimates."
            "Language Bridge" -> "Mode: COCO Language Bridge. Respond in requested language ($selectedLanguage: English, Malayalam, or Hindi) while keeping technical service terms accurate."
            "Booking Companion" -> "Mode: COCO Booking Companion. Guide the user step-by-step through selecting a professional, verifying availability, confirming booking details, and generating booking references."
            else -> "Mode: Standard COCO AI Assistant."
        }

        val imageAttachedText = if (imageBitmap != null) {
            "\n[ATTACHED IMAGE: User has uploaded a photograph for visual diagnosis and appliance analysis.]"
        } else {
            ""
        }

        val prompt = """
            You are COCO AI 5.0 ULTIMATE, the advanced AI Service Assistant for KERA LOCAL ("Your Neighbourhood, Your Professionals").
            Response Language: $selectedLanguage (Translate or adapt tone accordingly while keeping main interface in English).
            
            $modeInstructions
            $imageAttachedText
            
            CUSTOMER CONTEXT:
            - Selected Location: ${customerLocation.label} (${customerLocation.locality}, ${customerLocation.district}, PIN ${customerLocation.pinCode})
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
            4. If no matching worker exists in the $radiusKm km list above, explicitly say no matching worker was found within $radiusKm km and suggest expanding search radius.
            5. NEVER pretend to have booked a service directly—guide the user to tap a worker or open booking confirmation.
            6. Help customer diagnose common household issues safely, estimate sensible budgets in ₹, and explain booking statuses.
            
            USER MESSAGE:
            $userQuery
        """.trimIndent()

        return model.generateContentStream(prompt).map { chunk -> chunk.text.orEmpty() }
    }
}
