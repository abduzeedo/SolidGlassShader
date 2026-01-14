package co.steale.shaderlabs.effects

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import androidx.compose.ui.unit.IntSize

/**
 * Base interface for all shader effects.
 * Each effect manages its own shader, parameters, and rendering logic.
 */
abstract class Effect {
    abstract val name: String
    abstract val description: String
    abstract val shaderSource: String

    // Effect state
    var enabled: Boolean = true

    // Runtime shader instance
    protected var shader: RuntimeShader? = null

    // Parameters for this effect
    abstract val parameters: List<EffectParameter>

    /**
     * Initialize or recreate the shader.
     * Called when the effect is first created or needs to be recompiled.
     */
    open fun initializeShader() {
        shader = RuntimeShader(shaderSource)
    }

    /**
     * Update shader uniforms based on current parameter values.
     * @param size The size of the rendering surface
     */
    abstract fun updateUniforms(size: IntSize)

    /**
     * Update a specific parameter value.
     * @param paramName The name of the parameter to update
     * @param value The new value for the parameter
     */
    abstract fun updateParameter(paramName: String, value: Any)

    /**
     * Get a parameter by name.
     * @param paramName The name of the parameter
     * @return The parameter or null if not found
     */
    fun getParameter(paramName: String): EffectParameter? {
        return parameters.find { it.name == paramName }
    }

    /**
     * Create a RenderEffect from this shader effect.
     * @return A RenderEffect that can be applied to a graphics layer
     */
    fun createRenderEffect(): RenderEffect? {
        if (!enabled) return null
        return shader?.let {
            RenderEffect.createRuntimeShaderEffect(it, "content")
        }
    }

    /**
     * Clone this effect with its current parameter values.
     * Useful for creating presets or duplicating effects.
     */
    abstract fun clone(): Effect
}
