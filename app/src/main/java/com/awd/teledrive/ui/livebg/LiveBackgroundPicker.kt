package com.awd.teledrive.ui.livebg

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.awd.teledrive.R

private const val PREVIEW_OPACITY = 0.55f
private val PreviewBase = Color(0xFF0B1426)

@Composable
fun LiveBackgroundPicker(
    selected: LiveTheme,
    onSelect: (LiveTheme) -> Unit,
    modifier: Modifier = Modifier
) {
    val controller = LocalLiveBackground.current
    // ONE shared clock drives all 5 previews. It pauses on scroll / app background / Battery Saver.
    val time = rememberClock { controller.animationActive }

    Column(modifier.selectableGroup().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(stringResource(R.string.live_background), style = MaterialTheme.typography.titleMedium)
        Text(
            stringResource(R.string.live_background_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
        )
        LiveTheme.values().forEach { theme ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .selectable(theme == selected, role = Role.RadioButton) { onSelect(theme) }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(width = 96.dp, height = 64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PreviewBase)
                        .border(
                            BorderStroke(
                                if (theme == selected) 2.dp else 1.dp,
                                if (theme == selected) MaterialTheme.colorScheme.primary
                                else Color.White.copy(alpha = 0.12f)
                            ),
                            RoundedCornerShape(12.dp)
                        )
                ) {
                    if (theme != LiveTheme.MINIMAL) {
                        ThemeCanvas(theme, time, dark = true, Modifier.matchParentSize(), PREVIEW_OPACITY)
                    }
                    // fake file rows: shows the user that text stays readable
                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0.7f, 0.5f, 0.6f).forEach { f ->
                            Box(
                                Modifier.fillMaxWidth(f).height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Color.White.copy(alpha = 0.28f))
                            )
                        }
                    }
                }
                Text(
                    stringResource(theme.labelRes),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f).padding(horizontal = 16.dp)
                )
                RadioButton(selected = theme == selected, onClick = null)
            }
        }
    }
}
