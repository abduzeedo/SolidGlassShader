# Multi-Effect Shader Lab - Android Compose

This project demonstrates a **scalable multi-effect shader system** built with Android's Jetpack Compose and AGSL (Android Graphics Shading Language). The application features a modular architecture that allows you to dynamically add, remove, and combine multiple shader effects in real-time.

**New in v2.0:** Complete architectural refactor to support unlimited shader effects with a clean, extensible design!

<img src="https://abduzeedo.com/sites/default/files/styles/max_2600x2600/public/originals/hero_glass-shader.jpg.webp?itok=1szeDzJs"/>

## Features

### Core Architecture
*   **🎨 Multi-Effect System:** Add multiple shader effects to the same content layer
*   **🔄 Dynamic Composition:** Add, remove, and reorder effects at runtime
*   **⚡ Effect Chaining:** Effects are chained using Android's RenderEffect API
*   **🎛️ Per-Effect Controls:** Each effect has its own enable/disable toggle and parameters
*   **🏗️ Modular Design:** Easy to extend with new custom effects

### Built-in Effects

#### 1. Glass Effect (Advanced)
*   Interactive draggable circular lens
*   Real-time refraction using Snell's Law
*   Fresnel-based reflection
*   Specular highlights with smooth bevel
*   Cast shadow beneath lens
*   Chromatic aberration (RGB color separation)
*   Frosted glass blur effect
*   **Parameters:** Radius, IOR, Highlight, Bevel, Thickness, Shadow, Chromatic, Frosted

#### 2. Blur Effect
*   Gaussian-style blur filter
*   **Parameters:** Blur radius (0-20 pixels)

#### 3. Color Tint Effect
*   Apply color overlay/tint
*   **Parameters:** RGB color, Intensity

#### 4. Saturation Effect
*   Adjust color saturation
*   **Parameters:** Saturation (0 = grayscale, 1 = normal, >1 = oversaturated)

*   Demo: https://youtube.com/shorts/fgomVJwwMFs?si=vwecFL0OU7efFNtE

## How it Works

The application uses a **modular effect system** where each effect is an independent `RuntimeShader` that can be composed with others.

### Effect Pipeline
```
Content → Effect 1 → Effect 2 → Effect 3 → Final Output
```

Example combinations:
- **Glass + Blur:** Refracted content with soft edges
- **Saturation + Tint:** Grayscale content with blue overlay
- **All Effects:** Desaturated → Tinted → Glass refraction → Final blur

### Architecture Components

1. **Effect Base Class** (`Effect.kt`)
   - Abstract base for all shader effects
   - Manages shader lifecycle and uniforms
   - Provides parameter interface
   - Supports enable/disable state

2. **Effect Compositor** (`EffectCompositor.kt`)
   - Manages list of effects in render order
   - Chains effects using `RenderEffect.createChainEffect()`
   - Updates uniforms for all enabled effects
   - Provides add/remove/toggle functionality

3. **Individual Effects** (e.g., `GlassEffect.kt`, `BlurEffect.kt`)
   - Each effect is self-contained with its own AGSL shader
   - Defines its parameters and valid ranges
   - Implements uniform update logic
   - Independent and reusable

4. **Dynamic UI** (`EffectUI.kt`)
   - Collapsible panels for each effect
   - Auto-generated parameter controls
   - Add/remove effect dialog
   - Enable/disable toggles

See [ARCHITECTURE.md](ARCHITECTURE.md) for detailed technical documentation.

## Code Structure

```
app/src/main/java/co/steale/shaderlabs/
├── MainActivity.kt                    # Main app entry & MultiEffectShaderApp composable
├── effects/                           # Effect system
│   ├── Effect.kt                      # Abstract base class for all effects
│   ├── EffectParameter.kt             # Parameter type definitions
│   ├── EffectCompositor.kt            # Multi-effect manager & compositor
│   ├── glass/
│   │   └── GlassEffect.kt            # Glass shader effect
│   ├── blur/
│   │   └── BlurEffect.kt             # Blur effect
│   └── color/
│       ├── ColorTintEffect.kt        # Color tint overlay
│       └── SaturationEffect.kt       # Saturation adjustment
└── ui/
    ├── EffectUI.kt                    # Effect control panels & dialogs
    └── theme/                         # Material 3 theme
```

**Key Files:**
- **`Effect.kt`**: Base abstraction for shader effects
- **`EffectCompositor.kt`**: Manages and chains multiple effects
- **`GlassEffect.kt`**: Advanced glass shader (extracted from original monolithic implementation)
- **`EffectUI.kt`**: Reusable UI components for effect controls
- **`MainActivity.kt`**: Main app UI with effect management

## Getting Started

1.  Clone the repository.
2.  Open the project in Android Studio (latest stable version recommended).
3.  Ensure you have an Android device or emulator running API level 33 (Android 13) or higher, as `RuntimeShader` was introduced in this version.
4.  Build and run the application.

## Usage

### Basic Usage
1. **Add Effects:** Tap the "+ Add Effect" button to add new effects
2. **Control Effects:** Expand effect panels to adjust parameters
3. **Enable/Disable:** Toggle effects on/off without removing them
4. **Remove Effects:** Remove effects you no longer need
5. **Drag Glass Lens:** Drag on the preview to move glass effect position

### Creating Effect Combinations

**Example 1: Dramatic Glass**
```
1. Add Glass Effect
2. Set IOR to 1.8 (high refraction)
3. Set Highlight to 2.0 (strong highlights)
4. Enable Chromatic Aberration
```

**Example 2: Dreamy Blur**
```
1. Add Saturation (set to 0.5)
2. Add Color Tint (set to soft blue)
3. Add Blur (set radius to 10)
4. Add Glass Effect (subtle)
```

**Example 3: Frosted Glass Window**
```
1. Add Glass Effect
2. Set Frosted to 0.015
3. Increase Shadow to 0.5
4. Add slight Blur (radius 3)
```

## Adding Custom Effects

See [ARCHITECTURE.md](ARCHITECTURE.md) for a complete guide on creating custom effects. Basic steps:

1. Create a new effect class extending `Effect`
2. Define AGSL shader code
3. Declare parameters
4. Implement uniform updates
5. Register in the UI dialog

Example:
```kotlin
class MyEffect : Effect() {
    override val name = "My Effect"
    override val description = "What this effect does"

    @Language("AGSL")
    override val shaderSource = """
        uniform shader content;
        half4 main(float2 fragCoord) {
            // Your shader code here
            return content.eval(fragCoord);
        }
    """
    // ... implement abstract methods
}
```

## Potential Improvements & Future Work

*   **✅ Multi-Effect System** (Completed)
*   **✅ Modular Architecture** (Completed)
*   **✅ Dynamic Effect Management** (Completed)
*   **🔜 Effect Reordering:** Drag-and-drop to change effect order
*   **🔜 Effect Presets:** Save/load favorite effect combinations
*   **🔜 Effect Categories:** Organize effects (Color, Distortion, Blur, etc.)
*   **🔜 Blend Modes:** Custom blending between effects
*   **🔜 More Effects:** Pixelate, Vignette, Edge Detection, Color Grading
*   **🔜 Environment Mapping:** Reflect environment onto glass surface
*   **🔜 Caustics:** Simulate light patterns through glass
*   **🔜 Performance Monitoring:** FPS counter and render time display
*   **🔜 Effect Library:** Import/export custom effects

## Requirements

*   Android Studio (latest stable version)
*   Android API Level 35+ (Android 13 or higher) for `RuntimeShader` support
*   Kotlin 1.9+
*   Jetpack Compose

## Performance Notes

- Each effect adds one render pass
- Glass effect is computationally expensive (625 samples for frosted blur)
- Recommended: Keep total effects under 5-7 for smooth 60fps
- Disable unused effects rather than removing them to preserve settings

## Technical Highlights

- **AGSL Shaders:** Custom shader code running on GPU
- **RenderEffect Chaining:** Native Android effect composition
- **Reactive State:** Compose state management for real-time updates
- **Modular Design:** SOLID principles with clear separation of concerns
- **Type-Safe Parameters:** Sealed class hierarchy for parameter types
- **Lifecycle Management:** Proper shader initialization and cleanup

## Documentation

- **[ARCHITECTURE.md](ARCHITECTURE.md)** - Detailed technical architecture
- **Code Comments** - Inline documentation in shader code
- **Effect Classes** - Self-documenting parameter definitions

## Contribution

Contributions are welcome! Areas of interest:
- 🎨 New shader effects
- ⚡ Performance optimizations
- 🎛️ UI/UX improvements
- 📚 Documentation
- 🧪 Testing

Feel free to fork the project, experiment with shader code, and submit pull requests!

## License

See LICENSE file for details.

## Credits

Original glass shader concept and implementation by Abdu Zeedo.
Multi-effect architecture refactor for scalability and extensibility.
