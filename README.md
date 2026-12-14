# Lightning Flash (Lighting Simulator)

An Android app that simulates lightning and thunder effects for dramatic photography sessions.

Built with **Kotlin + Jetpack Compose**, it uses the device camera flash (when available), full-screen light bursts, haptic feedback, and synchronized synthesized thunder audio to create controllable storm-lighting effects.

## Features

- **Lightning discharge presets**
  - Direct Bolt
  - Forked Strike
  - Sheet / Cloud
  - Supercell Barrage
  - Strobe (10Hz) mode
- **Multiple emitter modes**
  - Back camera LED flash (hardware)
  - Screen softbox (full-screen color flash)
  - Dual mode (LED + screen)
- **Screen color temperature presets** for softbox mode
  - Cool Daylight, Electric Cyan, Deep Violet, Heat Amber, Studio Neutral
- **Capture tools**
  - Instant strike trigger
  - Shutter delay timers (3s / 5s / 10s)
  - Auto storm loop with interval presets (Frequent / Natural / Occasional)
- **Sensory effects**
  - Synchronized thunder audio (procedurally generated)
  - Haptic vibration pulses
- **Photography-friendly UI**
  - Real-time strike visualizer and session counters
  - Full-screen softbox panel mode
  - In-app photography tips

## Tech Stack

- Kotlin
- Jetpack Compose (Material 3)
- Android Camera2 (`CameraManager` torch control)
- Android AudioTrack (procedural thunder synthesis)
- Coroutines / StateFlow

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt
├── model/
│   └── LightningPreset.kt        # Presets, modes, tint/source enums
├── service/
│   ├── FlashController.kt        # Torch/screen flash + vibration orchestration
│   └── ThunderAudioPlayer.kt     # Procedural thunder audio
└── ui/
    ├── LightningScreen.kt        # Main screen + softbox overlay/panel
    ├── LightningViewModel.kt     # UI state and strike/storm logic
    ├── components/
    │   ├── LightningControls.kt
    │   ├── LightningVisualizer.kt
    │   └── PhotographyGuideDialog.kt
    └── theme/
```

## Getting Started

### Prerequisites
- Android Studio (latest stable recommended)
- Android SDK / emulator or a physical Android device
- A device with a camera flash is recommended for hardware LED mode

### Run locally
1. Clone the repository:
   ```bash
   git clone https://github.com/Sasi295/Lighting-simulator-.git
   ```
2. Open the project in **Android Studio**.
3. Let Gradle sync complete.
4. Run the `app` configuration on a device/emulator.

## Usage Tips

- Use **Screen Softbox** mode on devices without a rear flash (or for softer lighting).
- Use **3s/5s/10s delay** to sync strikes with your camera shutter.
- Try **Auto Storm** for repeated strikes while adjusting composition.
- For darker scenes, combine a longer exposure with burst presets like *Forked Strike* or *Supercell*.

## Notes

- Hardware flash support depends on the device.
- Audio/haptics may vary by device settings and OEM behavior.
- The app keeps the screen awake during sessions for photography convenience.

## License

No license specified yet.
