package co.steale.shaderlabs.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.steale.shaderlabs.effects.Effect
import co.steale.shaderlabs.effects.EffectParameter

/**
 * UI for displaying and controlling a single effect.
 */
@Composable
fun EffectControlPanel(
    effect: Effect,
    onParameterChange: (String, Any) -> Unit,
    onToggleEnabled: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(true) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (effect.enabled) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            }
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header with effect name and controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { expanded = !expanded },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (expanded) "▼" else "▶",
                        fontSize = 12.sp,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = effect.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (effect.enabled) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        }
                    )
                }

                Row {
                    // Enable/Disable toggle
                    Switch(
                        checked = effect.enabled,
                        onCheckedChange = { onToggleEnabled() },
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    // Remove button
                    TextButton(onClick = onRemove) {
                        Text("Remove", fontSize = 12.sp)
                    }
                }
            }

            // Parameters (shown when expanded)
            if (expanded) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = effect.description,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                effect.parameters.forEach { param ->
                    when (param) {
                        is EffectParameter.FloatParam -> {
                            FloatParameterControl(
                                param = param,
                                enabled = effect.enabled,
                                onValueChange = { value ->
                                    onParameterChange(param.name, value)
                                }
                            )
                        }
                        is EffectParameter.Float2Param -> {
                            // Float2 parameters are typically controlled by drag gestures
                            // Not shown in the parameter list
                        }
                        is EffectParameter.BooleanParam -> {
                            BooleanParameterControl(
                                param = param,
                                enabled = effect.enabled,
                                onValueChange = { value ->
                                    onParameterChange(param.name, value)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * UI control for a float parameter.
 */
@Composable
fun FloatParameterControl(
    param: EffectParameter.FloatParam,
    enabled: Boolean,
    onValueChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${param.displayName}:",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(90.dp),
            color = if (enabled) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            }
        )
        Slider(
            value = param.value,
            onValueChange = onValueChange,
            valueRange = param.min..param.max,
            steps = param.step,
            enabled = enabled,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = String.format("%.${param.decimalPlaces}f", param.value),
            fontSize = 12.sp,
            modifier = Modifier.width(50.dp),
            color = if (enabled) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            }
        )
    }
}

/**
 * UI control for a boolean parameter.
 */
@Composable
fun BooleanParameterControl(
    param: EffectParameter.BooleanParam,
    enabled: Boolean,
    onValueChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${param.displayName}:",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (enabled) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            }
        )
        Switch(
            checked = param.value,
            onCheckedChange = onValueChange,
            enabled = enabled
        )
    }
}

/**
 * Dialog for selecting an effect to add.
 */
@Composable
fun AddEffectDialog(
    onDismiss: () -> Unit,
    onEffectSelected: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Effect") },
        text = {
            Column {
                Text("Select an effect to add:", fontSize = 14.sp, modifier = Modifier.padding(bottom = 8.dp))

                val effectTypes = listOf(
                    "Glass Effect" to "Advanced glass shader with refraction and reflection",
                    "Blur Effect" to "Apply blur to content",
                    "Color Tint" to "Apply a color tint overlay",
                    "Saturation" to "Adjust color saturation"
                )

                effectTypes.forEach { (name, description) ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable {
                                onEffectSelected(name)
                                onDismiss()
                            }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(description, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
