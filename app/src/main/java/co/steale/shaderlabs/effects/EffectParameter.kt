package co.steale.shaderlabs.effects

/**
 * Represents a parameter for a shader effect.
 * Each parameter has a name, current value, and range constraints.
 */
sealed class EffectParameter {
    abstract val name: String
    abstract val displayName: String

    data class FloatParam(
        override val name: String,
        override val displayName: String,
        val value: Float,
        val min: Float,
        val max: Float,
        val step: Int = 100,
        val decimalPlaces: Int = 2
    ) : EffectParameter()

    data class Float2Param(
        override val name: String,
        override val displayName: String,
        val x: Float,
        val y: Float
    ) : EffectParameter()

    data class BooleanParam(
        override val name: String,
        override val displayName: String,
        val value: Boolean
    ) : EffectParameter()
}
