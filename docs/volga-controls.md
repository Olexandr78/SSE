# GAZ-24-10 Volga

The Volga is a server-authoritative driveable vehicle for Minecraft 1.17.1 / Forge 37.1.1. The current model is a low-poly block-built GAZ-24-10 approximation using vanilla block textures; it does not require a resource pack.

## Getting the car

Craft a Volga key from 3 iron ingots and 1 redstone. Use the key to spawn the car in front of you and automatically take the driver's seat. The key has a short cooldown to prevent accidental repeated spawning.

## Driving and gearbox

The car has four forward gears and reverse. Gear selection only changes while the clutch is pressed. The clutch disconnects engine torque, so pressing it makes the car coast. Braking slows the car; steering becomes more effective as speed rises. If control packets stop arriving, the server releases the throttle and applies a light safety brake.

### Keyboard

- W: accelerator; S: brake; A/D: steering.
- Left Ctrl: clutch.
- Z/X/C/V: gears 1–4 while clutch is held; B: reverse.

### Esperanza EGW102 — DirectInput defaults

Use the wheel's PC Direct-X mode (the manual identifies this as the default PC mode):

- Steering: joystick X axis (axis 0).
- Accelerator and brake: shared Y axis (axis 1). Gas is negative; brake is positive.
- Clutch: L1 button (Direct-X button 5, zero-based joystick button 4).
- Sequential shifter: minus (Direct-X button 7, zero-based button 6) and plus (Direct-X button 8, zero-based button 7).
- Gear changes are accepted only while the clutch is held.
- EGW102 has two pedals, not a third clutch pedal, so L1 is used as the clutch control.

The game polls the wheel through GLFW's joystick interface. Actual enumeration and axis orientation can differ between Windows drivers and wheel modes, so the mapping is configurable and still needs to be verified on the physical wheel.

## Configuration

On first driving the car, the client creates `config/sashasurvival-volga.properties`.

| Property | Default | Purpose |
|---|---:|---|
| `steering_axis` | `0` | Steering axis index |
| `pedal_mode` | `combined` | `combined` for shared pedal axis or `split` for separate axes |
| `pedal_axis` | `1` | Shared gas/brake axis |
| `throttle_axis` | `-1` | Accelerator axis in split mode |
| `brake_axis` | `-1` | Brake axis in split mode |
| `clutch_button` | `4` | Clutch button; `-1` uses keyboard |
| `gear_down_button` | `6` | Sequential downshift button |
| `gear_up_button` | `7` | Sequential upshift button |
| `joystick_id` | `-1` | `-1` auto-selects the first joystick |
| `invert_steering` | `false` | Reverse steering direction |
| `invert_combined_pedals` | `false` | Reverse shared pedal axis direction |
| `invert_throttle` | `false` | Reverse split accelerator axis |
| `invert_brake` | `false` | Reverse split brake axis |
| `invert_clutch` | `false` | Reverse clutch button state |

Axis and button indexes are zero-based. Set a missing axis/button to `-1` to use keyboard fallback where supported. Restart Minecraft after changing joystick selection or axis settings.
