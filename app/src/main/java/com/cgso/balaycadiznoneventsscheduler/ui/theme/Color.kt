package com.cgso.balaycadiznoneventsscheduler.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Light SaaS Neutrals
val LightBackground = Color(0xFFF8FAFC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF1F5F9)
val LightBorder = Color(0xFFE2E8F0)
val LightTextPrimary = Color(0xFF0F172A)
val LightTextSecondary = Color(0xFF475569)
val LightPrimary = Color(0xFF1D4ED8)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFDBEAFE)
val LightOnPrimaryContainer = Color(0xFF1E3A8A)
val LightSecondary = Color(0xFF0F766E)
val LightSecondaryContainer = Color(0xFFCCFBF1)
val LightOnSecondaryContainer = Color(0xFF134E4A)
val LightError = Color(0xFFDC2626)
val LightErrorContainer = Color(0xFFFEE2E2)
val LightOnErrorContainer = Color(0xFF991B1B)

// Dark SaaS Neutrals
val DarkBackground = Color(0xFF0B1120)
val DarkSurface = Color(0xFF111827)
val DarkSurfaceVariant = Color(0xFF1E293B)
val DarkBorder = Color(0xFF283548)
val DarkTextPrimary = Color(0xFFF8FAFC)
val DarkTextSecondary = Color(0xFF94A3B8)
val DarkPrimary = Color(0xFF60A5FA)
val DarkOnPrimary = Color(0xFF082F49)
val DarkPrimaryContainer = Color(0xFF1E3A8A)
val DarkOnPrimaryContainer = Color(0xFFDBEAFE)
val DarkSecondary = Color(0xFF2DD4BF)
val DarkSecondaryContainer = Color(0xFF134E4A)
val DarkOnSecondaryContainer = Color(0xFFCCFBF1)
val DarkError = Color(0xFFF87171)
val DarkErrorContainer = Color(0xFF7F1D1D)
val DarkOnErrorContainer = Color(0xFFFEE2E2)

@Immutable
data class BadgeStyle(
    val container: Color,
    val content: Color,
    val border: Color
)

@Immutable
data class AppStatusColors(
    val confirmed: BadgeStyle,
    val tentative: BadgeStyle,
    val cancelled: BadgeStyle,
    val government: BadgeStyle,
    val privateEvent: BadgeStyle,
    val paid: BadgeStyle,
    val partial: BadgeStyle,
    val unpaid: BadgeStyle,
    val exempt: BadgeStyle,
    val waived: BadgeStyle,
    val cardBorder: Color,
    val mutedText: Color
)

val LightStatusColors = AppStatusColors(
    confirmed = BadgeStyle(
        container = Color(0xFFECFDF5),
        content = Color(0xFF047857),
        border = Color(0xFFA7F3D0)
    ),
    tentative = BadgeStyle(
        container = Color(0xFFFFFBEB),
        content = Color(0xFFB45309),
        border = Color(0xFFFDE68A)
    ),
    cancelled = BadgeStyle(
        container = Color(0xFFFEF2F2),
        content = Color(0xFFB91C1C),
        border = Color(0xFFFECACA)
    ),
    government = BadgeStyle(
        container = Color(0xFFEFF6FF),
        content = Color(0xFF1D4ED8),
        border = Color(0xFFBFDBFE)
    ),
    privateEvent = BadgeStyle(
        container = Color(0xFFF5F3FF),
        content = Color(0xFF6D28D9),
        border = Color(0xFFDDD6FE)
    ),
    paid = BadgeStyle(
        container = Color(0xFFECFDF5),
        content = Color(0xFF047857),
        border = Color(0xFFA7F3D0)
    ),
    partial = BadgeStyle(
        container = Color(0xFFFFFBEB),
        content = Color(0xFFB45309),
        border = Color(0xFFFDE68A)
    ),
    unpaid = BadgeStyle(
        container = Color(0xFFFEF2F2),
        content = Color(0xFFB91C1C),
        border = Color(0xFFFECACA)
    ),
    exempt = BadgeStyle(
        container = Color(0xFFF0F9FF),
        content = Color(0xFF0369A1),
        border = Color(0xFFBAE6FD)
    ),
    waived = BadgeStyle(
        container = Color(0xFFF1F5F9),
        content = Color(0xFF475569),
        border = Color(0xFFCBD5E1)
    ),
    cardBorder = LightBorder,
    mutedText = LightTextSecondary
)

val DarkStatusColors = AppStatusColors(
    confirmed = BadgeStyle(
        container = Color(0xFF064E3B),
        content = Color(0xFF6EE7B7),
        border = Color(0xFF065F46)
    ),
    tentative = BadgeStyle(
        container = Color(0xFF451A03),
        content = Color(0xFFFCD34D),
        border = Color(0xFF78350F)
    ),
    cancelled = BadgeStyle(
        container = Color(0xFF450A0A),
        content = Color(0xFFFCA5A5),
        border = Color(0xFF7F1D1D)
    ),
    government = BadgeStyle(
        container = Color(0xFF172554),
        content = Color(0xFF93C5FD),
        border = Color(0xFF1E3A8A)
    ),
    privateEvent = BadgeStyle(
        container = Color(0xFF2E1065),
        content = Color(0xFFC4B5FD),
        border = Color(0xFF4C1D95)
    ),
    paid = BadgeStyle(
        container = Color(0xFF064E3B),
        content = Color(0xFF6EE7B7),
        border = Color(0xFF065F46)
    ),
    partial = BadgeStyle(
        container = Color(0xFF451A03),
        content = Color(0xFFFCD34D),
        border = Color(0xFF78350F)
    ),
    unpaid = BadgeStyle(
        container = Color(0xFF450A0A),
        content = Color(0xFFFCA5A5),
        border = Color(0xFF7F1D1D)
    ),
    exempt = BadgeStyle(
        container = Color(0xFF082F49),
        content = Color(0xFF7DD3FC),
        border = Color(0xFF0C4A6E)
    ),
    waived = BadgeStyle(
        container = Color(0xFF1E293B),
        content = Color(0xFFCBD5E1),
        border = Color(0xFF334155)
    ),
    cardBorder = DarkBorder,
    mutedText = DarkTextSecondary
)
