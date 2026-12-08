package com.phoneuse.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Compact KELTA monogram; flat geometry remains crisp at launcher and toolbar sizes. */
@Composable
fun KeltaMark(modifier: Modifier = Modifier, size: Dp = 40.dp) {
    val shape = RoundedCornerShape(size * 0.28f)
    Box(
        modifier = modifier.size(size).clip(shape)
            .background(Color(0xFF09070D))
            .border(1.dp, Color(0xFF6631A8), shape)
            .padding(size * 0.06f),
        contentAlignment = Alignment.Center,
    ) {
        Text("K", fontSize = (size.value * 0.62f).sp, lineHeight = (size.value * 0.68f).sp,
            fontWeight = FontWeight.Black, color = Color.White, letterSpacing = (-1.5).sp)
        Box(Modifier.align(Alignment.TopEnd).padding(2.dp).size(size * 0.11f)
            .clip(CircleShape).background(Color(0xFFB65CFF)))
    }
}
