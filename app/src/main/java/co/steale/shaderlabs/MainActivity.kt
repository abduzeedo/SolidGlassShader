package co.steale.shaderlabs

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.steale.shaderlabs.effects.EffectCompositor
import co.steale.shaderlabs.effects.blur.BlurEffect
import co.steale.shaderlabs.effects.color.ColorTintEffect
import co.steale.shaderlabs.effects.color.SaturationEffect
import co.steale.shaderlabs.effects.glass.GlassEffect
import co.steale.shaderlabs.ui.AddEffectDialog
import co.steale.shaderlabs.ui.EffectControlPanel
import co.steale.shaderlabs.ui.theme.ShaderLabsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShaderLabsTheme {
                MultiEffectShaderApp()
            }
        }
    }
}

@Composable
fun MultiEffectShaderApp() {
    // Effect compositor for managing multiple effects
    val compositor = remember { EffectCompositor() }

    // State to hold the size of the rendered content
    var contentSize by remember { mutableStateOf(IntSize.Zero) }

    // State to track whether to show add effect dialog
    var showAddEffectDialog by remember { mutableStateOf(false) }

    // State for drag offset (used for glass effect center)
    var dragOffset by remember { mutableStateOf(Offset.Zero) }

    // Scroll state for controls
    val scrollState = rememberScrollState()

    // Trigger recomposition counter to force UI updates
    var recompositionTrigger by remember { mutableStateOf(0) }

    // Initialize with a glass effect
    LaunchedEffect(Unit) {
        val glassEffect = GlassEffect()
        compositor.addEffect(glassEffect)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Title
        Text(
            text = "Multi-Effect Shader Lab",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        )

        // Content preview with effects applied
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.4f)
                .clip(RoundedCornerShape(16.dp))
                .onSizeChanged {
                    contentSize = it
                    dragOffset = Offset(it.width / 2f, it.height / 2f)
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        dragOffset = (dragOffset + dragAmount).let { new ->
                            Offset(
                                x = new.x.coerceIn(0f, contentSize.width.toFloat()),
                                y = new.y.coerceIn(0f, contentSize.height.toFloat())
                            )
                        }

                        // Update glass effect center if present
                        compositor.effects.filterIsInstance<GlassEffect>().forEach { glassEffect ->
                            val normalizedX = dragOffset.x / contentSize.width
                            val normalizedY = dragOffset.y / contentSize.height
                            glassEffect.setCenter(Offset(normalizedX, normalizedY))
                        }
                    }
                }
                .graphicsLayer {
                    if (contentSize.width > 0 && contentSize.height > 0) {
                        compositor.updateAllUniforms(contentSize)
                        renderEffect = compositor.composeEffects()
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "GLASS\nPROPERTIES",
                        fontSize = 44.sp,
                        lineHeight = 50.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Glass is an amorphous solid, meaning it lacks a long-range ordered atomic structure. This unique atomic arrangement gives rise to its characteristic properties including optical transparency, mechanical brittleness, thermal insulation, and chemical resistance.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .fillMaxWidth()
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Add Effect Button
        Button(
            onClick = { showAddEffectDialog = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Add Effect")
        }

        Spacer(Modifier.height(8.dp))

        // Effect List and Controls
        Text(
            text = "Effects (${compositor.size})",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.6f)
                .verticalScroll(scrollState)
        ) {
            compositor.effects.forEachIndexed { index, effect ->
                EffectControlPanel(
                    effect = effect,
                    onParameterChange = { paramName, value ->
                        effect.updateParameter(paramName, value)
                        recompositionTrigger++
                    },
                    onToggleEnabled = {
                        compositor.toggleEffect(effect)
                        recompositionTrigger++
                    },
                    onRemove = {
                        compositor.removeEffect(effect)
                        recompositionTrigger++
                    }
                )
            }

            if (compositor.isEmpty) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Text(
                        text = "No effects added. Click '+ Add Effect' to get started!",
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    // Add Effect Dialog
    if (showAddEffectDialog) {
        AddEffectDialog(
            onDismiss = { showAddEffectDialog = false },
            onEffectSelected = { effectName ->
                val newEffect = when (effectName) {
                    "Glass Effect" -> GlassEffect()
                    "Blur Effect" -> BlurEffect()
                    "Color Tint" -> ColorTintEffect()
                    "Saturation" -> SaturationEffect()
                    else -> null
                }
                newEffect?.let {
                    compositor.addEffect(it)
                    recompositionTrigger++
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ShaderLabsTheme {
        MultiEffectShaderApp()
    }
}
