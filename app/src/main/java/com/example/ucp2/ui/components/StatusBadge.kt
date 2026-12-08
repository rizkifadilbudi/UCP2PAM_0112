package com.example.ucp2.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ucp2.ui.theme.StatusTerjualBg
import com.example.ucp2.ui.theme.StatusTerjualText
import com.example.ucp2.ui.theme.StatusTersediaBg
import com.example.ucp2.ui.theme.StatusTersediaText

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val isTersedia = status.equals("tersedia", ignoreCase = true)
    val bgColor = if (isTersedia) StatusTersediaBg else StatusTerjualBg
    val textColor = if (isTersedia) StatusTersediaText else StatusTerjualText
    val label = if (isTersedia) "Tersedia" else "Terjual"

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}
