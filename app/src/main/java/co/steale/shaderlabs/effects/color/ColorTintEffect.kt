package co.steale.shaderlabs.effects.color

import androidx.compose.ui.unit.IntSize
import co.steale.shaderlabs.effects.Effect
import co.steale.shaderlabs.effects.EffectParameter
import org.intellij.lang.annotations.Language

/**
 * Applies a color tint/overlay to the content.
 */
class ColorTintEffect(
    initialTintR: Float = 1.0f,
    initialTintG: Float = 1.0f,
    initialTintB: Float = 1.0f,
    initialIntensity: Float = 0.0f
) : Effect() {

    override val name = "Color Tint"
    override val description = "Applies a color tint overlay to the content"

    @Language("AGSL")
    override val shaderSource = """
uniform float2 iResolution;
uniform shader content;
uniform float3 tintColor;    // RGB tint color (0..1)
uniform float intensity;      // Tint intensity (0..1)

half4 main(float2 fragCoord) {
    half4 originalColor = content.eval(fragCoord);

    if (intensity <= 0.0) {
        return originalColor;
    }

    // Blend the original color with the tint color
    half3 tinted = mix(originalColor.rgb, half3(tintColor), intensity);

    return half4(tinted, originalColor.a);
}
"""

    private var _tintR = initialTintR
    private var _tintG = initialTintG
    private var _tintB = initialTintB
    private var _intensity = initialIntensity

    override val parameters: List<EffectParameter>
        get() = listOf(
            EffectParameter.FloatParam("tintR", "Tint Red", _tintR, 0.0f, 1.0f, 100, 2),
            EffectParameter.FloatParam("tintG", "Tint Green", _tintG, 0.0f, 1.0f, 100, 2),
            EffectParameter.FloatParam("tintB", "Tint Blue", _tintB, 0.0f, 1.0f, 100, 2),
            EffectParameter.FloatParam("intensity", "Intensity", _intensity, 0.0f, 1.0f, 100, 2)
        )

    override fun updateUniforms(size: IntSize) {
        shader?.let { s ->
            s.setFloatUniform("iResolution", size.width.toFloat(), size.height.toFloat())
            s.setFloatUniform("tintColor", _tintR, _tintG, _tintB)
            s.setFloatUniform("intensity", _intensity)
        }
    }

    override fun updateParameter(paramName: String, value: Any) {
        when (paramName) {
            "tintR" -> _tintR = value as Float
            "tintG" -> _tintG = value as Float
            "tintB" -> _tintB = value as Float
            "intensity" -> _intensity = value as Float
        }
    }

    override fun clone(): Effect {
        return ColorTintEffect(
            initialTintR = _tintR,
            initialTintG = _tintG,
            initialTintB = _tintB,
            initialIntensity = _intensity
        )
    }
}
