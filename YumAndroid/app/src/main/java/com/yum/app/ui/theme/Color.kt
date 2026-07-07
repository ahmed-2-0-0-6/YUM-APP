package com.yum.app.ui.theme

import androidx.compose.ui.graphics.Color

// Exact tokens from YUM_DESIGN_SYSTEM.md §2 / §10
// Light-mode ONLY by design — do not add a dark theme.

val YumBackground = Color(0xFFFFFFFF)
val YumForeground = Color(0xFF211B1A)          // warm near-black — never pure #000
val YumPrimary = Color(0xFF2A2320)              // dark CTA buttons
val YumPrimaryForeground = Color(0xFFFFFFFF)
val YumSecondary = Color(0xFFF7F5F4)            // hero bg / placeholders / hover chips
val YumMuted = Color(0xFFF7F5F4)
val YumMutedForeground = Color(0xFF736C69)
val YumAccent = Color(0xFFC1272D)               // cherry red — the ONLY chromatic color
val YumAccentForeground = Color(0xFFFFFFFF)
val YumBorder = Color(0xFFEAE7E5)
val YumDestructive = YumAccent
val YumSaleBadgeRed = Color(0xFFDC2626)         // bg-red-600 — fixed marketing badge color

// Toast-only exceptions (the ONE place non-brand colors are allowed, per §5.8)
val YumToastSuccess = Color(0xFF16A34A)
val YumToastError = YumAccent
