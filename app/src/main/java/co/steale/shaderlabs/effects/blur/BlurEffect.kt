package co.steale.shaderlabs.effects.blur

import androidx.compose.ui.unit.IntSize
import co.steale.shaderlabs.effects.Effect
import co.steale.shaderlabs.effects.EffectParameter
import org.intellij.lang.annotations.Language

/**
 * A simple Gaussian-style blur effect.
 */
class BlurEffect(
    initialBlurRadius: Float = 5.0f
) : Effect() {

    override val name = "Blur Effect"
    override val description = "Applies a blur to the content"

    @Language("AGSL")
    override val shaderSource = """
uniform float2 iResolution;
uniform shader content;
uniform float blurRadius; // Blur radius in pixels

half4 main(float2 fragCoord) {
    if (blurRadius <= 0.0) {
        return content.eval(fragCoord);
    }

    const int samples = 8;
    half4 sum = half4(0.0);
    float totalWeight = 0.0;

    for (int x = -samples; x <= samples; x++) {
        for (int y = -samples; y <= samples; y++) {
            float2 offset = float2(float(x), float(y)) * blurRadius / float(samples);
            float weight = 1.0;
            sum += content.eval(fragCoord + offset) * weight;
            totalWeight += weight;
        }
    }

    return sum / totalWeight;
}
"""

    private var _blurRadius = initialBlurRadius

    override val parameters: List<EffectParameter>
        get() = listOf(
            EffectParameter.FloatParam("blurRadius", "Blur Radius", _blurRadius, 0.0f, 20.0f, 100, 1)
        )

    override fun updateUniforms(size: IntSize) {
        shader?.let { s ->
            s.setFloatUniform("iResolution", size.width.toFloat(), size.height.toFloat())
            s.setFloatUniform("blurRadius", _blurRadius)
        }
    }

    override fun updateParameter(paramName: String, value: Any) {
        when (paramName) {
            "blurRadius" -> _blurRadius = value as Float
        }
    }

    override fun clone(): Effect {
        return BlurEffect(initialBlurRadius = _blurRadius)
    }
}
