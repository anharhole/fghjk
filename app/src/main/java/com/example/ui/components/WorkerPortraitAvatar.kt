package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.ServiceCategoryGroup
import kotlin.math.abs

private val keralaSkinTones = listOf(
    Color(0xFFC6865C),
    Color(0xFFB57248),
    Color(0xFF9C5E3B),
    Color(0xFF834C2F),
    Color(0xFFD29972),
    Color(0xFFA86B46)
)

private val hairShades = listOf(
    Color(0xFF1A1718),
    Color(0xFF231F20),
    Color(0xFF2E282A),
    Color(0xFF3E3A3C) // silver-salt streak base
)

private val backdropPalettes = listOf(
    listOf(Color(0xFF0B4055), Color(0xFF159B82)), // Backwater dusk
    listOf(Color(0xFF087C78), Color(0xFF48B9B0)), // Lagoon teal
    listOf(Color(0xFF155E63), Color(0xFFA6D8C5)), // Munnar mist
    listOf(Color(0xFF07334A), Color(0xFF087C78)), // Deep ocean
    listOf(Color(0xFF2E5A44), Color(0xFF8CC0A8)), // Coconut grove
    listOf(Color(0xFF7D5A44), Color(0xFFE7E4D5))  // Kerala laterite porch
)

private fun isLikelyFemaleName(name: String): Boolean {
    val first = name.trim().split(" ").firstOrNull()?.lowercase() ?: return false
    val femaleNames = setOf(
        "anitha", "meera", "shahana", "lakshmi", "mini", "bindu", "aswathy",
        "shabna", "sujatha", "radha", "molly", "raji", "saritha", "kalyani",
        "jaseela", "sreelatha", "roshni", "fathima", "sreeja", "devika",
        "shameena", "gayathri", "reshma", "latha", "meenakshi", "anjali"
    )
    return femaleNames.contains(first) ||
        first.endsWith("a") || first.endsWith("i") || first.endsWith("y")
}

@Composable
fun WorkerPortraitAvatar(
    name: String,
    avatarSeed: Int,
    categoryGroup: ServiceCategoryGroup,
    photoUri: String?,
    size: Dp = 64.dp,
    showDemoCornerTag: Boolean = true,
    modifier: Modifier = Modifier
) {
    val hash = abs(avatarSeed * 31 + name.hashCode())
    val isFemale = isLikelyFemaleName(name)
    val skin = keralaSkinTones[hash % keralaSkinTones.size]
    val hair = hairShades[(hash / 7) % hairShades.size]
    val hasSaltPepper = (hash % 5 == 0)
    val hasGlasses = (hash % 4 == 1)
    val hasMoustache = !isFemale && (hash % 3 != 2)
    val hasBeard = !isFemale && (hash % 4 == 0 || hash % 4 == 3)
    val hasHeadscarf = isFemale && (name.contains("Shahana") || name.contains("Shabna") || name.contains("Jaseela") || name.contains("Fathima") || name.contains("Shameena"))
    val hasJasmineBun = isFemale && !hasHeadscarf && (hash % 2 == 0)
    val bgColors = backdropPalettes[(hash / 3) % backdropPalettes.size]

    val shirtColor = when (categoryGroup) {
        ServiceCategoryGroup.HOME_SERVICES -> if (hash % 2 == 0) Color(0xFF0B4055) else Color(0xFF087C78)
        ServiceCategoryGroup.APPLIANCE_SERVICES -> Color(0xFF125B7A)
        ServiceCategoryGroup.CONSTRUCTION_LABOUR -> if (hash % 2 == 0) Color(0xFFB4692D) else Color(0xFF4A6B5D)
        ServiceCategoryGroup.VEHICLE_SERVICES -> Color(0xFF284B63)
        ServiceCategoryGroup.BEAUTY_PERSONAL -> Color(0xFF8E3B63)
        ServiceCategoryGroup.EVENTS -> Color(0xFF3E4E88)
        ServiceCategoryGroup.EDUCATION -> Color(0xFF159B82)
        ServiceCategoryGroup.DAILY_NEEDS -> Color(0xFF5D6D37)
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(16.dp))
            .border(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
    ) {
        if (!photoUri.isNullOrBlank()) {
            AsyncImage(
                model = photoUri,
                contentDescription = "Uploaded portrait for $name",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height

                // Authentic Kerala environment backdrop gradient
                drawRect(
                    brush = Brush.linearGradient(colors = bgColors)
                )

                // Subtle palm/hill silhouette in background
                drawCircle(
                    color = Color.White.copy(alpha = 0.12f),
                    radius = w * 0.28f,
                    center = Offset(w * 0.78f, h * 0.24f)
                )
                val hillPath = Path().apply {
                    moveTo(0f, h * 0.85f)
                    quadraticTo(w * 0.35f, h * 0.62f, w * 0.7f, h * 0.78f)
                    lineTo(w, h * 0.68f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(hillPath, color = Color(0xFF07334A).copy(alpha = 0.28f))

                // Shoulders & work attire
                val shoulderPath = Path().apply {
                    moveTo(w * 0.12f, h)
                    quadraticTo(w * 0.18f, h * 0.72f, w * 0.5f, h * 0.70f)
                    quadraticTo(w * 0.82f, h * 0.72f, w * 0.88f, h)
                    close()
                }
                drawPath(shoulderPath, color = shirtColor)

                // Collar accent
                drawLine(
                    color = Color.White.copy(alpha = 0.65f),
                    start = Offset(w * 0.40f, h * 0.73f),
                    end = Offset(w * 0.50f, h * 0.84f),
                    strokeWidth = w * 0.03f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.65f),
                    start = Offset(w * 0.60f, h * 0.73f),
                    end = Offset(w * 0.50f, h * 0.84f),
                    strokeWidth = w * 0.03f,
                    cap = StrokeCap.Round
                )

                // Neck
                drawRoundRect(
                    color = skin.copy(alpha = 0.92f),
                    topLeft = Offset(w * 0.42f, h * 0.56f),
                    size = Size(w * 0.16f, h * 0.18f),
                    cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                )

                // Back hair / headscarf / bun
                if (hasHeadscarf) {
                    drawCircle(
                        color = Color(0xFF159B82).copy(alpha = 0.92f),
                        radius = w * 0.27f,
                        center = Offset(w * 0.5f, h * 0.43f)
                    )
                    drawRoundRect(
                        color = Color(0xFF0E7B67),
                        topLeft = Offset(w * 0.26f, h * 0.48f),
                        size = Size(w * 0.48f, h * 0.30f),
                        cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
                    )
                } else if (isFemale) {
                    drawCircle(
                        color = hair,
                        radius = w * 0.24f,
                        center = Offset(w * 0.5f, h * 0.42f)
                    )
                    if (hasJasmineBun) {
                        drawCircle(
                            color = hair,
                            radius = w * 0.11f,
                            center = Offset(w * 0.5f, h * 0.19f)
                        )
                        // Subtle jasmine garland accent
                        drawCircle(
                            color = Color(0xFFFDFBF7),
                            radius = w * 0.035f,
                            center = Offset(w * 0.43f, h * 0.22f)
                        )
                        drawCircle(
                            color = Color(0xFFFDFBF7),
                            radius = w * 0.035f,
                            center = Offset(w * 0.57f, h * 0.22f)
                        )
                    } else {
                        drawRoundRect(
                            color = hair,
                            topLeft = Offset(w * 0.27f, h * 0.36f),
                            size = Size(w * 0.46f, h * 0.30f),
                            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
                        )
                    }
                }

                // Ears
                drawCircle(color = skin, radius = w * 0.045f, center = Offset(w * 0.29f, h * 0.45f))
                drawCircle(color = skin, radius = w * 0.045f, center = Offset(w * 0.71f, h * 0.45f))

                // Face oval
                val faceWidth = w * 0.40f
                val faceHeight = h * 0.44f
                drawOval(
                    color = skin,
                    topLeft = Offset(w * 0.30f, h * 0.22f),
                    size = Size(faceWidth, faceHeight)
                )

                // Hairline / Crown
                if (!hasHeadscarf) {
                    val hairPath = Path().apply {
                        moveTo(w * 0.29f, h * 0.40f)
                        quadraticTo(w * 0.31f, h * 0.18f, w * 0.50f, h * 0.19f)
                        quadraticTo(w * 0.69f, h * 0.18f, w * 0.71f, h * 0.40f)
                        quadraticTo(w * 0.64f, h * 0.28f, w * 0.50f, h * 0.29f)
                        quadraticTo(w * 0.36f, h * 0.28f, w * 0.29f, h * 0.40f)
                        close()
                    }
                    drawPath(hairPath, color = hair)
                    if (hasSaltPepper) {
                        drawLine(
                            color = Color(0xFFD1D5DB).copy(alpha = 0.75f),
                            start = Offset(w * 0.33f, h * 0.28f),
                            end = Offset(w * 0.42f, h * 0.25f),
                            strokeWidth = w * 0.02f,
                            cap = StrokeCap.Round
                        )
                    }
                }

                // Eyebrows
                drawLine(
                    color = hair,
                    start = Offset(w * 0.37f, h * 0.38f),
                    end = Offset(w * 0.45f, h * 0.375f),
                    strokeWidth = w * 0.022f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = hair,
                    start = Offset(w * 0.55f, h * 0.375f),
                    end = Offset(w * 0.63f, h * 0.38f),
                    strokeWidth = w * 0.022f,
                    cap = StrokeCap.Round
                )

                // Warm expressive eyes
                drawCircle(color = Color(0xFF1A1412), radius = w * 0.023f, center = Offset(w * 0.415f, h * 0.425f))
                drawCircle(color = Color(0xFF1A1412), radius = w * 0.023f, center = Offset(w * 0.585f, h * 0.425f))
                drawCircle(color = Color.White, radius = w * 0.007f, center = Offset(w * 0.422f, h * 0.42f))
                drawCircle(color = Color.White, radius = w * 0.007f, center = Offset(w * 0.592f, h * 0.42f))

                // Optional spectacles
                if (hasGlasses) {
                    val frameStroke = Stroke(width = w * 0.018f)
                    drawCircle(
                        color = Color(0xFF1F2937),
                        radius = w * 0.062f,
                        center = Offset(w * 0.415f, h * 0.425f),
                        style = frameStroke
                    )
                    drawCircle(
                        color = Color(0xFF1F2937),
                        radius = w * 0.062f,
                        center = Offset(w * 0.585f, h * 0.425f),
                        style = frameStroke
                    )
                    drawLine(
                        color = Color(0xFF1F2937),
                        start = Offset(w * 0.477f, h * 0.425f),
                        end = Offset(w * 0.523f, h * 0.425f),
                        strokeWidth = w * 0.018f
                    )
                }

                // Nose bridge
                drawLine(
                    color = Color(0xFF4A2511).copy(alpha = 0.25f),
                    start = Offset(w * 0.50f, h * 0.43f),
                    end = Offset(w * 0.485f, h * 0.50f),
                    strokeWidth = w * 0.018f,
                    cap = StrokeCap.Round
                )

                // Optional Kerala bindi on some female portraits
                if (isFemale && !hasHeadscarf && hash % 3 == 0) {
                    drawCircle(
                        color = Color(0xFF9F1239),
                        radius = w * 0.014f,
                        center = Offset(w * 0.50f, h * 0.365f)
                    )
                }

                // Optional beard / moustache
                if (hasBeard) {
                    val beardColor = if (hasSaltPepper) Color(0xFF4B5563) else hair
                    drawArc(
                        color = beardColor.copy(alpha = 0.85f),
                        startAngle = 15f,
                        sweepAngle = 150f,
                        useCenter = false,
                        topLeft = Offset(w * 0.32f, h * 0.43f),
                        size = Size(w * 0.36f, h * 0.23f),
                        style = Stroke(width = w * 0.045f, cap = StrokeCap.Round)
                    )
                }
                if (hasMoustache) {
                    val mColor = if (hasSaltPepper) Color(0xFF4B5563) else hair
                    drawArc(
                        color = mColor,
                        startAngle = 200f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(w * 0.42f, h * 0.515f),
                        size = Size(w * 0.16f, h * 0.055f),
                        style = Stroke(width = w * 0.028f, cap = StrokeCap.Round)
                    )
                }

                // Friendly smile
                drawArc(
                    color = Color(0xFF6B2D1F),
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(w * 0.425f, h * 0.525f),
                    size = Size(w * 0.15f, h * 0.065f),
                    style = Stroke(width = w * 0.022f, cap = StrokeCap.Round)
                )
            }
        }

        if (showDemoCornerTag) {
            Surface(
                color = Color(0xFF07334A).copy(alpha = 0.88f),
                shape = RoundedCornerShape(topStart = 6.dp),
                modifier = Modifier.align(Alignment.BottomEnd)
            ) {
                Text(
                    text = "DEMO",
                    color = Color(0xFFA6D8C5),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }
    }
}
