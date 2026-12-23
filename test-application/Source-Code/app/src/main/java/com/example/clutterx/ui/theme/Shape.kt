package com.example.clutterx.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes

val ClutterXShapes = Shapes(
    small = RoundedCornerShape(ClutterXRadius.small),
    medium = RoundedCornerShape(ClutterXRadius.medium),
    large = RoundedCornerShape(ClutterXRadius.card),
    extraLarge = RoundedCornerShape(ClutterXRadius.dialog)
)
