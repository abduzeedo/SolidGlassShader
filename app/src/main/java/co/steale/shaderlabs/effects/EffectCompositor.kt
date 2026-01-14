package co.steale.shaderlabs.effects

import android.graphics.RenderEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.unit.IntSize

/**
 * Manages multiple effects and composes them into a single render effect chain.
 * Effects are applied in order from first to last in the list.
 */
class EffectCompositor {

    // List of effects to be applied (order matters)
    private val _effects: SnapshotStateList<Effect> = mutableStateListOf()
    val effects: List<Effect> get() = _effects

    /**
     * Add an effect to the compositor.
     * @param effect The effect to add
     * @param index The position to insert at, or null to append to the end
     */
    fun addEffect(effect: Effect, index: Int? = null) {
        effect.initializeShader()
        if (index != null && index in 0.._effects.size) {
            _effects.add(index, effect)
        } else {
            _effects.add(effect)
        }
    }

    /**
     * Remove an effect from the compositor.
     * @param effect The effect to remove
     */
    fun removeEffect(effect: Effect) {
        _effects.remove(effect)
    }

    /**
     * Remove an effect at a specific index.
     * @param index The index of the effect to remove
     */
    fun removeEffectAt(index: Int) {
        if (index in _effects.indices) {
            _effects.removeAt(index)
        }
    }

    /**
     * Move an effect from one position to another.
     * @param fromIndex The current index of the effect
     * @param toIndex The target index for the effect
     */
    fun moveEffect(fromIndex: Int, toIndex: Int) {
        if (fromIndex in _effects.indices && toIndex in _effects.indices) {
            val effect = _effects.removeAt(fromIndex)
            _effects.add(toIndex, effect)
        }
    }

    /**
     * Clear all effects from the compositor.
     */
    fun clear() {
        _effects.clear()
    }

    /**
     * Update uniforms for all enabled effects.
     * @param size The size of the rendering surface
     */
    fun updateAllUniforms(size: IntSize) {
        _effects.filter { it.enabled }.forEach { effect ->
            effect.updateUniforms(size)
        }
    }

    /**
     * Compose all enabled effects into a single RenderEffect chain.
     * Effects are applied in order using chain composition.
     *
     * Note: Android's RenderEffect chaining applies effects in sequence:
     * content -> effect1 -> effect2 -> ... -> final output
     *
     * @return A composed RenderEffect or null if no effects are enabled
     */
    fun composeEffects(): androidx.compose.ui.graphics.RenderEffect? {
        val enabledEffects = _effects.filter { it.enabled }

        if (enabledEffects.isEmpty()) {
            return null
        }

        // For a single effect, just return it
        if (enabledEffects.size == 1) {
            return enabledEffects[0].createRenderEffect()?.asComposeRenderEffect()
        }

        // Chain multiple effects
        // Start with the first effect and chain the rest
        var composedEffect: RenderEffect? = enabledEffects[0].createRenderEffect()

        for (i in 1 until enabledEffects.size) {
            val nextEffect = enabledEffects[i].createRenderEffect()
            if (composedEffect != null && nextEffect != null) {
                // Chain: previous effect output becomes input to next effect
                composedEffect = RenderEffect.createChainEffect(composedEffect, nextEffect)
            }
        }

        return composedEffect?.asComposeRenderEffect()
    }

    /**
     * Get an effect by name.
     * @param name The name of the effect
     * @return The effect or null if not found
     */
    fun getEffectByName(name: String): Effect? {
        return _effects.find { it.name == name }
    }

    /**
     * Toggle an effect's enabled state.
     * @param effect The effect to toggle
     */
    fun toggleEffect(effect: Effect) {
        effect.enabled = !effect.enabled
    }

    /**
     * Get the number of effects in the compositor.
     */
    val size: Int get() = _effects.size

    /**
     * Check if the compositor has any effects.
     */
    val isEmpty: Boolean get() = _effects.isEmpty()

    /**
     * Check if the compositor has any enabled effects.
     */
    val hasEnabledEffects: Boolean get() = _effects.any { it.enabled }
}
