package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.StudioSettings
import com.example.model.LowerThirdStyle
import com.example.ui.theme.BreakingAmber
import com.example.ui.theme.BroadcastCyan
import com.example.ui.theme.NewsCrimson
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun GlobalSettingsDialog(
    settings: StudioSettings,
    onDismiss: () -> Unit,
    onSave: (
        headlineEnabled: Boolean,
        breakingNewsEnabled: Boolean,
        boxStyle: LowerThirdStyle,
        defaultHeadlineText: String,
        defaultBreakingText: String
    ) -> Unit
) {
    var headlineEnabled by remember(settings.globalHeadlineEnabled) {
        mutableStateOf(settings.globalHeadlineEnabled)
    }
    var breakingNewsEnabled by remember(settings.globalBreakingNewsEnabled) {
        mutableStateOf(settings.globalBreakingNewsEnabled)
    }
    var selectedBoxStyle by remember(settings.globalHeadlineBoxStyle) {
        mutableStateOf(settings.globalHeadlineBoxStyle)
    }
    var defaultHeadlineText by remember(settings.globalDefaultHeadlineText) {
        mutableStateOf(settings.globalDefaultHeadlineText)
    }
    var defaultBreakingText by remember(settings.globalDefaultBreakingText) {
        mutableStateOf(settings.globalDefaultBreakingText)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = StudioSurface,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, BroadcastCyan.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 560.dp)
                .heightIn(max = 760.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                            tint = BroadcastCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "গ্লোবাল ব্রডকাস্ট সেটিংস",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = "সব প্রজেক্টে হেডলাইন ও ব্রেকিং নিউজ বক্স নিয়ন্ত্রণ",
                                style = MaterialTheme.typography.labelSmall,
                                color = BroadcastCyan
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close Settings", tint = TextSecondary)
                    }
                }

                Spacer(Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = StudioSurfaceElevated,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, StudioOutline)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = "হেডলাইন বক্স (Headline Box)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "বন্ধ করলে সব প্রজেক্টে হেডলাইন বক্স লুকানো থাকবে",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                                Switch(
                                    checked = headlineEnabled,
                                    onCheckedChange = { headlineEnabled = it },
                                    modifier = Modifier.testTag("global_headline_switch")
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = "ব্রেকিং নিউজ ও স্ক্রলিং টিকার",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "চালু করলে নিচে স্ক্রলিং টিকার ও লাইভ/ব্রেকিং ব্যাজ দেখাবে",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                                Switch(
                                    checked = breakingNewsEnabled,
                                    onCheckedChange = { breakingNewsEnabled = it },
                                    modifier = Modifier.testTag("global_breaking_switch")
                                )
                            }
                        }
                    }

                    Text(
                        text = "হেডলাইন ও নিউজপেপার বক্স স্টাইল",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(LowerThirdStyle.entries) { style ->
                            val isSelected = selectedBoxStyle == style
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedBoxStyle = style },
                                label = { Text(style.label, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (style == LowerThirdStyle.NEWSPAPER_MASTHEAD) BreakingAmber else BroadcastCyan,
                                    selectedLabelColor = StudioBlack
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("global_box_style_${style.name.lowercase()}")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = defaultHeadlineText,
                        onValueChange = { defaultHeadlineText = it },
                        label = { Text("গ্লোবাল হেডলাইন টেক্সট (ঐচ্ছিক)") },
                        placeholder = { Text("খালি রাখলে প্রতিটি প্রজেক্টের নিজস্ব হেডলাইন দেখাবে") },
                        maxLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("global_headline_text_input")
                    )

                    OutlinedTextField(
                        value = defaultBreakingText,
                        onValueChange = { defaultBreakingText = it },
                        label = { Text("ব্রেকিং নিউজ স্ক্রলিং টেক্সট (ঐচ্ছিক)") },
                        placeholder = { Text("খালি রাখলে প্রতিটি প্রজেক্টের স্ক্রিপ্ট/টিকার দেখাবে") },
                        maxLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("global_breaking_text_input")
                    )

                    Surface(
                        color = StudioBlack,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, StudioOutline)
                    ) {
                        Text(
                            text = "টিপস: এখানে টেক্সট লিখে দিলে ও অপশন চালু থাকলে সব নতুন ও পুরনো প্রজেক্টের সামনে নিউজপেপার বা ব্রেকিং স্টাইলে স্ক্রল হয়ে দেখাবে। অফ করলে সব প্রজেক্ট থেকেই বন্ধ থাকবে।",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(0.42f)
                            .minimumInteractiveComponentSize()
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            onSave(
                                headlineEnabled,
                                breakingNewsEnabled,
                                selectedBoxStyle,
                                defaultHeadlineText,
                                defaultBreakingText
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NewsCrimson, contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(0.58f)
                            .minimumInteractiveComponentSize()
                            .testTag("save_global_settings_button")
                    ) {
                        Text("সব প্রজেক্টে সেভ করুন", maxLines = 1)
                    }
                }
            }
        }
    }
}
