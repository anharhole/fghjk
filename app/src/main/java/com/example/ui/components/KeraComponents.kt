package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.HomeRepairService
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AvailabilityStatus
import com.example.model.CustomerLocation
import com.example.model.HaversineDistance
import com.example.model.LocationSource
import com.example.model.ServiceCategoryGroup
import com.example.model.WorkerProfile
import com.example.model.WorkerWithDistance
import com.example.ui.theme.AmberBadge
import com.example.ui.theme.AmberBadgeBg
import com.example.ui.theme.CoastalBlue
import com.example.ui.theme.CoconutGreen
import com.example.ui.theme.DarkText
import com.example.ui.theme.DeepOceanBlue
import com.example.ui.theme.SoftSeaMist
import com.example.ui.theme.SunshineYellow
import com.example.ui.theme.Turquoise

fun categoryIcon(group: ServiceCategoryGroup): ImageVector = when (group) {
    ServiceCategoryGroup.HOME_SERVICES -> Icons.Default.HomeRepairService
    ServiceCategoryGroup.APPLIANCE_SERVICES -> Icons.Default.Build
    ServiceCategoryGroup.CONSTRUCTION_LABOUR -> Icons.Default.Engineering
    ServiceCategoryGroup.VEHICLE_SERVICES -> Icons.Default.DirectionsCar
    ServiceCategoryGroup.BEAUTY_PERSONAL -> Icons.Default.Spa
    ServiceCategoryGroup.EVENTS -> Icons.Default.Celebration
    ServiceCategoryGroup.EDUCATION -> Icons.Default.School
    ServiceCategoryGroup.DAILY_NEEDS -> Icons.Default.ShoppingBag
}

fun categoryGradient(group: ServiceCategoryGroup): List<Color> = when (group) {
    ServiceCategoryGroup.HOME_SERVICES -> listOf(DeepOceanBlue, CoastalBlue)
    ServiceCategoryGroup.APPLIANCE_SERVICES -> listOf(CoastalBlue, Turquoise)
    ServiceCategoryGroup.CONSTRUCTION_LABOUR -> listOf(Color(0xFF1E5675), DeepOceanBlue)
    ServiceCategoryGroup.VEHICLE_SERVICES -> listOf(CoastalBlue, Color(0xFF328FB6))
    ServiceCategoryGroup.BEAUTY_PERSONAL -> listOf(Turquoise, CoconutGreen)
    ServiceCategoryGroup.EVENTS -> listOf(DeepOceanBlue, Turquoise)
    ServiceCategoryGroup.EDUCATION -> listOf(CoconutGreen, CoastalBlue)
    ServiceCategoryGroup.DAILY_NEEDS -> listOf(SunshineYellow, DeepOceanBlue)
}

@Composable
fun KeraLocalLogo(modifier: Modifier = Modifier, onLight: Boolean = false) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        listOf(DeepOceanBlue, CoastalBlue)
                    )
                )
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = "KERA LOCAL Logo",
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                text = "KERA LOCAL",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (onLight) DarkText else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Coastal Kerala Marketplace",
                style = MaterialTheme.typography.labelSmall,
                color = CoastalBlue,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun DemoProfileBanner(modifier: Modifier = Modifier) {
    Surface(
        color = AmberBadgeBg,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, AmberBadge.copy(alpha = 0.4f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = "Info",
                tint = AmberBadge,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = "Marketplace Preview Mode",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = AmberBadge
                )
                Text(
                    text = "Showing verified preview listings while local provider onboarding is underway across Kerala.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun LocationHeaderPill(
    location: CustomerLocation,
    radiusKm: Int,
    isGpsLoading: Boolean,
    onLocationClick: (() -> Unit)? = null,
    onSelectLocationClick: (() -> Unit)? = null,
    onGpsClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    unreadNotifications: Int,
    modifier: Modifier = Modifier
) {
    val clickAction = onSelectLocationClick ?: onLocationClick ?: {}
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth()
    ) {
        Surface(
            color = Color.White.copy(alpha = 0.18f),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = clickAction)
                .testTag("location_selector_pill")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Selected Location",
                    tint = Turquoise,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = location.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${location.source.label} • Within $radiusKm km",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftSeaMist,
                        maxLines = 1
                    )
                }
                if (location.source == LocationSource.DEMO_SIMULATOR) {
                    Surface(
                        color = AmberBadge,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "SIM",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.width(6.dp))

        IconButton(
            onClick = onGpsClick,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.16f))
                .testTag("gps_refresh_button")
        ) {
            if (isGpsLoading) {
                CircularProgressIndicator(
                    color = Turquoise,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.GpsFixed,
                    contentDescription = "Use Live GPS Location",
                    tint = Turquoise
                )
            }
        }

        Spacer(Modifier.width(6.dp))

        IconButton(
            onClick = onNotificationsClick,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.16f))
                .testTag("notifications_button")
        ) {
            BadgedBox(
                badge = {
                    if (unreadNotifications > 0) {
                        Badge(containerColor = Turquoise) {
                            Text(unreadNotifications.toString(), color = Color.White)
                        }
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Notifications",
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
fun WorkerCard(
    item: WorkerWithDistance,
    isFavourite: Boolean,
    isCompared: Boolean,
    onClick: () -> Unit,
    onToggleFavourite: () -> Unit,
    onToggleCompare: () -> Unit,
    onRequestClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val w = item.worker
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("worker_card_${w.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                WorkerPortraitAvatar(
                    name = w.name,
                    avatarSeed = w.avatarSeed,
                    categoryGroup = w.categoryGroup,
                    photoUri = w.photoUri,
                    size = 68.dp
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = w.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onToggleFavourite,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = if (isFavourite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = if (isFavourite) "Remove from favourites" else "Save to favourites",
                                tint = if (isFavourite) Color(0xFFD94848) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = w.profession,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CoastalBlue,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = SoftSeaMist,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "${w.locality} • ${HaversineDistance.formatDistance(item.distanceKm)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = DarkText,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Sample Rating",
                                tint = AmberBadge,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(2.dp))
                            Text(
                                text = "${w.sampleRating} (sample)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = w.specialisations.take(3).joinToString(" • "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "₹${w.startingPriceInr}${w.pricingMethod.unitSuffix}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DeepOceanBlue
                    )
                    Text(
                        text = "${w.pricingMethod.label} • ${w.availability.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (w.availability == AvailabilityStatus.AVAILABLE_TODAY) CoconutGreen
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = onToggleCompare,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.CompareArrows,
                            contentDescription = "Compare worker",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (isCompared) "Added" else "Compare", style = MaterialTheme.typography.labelMedium)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onRequestClick,
                        colors = ButtonDefaults.buttonColors(containerColor = DeepOceanBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text("Request", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = "DEMO PROFILE — Fictional sample worker (${w.experienceYears} yrs exp)",
                style = MaterialTheme.typography.labelSmall,
                color = AmberBadge,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun EmptyStateView(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SoftSeaMist.copy(alpha = 0.6f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(20.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_kera_empty_state),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (actionLabel != null && onActionClick != null) {
                Spacer(Modifier.height(12.dp))
                FilledTonalButton(
                    onClick = onActionClick,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun GoogleSignInButton(
    isLoading: Boolean,
    label: String = "Sign in with Google",
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = !isLoading,
        colors = ButtonDefaults.buttonColors(containerColor = DeepOceanBlue),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("google_sign_in_button")
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.dp,
                modifier = Modifier.size(22.dp)
            )
        } else {
            Icon(
                imageVector = Icons.Default.VerifiedUser,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun LocationHeaderBar(
    location: CustomerLocation,
    radiusKm: Int,
    isGpsLoading: Boolean,
    onLocationClick: (() -> Unit)? = null,
    onSelectLocationClick: (() -> Unit)? = null,
    onGpsClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    unreadNotifications: Int,
    modifier: Modifier = Modifier
) {
    LocationHeaderPill(
        location = location,
        radiusKm = radiusKm,
        isGpsLoading = isGpsLoading,
        onLocationClick = onLocationClick,
        onSelectLocationClick = onSelectLocationClick,
        onGpsClick = onGpsClick,
        onNotificationsClick = onNotificationsClick,
        unreadNotifications = unreadNotifications,
        modifier = modifier
    )
}
