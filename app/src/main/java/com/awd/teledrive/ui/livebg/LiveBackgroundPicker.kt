package com.awd.teledrive.ui.livebg

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.awd.teledrive.R

/**
 * Segmented theme picker (My Compressor style): one row of theme names on a
 * dark track, the selected theme is a light-blue filled button.
 */
@Composable
fun LiveBackgroundPicker(
    selected: LiveTheme,
    onSelect: (LiveTheme) -> Unit,
    modifier: Modifier = Modifier
) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val titleColor = if (dark) Color.White else Color(0xFF1C1B1F)
    val hintColor = if (dark) Color(0xFFB9BEC9) else Color(0xFF5A5F6B)
    val trackColor = if (dark) Color(0xFF262A31) else Color(0xFFE4E7EE)
    val selectedColor = Color(0xFF93CCF5)
    val selectedTextColor = Color(0xFF10222E)
    val unselectedTextColor = if (dark) Color(0xFFD5D9E0) else Color(0xFF3C414D)

    Column(modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(
            text = stringResource(R.string.live_background),
            style = MaterialTheme.typography.titleMedium,
            color = titleColor
        )
        Text(
            text = stringResource(R.string.live_background_hint),
            style = MaterialTheme.typography.bodySmall,
            color = hintColor,
            modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(trackColor)
                .padding(4.dp)
                .selectableGroup(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiveTheme.values().forEach { theme ->
                val isSelected = theme == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) selectedColor else Color.Transparent)
                        .selectable(isSelected, role = Role.RadioButton) { onSelect(theme) }
                        .padding(vertical = 12.dp, horizontal = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(theme.labelRes),
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (isSelected) selectedTextColor else unselectedTextColor,
                        maxLines = 1,
                        softWrap = false,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
