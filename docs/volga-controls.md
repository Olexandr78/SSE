# GAZ-24-10 Volga controls

The Volga reads joystick axes/buttons on the client and sends controls to the server.

## Esperanza EGW102 — DirectInput defaults

Use the wheel's PC Direct-X mode (the manual identifies this as the default PC mode):

- Steering: joystick X axis (axis 0).
- Accelerator and brake: shared Y axis (axis 1). Gas is negative; brake is positive.
- Clutch: L1 button (Direct-X button 5, zero-based joystick button 4).
- Sequential shifter: minus (Direct-X button 7, zero-based button 6) and plus (Direct-X button 8, zero-based button 7).
- Gear changes are accepted only while the clutch is held.
- EGW102 has two pedals, not a third clutch pedal, so L1 is used as the clutch control.

## Keyboard fallback

- W: accelerator; S: brake; A/D: steering.
- Left Ctrl: clutch.
- Z/X/C/V: gears 1–4 while clutch is held; B: reverse.

## Configuration

On first driving the car, the client creates config/sashasurvival-volga.properties.

Edit steering_axis, pedal_mode (combined or split), pedal_axis, throttle_axis, brake_axis, clutch_button, gear_down_button, and gear_up_button if the device reports a different layout. Set an axis or button index to -1 to use keyboard input. Button indexes are zero-based.
