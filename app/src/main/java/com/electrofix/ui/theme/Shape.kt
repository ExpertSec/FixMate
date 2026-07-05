package com.electrofix.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val ElectroFixShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small      = RoundedCornerShape(8.dp),
    medium     = RoundedCornerShape(12.dp),
    large      = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

// Convenience aliases
val ShapeSm  = RoundedCornerShape(8.dp)
val ShapeMd  = RoundedCornerShape(12.dp)
val ShapeLg  = RoundedCornerShape(16.dp)
val ShapeXl  = RoundedCornerShape(20.dp)
val ShapeXxl = RoundedCornerShape(24.dp)
val ShapeCircle = RoundedCornerShape(50)
