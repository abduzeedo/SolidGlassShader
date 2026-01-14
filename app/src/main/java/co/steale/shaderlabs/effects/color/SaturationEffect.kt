package co.steale.shaderlabs.effects.color

import androidx.compose.ui.unit.IntSize
import co.steale.shaderlabs.effects.Effect
import co.steale.shaderlabs.effects.EffectParameter
import org.intellij.lang.annotations.Language

/**
 * Adjusts the saturation of the content.
 */
class SaturationEffect(
    initialSaturation: Float = 1.0f
) : Effect() {

    override val name = "Saturation"
    override val description = "Adjusts color saturation (0 = grayscale, 1 = normal, >1 = oversaturated)"

    @Language("AGSL")
    override val shaderSource = """
uniform float2 iResolution;
uniform shader content;
uniform float saturation; // Saturation multiplier (0 = grayscale, 1 = normal, >1 = oversaturated)

half4 main(float2 fragCoord) {
    half4 color = content.eval(fragCoord);

    // Calculate luminance (perceived brightness)
    float luma = dot(color.rgb, half3(0.299, 0.587, 0.114));

    // Mix between grayscale and original color based on saturation
    half3 result = mix(half3(luma), color.rgb, saturation);

    return half4(result, color.a);
}
"""

    private var _saturation = initialSaturation

    override val parameters: List<EffectParameter>
        get() = listOf(
            EffectParameter.FloatParam("saturation", "Saturation", _saturation, 0.0f, 2.0f, 100, 2)
        )

    override fun updateUniforms(size: IntSize) {
        shader?.let { s ->
            s.setFloatUniform("iResolution", size.width.toFloat(), size.height.toFloat())
            s.setFloatUniform("saturation", _saturation)
        }
    }

    override fun updateParameter(paramName: String, value: Any) {
        when (paramName) {
            "saturation" -> _saturation = value as Float
        }
    }

    override fun clone(): Effect {
        return SaturationEffect(initialSaturation = _saturation)
    }
}
